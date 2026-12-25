package com.syzygyhub.ui.android

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction

fun SemanticsNodeInteraction.editableText(): String = fetchSemanticsNode().config[SemanticsProperties.EditableText].text
