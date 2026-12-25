package com.syzygyhub.ui.android.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/** True when the user has turned animations off ("Remove animations" sets the animator scale to 0). */
@Composable
internal fun isReduceMotionEnabled(): Boolean =
    Settings.Global.getFloat(LocalContext.current.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
