package com.example.arogyanidhi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.arogyanidhi.ui.MainAppNavigation
import com.example.arogyanidhi.ui.theme.ArogyaNidhiTheme
import com.example.arogyanidhi.viewmodel.ArogyaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArogyaNidhiTheme {
                // A surface container using the 'background' color from the theme
                Surface(color = MaterialTheme.colorScheme.background) {
                    val viewModel: ArogyaViewModel = viewModel()
                    MainAppNavigation(viewModel)
                }
            }
        }
    }
}