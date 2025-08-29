package com.zelgius.match_making.ui.settings

import android.content.Context
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zelgius.match_making.data.repository.PlayerRepository
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.PlayerPreference
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val playerRepository: PlayerRepository,
) : ViewModel() {
    val players = playerRepository.playerNotDeleted()

    fun deletePlayer(player: Player) {
        File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "${player.id}.png"
        ).delete()

        viewModelScope.launch {
            playerRepository.updatePlayer(player, true)

        }
    }

    fun updatePreference(player: Player, preference: PlayerPreference){
        viewModelScope.launch{
            playerRepository.updatePlayer(player.copy(preference = preference))
        }
    }
}