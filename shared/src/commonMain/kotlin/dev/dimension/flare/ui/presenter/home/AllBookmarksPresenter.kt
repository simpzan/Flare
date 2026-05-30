package dev.dimension.flare.ui.presenter.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import dev.dimension.flare.common.PagingState
import dev.dimension.flare.common.combineLatestFlowLists
import dev.dimension.flare.common.refreshSuspend
import dev.dimension.flare.data.datasource.microblog.AuthenticatedMicroblogDataSource
import dev.dimension.flare.data.datasource.microblog.datasource.TimelineTabConfigurationDataSource
import dev.dimension.flare.data.datasource.microblog.datasource.UserDataSource
import dev.dimension.flare.data.datasource.microblog.paging.RemoteLoader
import dev.dimension.flare.data.model.tab.SourceTimelineTabItemV2
import dev.dimension.flare.data.model.tab.TimelineTabItemV2
import dev.dimension.flare.data.repository.AccountRepository
import dev.dimension.flare.data.repository.allAccountServicesFlow
import dev.dimension.flare.ui.model.UiProfile
import dev.dimension.flare.ui.model.UiTimelineV2
import dev.dimension.flare.ui.model.map
import dev.dimension.flare.ui.model.takeSuccess
import dev.dimension.flare.ui.model.toUi
import dev.dimension.flare.ui.presenter.PresenterBase
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

public data class BookmarkAccountItem(
    val stableKey: String,
    val profile: UiProfile,
    val timelineTabItem: TimelineTabItemV2,
)

public class AllBookmarksPresenter :
    PresenterBase<AllBookmarksPresenter.State>(),
    KoinComponent {
    private val accountRepository: AccountRepository by inject()
    private val selectedAccountFlow = MutableStateFlow<UiProfile?>(null)

    @androidx.compose.runtime.Immutable
    public interface State {
        public val bookmarks: ImmutableList<BookmarkAccountItem>
        public val timeline: PagingState<UiTimelineV2>
        public val selectedAccount: UiProfile?
        public val selectedAccountIndex: Int

        public fun setAccount(profile: UiProfile)

        public suspend fun refreshSuspend()
    }

    private val accountsBookmarksFlow by lazy {
        allAccountServicesFlow(accountRepository)
            .map { accounts ->
                accounts.map { dataSource ->
                    if (
                        dataSource !is UserDataSource ||
                        dataSource !is AuthenticatedMicroblogDataSource ||
                        dataSource !is TimelineTabConfigurationDataSource
                    ) {
                        flowOf(null)
                    } else {
                        val bookmarkTabItem = dataSource.builtInTimelineTabs.firstOrNull { it.isBookmarkTimeline }
                        if (bookmarkTabItem == null) {
                            return@map flowOf(null)
                        }
                        dataSource.userHandler.userById(dataSource.accountKey.id).toUi().map { user ->
                            user.map { profile ->
                                BookmarkAccountItem(
                                    stableKey = "${profile.key.host}:${profile.key.id}",
                                    profile = profile,
                                    timelineTabItem = bookmarkTabItem,
                                )
                            }
                        }
                    }
                }
            }.combineLatestFlowLists()
            .map {
                it
                    .mapNotNull { it?.takeSuccess() }
                    .toImmutableList()
            }
    }

    private val selectedBookmarkFlow by lazy {
        combine(
            accountsBookmarksFlow,
            selectedAccountFlow,
        ) { bookmarks, selectedAccount ->
            bookmarks.firstOrNull { it.profile.key == selectedAccount?.key } ?: bookmarks.firstOrNull()
        }.distinctUntilChanged { old, new ->
            old?.timelineTabItem?.id == new?.timelineTabItem?.id
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val timelinePresenter by lazy {
        object : TimelinePresenter() {
            override val loader: Flow<RemoteLoader<UiTimelineV2>> by lazy {
                selectedBookmarkFlow
                    .filterNotNull()
                    .flatMapLatest { item ->
                        item.timelineTabItem.createPresenter().loader
                    }
            }
        }
    }

    @Composable
    override fun body(): State {
        val bookmarks by accountsBookmarksFlow.collectAsState(emptyList<BookmarkAccountItem>().toImmutableList())
        val selectedAccount by selectedAccountFlow.collectAsState()
        val selectedAccountIndex by remember {
            derivedStateOf {
                val maxIndex = (bookmarks.size - 1).coerceAtLeast(0)
                selectedAccount?.let { profile ->
                    bookmarks
                        .indexOfFirst { it.profile.key == profile.key }
                        .coerceIn(0, maxIndex)
                } ?: 0
            }
        }

        LaunchedEffect(bookmarks) {
            val current = selectedAccountFlow.value
            if (current == null || bookmarks.none { it.profile.key == current.key }) {
                selectedAccountFlow.value = bookmarks.firstOrNull()?.profile
            }
        }

        val listState = timelinePresenter.body().listState

        return object : State {
            override val bookmarks = bookmarks
            override val timeline = listState
            override val selectedAccount = selectedAccount
            override val selectedAccountIndex = selectedAccountIndex

            override fun setAccount(profile: UiProfile) {
                selectedAccountFlow.value = profile
            }

            override suspend fun refreshSuspend() {
                listState.refreshSuspend()
            }
        }
    }
}

private val TimelineTabItemV2.isBookmarkTimeline: Boolean
    get() =
        this is SourceTimelineTabItemV2 &&
            (
                source?.specId?.endsWith(".bookmark") == true ||
                    source?.specId == "vvo.favorite"
            )
