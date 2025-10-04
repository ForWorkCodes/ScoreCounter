package com.sologenesis.scorecounter

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

@Serializable
data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val score: Int = 0
)

@Serializable
data class UiState(
    val players: List<Player> = emptyList()
)

private const val KEY_STATE = "ui_state_json"

class ScoreViewModel(private val saved: SavedStateHandle) : ViewModel() {

    private val _state: MutableStateFlow<UiState> = MutableStateFlow(
        saved.get<String>(KEY_STATE)?.let { json ->
            Json.decodeFromString<UiState>(json)
        } ?: UiState()
    )
    val state: StateFlow<UiState> = _state

    private fun persist() {
        saved[KEY_STATE] = Json.encodeToString(_state.value)
    }

    fun addPlayer(name: String) {
        if (name.isBlank()) return
        _state.update { s -> s.copy(players = s.players + Player(name = name.trim())) }
        persist()
    }

    fun inc(id: String, by: Int = 1) {
        val delta = if (by > 0) by else 1
        _state.update { s ->
            s.copy(players = s.players.map { if (it.id == id) it.copy(score = it.score + delta) else it })
        }
        persist()
    }

    fun dec(id: String, by: Int = 1) {
        val delta = if (by > 0) by else 1
        _state.update { s ->
            s.copy(players = s.players.map { if (it.id == id) it.copy(score = it.score - delta) else it })
        }
        persist()
    }

    fun resetScores() {
        _state.update { s -> s.copy(players = s.players.map { it.copy(score = 0) }) }
        persist()
    }

    fun remove(id: String) {
        _state.update { s -> s.copy(players = s.players.filterNot { it.id == id }) }
        persist()
    }

    fun clearAll() {
        _state.value = UiState()
        persist()
    }
}
