package com.phicdy.totoanticipation.ui_common

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource

@Composable
fun TotoAnticipationTheme(content: @Composable () -> Unit) {
    val brand = colorResource(R.color.colorPrimary)
    val accent = colorResource(R.color.colorAccent)
    val background = colorResource(R.color.background_card)
    MaterialTheme(
        colorScheme = lightColorScheme(
            // Controls such as radio buttons, switches and text buttons use the accent color.
            primary = accent,
            onPrimary = Color.White,
            // App bars use the brand color.
            primaryContainer = brand,
            onPrimaryContainer = Color.Black,
            // Selected item of the navigation bar
            secondaryContainer = brand,
            onSecondaryContainer = Color.Black,
            background = background,
            onBackground = Color.Black,
            surface = background,
            onSurface = Color.Black,
            surfaceContainer = Color.White,
            surfaceContainerHigh = Color.White,
            surfaceContainerHighest = Color.White
        ),
        content = content
    )
}
