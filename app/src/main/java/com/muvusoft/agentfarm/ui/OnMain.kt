package com.muvusoft.agentfarm.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

// What a screen draws is written on the main thread, whatever resumed the coroutine that writes it. The farm
// answers on the socket's thread, and only the app's own composition dispatcher hops back to main: the Compose
// test runs effects unconfined, so there a farm answer recomposed on the socket's thread and a card leaving the
// screen threw CalledFromWrongThreadException. test/test_ui_main.js holds every screen to these doors.

/** The scope a screen's taps launch in: what it starts resumes on the main thread. */
@Composable
fun rememberMainScope(): CoroutineScope = rememberCoroutineScope { Dispatchers.Main }

/** A state drawn by a screen, collected on the main thread whichever thread updates it. */
@Composable
fun <T> StateFlow<T>.collectOnMain(): State<T> = collectAsState(Dispatchers.Main)

/** A flow drawn by a screen from [initial] on, collected on the main thread. */
@Composable
fun <T> Flow<T>.collectOnMain(initial: T): State<T> = collectAsState(initial, Dispatchers.Main)

/** An effect that waits on the farm: its body starts and resumes on the main thread. */
@Composable
fun LaunchedOnMain(vararg keys: Any?, block: suspend CoroutineScope.() -> Unit) {
    LaunchedEffect(*keys) { withContext(Dispatchers.Main, block) }
}
