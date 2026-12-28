package com.syzygyhub.ui.android.components.display

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.syzygyhub.foundation.primitives.pagination.Page
import com.syzygyhub.foundation.primitives.state.LoadState
import com.syzygyhub.ui.android.components.buttons.SecondaryButton
import com.syzygyhub.ui.android.components.feedback.DefaultEmptyView
import com.syzygyhub.ui.android.components.feedback.ErrorStateView
import com.syzygyhub.ui.android.components.feedback.InlineAlert
import com.syzygyhub.ui.android.components.feedback.InlineAlertVariant
import com.syzygyhub.ui.android.components.feedback.LoadingView
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** Remembers which page the next one has been asked for, by identity. */
private class AskedPage {
    var page: Any? = null
}

/**
 * A lazy list of the pages held in [state]. [loadNext] is called when the last row appears and the
 * page says there is more, once per page, and never while loading or after a failure. The footer
 * shows loading, or the error with a retry button that calls [retry]. Join the pages in your own
 * code with Foundation's `appendPage`.
 */
@Composable
fun <T : Any> PagedList(
    state: LoadState<Page<T>>,
    loadNext: () -> Unit,
    retry: () -> Unit,
    modifier: Modifier = Modifier,
    empty: (@Composable () -> Unit)? = null,
    theme: SyzygyTheme? = null,
    row: @Composable (T) -> Unit,
) {
    Themed(theme) { theme ->
        val page = state.value
        val error = state.error
        val asked = remember { AskedPage() }
        // After a failure the same page may be asked for again.
        if (state is LoadState.Failed) asked.page = null

        if (page == null) {
            Column(modifier = modifier.fillMaxWidth()) {
                when {
                    error != null -> ErrorStateView(error = error, onRetryClick = retry)
                    state.isLoading -> LoadingView()
                    empty != null -> empty()
                    else -> DefaultEmptyView()
                }
            }
        } else {
            val listState = rememberLazyListState()
            val items = page.items
            val lastRowShown by remember(listState, items.size) {
                derivedStateOf { listState.layoutInfo.visibleItemsInfo.any { it.index == items.lastIndex } }
            }
            val wantsMore = state is LoadState.Loaded && lastRowShown && page.hasNextPage
            val currentLoadNext by rememberUpdatedState(loadNext)
            LaunchedEffect(wantsMore, page) {
                if (wantsMore && asked.page !== page) {
                    asked.page = page
                    currentLoadNext()
                }
            }

            LazyColumn(modifier = modifier.fillMaxWidth(), state = listState) {
                itemsIndexed(items) { _, item -> row(item) }
                if (state.isLoading) {
                    item { LoadingView() }
                } else if (error != null) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(theme.spacing.md),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(theme.spacing.sm),
                        ) {
                            InlineAlert(error.message, InlineAlertVariant.ERROR, Modifier.fillMaxWidth())
                            SecondaryButton(text = theme.strings.retry, onClick = retry)
                        }
                    }
                }
            }
        }
    }
}
