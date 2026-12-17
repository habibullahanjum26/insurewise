package com.insurewise.app.core.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.insurewise.app.core.ads.AdsManager
import com.insurewise.app.core.datastore.AppSettingsSnapshot
import com.insurewise.app.feature.book.BookIndexScreen
import com.insurewise.app.feature.book.GlossaryScreen
import com.insurewise.app.feature.calculator.BudgetPlannerScreen
import com.insurewise.app.feature.calculator.DeductibleCalculatorScreen
import com.insurewise.app.feature.calculator.PremiumCalculatorScreen
import com.insurewise.app.feature.calculator.ToolsHubScreen
import com.insurewise.app.feature.chapters.ChapterReaderScreen
import com.insurewise.app.feature.claims.ClaimPrepWizardScreen
import com.insurewise.app.feature.claims.ClaimsListScreen
import com.insurewise.app.feature.comparison.ComparisonScreen
import com.insurewise.app.feature.comparison.PolicyEditorScreen
import com.insurewise.app.feature.documents.DocumentsScreen
import com.insurewise.app.feature.home.HomeScreen
import com.insurewise.app.feature.onboarding.OnboardingScreen
import com.insurewise.app.feature.reminders.RemindersScreen
import com.insurewise.app.feature.settings.ProfileSettingsScreen
import kotlinx.serialization.Serializable

enum class TopLevelTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
    LEARN("Learn", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "tab_learn"),
    COMPARE("Compare", Icons.Filled.Balance, Icons.Outlined.Balance, "tab_compare"),
    TOOLS("Tools", Icons.Filled.Build, Icons.Outlined.Build, "tab_tools"),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
}

@Serializable object HomeRootRoute
@Serializable object LearnRootRoute
@Serializable data class ChapterReaderRoute(val chapterId: Int)
@Serializable object GlossaryRoute
@Serializable object CompareRootRoute
@Serializable data class PolicyEditorRoute(val policyId: Long? = null)
@Serializable object ToolsRootRoute
@Serializable object PremiumCalcRoute
@Serializable object DeductibleCalcRoute
@Serializable object BudgetPlannerRoute
@Serializable object ClaimsListRoute
@Serializable data class ClaimWizardRoute(val claimId: Long? = null)
@Serializable object DocumentsRoute
@Serializable object RemindersRoute
@Serializable object ProfileRootRoute

@Composable
fun InsureWiseRoot(
    settings: AppSettingsSnapshot,
    adsManager: AdsManager
) {
    val context = LocalContext.current
    var forceOnboarding by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (context is Activity) {
            adsManager.requestConsentAndInitialize(context)
        } else {
            adsManager.initializeMobileAds()
        }
    }

    if (!settings.onboardingCompleted || forceOnboarding) {
        OnboardingScreen(
            onFinished = { forceOnboarding = false }
        )
    } else {
        val showAds = System.currentTimeMillis() > settings.rewardedBonusActiveUntil
        MainTabShell(
            showAds = showAds,
            personalizedAdsAllowed = settings.personalizedAdsConsent,
            adsManager = adsManager,
            onReplayOnboarding = { forceOnboarding = true }
        )
    }
}

