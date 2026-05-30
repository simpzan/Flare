package dev.dimension.flare.ui.presenter.web

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import dev.dimension.flare.common.decodeJson
import dev.dimension.flare.data.datasource.microblog.AuthenticatedMicroblogDataSource
import dev.dimension.flare.data.datasource.microblog.ComposeData
import dev.dimension.flare.data.datasource.microblog.ProfileTab
import dev.dimension.flare.data.datasource.microblog.datasource.ListDataSource
import dev.dimension.flare.data.datasource.microblog.list.ListMetaData
import dev.dimension.flare.data.datasource.microblog.paging.RemoteLoader
import dev.dimension.flare.data.model.AvatarShape
import dev.dimension.flare.data.model.BottomBarBehavior
import dev.dimension.flare.data.model.BottomBarStyle
import dev.dimension.flare.data.model.DataExport
import dev.dimension.flare.data.model.PostActionStyle
import dev.dimension.flare.data.model.Theme
import dev.dimension.flare.data.model.TimelineDisplayMode
import dev.dimension.flare.data.model.VideoAutoplay
import dev.dimension.flare.data.model.appearance.AppearanceKey
import dev.dimension.flare.data.model.appearance.AppearanceKeys
import dev.dimension.flare.data.model.appearance.GlobalAppearance
import dev.dimension.flare.data.model.appearance.TimelineAppearance
import dev.dimension.flare.data.repository.AccountRepository
import dev.dimension.flare.data.repository.LocalFilterRepository
import dev.dimension.flare.data.repository.SettingsRepository
import dev.dimension.flare.data.repository.accountServiceFlow
import dev.dimension.flare.model.AccountType
import dev.dimension.flare.model.MicroBlogKey
import dev.dimension.flare.model.PlatformType
import dev.dimension.flare.ui.model.UiAccount
import dev.dimension.flare.ui.model.UiKeywordFilter
import dev.dimension.flare.ui.model.UiState
import dev.dimension.flare.ui.model.UiTimelineV2
import dev.dimension.flare.ui.model.collectAsUiState
import dev.dimension.flare.ui.presenter.ExportDataPresenter
import dev.dimension.flare.ui.presenter.ImportSettingsPresenter
import dev.dimension.flare.ui.presenter.PresenterBase
import dev.dimension.flare.ui.presenter.compose.ComposeStatus
import dev.dimension.flare.ui.presenter.home.DeepLinkPresenter
import dev.dimension.flare.ui.presenter.home.TimelinePresenter
import dev.dimension.flare.ui.presenter.settings.ImportAppDatabasePresenter
import dev.dimension.flare.ui.route.DeeplinkRoute
import dev.dimension.flare.web.shared.WebPresenter
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private fun microBlogKey(
    host: String,
    id: String,
): MicroBlogKey = MicroBlogKey(host = host, id = id)

private fun encodeWebComponent(value: String): String {
    val hex = "0123456789ABCDEF"
    return buildString {
        value.encodeToByteArray().forEach { byte ->
            val unsigned = byte.toInt() and 0xff
            val char = unsigned.toChar()
            if (
                char in 'A'..'Z' ||
                char in 'a'..'z' ||
                char in '0'..'9' ||
                char == '-' ||
                char == '.' ||
                char == '_' ||
                char == '~'
            ) {
                append(char)
            } else {
                append('%')
                append(hex[unsigned shr 4])
                append(hex[unsigned and 0x0f])
            }
        }
    }
}

private fun MicroBlogKey.toWebPathSegment(): String =
    "${encodeWebComponent(host)}/${encodeWebComponent(id)}"

private fun AccountType.toWebQuery(): String =
    when (this) {
        is AccountType.Specific ->
            "accountHost=${encodeWebComponent(accountKey.host)}&accountId=${encodeWebComponent(accountKey.id)}"
        is AccountType.GuestHost -> "accountHost=${encodeWebComponent(host)}"
        else -> ""
    }

private fun appendQuery(
    path: String,
    vararg parts: String?,
): String {
    val query = parts.filterNot { it.isNullOrBlank() }.joinToString("&")
    return if (query.isBlank()) path else "$path?$query"
}

private fun queryPart(
    key: String,
    value: String?,
): String? =
    value?.takeIf(String::isNotBlank)?.let { "$key=${encodeWebComponent(it)}" }

