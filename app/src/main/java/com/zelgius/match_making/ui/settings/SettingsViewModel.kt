package com.zelgius.match_making.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zelgius.match_making.data.repository.PlayerRepository
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.PlayerPreference
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val playerRepository: PlayerRepository
) : ViewModel() {
    val players = playerRepository.playerNotDeleted()

    fun deletePlayer(player: Player) {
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