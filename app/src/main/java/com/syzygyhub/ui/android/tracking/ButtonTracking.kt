package com.syzygyhub.ui.android.tracking

import com.syzygyhub.foundation.contracts.analytics.AnalyticsEvent
import com.syzygyhub.foundation.contracts.analytics.AnalyticsProvider
import com.syzygyhub.foundation.contracts.analytics.AnalyticsValue
import com.syzygyhub.foundation.contracts.logging.LoggerProtocol

/**
 * [onClick] with the tap recorded first. Nothing is recorded without a [trackingName]; a button's
 * title is never used in its place.
 */
internal fun tracked(
    trackingName: String?,
    logger: LoggerProtocol?,
    analytics: AnalyticsProvider?,
    onClick: () -> Unit,
): () -> Unit =
    {
        if (!trackingName.isNullOrBlank()) {
            logger?.info("Button tapped", mapOf("button" to trackingName))
            analytics?.track(AnalyticsEvent("button_tap", mapOf("button" to AnalyticsValue.of(trackingName))))
        }
        onClick()
    }
