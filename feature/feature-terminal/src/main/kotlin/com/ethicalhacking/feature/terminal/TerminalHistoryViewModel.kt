package com.ethicalhacking.feature.terminal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.terminal.TerminalHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TerminalHistoryViewModel @Inject constructor(
    private val historyRepo: TerminalHistoryRepository,
) : ViewModel() {

    val history = historyRepo.allHistory.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    fun clearAll() = viewModelScope.launch { historyRepo.clearAll() }
}
