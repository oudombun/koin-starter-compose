/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.starter.feature.notes

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oudombun.starter.core.common.AppResult
import com.oudombun.starter.core.data.Note
import com.oudombun.starter.core.data.NoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class NoteUiState(
    val notes: List<Note> = emptyList(),
    val isSyncing: Boolean = false,
    val errorMessage: String? = null,
)

class NoteViewModel(
    private val noteRepository: NoteRepository,
) : ViewModel() {

    private val isSyncing = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NoteUiState> = combine(
        noteRepository.observeNotes(),
        isSyncing,
        errorMessage,
    ) { notes, syncing, error ->
        NoteUiState(
            notes = notes,
            isSyncing = syncing,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = NoteUiState(),
    )

    fun addNote(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            noteRepository.addNote(title = title.trim())
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            noteRepository.deleteNote(id)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            isSyncing.value = true
            errorMessage.value = null
            when (val result = noteRepository.refreshFromApi()) {
                is AppResult.Success -> Unit
                is AppResult.Error -> errorMessage.value = result.message ?: "Sync failed"
            }
            isSyncing.value = false
        }
    }
}
