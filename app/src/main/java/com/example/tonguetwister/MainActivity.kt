package com.example.tonguetwister

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tonguetwister.preferences.OnboardingPreferences
import com.example.tonguetwister.ui.MainViewModel
import com.example.tonguetwister.ui.ViewModelFactory
import com.example.tonguetwister.ui.screens.HistoryScreen
import com.example.tonguetwister.ui.screens.OnboardingOverlay
import com.example.tonguetwister.ui.screens.SettingsScreen
import com.example.tonguetwister.ui.theme.AnimatingText
import com.example.tonguetwister.ui.theme.TongueTwisterTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val factory = ViewModelFactory(applicationContext)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

        setContent {
            TongueTwisterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    TwisterooApp(viewModel, applicationContext)
                }
            }
        }
    }
}

@Composable
fun TwisterooBottomNav(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == "main",
            onClick = {
                navController.navigate("main") {
                    popUpTo("main") { inclusive = false }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentRoute == "history",
            onClick = {
                navController.navigate("history") {
                    popUpTo("main") { inclusive = false }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Filled.History, contentDescription = "History") },
            label = { Text("History") }
        )
        NavigationBarItem(
            selected = currentRoute == "settings",
            onClick = {
                navController.navigate("settings") {
                    popUpTo("main") { inclusive = false }
                    launchSingleTop = true
                }
            },
            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}

@Composable
fun TwisterooApp(viewModel: MainViewModel, appContext: Context) {
    val navController = rememberNavController()
    val onboardingPrefs = remember { OnboardingPreferences(appContext) }
    var showOnboarding by remember { mutableStateOf(!onboardingPrefs.hasSeenOnboarding()) }

    Scaffold(
        bottomBar = { TwisterooBottomNav(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "main",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("main") { MainScreen(viewModel) }
            composable("history") { HistoryScreen(viewModel, navController) }
            composable("settings") { SettingsScreen(navController) }
        }
    }

    OnboardingOverlay(visible = showOnboarding) {
        onboardingPrefs.markOnboardingSeen()
        showOnboarding = false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val isFlipped by viewModel.isFlipped.collectAsState()
    val selectedDifficulty by viewModel.selectedDifficulty.collectAsState()
    val streak = viewModel.streak
    val context = LocalContext.current
    val difficulties = listOf("Easy", "Medium", "Hard", "Expert")

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (streak > 0) {
                Text(
                    text = "$streak day streak",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Box(modifier = Modifier)
            }
            IconButton(onClick = { viewModel.shareCurrentTwister(context) }) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = "Share",
                    tint = Color.White
                )
            }
        }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedDifficulty == null,
                    onClick = { viewModel.setDifficultyFilter(null) },
                    label = { Text("All") }
                )
            }
            items(difficulties) { difficulty ->
                FilterChip(
                    selected = selectedDifficulty == difficulty,
                    onClick = {
                        viewModel.setDifficultyFilter(
                            if (selectedDifficulty == difficulty) null else difficulty
                        )
                    },
                    label = { Text(difficulty) }
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            FlippableCard(viewModel, isFlipped)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FlippableCard(viewModel: MainViewModel, isFlipped: Boolean) {
    val malayalamTwister by viewModel.malayalamTwister.collectAsState()
    val englishTwister by viewModel.englishTwister.collectAsState()
    val haptic = LocalHapticFeedback.current

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    )

    val currentTwister = if (rotation <= 90f) malayalamTwister else englishTwister
    val difficulty = currentTwister?.difficulty ?: "Medium"
    val difficultyColor = when (difficulty) {
        "Easy" -> Color(0xFF4CAF50)
        "Medium" -> Color(0xFFFFC107)
        "Hard" -> Color(0xFFFF9800)
        "Expert" -> Color(0xFF9C27B0)
        else -> Color(0xFFFFC107)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .fillMaxSize()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 20 * this.density
            }
            .combinedClickable(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.flipCard()
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.refreshTwister()
                }
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                    .graphicsLayer(rotationY = if (rotation > 90f) 180f else 0f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (rotation <= 90f) "Malayalam" else "English",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = difficultyColor)
                ) {
                    Text(
                        text = difficulty,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            if (rotation <= 90f) {
                malayalamTwister?.let {
                    AnimatingText(text = it.text, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
                }
            } else {
                englishTwister?.let {
                    AnimatingText(
                        modifier = Modifier.graphicsLayer(rotationY = 180f),
                        text = it.text,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
