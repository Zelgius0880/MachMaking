package com.zelgius.match_making.ui.player

import android.widget.TextView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import com.zelgius.match_making.R
import com.zelgius.match_making.ui.BottomSheet
import com.zelgius.match_making.ui.theme.MatchMakingTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlayer(onAdded: (String) -> Unit) {
    var text by remember {
        mutableStateOf("")
    }
    var error by remember {
        mutableStateOf(false)
    }

    val showError by remember {
        derivedStateOf {
            error && text.isEmpty()
        }
    }

    BottomSheet(
        header = {
            Text(text = stringResource(id = R.string.new_player))
        },
        footer = {
            Button(onClick = {
                if(text.isNotEmpty()) onAdded(text)
                else error = true
            }, Modifier.align(Alignment.CenterEnd)) {
                Text(text = stringResource(id = R.string.add))
            }
        }
    ) {
        OutlinedTextField(
            value = text,
            keyboardOptions = KeyboardOptions.Default.copy(capitalization = KeyboardCapitalization.Words),
            label = { Text(text = stringResource(id = R.string.player_name_field)) },
            onValueChange = {
                text = it
            },
            isError = showError,
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = showError) {
            Text(text = stringResource(id = R.string.error_empty_field), color = MaterialTheme.colorScheme.error)
        }
    }
}


@Preview
@Composable
fun AddPlayerPreview() {
    MatchMakingTheme {
        AddPlayer() {}
    }
}