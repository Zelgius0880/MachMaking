package com.zelgius.match_making.domain.generation

import android.content.Context
import android.os.Environment
import com.zelgius.match_making.data.repository.PlayerRepository
import com.zelgius.match_making.data.repository.model.Player
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import java.io.File

class GenerateAvatarUseCase @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val avatarGenerationService: AvatarGenerationService,
    private val playerRepository: PlayerRepository,
){
    suspend fun execute() {
        playerRepository.getNotDeleted().filter {
            !File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                "${it.id}.png"
            ).exists()
        }.forEach {
            avatarGenerationService.generate(
                GenerationRequest(
                    name = "${it.id}",
                    animal = Avatar.entries.random()
                )
            )
        }
    }

    suspend fun execute(animal: Avatar, player: Player) {
        File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "${player.id}.png"
        ).delete()
        avatarGenerationService.generate(
            GenerationRequest(
                name = "${player.id}",
                animal = animal
            )
        )
    }
}