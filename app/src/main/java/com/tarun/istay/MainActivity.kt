package com.tarun.istay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.ui.components.LoadingBox
import com.tarun.istay.ui.navigation.Dashboard
import com.tarun.istay.ui.navigation.IStayNavHost
import com.tarun.istay.ui.navigation.Onboarding
import com.tarun.istay.ui.theme.IStayTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()   // draw behind the status & navigation bars, like iOS
        setContent {
            IStayTheme {
                val mainViewModel: MainViewModel = hiltViewModel()
                val startState by mainViewModel.startState.collectAsStateWithLifecycle()

                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    when (startState) {
                        StartState.Loading -> LoadingBox()
                        StartState.NeedsOnboarding -> IStayNavHost(startDestination = Onboarding)
                        StartState.Ready -> IStayNavHost(startDestination = Dashboard)
                    }
                }
            }
        }
    }
}
