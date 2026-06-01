package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Trade
import com.example.data.TradeRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TradeViewModel(private val repository: TradeRepository) : ViewModel() {
    val allTrades: StateFlow<List<Trade>> = repository.allTrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveTrade(trade: Trade) {
        viewModelScope.launch {
            if (trade.id == 0) {
                repository.insert(trade)
            } else {
                repository.update(trade)
            }
        }
    }

    fun deleteTrade(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    suspend fun getTradeById(id: Int): Trade? {
        return repository.getTradeById(id)
    }
}
