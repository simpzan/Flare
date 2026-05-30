package dev.dimension.flare.ui.screen.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.dimension.flare.LocalWindowPadding
import dev.dimension.flare.RegisterTabCallback
import dev.dimension.flare.common.isRefreshing
import dev.dimension.flare.ui.component.AvatarComponent
import dev.dimension.flare.ui.component.AvatarComponentDefaults
import dev.dimension.flare.ui.component.FlareScrollBar
import dev.dimension.flare.ui.component.status.LazyStatusVerticalStaggeredGrid
import dev.dimension.flare.ui.component.status.status
import dev.dimension.flare.ui.presenter.home.AllBookmarksPresenter
import dev.dimension.flare.ui.presenter.invoke
import io.github.composefluent.component.LiteFilter
import io.github.composefluent.component.PillButton
import io.github.composefluent.component.ProgressBar
import io.github.composefluent.component.Text
import kotlinx.coroutines.launch
import moe.tlaster.precompose.molecule.producePresenter

@Composable
internal fun BookmarksScreen() {
    val state by producePresenter(
        key = "bookmarks",
    ) {
        presenter()
    }
    val listState = rememberLazyStaggeredGridState()
    RegisterTabCallback(listState, onRefresh = state::refresh)
    Box(
        modifier =
            Modifier
                .fillMaxSize(),
    ) {
        FlareScrollBar(listState) {
            LazyStatusVerticalStaggeredGrid(
                contentPadding = LocalWindowPadding.current,
                state = listState,
            ) {
                if (state.bookmarks.size > 1) {
                    item(
                        span = StaggeredGridItemSpan.FullLine,
                    ) {
                        LiteFilter {
                            state.bookmarks.forEach { item ->
                                val profile = item.profile
                                PillButton(
                                    selected = state.selectedAccount?.key == profile.key,
                                    onSelectedChanged = {
                                        if (it) {
                                            state.setAccount(profile)
                                        }
                                    },
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        AvatarComponent(
                                            data = profile.avatar,
                                            size = AvatarComponentDefaults.compatSize,
                                        )
                                        Text(
                                            profile.handle.canonical,
                                            maxLines = 1,
                                            modifier = Modifier.padding(start = 8.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (state.bookmarks.isEmpty()) {
                    item(
                        span = StaggeredGridItemSpan.FullLine,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Bookmarks")
                        }
                    }
                } else {
                    status(state.timeline)
                }
            }
        }
        if (state.timeline.isRefreshing) {
            ProgressBar(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun presenter() =
    run {
        val scope = rememberCoroutineScope()
        val state = remember { AllBookmarksPresenter() }.invoke()
        object : AllBookmarksPresenter.State by state {
            fun refresh() {
                scope.launch {
                    state.refreshSuspend()
                }
            }
        }
    }
