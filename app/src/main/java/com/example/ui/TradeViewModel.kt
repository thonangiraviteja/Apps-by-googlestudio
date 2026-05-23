package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.TradeDatabase
import com.example.database.TradeEntity
import com.example.database.TradeRepository
import com.example.network.GeminiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TradeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TradeRepository

    init {
        val database = TradeDatabase.getDatabase(application)
        repository = TradeRepository(database.tradeDao())
    }

    val tradesState: StateFlow<List<TradeEntity>> = repository.allTrades
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _aiInsights = MutableStateFlow<String>("")
    val aiInsights: StateFlow<String> = _aiInsights.asStateFlow()

    private val _isGeneratingInsights = MutableStateFlow(false)
    val isGeneratingInsights: StateFlow<Boolean> = _isGeneratingInsights.asStateFlow()

    fun logTrade(
        symbol: String,
        side: String,
        status: String,
        entryPrice: Double,
        exitPrice: Double?,
        quantity: Double,
        commissions: Double,
        stopLoss: Double?,
        takeProfit: Double?,
        notes: String,
        setup: String,
        emotion: String,
        entryDate: Long = System.currentTimeMillis(),
        exitDate: Long? = null
    ) {
        viewModelScope.launch {
            val trade = TradeEntity(
                symbol = symbol.uppercase().trim(),
                side = side,
                status = status,
                entryPrice = entryPrice,
                exitPrice = exitPrice,
                quantity = quantity,
                commissions = commissions,
                stopLoss = stopLoss,
                takeProfit = takeProfit,
                notes = notes,
                setup = setup,
                emotion = emotion,
                entryDate = entryDate,
                exitDate = exitDate ?: if (status == "Closed") System.currentTimeMillis() else null
            )
            repository.insert(trade)
        }
    }

    fun updateTrade(trade: TradeEntity) {
        viewModelScope.launch {
            repository.update(trade)
        }
    }

    fun deleteTrade(trade: TradeEntity) {
        viewModelScope.launch {
            repository.delete(trade)
        }
    }

    fun deleteTradeById(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun getAiInsights() {
        if (_isGeneratingInsights.value) return
        _isGeneratingInsights.value = true
        _aiInsights.value = "Consulting performance psychologist..."
        viewModelScope.launch {
            val currentTrades = tradesState.value
            val insights = GeminiClient.getTradeReviewInsight(currentTrades)
            _aiInsights.value = insights
            _isGeneratingInsights.value = false
        }
    }

    fun clearInsights() {
        _aiInsights.value = ""
    }
}
