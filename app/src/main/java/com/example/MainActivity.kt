package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ReUseBottomNavBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.ReUseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ReUseApp()
            }
        }
    }
}

@Composable
fun ReUseApp(viewModel: ReUseViewModel = viewModel()) {
    val uiState = viewModel.uiState.collectAsState().value
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isLoggedIn, uiState.currentUserEmail) {
        viewModel.initTreeTracker(context)
    }

    // Toast / Snackbar notification listener
    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    // Android Hardware / Gesture Back Navigation
    val isRootScreen = uiState.currentScreen in listOf(AppScreen.HOME, AppScreen.SPLASH, AppScreen.AUTH)
    BackHandler(enabled = !isRootScreen) {
        viewModel.navigateBack()
    }

    val prefs = remember { context.getSharedPreferences("reuse_auth_prefs", android.content.Context.MODE_PRIVATE) }

    val isMainTab = uiState.currentScreen in listOf(
        AppScreen.HOME,
        AppScreen.EXPLORE,
        AppScreen.AI_ASSISTANT,
        AppScreen.SELL,
        AppScreen.PROFILE
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (isMainTab) {
                ReUseBottomNavBar(
                    currentScreen = uiState.currentScreen,
                    onTabSelected = { target ->
                        viewModel.navigateTo(target)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isMainTab) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            AnimatedContent(
                targetState = uiState.currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    AppScreen.SPLASH -> SplashScreen(
                        onSplashFinished = {
                            val isLogged = prefs.getBoolean("is_logged_in", false)
                            val savedName = prefs.getString("user_name", null)
                            val savedEmail = prefs.getString("user_email", null)
                            val savedHandle = prefs.getString("user_handle", null)
                            viewModel.completeSplash(isLogged, savedName, savedEmail, savedHandle)
                        }
                    )
                    AppScreen.AUTH -> AuthScreen(
                        viewModel = viewModel,
                        onAuthSuccess = { name, email, handle, isNewUser ->
                            prefs.edit()
                                .putBoolean("is_logged_in", true)
                                .putString("user_name", name)
                                .putString("user_email", email)
                                .putString("user_handle", handle)
                                .apply()
                            viewModel.completeAuth(name, email, handle, isNewUser)
                        }
                    )
                    AppScreen.HOME -> HomeScreen(viewModel = viewModel)
                    AppScreen.EXPLORE -> ExploreScreen(viewModel = viewModel)
                    AppScreen.AI_ASSISTANT -> AIAssistantScreen(viewModel = viewModel)
                    AppScreen.SELL -> SellScreen(viewModel = viewModel)
                    AppScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                    AppScreen.PRODUCT_DETAIL -> ProductDetailScreen(viewModel = viewModel)
                    AppScreen.DONATION_HUB -> DonationScreen(viewModel = viewModel)
                    AppScreen.DONATION_WIZARD -> DonationWizardScreen(viewModel = viewModel)
                    AppScreen.DONATION_DETAIL -> DonationDetailScreen(viewModel = viewModel)
                    AppScreen.LEADERBOARD -> LeaderboardScreen(viewModel = viewModel)
                    AppScreen.DONATUR_PROFILE -> DonaturProfileScreen(viewModel = viewModel)
                    AppScreen.POINTS_REWARD -> PointsRewardScreen(viewModel = viewModel)
                    AppScreen.CART -> CartScreen(viewModel = viewModel)
                    AppScreen.MERCHANT_CHAT -> MerchantChatScreen(viewModel = viewModel)
                    AppScreen.MY_ORDERS -> MyOrdersScreen(viewModel = viewModel)
                    AppScreen.ORDER_DETAIL -> OrderDetailScreen(viewModel = viewModel)
                    AppScreen.MY_GREEN_IMPACT -> MyGreenImpactScreen(viewModel = viewModel)
                    AppScreen.TREE_DETAIL -> TreeDetailScreen(viewModel = viewModel)
                    AppScreen.TREE_ADMIN -> TreeAdminScreen(viewModel = viewModel)
                    else -> HomeScreen(viewModel = viewModel)
                }
            }
        }
    }
}

