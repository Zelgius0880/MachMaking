package com.zelgius.match_making.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.dashedBorder(
    left: Dp = 0.dp,
    top: Dp = 0.dp,
    right: Dp = 0.dp,
    bottom: Dp = 0.dp,
    color: Color
) =
    drawBehind {
        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)

        if (left > 0.dp) drawBorder(left, color, BorderDirection.Left, pathEffect)
        if (right > 0.dp) drawBorder(right, color, BorderDirection.Right, pathEffect)
        if (top > 0.dp) drawBorder(top, color, BorderDirection.Top, pathEffect)
        if (bottom > 0.dp) drawBorder(bottom, color, BorderDirection.Bottom, pathEffect)
    }

fun Modifier.border(
    left: Dp = 0.dp,
    top: Dp = 0.dp,
    right: Dp = 0.dp,
    bottom: Dp = 0.dp,
    color: Color
) =
    drawBehind {
        if (left > 0.dp) drawBorder(left, color, BorderDirection.Left)
        if (right > 0.dp) drawBorder(right, color, BorderDirection.Right)
        if (top > 0.dp) drawBorder(top, color, BorderDirection.Top)
        if (bottom > 0.dp) drawBorder(bottom, color, BorderDirection.Bottom)
    }

private enum class BorderDirection {
    Left, Top, Right, Bottom
}

private fun DrawScope.drawBorder(
    width: Dp,
    color: Color,
    direction: BorderDirection,
    pathEffect: PathEffect? = null
) {
    val strokeWidth = width.value * density
    val y = size.height - strokeWidth / 2
    val x = size.width - strokeWidth / 2

    val (start, end) = when (direction) {
        BorderDirection.Bottom -> Offset(0f, y) to Offset(size.width, y)
        BorderDirection.Top -> Offset(0f, strokeWidth / 2) to Offset(size.width, strokeWidth / 2)
        BorderDirection.Left -> Offset(strokeWidth / 2, 0f) to Offset(strokeWidth / 2, size.height)
        BorderDirection.Right -> Offset(x, 0f) to Offset(x, size.height)
    }

    drawLine(
        color,
        start,
        end,
        strokeWidth,
        pathEffect = pathEffect
    )
}

inline fun Modifier.applyIf(condition: Boolean, crossinline other: Modifier.() -> Modifier,
) = if (condition) other() else this