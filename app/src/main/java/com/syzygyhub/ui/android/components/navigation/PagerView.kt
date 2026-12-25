package com.syzygyhub.ui.android.components.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * Swipeable, paged content — e.g. onboarding screens or an image carousel.
 * Distinct from [TabBar], which is navigation chrome; this has no chrome of
 * its own, just paged content driven by a [PagerState]. To start on another page, create the
 * state with `rememberPagerState(initialPage = n) { count }`.
 */
@Composable
fun PagerView(
    state: PagerState,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
    pageContent: @Composable (page: Int) -> Unit,
) {
    Themed(theme) { _ ->
        HorizontalPager(
            state = state,
            modifier = modifier.fillMaxSize(),
        ) { page ->
            pageContent(page)
        }
    }
}
