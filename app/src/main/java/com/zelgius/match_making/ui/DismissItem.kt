package com.zelgius.match_making.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun SwipeItem(
    onDismiss: (SwipeToDismissBoxValue) -> Unit,
    modifier: Modifier = Modifier,
    dismissState: SwipeToDismissBoxState = rememberSwipeToDismissBoxState(
        SwipeToDismissBoxValue.Settled,
        SwipeToDismissBoxDefaults.positionalThreshold
    ),
    content: @Composable RowScope.() -> Unit
) {

    LaunchedEffect(Unit) {
        dismissState.snapTo(SwipeToDismissBoxValue.Settled)
    }

    val shapeCorner by animateDpAsState(
        if (dismissState.dismissDirection == SwipeToDismissBoxValue.Settled) 0.dp else 8.dp
    )

    val scope = rememberCoroutineScope()

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        onDismiss = {
            scope.launch {
                onDismiss(it)
            }
        },
        backgroundContent = {
            val color: Color by animateColorAsState(
                when (dismissState.dismissDirection) {
                    SwipeToDismissBoxValue.Settled -> MaterialTheme.colorScheme.surface
                    else -> MaterialTheme.colorScheme.error
                }
            )
            val alignment = Alignment.CenterEnd
            val icon = Icons.Default.Delete


            val scale by animateFloatAsState(
                if (dismissState.dismissDirection == SwipeToDismissBoxValue.Settled) 0.0f else 1f
            )

            Box(
                Modifier
                    .fillMaxSize()
                    .background(color)
                    .padding(horizontal = 20f.dp),
                contentAlignment = alignment
            ) {
                Icon(
                    icon,
                    tint = MaterialTheme.colorScheme.onError,
                    contentDescription = "Delete Icon",
                    modifier = Modifier.scale(scale)
                )
            }
        },
        content = {
            Surface(
                Modifier.clip(
                    RoundedCornerShape(
                        topEnd = shapeCorner,
                        bottomEnd = shapeCorner
                    )
                )
            ) {
                content()
            }
        })
}