private fun MicroBlogKey?.toAccountQuery(): String? =
    this?.let { "accountHost=${encodeWebComponent(it.host)}&accountId=${encodeWebComponent(it.id)}" }

private inline fun <reified T : Enum<T>> enumValueOrNull(name: String): T? =
    enumValues<T>().firstOrNull { it.name == name }

private fun ULong.toColorHex(): String =
    "#${toString(16).padStart(6, '0').takeLast(6).uppercase()}"

private fun parseColorSeed(value: String): ULong? {
    val hex = value.trim().removePrefix("#")
    if (!Regex("[0-9a-fA-F]{6,16}").matches(hex)) return null
    return hex.toULongOrNull(16)
}

private fun <T : Any> updateAppearance(
    scope: kotlinx.coroutines.CoroutineScope,
    repository: SettingsRepository,
    key: AppearanceKey<T>,
    value: T,
) {
    scope.launch {
        repository.updateAppearance(key, value)
    }
}

private fun DeeplinkRoute.toWebPath(): String? =
    when (this) {
        DeeplinkRoute.Login -> "/settings/accounts"
        is DeeplinkRoute.Status.Detail ->
            appendQuery(
                "/status/${statusKey.toWebPathSegment()}",
                accountType.toWebQuery(),
            )
        is DeeplinkRoute.Status.DeleteConfirm ->
            appendQuery(
                "/status/${statusKey.toWebPathSegment()}",
                accountType.toWebQuery(),
                "dialog=delete",
            )
        is DeeplinkRoute.Status.MastodonReport ->
            appendQuery(
                "/profile/${userKey.toWebPathSegment()}",
                accountType.toWebQuery(),
                "dialog=report",
                queryPart("statusHost", statusKey?.host),
                queryPart("statusId", statusKey?.id),
            )
        is DeeplinkRoute.Status.ShareSheet ->
            appendQuery(
                "/status/${statusKey.toWebPathSegment()}",
                accountType.toWebQuery(),
                "dialog=share",
                queryPart("shareUrl", shareUrl),
                queryPart("fxShareUrl", fxShareUrl),
                queryPart("fixvxShareUrl", fixvxShareUrl),
            )
        is DeeplinkRoute.Rss.Detail ->
            appendQuery(
                "/rss/detail",
                queryPart("url", url),
                queryPart("descriptionHtml", descriptionHtml),
                queryPart("title", title),
            )
        is DeeplinkRoute.Search ->
            appendQuery(
                "/search",
                queryPart("q", query),
                accountType.toWebQuery(),
            )
        DeeplinkRoute.Compose.New -> "/compose"
        is DeeplinkRoute.Compose.Reply ->
            appendQuery(
                "/compose",
                queryPart("accountHost", accountKey.host),
                queryPart("accountId", accountKey.id),
                queryPart("replyHost", statusKey.host),
                queryPart("replyId", statusKey.id),
            )
        is DeeplinkRoute.Compose.Quote ->
            appendQuery(
                "/compose",
                queryPart("accountHost", accountKey.host),
                queryPart("accountId", accountKey.id),
                queryPart("quoteHost", statusKey.host),
                queryPart("quoteId", statusKey.id),
            )
        is DeeplinkRoute.Media.Image ->
            appendQuery(
                "/media",
                queryPart("url", uri),
                queryPart("previewUrl", previewUrl),
            )
        is DeeplinkRoute.Media.StatusMedia ->
            appendQuery(
                "/status/${statusKey.toWebPathSegment()}",
                accountType.toWebQuery(),
                "media=$index",
                queryPart("previewUrl", preview),
            )
        is DeeplinkRoute.Profile.User ->
            appendQuery(
                "/profile/${userKey.toWebPathSegment()}",
                accountType.toWebQuery(),
            )
        is DeeplinkRoute.Profile.UserNameWithHost ->
            appendQuery(
                "/profile/lookup",
                queryPart("userName", userName),
                queryPart("host", host),
                accountType.toWebQuery(),
            )
        is DeeplinkRoute.DeepLinkAccountPicker ->
            data.values.firstNotNullOfOrNull { it.toWebPath() }
        is DeeplinkRoute.BlockUser ->
            appendQuery("/profile/${userKey.toWebPathSegment()}", accountKey.toAccountQuery(), "dialog=block")
        is DeeplinkRoute.UnblockUser ->
            appendQuery("/profile/${userKey.toWebPathSegment()}", accountKey.toAccountQuery(), "dialog=unblock")
        is DeeplinkRoute.MuteUser ->
            appendQuery("/profile/${userKey.toWebPathSegment()}", accountKey.toAccountQuery(), "dialog=mute")
        is DeeplinkRoute.UnmuteUser ->
            appendQuery("/profile/${userKey.toWebPathSegment()}", accountKey.toAccountQuery(), "dialog=unmute")
        is DeeplinkRoute.ReportUser ->
            appendQuery("/profile/${userKey.toWebPathSegment()}", accountKey.toAccountQuery(), "dialog=report")
        is DeeplinkRoute.AllLists ->
            "/lists/${accountKey.toWebPathSegment()}"
        is DeeplinkRoute.OpenLinkDirectly,
        is DeeplinkRoute.Timeline.XQTDeviceFollow,
        is DeeplinkRoute.Status.AddReaction,
        is DeeplinkRoute.Status.AltText,
        is DeeplinkRoute.Status.BlueskyReport,
        is DeeplinkRoute.Status.MisskeyReport,
        is DeeplinkRoute.Status.VVOComment,
        is DeeplinkRoute.Status.VVOStatus,
        is DeeplinkRoute.TwitterArticle,
        is DeeplinkRoute.Compose.VVOReplyComment,
        is DeeplinkRoute.Media.Podcast,
        is DeeplinkRoute.EditUserList,
        is DeeplinkRoute.DirectMessage,
        is DeeplinkRoute.AllDirectMessages,
        is DeeplinkRoute.Bluesky.AllFeeds,
        is DeeplinkRoute.Misskey.AllAntennas,
        is DeeplinkRoute.Misskey.AllChannels,
        -> null
    }

