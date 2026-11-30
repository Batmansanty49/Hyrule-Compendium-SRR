package com.example.hyrulecompendiumsrr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.hyrulecompendiumsrr.ui.screens.EntryDetailScreen
import com.example.hyrulecompendiumsrr.ui.screens.FullListScreen
import com.example.hyrulecompendiumsrr.ui.screens.HomeScreen
import com.example.hyrulecompendiumsrr.ui.screens.LoginScreen
import com.example.hyrulecompendiumsrr.ui.theme.HyruleCompendiumSRRTheme
import com.example.hyrulecompendiumsrr.viewmodel.CompendiumViewModel
import com.example.hyrulecompendiumsrr.viewmodel.MusicManager

private object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val FULL_LIST = "full_list"
    const val DETAIL = "detail"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MusicManager.init(this)
        enableEdgeToEdge()
        setContent {
            HyruleCompendiumSRRTheme {
                HyruleAppNavigation()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        MusicManager.startIfNotMuted()
    }

    override fun onPause() {
        super.onPause()
        MusicManager.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            MusicManager.release()
        }
    }
}

@Composable
fun HyruleAppNavigation() {
    val navController = rememberNavController()
    val compendiumViewModel: CompendiumViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                viewModel = compendiumViewModel,
                onEntryClick = { entry ->
                    compendiumViewModel.selectEntry(entry)
                    navController.navigate(Routes.DETAIL)
                },
                onShowMoreClick = {
                    navController.navigate(Routes.FULL_LIST)
                }
            )
        }

        composable(Routes.FULL_LIST) {
            FullListScreen(
                viewModel = compendiumViewModel,
                onBackClick = { navController.popBackStack() },
                onEntryClick = { entry ->
                    compendiumViewModel.selectEntry(entry)
                    navController.navigate(Routes.DETAIL)
                }
            )
        }

        composable(Routes.DETAIL) {
            EntryDetailScreen(
                viewModel = compendiumViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}