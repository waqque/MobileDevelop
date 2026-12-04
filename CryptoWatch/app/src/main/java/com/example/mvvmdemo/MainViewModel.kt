package com.example.mvvmdemo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val apiClient = CryptoApiClient()

    val cryptoCurrencies = listOf("ETH", "BTC", "SOL", "TON", "BNB", "XRP", "DOGE", "ADA", "LTC")
    val fiatCurrencies = listOf("USD", "EUR", "RUB", "JPY", "GBP", "CNY")

    var selectedCrypto: String = cryptoCurrencies.first()
        private set
    var selectedFiat: String = fiatCurrencies.first()
        private set

    private val _currentQuote = MutableLiveData<Quote?>()
    val currentQuote: LiveData<Quote?> = _currentQuote

    private val _quoteHistory = MutableLiveData<List<Quote>>(emptyList())
    val quoteHistory: LiveData<List<Quote>> = _quoteHistory

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isAutoUpdateEnabled = MutableLiveData(false)
    val isAutoUpdateEnabled: LiveData<Boolean> = _isAutoUpdateEnabled

    private val _autoUpdateIntervalSec = MutableLiveData(DEFAULT_INTERVAL_SEC)
    val autoUpdateIntervalSec: LiveData<Int> = _autoUpdateIntervalSec

    private var timerJob: Job? = null

    fun selectCrypto(crypto: String) {
        selectedCrypto = crypto
    }

    fun selectFiat(fiat: String) {
        selectedFiat = fiat
    }

    fun refreshQuote() {
        viewModelScope.launch {
            fetchQuoteInternal()
        }
    }

    fun setAutoUpdate(enabled: Boolean, intervalSeconds: Int) {
        val safeInterval = intervalSeconds.coerceAtLeast(MIN_INTERVAL_SEC)
        _autoUpdateIntervalSec.value = safeInterval
        _isAutoUpdateEnabled.value = enabled

        timerJob?.cancel()
        timerJob = null

        if (enabled) {
            startAutoUpdateLoop(safeInterval)
        }
    }

    fun updateIntervalIfRunning(intervalSeconds: Int) {
        val safeInterval = intervalSeconds.coerceAtLeast(MIN_INTERVAL_SEC)
        if (_autoUpdateIntervalSec.value == safeInterval) return
        _autoUpdateIntervalSec.value = safeInterval

        if (_isAutoUpdateEnabled.value == true) {
            timerJob?.cancel()
            startAutoUpdateLoop(safeInterval)
        }
    }

    fun clearHistory() {
        _quoteHistory.value = emptyList()
    }

    private fun startAutoUpdateLoop(intervalSeconds: Int) {
        timerJob = viewModelScope.launch {
            while (isActive) {
                fetchQuoteInternal()
                delay(intervalSeconds * 1000L)
            }
        }
    }

    private suspend fun fetchQuoteInternal() {
        _isLoading.value = true
        _errorMessage.value = null

        val result = apiClient.fetchQuote(selectedCrypto, selectedFiat)
        result.onSuccess { quote ->
            _currentQuote.value = quote
            val updatedHistory = buildList {
                add(quote)
                addAll(_quoteHistory.value.orEmpty())
            }
            _quoteHistory.value = updatedHistory
        }.onFailure { error ->
            _errorMessage.value = error.localizedMessage ?: "Не удалось загрузить котировку"
        }

        _isLoading.value = false
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    companion object {
        const val DEFAULT_INTERVAL_SEC = 10
        const val MIN_INTERVAL_SEC = 2
    }
}
