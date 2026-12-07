/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.starter.di

import androidx.datastore.core.DataStore
import androidx.datastore.core.FileStorage
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import androidx.room.Room
import com.oudombun.starter.BuildConfig
import com.oudombun.starter.core.data.NoteRepository
import com.oudombun.starter.core.data.OfflineFirstNoteRepository
import com.oudombun.starter.core.database.NoteDao
import com.oudombun.starter.core.database.StarterDatabase
import com.oudombun.starter.core.datastore.AppPreferences
import com.oudombun.starter.core.datastore.AppPreferencesDataSource
import com.oudombun.starter.core.datastore.AppPreferencesSerializer
import com.oudombun.starter.core.network.NoteApiService
import com.oudombun.starter.feature.notes.NoteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            StarterDatabase::class.java,
            "starter.db",
        ).build()
    }
    single<NoteDao> { get<StarterDatabase>().noteDao() }
}

val dataStoreModule = module {
    single<DataStore<AppPreferences>> {
        DataStore.Builder(
            storage = FileStorage(
                serializer = AppPreferencesSerializer,
                produceFile = { androidContext().dataStoreFile("app_preferences.json") },
            ),
            context = Dispatchers.IO + SupervisorJob(),
        )
            .setCorruptionHandler(ReplaceFileCorruptionHandler { AppPreferences() })
            .build()
    }
    single { AppPreferencesDataSource(get()) }
}

val networkModule = module {
    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }
    single {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    single {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory("application/json".toMediaType()))
            .build()
    }
    single<NoteApiService> { get<Retrofit>().create(NoteApiService::class.java) }
}

val appModule = module {
    single<NoteRepository> { OfflineFirstNoteRepository(get(), get()) }
    viewModel { NoteViewModel(get()) }
}
