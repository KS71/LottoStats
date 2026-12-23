package dk.lottotracker

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dk.lottotracker.ui.PurchaseViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dk.lottotracker.ui.screens.AddPurchaseScreen
import dk.lottotracker.ui.screens.GuideScreen
import dk.lottotracker.ui.screens.HomeScreen
import dk.lottotracker.ui.screens.LotteriDetailScreen
import dk.lottotracker.ui.screens.PrivacyPolicyScreen
import dk.lottotracker.ui.screens.SettingsScreen
import dk.lottotracker.ui.screens.StatsScreen
import dk.lottotracker.ui.theme.LottoTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Analytics.init(this)
        enableEdgeToEdge()
        setContent {
            LottoTheme {
                AppRoot()
            }
        }
    }
}

@Composable
private fun AppRoot() {
    val navController = rememberNavController()
    val viewModel: PurchaseViewModel = viewModel()
    var selectedLotteri by rememberSaveable { mutableStateOf("") }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val context = LocalContext.current
    var showAnalyticsPrompt by rememberSaveable { mutableStateOf(!Analytics.hasAsked(context)) }
    LaunchedEffect(currentRoute) { currentRoute?.let { Analytics.logScreen(it) } }
    if (showAnalyticsPrompt) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.analytics_prompt_title)) },
            text = { Text(stringResource(R.string.analytics_prompt_body)) },
            confirmButton = {
                TextButton(onClick = { Analytics.setEnabled(context, true); showAnalyticsPrompt = false }) {
                    Text(stringResource(R.string.analytics_prompt_yes))
                }
            },
            dismissButton = {
                TextButton(onClick = { Analytics.setEnabled(context, false); showAnalyticsPrompt = false }) {
                    Text(stringResource(R.string.analytics_prompt_no))
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // safeDrawing = systembarer + kamera-udskæring + tastatur, så indhold aldrig
        // havner under dem i liggende format, på foldbare eller i opdelt skærm.
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (currentRoute !in listOf("add", "settings", "lotteriDetail", "guide", "privacyPolicy")) {
                BottomBar(
                    currentRoute = currentRoute,
                    onSelect = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAdd = { navController.navigate("add") }
                )
            }
        }
    ) { padding ->
        // På tablets, udfoldede foldbare og store vinduer centreres indholdet med en
        // maksimal bredde, så kort og knapper ikke strækkes ud over hele skærmen.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = MaxContentWidth)
            ) {
                composable("home") {
                    HomeScreen(
                        viewModel,
                        onSettings = { navController.navigate("settings") },
                        onOpenLotteri = { name ->
                            selectedLotteri = name
                            navController.navigate("lotteriDetail")
                        }
                    )
                }
                composable("stats") {
                    StatsScreen(viewModel, onSettings = { navController.navigate("settings") })
                }
                composable("add") {
                    AddPurchaseScreen(
                        viewModel = viewModel,
                        onDone = { navController.popBackStack() }
                    )
                }
                composable("settings") {
                    SettingsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onOpenGuide = { navController.navigate("guide") },
                        onOpenPrivacyPolicy = { navController.navigate("privacyPolicy") }
                    )
                }
                composable("guide") {
                    GuideScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("privacyPolicy") {
                    PrivacyPolicyScreen(
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("lotteriDetail") {
                    LotteriDetailScreen(
                        viewModel = viewModel,
                        lotteri = selectedLotteri,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

private val MaxContentWidth = 720.dp

@Composable
private fun BottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(WindowInsets.displayCutout)
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                )
                .wrapContentWidth()
                .widthIn(max = MaxContentWidth)
                .height(74.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Home,
                label = stringResource(R.string.nav_kob),
                selected = currentRoute == "home",
                onClick = { onSelect("home") }
            )
            // ➕ i midten — samme højde som de andre, ikke hævet
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = onAdd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = stringResource(R.string.nav_nyt_kob),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            NavItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.PieChart,
                label = stringResource(R.string.nav_statistik),
                selected = currentRoute == "stats",
                onClick = { onSelect("stats") }
            )
        }
    }
}

@Composable
private fun NavItem(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else androidx.compose.ui.graphics.Color.Transparent
                )
                .padding(horizontal = 18.dp, vertical = 4.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            label,
            fontSize = 11.sp,
            color = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
