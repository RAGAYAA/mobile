package com.lutfialvarop.ragaya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

import com.lutfialvarop.ragaya.ui.component.BottomNavBar
import com.lutfialvarop.ragaya.ui.component.MainTopBar

import com.lutfialvarop.ragaya.ui.explore.ExploreContent
import com.lutfialvarop.ragaya.ui.fittingroom.FittingRoomScreen
import com.lutfialvarop.ragaya.ui.theme.RAGAYATheme
import com.lutfialvarop.ragaya.ui.setting.SettingScreen
import com.lutfialvarop.ragaya.ui.stylist.StylistContent
import com.lutfialvarop.ragaya.ui.stylist.StylistResultScreen
import com.lutfialvarop.ragaya.ui.wardrobe.AddGarmentScreen
import com.lutfialvarop.ragaya.ui.wardrobe.WardrobeContent

class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            enableEdgeToEdge()

            setContent {
                RAGAYATheme(dynamicColor = false) {
                    // State untuk mengatur apakah kita di halaman Menu Utama atau Settings
                    var currentRoute by remember { mutableStateOf("Main") }
                    // State untuk mengatur tab mana yang aktif di Menu Utama
                    var currentTab by remember { mutableStateOf("Explore") }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        if (currentRoute == "Main") {
                            // KITA BUAT 1 SCAFFOLD GLOBAL DI SINI
                            Scaffold(
                                topBar = {
                                    // Hanya perlu ditulis 1x, akan muncul di semua tab
                                    MainTopBar(onProfileClick = { currentRoute = "Settings" })
                                },
                                bottomBar = {
                                    // Hanya perlu ditulis 1x
                                    BottomNavBar(
                                        currentRoute = currentTab,
                                        onNavigate = { currentTab = it }
                                    )
                                },
                                containerColor = MaterialTheme.colorScheme.background
                            ) { paddingValues ->

                                // Konten tengahnya saja yang berganti-ganti sesuai tab
                                when (currentTab) {
                                    "Explore" -> ExploreContent(modifier = Modifier.padding(paddingValues))
                                    "Stylist" -> StylistContent(
                                        modifier = Modifier.padding(paddingValues),
//                                        onHistoryClick = { currentRoute = "History" },
                                        onResultClick = { currentRoute = "Result" }
                                    )
                                    "Wardrobe" -> WardrobeContent(
                                        modifier = Modifier.padding(paddingValues),
                                        onAddGarmentClick = {
                                            currentRoute = "AddGarment"
                                        },
                                        onFittingRoomClick = {
                                            currentRoute = "FittingRoom"
                                        }
                                    )
                                }

                            }
                        } else if (currentRoute == "Settings") {
                            // Jika ke Settings, Scaffold global di atas akan hilang, diganti dengan SettingsScreen
                            SettingScreen(
                                onBackClick = { currentRoute = "Main" }
                            )
                        } else if (currentRoute == "AddGarment") {
                            AddGarmentScreen(
                                onBackClick = { currentRoute = "Main" }
                            )
                        }
                        else if (currentRoute == "FittingRoom") {
                            FittingRoomScreen (
                                onBackClick = { currentRoute = "Main" }
                            )
                        }
                        else if (currentRoute == "Result") {
                            StylistResultScreen (
                                onBackClick = { currentRoute = "Main" }
                            )
                        }
                    }
                }
            }
        }
    }