@WebPresenter("webDeepLink")
public class WebDeepLinkPresenter(
    private val onNavigate: (String) -> Unit,
    private val onExternalLink: (String) -> Unit,
) : PresenterBase<DeepLinkPresenter.State>() {
    @Composable
    override fun body(): DeepLinkPresenter.State =
        remember(onNavigate, onExternalLink) {
            DeepLinkPresenter(
                onRoute = { route ->
                    route.toWebPath()?.let(onNavigate)
                },
                onLink = onExternalLink,
            )
        }.body()
}

@WebPresenter("webCompose")
public class WebComposePresenter(
    private val accountHost: String?,
    private val accountId: String?,
    private val replyHost: String?,
    private val replyId: String?,
    private val quoteHost: String?,
    private val quoteId: String?,
) : PresenterBase<WebComposeState>(),
    KoinComponent {
    private val accountRepository: AccountRepository by inject()

    @Composable
    override fun body(): WebComposeState {
        val scope = rememberCoroutineScope()
        val accounts by accountRepository.allAccounts
            .map { accounts ->
                accounts
                    .filter { it.platformType == PlatformType.Mastodon }
                    .toImmutableList()
            }.collectAsUiState()
        var selectedAccountKey by remember(accountHost, accountId) {
            mutableStateOf(
                if (!accountHost.isNullOrBlank() && !accountId.isNullOrBlank()) {
                    microBlogKey(accountHost, accountId)
                } else {
                    null
                },
            )
        }
        var text by remember { mutableStateOf("") }
        var sending by remember { mutableStateOf(false) }
        var sent by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        val selectedAccount =
            accounts
                .let { it as? UiState.Success<ImmutableList<UiAccount>> }
                ?.data
                ?.firstOrNull { it.accountKey == selectedAccountKey }
                ?: accounts
                    .let { it as? UiState.Success<ImmutableList<UiAccount>> }
                    ?.data
                    ?.firstOrNull()

        return object : WebComposeState {
            override val accounts: UiState<ImmutableList<UiAccount>> = accounts
            override val selectedAccount: UiAccount? = selectedAccount
            override val text: String = text
            override val canSend: Boolean = selectedAccount != null && text.isNotBlank() && !sending
            override val sending: Boolean = sending
            override val sent: Boolean = sent
            override val error: String? = error

            override fun selectAccount(
                host: String,
                id: String,
            ) {
                selectedAccountKey = microBlogKey(host, id)
            }

            override fun setText(value: String) {
                text = value
                sent = false
                error = null
            }

            override fun send() {
                val account = selectedAccount ?: return
                if (text.isBlank() || sending) return
                sending = true
                error = null
                sent = false
                scope.launch {
                    runCatching {
                        val service =
                            accountServiceFlow(AccountType.Specific(account.accountKey), accountRepository)
                                .firstOrNull()
                        require(service is AuthenticatedMicroblogDataSource) {
                            "Selected account does not support composing"
                        }
                        service.compose(
                            data =
                                ComposeData(
                                    content = text,
                                    referenceStatus =
                                        when {
                                            !replyHost.isNullOrBlank() && !replyId.isNullOrBlank() ->
                                                ComposeData.ReferenceStatus(
                                                    ComposeStatus.Reply(microBlogKey(replyHost, replyId)),
                                                )

                                            !quoteHost.isNullOrBlank() && !quoteId.isNullOrBlank() ->
                                                ComposeData.ReferenceStatus(
                                                    ComposeStatus.Quote(microBlogKey(quoteHost, quoteId)),
                                                )

                                            else -> null
                                        },
                                ),
                            progress = {},
                        )
                    }.onSuccess {
                        text = ""
                        sent = true
                    }.onFailure {
                        error = it.message ?: it.toString()
                    }
                    sending = false
                }
            }
        }
    }
}

