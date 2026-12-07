/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.starter.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

@Serializable
data class AppPreferences(
    val darkTheme: Boolean = false,
)

object AppPreferencesSerializer : Serializer<AppPreferences> {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override val defaultValue: AppPreferences = AppPreferences()

    override suspend fun readFrom(input: InputStream): AppPreferences {
        return try {
            val raw = input.readBytes().decodeToString()
            if (raw.isBlank()) defaultValue else json.decodeFromString(AppPreferences.serializer(), raw)
        } catch (e: SerializationException) {
            throw CorruptionException("Unable to deserialize AppPreferences", e)
        }
    }

    override suspend fun writeTo(t: AppPreferences, output: OutputStream) {
        output.write(json.encodeToString(AppPreferences.serializer(), t).encodeToByteArray())
    }
}

class AppPreferencesDataSource(
    private val dataStore: DataStore<AppPreferences>,
) {
    val preferences: Flow<AppPreferences> = dataStore.data

    suspend fun update(transform: (AppPreferences) -> AppPreferences) {
        dataStore.updateData(transform)
    }
}
