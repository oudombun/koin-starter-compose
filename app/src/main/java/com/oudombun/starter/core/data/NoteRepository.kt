/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.starter.core.data

import androidx.compose.runtime.Immutable
import com.oudombun.starter.core.common.AppResult
import com.oudombun.starter.core.common.runCatchingResult
import com.oudombun.starter.core.database.NoteDao
import com.oudombun.starter.core.database.NoteEntity
import com.oudombun.starter.core.network.NoteApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Immutable
data class Note(
    val id: Long = 0L,
    val title: String,
    val body: String = "",
)

interface NoteRepository {
    fun observeNotes(): Flow<List<Note>>
    suspend fun addNote(title: String, body: String = "")
    suspend fun deleteNote(id: Long)
    suspend fun refreshFromApi(): AppResult<Unit>
}

class OfflineFirstNoteRepository(
    private val noteDao: NoteDao,
    private val noteApiService: NoteApiService,
) : NoteRepository {

    override fun observeNotes(): Flow<List<Note>> {
        return noteDao.observeNotes().map { entities ->
            entities.map { Note(id = it.id, title = it.title, body = it.body) }
        }
    }

    override suspend fun addNote(title: String, body: String) {
        noteDao.upsert(NoteEntity(title = title, body = body))
    }

    override suspend fun deleteNote(id: Long) {
        noteDao.deleteById(id)
    }

    override suspend fun refreshFromApi(): AppResult<Unit> = runCatchingResult {
        val dtos = noteApiService.getNotes().take(10)
        noteDao.upsertAll(
            dtos.map { NoteEntity(id = it.id.toLong(), title = it.title, body = it.body) },
        )
    }
}
