package com.syzygyhub.ui.android.components.feedback

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syzygyhub.foundation.contracts.connectivity.ConnectivityProvider
import com.syzygyhub.foundation.contracts.connectivity.ConnectivityState
import com.syzygyhub.foundation.errors.SyzygyErrorCode
import com.syzygyhub.foundation.primitives.state.LoadState
import com.syzygyhub.ui.android.TestError
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private class FakeConnectivity : ConnectivityProvider {
    override val state = MutableStateFlow(ConnectivityState.UNKNOWN)
    override val isConnected get() = state.value.isConnected
    var disposed = false

    override fun dispose() {
        disposed = true
    }
}

@RunWith(AndroidJUnit4::class)
class StateViewsTest {
    @get:Rule
    val compose = createComposeRule()

    private val retryable = TestError(SyzygyErrorCode.timeout)
    private val permanent = TestError(SyzygyErrorCode.forbidden, "Not allowed")

    @Test
    fun theErrorViewOffersRetryOnlyForARetryableErrorWithAnAction() {
        var error by mutableStateOf(retryable)
        var action by mutableStateOf<(() -> Unit)?>(null)
        var retries = 0
        compose.setContent { ErrorStateView(error = error, onRetryClick = action) }
        compose.onNodeWithText("Something went wrong").assertIsDisplayed()
        compose.onNodeWithText("It broke").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertDoesNotExist()

        action = { retries++ }
        compose.onNodeWithText("Retry").performClick()
        assertEquals(1, retries)

        error = permanent
        compose.onNodeWithText("Not allowed").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun theLoadStateViewShowsEachState() {
        var state by mutableStateOf(LoadState.initial<String>())
        compose.setContent { LoadStateView(state, retry = {}) { Text("Value $it") } }
        compose.onNodeWithContentDescription("Loading").assertIsDisplayed()

        state = LoadState.Empty
        compose.onNodeWithText("Nothing here yet").assertIsDisplayed()

        state = LoadState.Failed(retryable)
        compose.onNodeWithText("Something went wrong").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertIsDisplayed()

        state = LoadState.Loaded("one")
        compose.onNodeWithText("Value one").assertIsDisplayed()

        state = state.startLoading()
        compose.onNodeWithText("Value one").assertIsDisplayed()
        compose.onNodeWithContentDescription("Loading").assertDoesNotExist()

        state = state.fail(permanent)
        compose.onNodeWithText("Value one").assertIsDisplayed()
        compose.onNodeWithText("Not allowed").assertIsDisplayed()
        compose.onNodeWithText("Something went wrong").assertDoesNotExist()
        compose.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun theNoticeAboveAValueOffersRetryForARetryableError() {
        var state by mutableStateOf<LoadState<String>>(LoadState.Failed(retryable, "one"))
        var action by mutableStateOf<(() -> Unit)?>(null)
        var retries = 0
        compose.setContent { LoadStateView(state, retry = action) { Text("Value $it") } }
        compose.onNodeWithText("It broke").assertIsDisplayed()
        compose.onNodeWithText("Retry").assertDoesNotExist()

        action = { retries++ }
        compose.onNodeWithText("Retry").performClick()
        assertEquals(1, retries)

        state = LoadState.Failed(permanent, "one")
        compose.onNodeWithText("Retry").assertDoesNotExist()
    }

    @Test
    fun theBannerShowsOnlyWhileTheProviderIsDisconnected() {
        val provider = FakeConnectivity()
        var shown by mutableStateOf(true)
        compose.setContent { if (shown) NetworkStatusBanner(provider) }
        val banner = "No internet connection"
        compose.onNodeWithText(banner).assertDoesNotExist()

        provider.state.value = ConnectivityState.DISCONNECTED
        compose.onNodeWithText(banner).assertIsDisplayed()

        provider.state.value = ConnectivityState.CONNECTED
        compose.onNodeWithText(banner).assertDoesNotExist()

        provider.state.value = ConnectivityState.UNKNOWN
        compose.onNodeWithText(banner).assertDoesNotExist()

        shown = false
        compose.waitForIdle()
        assertEquals(false, provider.disposed)
    }
}
