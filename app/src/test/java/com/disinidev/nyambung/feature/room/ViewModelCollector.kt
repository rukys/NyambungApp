package com.disinidev.nyambung.feature.room

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal fun CoroutineScope.launchCollecting(viewModel: RoomViewModel): Job = launch { viewModel.uiState.collect {} }
