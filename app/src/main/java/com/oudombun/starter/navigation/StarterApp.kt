/*
 * Copyright 2026 Bun Monyoudom
 * https://github.com/oudombun
 * SPDX-License-Identifier: Apache-2.0
 */

package com.oudombun.starter.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.oudombun.starter.feature.detail.NoteDetailScreen
import com.oudombun.starter.feature.notes.NoteRoute
import kotlinx.serialization.Serializable

sealed interface StarterRoute : NavKey {
    @Serializable
    data object Notes : StarterRoute

    @Serializable
    data class Detail(val noteId: Long, val title: String, val body: String) : StarterRoute
}

@Composable
fun StarterApp(
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(StarterRoute.Notes)

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<StarterRoute.Notes> {
                NoteRoute(
                    onOpenDetail = { note ->
                        backStack.add(
                            StarterRoute.Detail(
                                noteId = note.id,
                                title = note.title,
                                body = note.body,
                            ),
                        )
                    },
                )
            }
            entry<StarterRoute.Detail> { route ->
                NoteDetailScreen(
                    noteId = route.noteId,
                    title = route.title,
                    body = route.body,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }
        },
        modifier = modifier.fillMaxSize(),
    )
}
