package com.zelgius.match_making.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalAnimationApi::class)
@ExperimentalMaterial3Api
@Composable
fun <T> DropDown(
    default: T,
    items: List<T>,
    onItemSelected: (T) -> Unit,
    content: @Composable (T) -> Unit,
    dropDownContent: @Composable (T) -> Unit = content,
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedItem by remember { mutableStateOf(default) }

    if(selectedItem != default) {
        selectedItem = default
    }

    Box(contentAlignment = Alignment.TopEnd) {
        Row(
            modifier = Modifier
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(percent = 50)
                )
                .clip(RoundedCornerShape(percent = 50))
                .clickable { expanded = true }
                .padding(8.dp)
        ) {
            AnimatedContent(targetState = selectedItem, transitionSpec = {
                (slideInVertically { height -> height } + fadeIn() with
                        slideOutVertically { height -> -height } + fadeOut()).using(
                    // Disable clipping since the faded slide-in/out should
                    // be displayed out of bounds.
                    SizeTransform(clip = false)
                )
            }) {
                content(it)
            }
            Icon(Icons.TwoTone.KeyboardArrowDown, contentDescription = null)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .heightIn(0.dp, 250.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            items.forEach {
                DropdownMenuItem(onClick = {
                    selectedItem = it
                    expanded = false
                    onItemSelected(it)
                }, text = {
                    dropDownContent(it)
                })
            }
        }
    }
}