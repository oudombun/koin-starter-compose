/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.starter.core.network

import kotlinx.serialization.Serializable
import retrofit2.http.GET

@Serializable
data class NoteDto(
    val id: Int,
    val title: String,
    val body: String = "",
    val userId: Int = 0,
)

interface NoteApiService {
    @GET("posts")
    suspend fun getNotes(): List<NoteDto>
}
