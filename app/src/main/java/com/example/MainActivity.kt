package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.SettingsRepository
import com.example.data.TradeRepository
import com.example.ui.TradeJournalNavHost
import com.example.ui.SettingsViewModel
import com.example.ui.TradeViewModel
import com.example.ui.theme.TradeJournalTheme

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var tradeRepository: TradeRepository
    private lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "trade_journal_db"
        ).build()

        tradeRepository = TradeRepository(database.tradeDao())
        settingsRepository = SettingsRepository(applicationContext)

        val factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(TradeViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return TradeViewModel(tradeRepository) as T
                }
                if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return SettingsViewModel(settingsRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            val tradeViewModel: TradeViewModel = viewModel(factory = factory)
            
            val isDarkMode by settingsViewModel.isDarkMode.collectAsState(initial = true)
            val themeColorIndex by settingsViewModel.themeColorIndex.collectAsState(initial = 0)

            TradeJournalTheme(
                darkTheme = isDarkMode,
                themeColorIndex = themeColorIndex
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TradeJournalNavHost(tradeViewModel, settingsViewModel)
                }
            }
        }
    }
}
