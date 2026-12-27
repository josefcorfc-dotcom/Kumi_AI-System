package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DeviceHub
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DeviceHub
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.AlephSigmaTheme

private data class NavDestination(
    val index: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val AppDestinations = listOf(
    NavDestination(0, R.string.nav_dash, Icons.Filled.Home, Icons.Outlined.Home, "nav_dash"),
    NavDestination(1, R.string.nav_omega, Icons.Filled.Waves, Icons.Outlined.Waves, "nav_omega"),
    NavDestination(2, R.string.nav_loop, Icons.Filled.Cloud, Icons.Outlined.Cloud, "nav_loop"),
    NavDestination(3, R.string.nav_node, Icons.Filled.DeviceHub, Icons.Outlined.DeviceHub, "nav_node"),
    NavDestination(4, R.string.nav_diag, Icons.Filled.Speed, Icons.Outlined.Speed, "nav_diag")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlephSigmaTheme {
                AlephSigmaApp()
            }
        }
    }
}

@Composable
fun AlephSigmaApp(vm: NeuroBinViewModel = viewModel()) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme

    // Return to Dashboard when pressing back on secondary tabs
    BackHandler(enabled = uiState.selectedTab != 0) {
        vm.selectTab(0)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = cs.background,
        contentWindowInsets = WindowInsets.systemBars,
        bottomBar = {
            NavigationBar(
                containerColor = cs.surface,
                tonalElevation = 0.dp
            ) {
                AppDestinations.forEach { dest ->
                    val selected = uiState.selectedTab == dest.index
                    val label = stringResource(dest.labelRes)
                    NavigationBarItem(
                        selected = selected,
                        onClick = { vm.selectTab(dest.index) },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = cs.primary,
                            selectedTextColor = cs.primary,
                            indicatorColor = cs.primaryContainer,
                            unselectedIconColor = cs.onSurfaceVariant,
                            unselectedTextColor = cs.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(dest.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Crossfade(targetState = uiState.selectedTab, label = "tabTransition") { tab ->
                when (tab) {
                    0 -> DashboardTab(
                        uiState = uiState,
                        onClearLogs = vm::clearLogs,
                        onOpenOmega = { vm.selectTab(1) }
                    )
                    1 -> OmegaEngineScreen(
                        uiState = uiState,
                        onScrambleKeypad = vm::scrambleKeypad,
                        onToggleAutoPermute = vm::toggleAutoPermute,
                        onPressDigit = vm::pressDynamoDigit,
                        onClearSequence = vm::clearKeypadSequence,
                        onUpdateCantorParams = vm::updateCantorParams
                    )
                    2 -> TrinitaryAndTermuxTab(uiState = uiState)
                    3 -> OperatorNodeAndVaultTab(
                        uiState = uiState,
                        onGenerateDigest = vm::generateLocalDigest
                    )
                    4 -> DiagnosticDashboardScreen(
                        uiState = uiState,
                        onRefreshDiagnostics = { vm.refreshDiagnostics(context) }
                    )
                }
            }
        }
    }
}
