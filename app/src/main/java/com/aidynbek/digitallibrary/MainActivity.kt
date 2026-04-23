package com.aidynbek.digitallibrary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aidynbek.digitallibrary.ui.DigitalLibraryApp
import com.aidynbek.digitallibrary.ui.theme.DigitalLibraryTheme
import com.aidynbek.digitallibrary.viewmodel.LibraryViewModel
import com.aidynbek.digitallibrary.viewmodel.LibraryViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DigitalLibraryTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val vm: LibraryViewModel = viewModel(factory = LibraryViewModelFactory(applicationContext))
                    DigitalLibraryApp(viewModel = vm)
                }
            }
        }
    }
}
