package com.zelgius.match_making.domain.match

import com.zelgius.match_making.data.repository.model.Player
import kotlin.collections.plus
import kotlin.collections.sortedBy

class SwapPositionUseCase {
    fun execute(
        field1: List<Player?>,
        field2: List<Player?>,
        allPlayers: List<Player>,
        player: Player?,
        position: Int
    ): SwapResult {
        val field1 = field1.toMutableList()
        val field2 = field2.toMutableList()

        fun breaks() : List<Player>{
            val playersOnField = (field1 + field2).filterNotNull()
            return allPlayers.filter { it !in playersOnField }.sortedBy { it.name }
        }

        return when (position) {
            in 0..3 -> {
                replace(player, field1, position, field2)
                SwapResult(field1, field2, breaks())
            }

            else -> {
                replace(player, field2, position - 4, field1)
                SwapResult(field1, field2, breaks())
            }
        }
    }

    fun replace(
        player: Player?,
        list: MutableList<Player?>,
        position: Int,
        otherList: MutableList<Player?>,
    ) {
        val tempList = list.toMutableList()
        tempList[position] = player

        val indexOfF1 = tempList.indexOf(player)
        if (indexOfF1 >= 0 && indexOfF1 != position) tempList[indexOfF1] = null

        list.clear(tempList)

        val indexOfF2 = otherList.indexOf(player)
        if (indexOfF2 >= 0) {
            otherList.clear(otherList.toMutableList().apply {
                this[indexOfF2] = null
            })
        }
    }

    private fun <T> MutableList<T>.clear(other: List<T>) {
        clear()
        addAll(other)
    }
}

data class SwapResult(
    val field1: List<Player?>,
    val field2: List<Player?>,
    val breaks: List<Player>
)