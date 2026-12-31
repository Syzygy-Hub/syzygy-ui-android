package com.syzygyhub.ui.android.components.display

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syzygyhub.foundation.errors.SyzygyErrorCode
import com.syzygyhub.foundation.primitives.pagination.Page
import com.syzygyhub.foundation.primitives.pagination.appendPage
import com.syzygyhub.foundation.primitives.state.LoadState
import com.syzygyhub.ui.android.TestError
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PagedListTest {
    @get:Rule
    val compose = createComposeRule()

    private var state by mutableStateOf<LoadState<Page<Int>>>(LoadState.initial())
    private var asked = 0
    private var retried = 0

    private fun page(
        number: Int,
        size: Int = 3,
        total: Int = 9,
    ) = Page(List(size) { (number - 1) * size + it }, total, number, size)

    private fun list(height: Int = 600) =
        compose.setContent {
            PagedList(state, loadNext = { asked++ }, retry = { retried++ }, Modifier.height(height.dp)) {
                Text("Row $it", Modifier.height(48.dp))
            }
        }

    private fun show(next: LoadState<Page<Int>>) {
        state = next
        compose.waitForIdle()
    }

    @Test
    fun theNextPageIsAskedForOnceWhenTheLastRowShows() {
        list()
        compose.onNodeWithContentDescription("Loading").assertIsDisplayed()

        show(LoadState.Loaded(page(1)))
        assertEquals(1, asked)

        show(state.startLoading())
        compose.onNodeWithContentDescription("Loading").assertIsDisplayed()
        assertEquals(1, asked)

        show(appendPage(state, page(2)))
        assertEquals(2, asked)

        // A repeated page is ignored by appendPage and must not ask again.
        show(state.startLoading())
        show(appendPage(state, page(2)))
        assertEquals(2, asked)

        show(appendPage(state, page(3)))
        compose.onNodeWithText("Row 8").assertIsDisplayed()
        assertEquals(2, asked)
    }

    @Test
    fun aReloadedPageAsksAgain() {
        list()
        show(LoadState.Loaded(page(1)))
        assertEquals(1, asked)

        show(state.startLoading())
        show(appendPage(state, page(1)))
        assertEquals(2, asked)
    }

    @Test
    fun aRowOutOfSightDoesNotAsk() {
        list(height = 200)
        show(LoadState.Loaded(page(1, size = 20, total = 40)))
        assertEquals(0, asked)

        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(19)
        compose.waitForIdle()
        assertEquals(1, asked)
    }

    @Test
    fun afterAFailureNothingIsAskedUntilRetry() {
        list()
        show(LoadState.Loaded(page(1)))
        show(state.fail(TestError(SyzygyErrorCode.timeout)))
        compose.onNodeWithText("It broke").assertIsDisplayed()
        assertEquals(1, asked)

        compose.onNodeWithText("Retry").performClick()
        assertEquals(1, retried)
        assertEquals(1, asked)

        show(LoadState.Loaded(state.value!!))
        assertEquals(2, asked)
    }

    @Test
    fun withoutAValueItShowsTheWholeScreenStates() {
        list()
        show(LoadState.Failed(TestError(SyzygyErrorCode.timeout)))
        compose.onNodeWithText("Something went wrong").assertIsDisplayed()
        compose.onNodeWithText("Retry").performClick()
        assertEquals(1, retried)

        show(LoadState.Empty)
        compose.onNodeWithText("Nothing here yet").assertIsDisplayed()
        assertEquals(0, asked)
    }
}
