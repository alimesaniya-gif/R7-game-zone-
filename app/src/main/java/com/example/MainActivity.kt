package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.GameRepository
import com.example.data.local.AppDatabase
import com.example.data.remote.GameApi
import com.example.ui.GameViewModel
import com.example.ui.GameViewModelFactory
import com.example.ui.R7GameZoneApp
import com.example.ui.theme.R7GameZoneTheme
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private val Context.dataStore by preferencesDataStore(name = "settings")

class MainActivity : ComponentActivity() {
    
    private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java, "game-database"
        ).build()

        val json = Json { 
            ignoreUnknownKeys = true 
            isLenient = true
        }
        val contentType = "application/json".toMediaType()
        val retrofit = Retrofit.Builder()
            .baseUrl("https://raw.githubusercontent.com/")
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()

        val api = retrofit.create(GameApi::class.java)
        val repository = GameRepository(api, db)
        val factory = GameViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[GameViewModel::class.java]

        setContent {
            val isDarkMode by dataStore.data
                .map { preferences -> preferences[DARK_MODE_KEY] ?: false }
                .collectAsState(initial = false)

            val scope = rememberCoroutineScope()

            R7GameZoneTheme(darkTheme = isDarkMode) {
                R7GameZoneApp(
                    viewModel = viewModel,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = { checked ->
                        scope.launch {
                            dataStore.edit { preferences ->
                                preferences[DARK_MODE_KEY] = checked
                            }
                        }
                    }
                )
            }
        }
    }
}