@Immutable
public interface WebComposeState {
    public val accounts: UiState<ImmutableList<UiAccount>>
    public val selectedAccount: UiAccount?
    public val text: String
    public val canSend: Boolean
    public val sending: Boolean
    public val sent: Boolean
    public val error: String?

    public fun selectAccount(
        host: String,
        id: String,
    )

    public fun setText(value: String)

    public fun send()
}

@WebPresenter("webListManager")
public class WebListManagerPresenter(
    private val accountHost: String?,
    private val accountId: String?,
) : PresenterBase<WebListManagerState>(),
    KoinComponent {
    private val accountRepository: AccountRepository by inject()

    @Composable
    override fun body(): WebListManagerState {
        val scope = rememberCoroutineScope()
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        var completed by remember { mutableStateOf(false) }
        val accountType: AccountType? =
            remember(accountHost, accountId) {
                if (!accountHost.isNullOrBlank() && !accountId.isNullOrBlank()) {
                    AccountType.Specific(microBlogKey(accountHost, accountId))
                } else {
                    null
                }
            }

        fun run(block: suspend (ListDataSource) -> Unit) {
            val targetAccountType = accountType
            if (targetAccountType == null) {
                error = "Mastodon account required"
                return
            }
            if (busy) return
            busy = true
            error = null
            completed = false
            scope.launch {
                runCatching {
                    val service =
                        accountServiceFlow(targetAccountType, accountRepository)
                            .firstOrNull()
                    require(service is ListDataSource) {
                        "Selected account does not support lists"
                    }
                    block(service)
                }.onSuccess {
                    completed = true
                }.onFailure {
                    error = it.message ?: it.toString()
                }
                busy = false
            }
        }

        return object : WebListManagerState {
            override val busy: Boolean = busy
            override val error: String? = error
            override val completed: Boolean = completed

            override fun clearResult() {
                error = null
                completed = false
            }

            override fun createList(
                title: String,
                description: String?,
            ) {
                val normalizedTitle = title.trim()
                if (normalizedTitle.isBlank()) return
                run {
                    it.listHandler.create(
                        ListMetaData(
                            title = normalizedTitle,
                            description = description?.trim()?.takeIf(String::isNotBlank),
                        ),
                    )
                }
            }

            override fun updateList(
                listId: String,
                title: String,
                description: String?,
            ) {
                val normalizedTitle = title.trim()
                if (listId.isBlank() || normalizedTitle.isBlank()) return
                run {
                    it.listHandler.update(
                        listId,
                        ListMetaData(
                            title = normalizedTitle,
                            description = description?.trim()?.takeIf(String::isNotBlank),
                        ),
                    )
                }
            }

            override fun deleteList(listId: String) {
                if (listId.isBlank()) return
                run {
                    it.listHandler.delete(listId)
                }
            }
        }
    }
}

@Immutable
public interface WebListManagerState {
    public val busy: Boolean
    public val error: String?
    public val completed: Boolean

    public fun clearResult()

    public fun createList(
        title: String,
        description: String?,
    )

    public fun updateList(
        listId: String,
        title: String,
        description: String?,
    )

    public fun deleteList(listId: String)
}

