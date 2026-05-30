package dev.dimension.flare.ui.screen.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LeadingIconTab
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.dimension.flare.R
import dev.dimension.flare.common.isRefreshing
import dev.dimension.flare.data.model.BottomBarBehavior
import dev.dimension.flare.ui.component.AvatarComponent
import dev.dimension.flare.ui.component.FlareScaffold
import dev.dimension.flare.ui.component.FlareTopAppBar
import dev.dimension.flare.ui.component.LocalGlobalAppearance
import dev.dimension.flare.ui.component.RefreshContainer
import dev.dimension.flare.ui.component.TabRowIndicator
import dev.dimension.flare.ui.component.status.LazyStatusVerticalStaggeredGrid
import dev.dimension.flare.ui.component.status.status
import dev.dimension.flare.ui.presenter.home.AllBookmarksPresenter
import dev.dimension.flare.ui.presenter.invoke
import kotlinx.coroutines.launch
import moe.tlaster.precompose.molecule.producePresenter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BookmarksScreen() {
    val state by producePresenter(key = "bookmarks") {
        presenter()
    }
    val lazyListState = rememberLazyStaggeredGridState()
    RegisterTabCallback(
        lazyListState = lazyListState,
        onRefresh = {
            state.refresh()
        },
    )
    val topAppBarScrollBehavior =
        if (LocalGlobalAppearance.current.bottomBarBehavior == BottomBarBehavior.AlwaysShow) {
            TopAppBarDefaults.pinnedScrollBehavior()
        } else {
            TopAppBarDefaults.enterAlwaysScrollBehavior()
        }
    FlareScaffold(
        topBar = {
            FlareTopAppBar(
                title = {
                    if (state.bookmarks.size > 1) {
                        SecondaryScrollableTabRow(
                            containerColor = Color.Transparent,
                            modifier = Modifier.fillMaxWidth(),
                            selectedTabIndex = state.selectedAccountIndex,
                            edgePadding = 0.dp,
                            divider = {},
                            indicator = {
                                TabRowIndicator(
                                    selectedIndex = state.selectedAccountIndex,
                                )
                            },
                            minTabWidth = 48.dp,
                        ) {
                            state.bookmarks.forEach { item ->
                                val account = item.profile
                                LeadingIconTab(
                                    modifier = Modifier.clip(CircleShape),
                                    selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    unselectedContentColor = LocalContentColor.current,
                                    selected = state.selectedAccount?.key == account.key,
                                    onClick = {
                                        state.setAccount(account)
                                    },
                                    text = {
                                        Text(
                                            text = account.handle.canonical,
                                            maxLines = 1,
                                        )
                                    },
                                    icon = {
                                        AvatarComponent(
                                            account.avatar,
                                            size = 24.dp,
                                        )
                                    },
                                )
                            }
                        }
                    } else {
                        Text(text = stringResource(id = R.string.home_tab_bookmarks_title))
                    }
                },
                scrollBehavior = topAppBarScrollBehavior,
            )
        },
        modifier = Modifier.nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
    ) { contentPadding ->
        RefreshContainer(
            indicatorPadding = contentPadding,
            onRefresh = state::refresh,
            isRefreshing = state.timeline.isRefreshing,
            content = {
                LazyStatusVerticalStaggeredGrid(
                    state = lazyListState,
                    contentPadding = contentPadding,
                ) {
                    if (state.bookmarks.isEmpty()) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = stringResource(id = R.string.home_tab_bookmarks_title))
                            }
                        }
                    } else {
                        status(state.timeline)
                    }
                }
            },
        )
    }
}

@Composable
private fun presenter() =
    run {
        val scope = rememberCoroutineScope()
        val state =
            remember {
                AllBookmarksPresenter()
            }.invoke()
        object : AllBookmarksPresenter.State by state {
            fun refresh() {
                scope.launch {
                    state.refreshSuspend()
                }
            }
        }
    }
