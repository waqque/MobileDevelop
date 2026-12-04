package com.example.mvvmdemo

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.materialswitch.MaterialSwitch

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var historyAdapter: QuoteHistoryAdapter

    private lateinit var spinnerCrypto: Spinner
    private lateinit var spinnerFiat: Spinner
    private lateinit var textCurrentQuote: TextView
    private lateinit var textStatus: TextView
    private lateinit var btnRefresh: Button
    private lateinit var switchAutoUpdate: MaterialSwitch
    private lateinit var editIntervalSec: EditText
    private lateinit var textTimerStatus: TextView
    private lateinit var btnClearHistory: Button
    private lateinit var recyclerHistory: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        initView()
        observeViewModel()
    }

    private fun initView() {
        spinnerCrypto = findViewById(R.id.spinner_crypto)
        spinnerFiat = findViewById(R.id.spinner_fiat)
        textCurrentQuote = findViewById(R.id.text_current_quote)
        textStatus = findViewById(R.id.text_status)
        btnRefresh = findViewById(R.id.btn_refresh)
        switchAutoUpdate = findViewById(R.id.switch_auto_update)
        editIntervalSec = findViewById(R.id.edit_interval_sec)
        textTimerStatus = findViewById(R.id.text_timer_status)
        btnClearHistory = findViewById(R.id.btn_clear_history)
        recyclerHistory = findViewById(R.id.recycler_history)

        setupSpinners()
        setupHistoryList()

        btnRefresh.setOnClickListener {
            viewModel.refreshQuote()
        }

        btnClearHistory.setOnClickListener {
            viewModel.clearHistory()
        }

        val savedInterval = viewModel.autoUpdateIntervalSec.value ?: MainViewModel.DEFAULT_INTERVAL_SEC
        editIntervalSec.setText(savedInterval.toString())
        switchAutoUpdate.isChecked = viewModel.isAutoUpdateEnabled.value == true

        switchAutoUpdate.setOnCheckedChangeListener { _, isChecked ->
            val interval = parseIntervalSeconds()
            editIntervalSec.setText(interval.toString())
            viewModel.setAutoUpdate(isChecked, interval)
        }

        editIntervalSec.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val parsed = s?.toString()?.toIntOrNull() ?: return
                if (parsed >= MainViewModel.MIN_INTERVAL_SEC) {
                    viewModel.updateIntervalIfRunning(parsed)
                }
            }
        })
    }

    private fun setupSpinners() {
        val cryptoAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            viewModel.cryptoCurrencies
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinnerCrypto.adapter = cryptoAdapter
        val cryptoIndex = viewModel.cryptoCurrencies.indexOf(viewModel.selectedCrypto).coerceAtLeast(0)
        spinnerCrypto.setSelection(cryptoIndex)
        spinnerCrypto.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.selectCrypto(viewModel.cryptoCurrencies[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }

        val fiatAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            viewModel.fiatCurrencies
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinnerFiat.adapter = fiatAdapter
        val fiatIndex = viewModel.fiatCurrencies.indexOf(viewModel.selectedFiat).coerceAtLeast(0)
        spinnerFiat.setSelection(fiatIndex)
        spinnerFiat.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.selectFiat(viewModel.fiatCurrencies[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun setupHistoryList() {
        historyAdapter = QuoteHistoryAdapter()
        recyclerHistory.layoutManager = LinearLayoutManager(this)
        recyclerHistory.adapter = historyAdapter
        recyclerHistory.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )
    }

    private fun observeViewModel() {
        viewModel.currentQuote.observe(this) { quote ->
            if (quote != null) {
                textCurrentQuote.text = "1 ${quote.crypto} = ${quote.formattedPrice()}"
            }
        }

        viewModel.quoteHistory.observe(this) { history ->
            historyAdapter.submitList(history)
            if (history.isNotEmpty()) {
                recyclerHistory.scrollToPosition(0)
            }
        }

        viewModel.isLoading.observe(this) { loading ->
            btnRefresh.isEnabled = !loading
            if (loading) {
                textStatus.visibility = View.VISIBLE
                textStatus.text = getString(R.string.status_loading)
            } else if (viewModel.errorMessage.value == null) {
                val quote = viewModel.currentQuote.value
                if (quote != null) {
                    textStatus.visibility = View.VISIBLE
                    textStatus.text = "Обновлено в ${quote.timestamp}"
                } else {
                    textStatus.visibility = View.GONE
                }
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            if (error != null) {
                textStatus.visibility = View.VISIBLE
                textStatus.text = "Ошибка: $error"
            }
        }

        viewModel.isAutoUpdateEnabled.observe(this) { enabled ->
            updateTimerStatusText(enabled, viewModel.autoUpdateIntervalSec.value ?: MainViewModel.DEFAULT_INTERVAL_SEC)
        }

        viewModel.autoUpdateIntervalSec.observe(this) { interval ->
            updateTimerStatusText(viewModel.isAutoUpdateEnabled.value == true, interval)
        }
    }

    private fun updateTimerStatusText(enabled: Boolean, intervalSec: Int) {
        textTimerStatus.text = if (enabled) {
            "Активно: каждые $intervalSec сек"
        } else {
            "Выключено (мин. ${MainViewModel.MIN_INTERVAL_SEC} сек)"
        }
    }

    private fun parseIntervalSeconds(): Int {
        val raw = editIntervalSec.text.toString().trim().toIntOrNull()
        return (raw ?: MainViewModel.DEFAULT_INTERVAL_SEC).coerceAtLeast(MainViewModel.MIN_INTERVAL_SEC)
    }
}