@WebPresenter("webProfileTimeline")
public class WebProfileTimelinePresenter(
    private val accountType: AccountType,
    private val userKey: MicroBlogKey,
    private val tab: String,
) : TimelinePresenter(),
    KoinComponent {
    private val accountRepository: AccountRepository by inject()

    override val loader: kotlinx.coroutines.flow.Flow<RemoteLoader<UiTimelineV2>>
        get() =
            accountServiceFlow(accountType, accountRepository)
                .map { service ->
                    when (tab) {
                        "Media" -> service.userTimeline(userKey, mediaOnly = true)
                        "StatusWithReplies" ->
                            service.profileTabs(userKey)
                                .firstNotNullOfOrNull {
                                    (it as? ProfileTab.Timeline)
                                        ?.takeIf { timeline -> timeline.type == ProfileTab.Timeline.Type.StatusWithReplies }
                                        ?.loader
                                }
                                ?: service.userTimeline(userKey)

                        else ->
                            service.profileTabs(userKey)
                                .firstNotNullOfOrNull {
                                    (it as? ProfileTab.Timeline)
                                        ?.takeIf { timeline -> timeline.type == ProfileTab.Timeline.Type.Status }
                                        ?.loader
                                }
                                ?: service.userTimeline(userKey)
                    }
                }
}

@WebPresenter("webAppearanceSettings")
public class WebAppearanceSettingsPresenter :
    PresenterBase<WebAppearanceSettingsState>(),
    KoinComponent {
    private val settingsRepository: SettingsRepository by inject()

    @Composable
    override fun body(): WebAppearanceSettingsState {
        val scope = rememberCoroutineScope()
        val global by settingsRepository.globalAppearance.collectAsState(GlobalAppearance.Default)
        val timeline by settingsRepository.timelineAppearance.collectAsState(TimelineAppearance.Default)

        fun <T : Any> update(
            key: AppearanceKey<T>,
            value: T,
        ) {
            updateAppearance(scope, settingsRepository, key, value)
        }

        return object : WebAppearanceSettingsState {
            override val theme: String = global.theme.name
            override val dynamicTheme: Boolean = global.dynamicTheme
            override val colorSeedHex: String = global.colorSeed.toColorHex()
            override val pureColorMode: Boolean = global.pureColorMode
            override val fontSizeDiff: Float = global.fontSizeDiff
            override val lineHeightDiff: Float = global.lineHeightDiff
            override val bottomBarStyle: String = global.bottomBarStyle.name
            override val bottomBarBehavior: String = global.bottomBarBehavior.name
            override val inAppBrowser: Boolean = global.inAppBrowser
            override val showComposeInHomeTimeline: Boolean = global.showComposeInHomeTimeline
            override val showBottomBarLabels: Boolean = global.showBottomBarLabels
            override val deckMode: Boolean = global.deckMode
            override val avatarShape: String = timeline.avatarShape.name
            override val showMedia: Boolean = timeline.showMedia
            override val showSensitiveContent: Boolean = timeline.showSensitiveContent
            override val expandMediaSize: Boolean = timeline.expandMediaSize
            override val videoAutoplay: String = timeline.videoAutoplay.name
            override val showLinkPreview: Boolean = timeline.showLinkPreview
            override val compatLinkPreview: Boolean = timeline.compatLinkPreview
            override val showNumbers: Boolean = timeline.showNumbers
            override val postActionStyle: String = timeline.postActionStyle.name
            override val fullWidthPost: Boolean = timeline.fullWidthPost
            override val absoluteTimestamp: Boolean = timeline.absoluteTimestamp
            override val showPlatformLogo: Boolean = timeline.showPlatformLogo
            override val timelineDisplayMode: String = timeline.timelineDisplayMode.name

            override fun setTheme(value: String) {
                enumValueOrNull<Theme>(value)?.let { update(AppearanceKeys.Theme, it) }
            }

            override fun setDynamicTheme(value: Boolean) {
                update(AppearanceKeys.DynamicTheme, value)
            }

            override fun setColorSeedHex(value: String) {
                parseColorSeed(value)?.let { update(AppearanceKeys.ColorSeed, it) }
            }

            override fun setPureColorMode(value: Boolean) {
                update(AppearanceKeys.PureColorMode, value)
            }

            override fun setFontSizeDiff(value: Float) {
                val fontSizeDiff = value.coerceIn(-4f, 4f)
                scope.launch {
                    settingsRepository.updateAppearance {
                        set(AppearanceKeys.FontSizeDiff, fontSizeDiff)
                            .set(AppearanceKeys.LineHeightDiff, fontSizeDiff * 2f)
                    }
                }
            }

            override fun setBottomBarStyle(value: String) {
                enumValueOrNull<BottomBarStyle>(value)?.let { update(AppearanceKeys.BottomBarStyle, it) }
            }

            override fun setBottomBarBehavior(value: String) {
                enumValueOrNull<BottomBarBehavior>(value)?.let { update(AppearanceKeys.BottomBarBehavior, it) }
            }

            override fun setInAppBrowser(value: Boolean) {
                update(AppearanceKeys.InAppBrowser, value)
            }

            override fun setShowComposeInHomeTimeline(value: Boolean) {
                update(AppearanceKeys.ShowComposeInHomeTimeline, value)
            }

            override fun setShowBottomBarLabels(value: Boolean) {
                update(AppearanceKeys.ShowBottomBarLabels, value)
            }

            override fun setAvatarShape(value: String) {
                enumValueOrNull<AvatarShape>(value)?.let { update(AppearanceKeys.AvatarShape, it) }
            }

            override fun setShowMedia(value: Boolean) {
                update(AppearanceKeys.ShowMedia, value)
            }

            override fun setShowSensitiveContent(value: Boolean) {
                update(AppearanceKeys.ShowSensitiveContent, value)
            }

            override fun setExpandMediaSize(value: Boolean) {
                update(AppearanceKeys.ExpandMediaSize, value)
            }

            override fun setVideoAutoplay(value: String) {
                enumValueOrNull<VideoAutoplay>(value)?.let { update(AppearanceKeys.VideoAutoplay, it) }
            }

            override fun setShowLinkPreview(value: Boolean) {
                update(AppearanceKeys.ShowLinkPreview, value)
            }

            override fun setCompatLinkPreview(value: Boolean) {
                update(AppearanceKeys.CompatLinkPreview, value)
            }

            override fun setShowNumbers(value: Boolean) {
                update(AppearanceKeys.ShowNumbers, value)
            }

            override fun setPostActionStyle(value: String) {
                enumValueOrNull<PostActionStyle>(value)?.let { update(AppearanceKeys.PostActionStyle, it) }
            }

            override fun setFullWidthPost(value: Boolean) {
                update(AppearanceKeys.FullWidthPost, value)
            }

            override fun setAbsoluteTimestamp(value: Boolean) {
                update(AppearanceKeys.AbsoluteTimestamp, value)
            }

            override fun setShowPlatformLogo(value: Boolean) {
                update(AppearanceKeys.ShowPlatformLogo, value)
            }

            override fun setTimelineDisplayMode(value: String) {
                enumValueOrNull<TimelineDisplayMode>(value)
                    ?.takeUnless { it == TimelineDisplayMode.Gallery }
                    ?.let { update(AppearanceKeys.TimelineDisplayMode, it) }
            }
        }
    }
}

