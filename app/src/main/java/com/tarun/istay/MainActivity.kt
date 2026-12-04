package com.tarun.istay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tarun.istay.ui.navigation.Dashboard
import com.tarun.istay.ui.navigation.IStayNavHost
import com.tarun.istay.ui.navigation.Onboarding
import com.tarun.istay.ui.theme.IStayTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IStayTheme {
                val mainViewModel: MainViewModel = hiltViewModel()
                val startState by mainViewModel.startState.collectAsStateWithLifecycle()

                when (startState) {
                    StartState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    StartState.NeedsOnboarding -> IStayNavHost(startDestination = Onboarding)
                    StartState.Ready -> IStayNavHost(startDestination = Dashboard)
                }
            }
        }
    }
}
