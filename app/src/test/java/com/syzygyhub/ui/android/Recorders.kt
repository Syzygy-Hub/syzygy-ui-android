package com.syzygyhub.ui.android

import com.syzygyhub.foundation.contracts.analytics.AnalyticsEvent
import com.syzygyhub.foundation.contracts.analytics.AnalyticsProvider
import com.syzygyhub.foundation.contracts.analytics.AnalyticsValue
import com.syzygyhub.foundation.contracts.logging.LogEntry
import com.syzygyhub.foundation.contracts.logging.LoggerProtocol
import com.syzygyhub.foundation.errors.SyzygyError
import com.syzygyhub.foundation.errors.SyzygyErrorCode
import com.syzygyhub.foundation.errors.SyzygyErrorSeverity

class RecordingLogger : LoggerProtocol {
    val entries = mutableListOf<LogEntry>()

    override fun log(entry: LogEntry) {
        entries += entry
    }
}

class RecordingAnalytics : AnalyticsProvider {
    val events = mutableListOf<AnalyticsEvent>()

    override fun track(event: AnalyticsEvent) {
        events += event
    }

    override fun identify(
        userId: String,
        traits: Map<String, AnalyticsValue>,
    ) = Unit

    override fun reset() = Unit
}

class TestError(
    override val code: SyzygyErrorCode,
    override val message: String = "It broke",
) : SyzygyError {
    override val severity = SyzygyErrorSeverity.ERROR
    override val underlyingError: Throwable? = null
}