@Immutable
public interface WebAppearanceSettingsState {
    public val theme: String
    public val dynamicTheme: Boolean
    public val colorSeedHex: String
    public val pureColorMode: Boolean
    public val fontSizeDiff: Float
    public val lineHeightDiff: Float
    public val bottomBarStyle: String
    public val bottomBarBehavior: String
    public val inAppBrowser: Boolean
    public val showComposeInHomeTimeline: Boolean
    public val showBottomBarLabels: Boolean
    public val deckMode: Boolean
    public val avatarShape: String
    public val showMedia: Boolean
    public val showSensitiveContent: Boolean
    public val expandMediaSize: Boolean
    public val videoAutoplay: String
    public val showLinkPreview: Boolean
    public val compatLinkPreview: Boolean
    public val showNumbers: Boolean
    public val postActionStyle: String
    public val fullWidthPost: Boolean
    public val absoluteTimestamp: Boolean
    public val showPlatformLogo: Boolean
    public val timelineDisplayMode: String

    public fun setTheme(value: String)

    public fun setDynamicTheme(value: Boolean)

    public fun setColorSeedHex(value: String)

    public fun setPureColorMode(value: Boolean)

    public fun setFontSizeDiff(value: Float)

    public fun setBottomBarStyle(value: String)

    public fun setBottomBarBehavior(value: String)

