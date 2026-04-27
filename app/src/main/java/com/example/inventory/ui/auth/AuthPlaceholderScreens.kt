package com.example.inventory.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import com.example.inventory.InventoryTopAppBar
import com.example.inventory.R
import com.example.inventory.ui.navigation.NavigationDestination

object GoogleAuthDestination : NavigationDestination {
    override val route: String = "auth_google"
    override val titleRes: Int = R.string.app_name
}

object OtpAuthDestination : NavigationDestination {
    override val route: String = "auth_otp"
    override val titleRes: Int = R.string.app_name
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleAuthPlaceholderScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "Google Sign-In",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("Google Sign-In is planned for a later phase")
            Text("Continue using Email/Password during development")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpAuthPlaceholderScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            InventoryTopAppBar(
                title = "OTP Login",
                canNavigateBack = true,
                navigateUp = onNavigateBack,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("OTP auth is planned for a later phase")
            Text("Continue using Email/Password during development")
        }
    }
}
