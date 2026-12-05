package com.tiveo.mobile.ui.theme

import com.tiveo.shared.ui.appearance.AppAppearance

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.tiveo.mobile.ui.TiveoPalette

@Composable
fun TiveoTheme(
    content: @Composable () -> Unit,
) {
    val accent =
        TiveoPalette.Accent
    val appTheme =
        TiveoPalette.Theme

    val colors = remember(accent, appTheme) { AppAppearance.colorScheme() }

    MaterialTheme(
        colorScheme = colors,
        typography =
            MaterialTheme.typography,
        content = content,
    )
}