    public fun setInAppBrowser(value: Boolean)

    public fun setShowComposeInHomeTimeline(value: Boolean)

    public fun setShowBottomBarLabels(value: Boolean)

    public fun setAvatarShape(value: String)

    public fun setShowMedia(value: Boolean)

    public fun setShowSensitiveContent(value: Boolean)

    public fun setExpandMediaSize(value: Boolean)

    public fun setVideoAutoplay(value: String)

    public fun setShowLinkPreview(value: Boolean)

    public fun setCompatLinkPreview(value: Boolean)

    public fun setShowNumbers(value: Boolean)

    public fun setPostActionStyle(value: String)

    public fun setFullWidthPost(value: Boolean)

    public fun setAbsoluteTimestamp(value: Boolean)

    public fun setShowPlatformLogo(value: Boolean)

    public fun setTimelineDisplayMode(value: String)
}

@WebPresenter("webDataPortability")
public class WebDataPortabilityPresenter : PresenterBase<WebDataPortabilityState>() {
    @Composable
    override fun body(): WebDataPortabilityState {
        val scope = rememberCoroutineScope()
        var exportText by remember { mutableStateOf<String?>(null) }
        var busy by remember { mutableStateOf(false) }
        var imported by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        return object : WebDataPortabilityState {
            override val exportText = exportText
            override val busy = busy
            override val imported = imported
            override val error = error

            override fun exportData() {
                if (busy) return
                busy = true
                error = null
                scope.launch {
                    runCatching {
                        ExportDataPresenter().export()
                    }.onSuccess {
                        exportText = it
                    }.onFailure {
                        error = it.message ?: it.toString()
                    }
                    busy = false
                }
            }

            override fun importData(jsonContent: String) {
                if (busy) return
                busy = true
                imported = false
                error = null
                scope.launch {
                    runCatching {
                        val export = jsonContent.decodeJson(DataExport.serializer())
                        ImportAppDatabasePresenter(export.appDatabase.toString()).import()
                        ImportSettingsPresenter(export.settings.toString()).import()
                    }.onSuccess {
                        imported = true
                    }.onFailure {
                        error = it.message ?: it.toString()
                    }
                    busy = false
                }
            }
        }
    }
}

@Immutable
public interface WebDataPortabilityState {
    public val exportText: String?
    public val busy: Boolean
    public val imported: Boolean
    public val error: String?

    public fun exportData()

    public fun importData(jsonContent: String)
}

@WebPresenter("webLocalFilter")
public class WebLocalFilterPresenter :
    PresenterBase<WebLocalFilterState>(),
    KoinComponent {
    private val repository by inject<LocalFilterRepository>()

    @Composable
    override fun body(): WebLocalFilterState {
        val items by remember { repository.getAllFlow() }.collectAsUiState()
        return object : WebLocalFilterState {
            override val items: UiState<ImmutableList<UiKeywordFilter>> = items

            override fun delete(keyword: String) {
                repository.delete(keyword)
            }

            override fun addKeyword(
                keyword: String,
                forTimeline: Boolean,
                forNotification: Boolean,
                forSearch: Boolean,
                isRegex: Boolean,
            ) {
                repository.add(
                    keyword = keyword,
                    forTimeline = forTimeline,
                    forNotification = forNotification,
                    forSearch = forSearch,
                    expiredAt = null,
                    isRegex = isRegex,
                )
            }

            override fun updateKeyword(
                keyword: String,
                forTimeline: Boolean,
                forNotification: Boolean,
                forSearch: Boolean,
                isRegex: Boolean,
            ) {
                repository.update(
                    keyword = keyword,
                    forTimeline = forTimeline,
                    forNotification = forNotification,
                    forSearch = forSearch,
                    expiredAt = null,
                    isRegex = isRegex,
                )
            }
        }
    }
}

@Immutable
public interface WebLocalFilterState {
    public val items: UiState<ImmutableList<UiKeywordFilter>>

    public fun delete(keyword: String)

    public fun addKeyword(
        keyword: String,
        forTimeline: Boolean,
        forNotification: Boolean,
        forSearch: Boolean,
        isRegex: Boolean,
    )

    public fun updateKeyword(
        keyword: String,
        forTimeline: Boolean,
        forNotification: Boolean,
        forSearch: Boolean,
        isRegex: Boolean,
    )
}
