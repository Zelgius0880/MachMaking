package com.team.timmy.data.generation.model

data class GenerationStatus(
    val status: Status,
    val queuedPosition: Int,
    val waitingTime: Int,
) {
    enum class Status {
        Finished,
        Processing,
        Waiting,
        Done,
        Faulted,
    }
}

