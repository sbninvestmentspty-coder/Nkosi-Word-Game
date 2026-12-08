package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.withTransaction
import com.example.data.local.NkosiWordsDatabase
import com.example.data.local.NkosiWordsRepository
import com.example.ui.game.GameScreen
import com.example.ui.game.NkosiWordsViewModel
import com.example.ui.theme.NkosiWordsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NkosiWordsTheme {
                NkosiWordsRoot()
            }
        }
    }
}

@Composable
private fun NkosiWordsRoot() {
    val viewModel: NkosiWordsViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = NkosiWordsDatabase.getInstance(app)
                val repository = NkosiWordsRepository(
                    dao = db.nkosiDao(),
                    runInTransaction = { block -> db.withTransaction { block() } }
                )
                NkosiWordsViewModel(repository = repository)
            }
        }
    )
    GameScreen(viewModel = viewModel)
}
