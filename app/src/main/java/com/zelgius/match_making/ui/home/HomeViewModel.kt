package com.zelgius.match_making.ui.home

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.filter
import com.zelgius.match_making.R
import com.zelgius.match_making.data.repository.MatchRepository
import com.zelgius.match_making.data.repository.PlayerRepository
import com.zelgius.match_making.data.repository.SessionRepository
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.PlayerPreference
import com.zelgius.match_making.domain.generation.Avatar
import com.zelgius.match_making.domain.generation.GenerateAvatarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val sessionRepository: SessionRepository,
    private val matchRepository: MatchRepository,
    private val generateAvatarUseCase: GenerateAvatarUseCase,
) : ViewModel() {
    val remainingPlayers = playerRepository.remainingPlayersForDate(LocalDate.now()).map {
        it.filter { p -> !p.deleted }
    }.cachedIn(viewModelScope)

    val playersForCurrentVersion =  playerRepository.pagingDataForDate(LocalDate.now())

    val hasPlayers = playerRepository.remainsPlayersForDate(LocalDate.now())
        .distinctUntilChanged()

    private val _message = MutableSharedFlow<Message>()
    val message = _message.asSharedFlow()

    suspend fun hasMatchInProgress(): Boolean {
        return sessionRepository.currentSession()?.let {
            matchRepository.getCurrentMatchForSession(it).isNotEmpty()
        }?: false

    }
    fun setPreference(player: Player, preference: PlayerPreference) {
        viewModelScope.launch {
            sessionRepository.updatePreference(LocalDate.now(), player, preference)
        }
    }

    fun linkUserForCurrentSession(player: Player) {
        viewModelScope.launch {
            sessionRepository.link(LocalDate.now(), player)
        }
    }

    fun removePlayer(player: Player) {
        viewModelScope.launch {
            sessionRepository.unlink(LocalDate.now(), player)
        }
    }

    fun insertPlayer(name: String) {
        viewModelScope.launch {
            if (playerRepository.playerExists(name))
                _message.emit(Error(R.string.error_player_exists))
            else {
                playerRepository.insert(Player(name = name)).also {
                    sessionRepository.link(LocalDate.now(), it)
                    generateAvatarUseCase.execute(Avatar.entries.random(), it)
                }
                _message.emit(Success(R.string.message_player_inserted))

            }
        }
    }


}

sealed class Message(@StringRes val message: Int)
class Error(@StringRes message: Int) : Message(message)
class Success(@StringRes message: Int) : Message(message)