@Composable
private fun MainTabShell(
    showAds: Boolean,
    personalizedAdsAllowed: Boolean,
    adsManager: AdsManager,
    onReplayOnboarding: () -> Unit
) {
    var activeTab by rememberSaveable { mutableStateOf(TopLevelTab.HOME) }
    val saveableStateHolder = rememberSaveableStateHolder()

    val homeNav = rememberNavController()
    val learnNav = rememberNavController()
    val compareNav = rememberNavController()
    val toolsNav = rememberNavController()
    val profileNav = rememberNavController()

    val activeNavController: NavHostController = when (activeTab) {
        TopLevelTab.HOME -> homeNav
        TopLevelTab.LEARN -> learnNav
        TopLevelTab.COMPARE -> compareNav
        TopLevelTab.TOOLS -> toolsNav
        TopLevelTab.PROFILE -> profileNav
    }

    BackHandler(enabled = activeNavController.previousBackStackEntry != null || activeTab != TopLevelTab.HOME) {
        if (!activeNavController.popBackStack()) {
            activeTab = TopLevelTab.HOME
        }
    }

    val onSelectTab: (TopLevelTab) -> Unit = { clickedTab ->
        if (clickedTab == activeTab) {
            when (clickedTab) {
                TopLevelTab.HOME -> homeNav.popBackStack(HomeRootRoute, inclusive = false)
                TopLevelTab.LEARN -> learnNav.popBackStack(LearnRootRoute, inclusive = false)
                TopLevelTab.COMPARE -> compareNav.popBackStack(CompareRootRoute, inclusive = false)
                TopLevelTab.TOOLS -> toolsNav.popBackStack(ToolsRootRoute, inclusive = false)
                TopLevelTab.PROFILE -> profileNav.popBackStack(ProfileRootRoute, inclusive = false)
            }
        } else {
            activeTab = clickedTab
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        TopLevelTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        TopLevelTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    saveableStateHolder.SaveableStateProvider(key = activeTab.name) {
                        when (activeTab) {
                            TopLevelTab.HOME -> HomeTabNavHost(
                                navController = homeNav,
                                showAds = showAds,
                                personalizedAdsAllowed = personalizedAdsAllowed,
                                adsManager = adsManager,
                                onNavigateToChapter = { chapterId ->
                                    activeTab = TopLevelTab.LEARN
                                    learnNav.navigate(ChapterReaderRoute(chapterId))
                                },
                                onNavigateToCompare = { activeTab = TopLevelTab.COMPARE },
                                onNavigateToTool = { route ->
                                    activeTab = TopLevelTab.TOOLS
                                    toolsNav.navigate(route)
                                },
                                onNavigateToProfile = { activeTab = TopLevelTab.PROFILE }
                            )

                            TopLevelTab.LEARN -> LearnTabNavHost(
                                navController = learnNav,
                                showAds = showAds,
                                personalizedAdsAllowed = personalizedAdsAllowed,
                                adsManager = adsManager
                            )

                            TopLevelTab.COMPARE -> CompareTabNavHost(navController = compareNav)

                            TopLevelTab.TOOLS -> ToolsTabNavHost(navController = toolsNav)

                            TopLevelTab.PROFILE -> ProfileTabNavHost(
                                navController = profileNav,
                                onReplayOnboarding = onReplayOnboarding
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTabNavHost(
    navController: NavHostController,
    showAds: Boolean,
    personalizedAdsAllowed: Boolean,
    adsManager: AdsManager,
    onNavigateToChapter: (Int) -> Unit,
    onNavigateToCompare: () -> Unit,
    onNavigateToTool: (Any) -> Unit,
    onNavigateToProfile: () -> Unit
) {
    NavHost(navController = navController, startDestination = HomeRootRoute) {
        composable<HomeRootRoute> {
            HomeScreen(
                onContinueReading = onNavigateToChapter,
                onOpenCompare = onNavigateToCompare,
                onOpenPremiumCalc = { onNavigateToTool(PremiumCalcRoute) },
                onOpenDeductibleCalc = { onNavigateToTool(DeductibleCalcRoute) },
                onOpenBudget = { onNavigateToTool(BudgetPlannerRoute) },
                onOpenClaimPrep = { onNavigateToTool(ClaimsListRoute) },
                onOpenDocuments = { onNavigateToTool(DocumentsRoute) },
                onOpenReminders = { onNavigateToTool(RemindersRoute) },
                onOpenProfile = onNavigateToProfile,
                showAds = showAds,
                personalizedAdsAllowed = personalizedAdsAllowed,
                adsManager = adsManager
            )
        }
    }
}

@Composable
private fun LearnTabNavHost(
    navController: NavHostController,
    showAds: Boolean,
    personalizedAdsAllowed: Boolean,
    adsManager: AdsManager
) {
    NavHost(navController = navController, startDestination = LearnRootRoute) {
        composable<LearnRootRoute> {
            BookIndexScreen(
                onOpenChapter = { id -> navController.navigate(ChapterReaderRoute(id)) },
                onOpenGlossary = { navController.navigate(GlossaryRoute) },
                showAds = showAds,
                personalizedAdsAllowed = personalizedAdsAllowed,
                adsManager = adsManager
            )
        }
        composable<ChapterReaderRoute> { entry ->
            val args = entry.toRoute<ChapterReaderRoute>()
            ChapterReaderScreen(
                initialChapterId = args.chapterId,
                onBack = { navController.popBackStack() },
                showAds = showAds,
                personalizedAdsAllowed = personalizedAdsAllowed,
                adsManager = adsManager
            )
        }
        composable<GlossaryRoute> {
            GlossaryScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun CompareTabNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = CompareRootRoute) {
        composable<CompareRootRoute> {
            ComparisonScreen(
                onAddPolicy = { navController.navigate(PolicyEditorRoute(null)) },
                onEditPolicy = { id -> navController.navigate(PolicyEditorRoute(id)) }
            )
        }
        composable<PolicyEditorRoute> { entry ->
            val args = entry.toRoute<PolicyEditorRoute>()
            PolicyEditorScreen(
                policyId = args.policyId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun ToolsTabNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = ToolsRootRoute) {
        composable<ToolsRootRoute> {
            ToolsHubScreen(
                onOpenPremiumCalc = { navController.navigate(PremiumCalcRoute) },
                onOpenDeductibleCalc = { navController.navigate(DeductibleCalcRoute) },
                onOpenBudgetPlanner = { navController.navigate(BudgetPlannerRoute) },
                onOpenClaimPrep = { navController.navigate(ClaimsListRoute) },
                onOpenDocuments = { navController.navigate(DocumentsRoute) },
                onOpenReminders = { navController.navigate(RemindersRoute) },
                onOpenGlossary = { navController.navigate(GlossaryRoute) }
            )
        }
        composable<PremiumCalcRoute> {
            PremiumCalculatorScreen(onBack = { navController.popBackStack() })
        }
        composable<DeductibleCalcRoute> {
            DeductibleCalculatorScreen(onBack = { navController.popBackStack() })
        }
        composable<BudgetPlannerRoute> {
            BudgetPlannerScreen(onBack = { navController.popBackStack() })
        }
        composable<ClaimsListRoute> {
            ClaimsListScreen(
                onBack = { navController.popBackStack() },
                onOpenWizard = { id -> navController.navigate(ClaimWizardRoute(id)) }
            )
        }
        composable<ClaimWizardRoute> { entry ->
            val args = entry.toRoute<ClaimWizardRoute>()
            ClaimPrepWizardScreen(
                claimId = args.claimId,
                onBack = { navController.popBackStack() }
            )
        }
        composable<DocumentsRoute> {
            DocumentsScreen(onBack = { navController.popBackStack() })
        }
        composable<RemindersRoute> {
            RemindersScreen(onBack = { navController.popBackStack() })
        }
        composable<GlossaryRoute> {
            GlossaryScreen(onBack = { navController.popBackStack() })
        }
    }
}

@Composable
private fun ProfileTabNavHost(
    navController: NavHostController,
    onReplayOnboarding: () -> Unit
) {
    NavHost(navController = navController, startDestination = ProfileRootRoute) {
        composable<ProfileRootRoute> {
            ProfileSettingsScreen(onReplayOnboarding = onReplayOnboarding)
        }
    }
}
