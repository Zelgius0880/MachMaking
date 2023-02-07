package com.zelgius.match_making.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun BottomSheet(
    header: (@Composable BoxScope.() -> Unit)? = null,
    footer: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface( // Since ModalBottomSheetLayout is still not available in Material3, using Surface there force the right colors for texts, ...
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.padding(8.dp)) {
            header?.let {
                Box(Modifier.padding(top = 8.dp)) {
                    CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.headlineSmall) {
                        it()
                    }
                }
            }

            GradientDivider(
                Modifier
                    .padding(8.dp))

            content()

            footer?.let {
                Box(
                    Modifier
                        .padding(vertical = 8.dp)
                        .fillMaxWidth()) {
                    it()
                }
            }
        }
    }
}

@Composable
fun GradientDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = DividerDefaults.Thickness,
    color: Color = DividerDefaults.color,
) {
    val targetThickness = if (thickness == Dp.Hairline) {
        (1f / LocalDensity.current.density).dp
    } else {
        thickness
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(targetThickness)
            .background(
                Brush.horizontalGradient(
                    0.1f to color,
                    .70f to Color.Transparent,
                    1.0f to Color.Transparent
                )
            )
    )
}

@Preview
@Composable
fun BottomSheetPreview() {
    BottomSheet(
        header = {Text("Header")},
        footer = { Button(onClick = {  }) {
            Text("Footer")
        }}
    ) {
        Text("Content")
        Text("Content")
    }
}