/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.starter

import android.app.Application
import com.oudombun.starter.di.appModule
import com.oudombun.starter.di.dataStoreModule
import com.oudombun.starter.di.databaseModule
import com.oudombun.starter.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class StarterApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(if (BuildConfig.DEBUG) Level.ERROR else Level.NONE)
            androidContext(this@StarterApplication)
            modules(databaseModule, dataStoreModule, networkModule, appModule)
        }
    }
}
