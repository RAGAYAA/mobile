package com.lutfialvarop.ragaya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lutfialvarop.ragaya.di.AppContainer
import com.lutfialvarop.ragaya.di.RagayaViewModelFactory
import com.lutfialvarop.ragaya.ui.component.BottomNavBar
import com.lutfialvarop.ragaya.ui.component.MainTopBar
import com.lutfialvarop.ragaya.ui.explore.ExploreContent
import com.lutfialvarop.ragaya.ui.explore.ExploreViewModel
import com.lutfialvarop.ragaya.ui.explore.OutfitDetailScreen
import com.lutfialvarop.ragaya.ui.fittingroom.FittingRoomScreen
import com.lutfialvarop.ragaya.ui.fittingroom.FittingRoomViewModel
import com.lutfialvarop.ragaya.ui.login.LoginScreen
import com.lutfialvarop.ragaya.ui.login.LoginViewModel
import com.lutfialvarop.ragaya.ui.setting.ProfileViewModel
import com.lutfialvarop.ragaya.ui.setting.SettingScreen
import com.lutfialvarop.ragaya.ui.stylist.StylistContent
import com.lutfialvarop.ragaya.ui.stylist.StylistHistorySheet
import com.lutfialvarop.ragaya.ui.stylist.StylistResultScreen
import com.lutfialvarop.ragaya.ui.stylist.StylistViewModel
import com.lutfialvarop.ragaya.ui.theme.RAGAYATheme
import com.lutfialvarop.ragaya.ui.wardrobe.AddGarmentScreen
import com.lutfialvarop.ragaya.ui.wardrobe.WardrobeContent
import com.lutfialvarop.ragaya.ui.wardrobe.WardrobeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RAGAYATheme(dynamicColor = false) {
                val context = LocalContext.current
                val appContainer = remember { AppContainer(context) }
                val factory = remember { RagayaViewModelFactory(appContainer.repository) }

                val loginViewModel: LoginViewModel = viewModel(factory = factory)
                val isLoggedIn by loginViewModel.isLoggedIn.collectAsState()

                var currentRoute by remember { mutableStateOf("Main") }
                var currentTab by remember { mutableStateOf("Explore") }
                var showStylistHistory by remember { mutableStateOf(false) }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (isLoggedIn) {
                        null -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        false -> {
                            LoginScreen(
                                viewModel = loginViewModel,
                                onLoginSuccess = {
                                    currentRoute = "Main"
                                    currentTab = "Explore"
                                }
                            )
                        }

                        true -> {
                            val exploreViewModel: ExploreViewModel = viewModel(factory = factory)
                            val wardrobeViewModel: WardrobeViewModel = viewModel(factory = factory)
                            val stylistViewModel: StylistViewModel = viewModel(factory = factory)
                            val fittingRoomViewModel: FittingRoomViewModel = viewModel(factory = factory)
                            val profileViewModel: ProfileViewModel = viewModel(factory = factory)

                            BackHandler(enabled = currentRoute != "Main") {
                                when (currentRoute) {
                                    "Result" -> stylistViewModel.resetState()
                                    "OutfitDetail" -> exploreViewModel.clearSelectedOutfit()
                                }
                                currentRoute = "Main"
                            }

                            if (showStylistHistory) {
                                StylistHistorySheet(
                                    viewModel = stylistViewModel,
                                    onDismiss = { showStylistHistory = false }
                                )
                            }

                            when (currentRoute) {
                                "Main" -> {
                                    Scaffold(
                                        topBar = {
                                            MainTopBar(onProfileClick = { currentRoute = "Settings" })
                                        },
                                        bottomBar = {
                                            BottomNavBar(
                                                currentRoute = currentTab,
                                                onNavigate = { currentTab = it }
                                            )
                                        },
                                        containerColor = MaterialTheme.colorScheme.background
                                    ) { paddingValues ->
                                        when (currentTab) {
                                            "Explore" -> ExploreContent(
                                                viewModel = exploreViewModel,
                                                modifier = Modifier.padding(paddingValues),
                                                onOutfitClick = { outfit ->
                                                    exploreViewModel.openOutfitDetail(outfit)
                                                    currentRoute = "OutfitDetail"
                                                },
                                                onNavigateToStylist = { currentTab = "Stylist" },
                                                onNavigateToTryOn = { currentRoute = "FittingRoom" }
                                            )
                                            "Stylist" -> StylistContent(
                                                viewModel = stylistViewModel,
                                                modifier = Modifier.padding(paddingValues),
                                                onHistoryClick = { showStylistHistory = true },
                                                onResultClick = { currentRoute = "Result" }
                                            )
                                            "Wardrobe" -> WardrobeContent(
                                                viewModel = wardrobeViewModel,
                                                modifier = Modifier.padding(paddingValues),
                                                onAddGarmentClick = { currentRoute = "AddGarment" },
                                                onFittingRoomClick = { currentRoute = "FittingRoom" }
                                            )
                                        }
                                    }
                                }
                                "Settings" -> {
                                    SettingScreen(
                                        viewModel = profileViewModel,
                                        onLogoutClick = { loginViewModel.logout() },
                                        onBackClick = { currentRoute = "Main" }
                                    )
                                }
                                "AddGarment" -> {
                                    AddGarmentScreen(
                                        viewModel = wardrobeViewModel,
                                        onBackClick = { currentRoute = "Main" }
                                    )
                                }
                                "FittingRoom" -> {
                                    FittingRoomScreen(
                                        viewModel = fittingRoomViewModel,
                                        onBackClick = { currentRoute = "Main" }
                                    )
                                }
                                "Result" -> {
                                    StylistResultScreen(
                                        viewModel = stylistViewModel,
                                        onBackClick = {
                                            stylistViewModel.resetState()
                                            currentRoute = "Main"
                                        }
                                    )
                                }
                                "OutfitDetail" -> {
                                    OutfitDetailScreen(
                                        viewModel = exploreViewModel,
                                        onNavigateToTryOn = {
                                            exploreViewModel.clearSelectedOutfit()
                                            currentRoute = "FittingRoom"
                                        },
                                        onBackClick = {
                                            exploreViewModel.clearSelectedOutfit()
                                            currentRoute = "Main"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}