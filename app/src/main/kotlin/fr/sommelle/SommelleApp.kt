package fr.sommelle

import fr.sommelle.core.model.*

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import fr.sommelle.core.data.SommelleRepository
import fr.sommelle.core.designsystem.SommelleIcons
import fr.sommelle.core.presentation.AppLinks
import fr.sommelle.core.presentation.CognitiveModule
import fr.sommelle.feature.cognitive.ModuleScreen
import fr.sommelle.feature.cognitive.ThoughtReframingScreen
import fr.sommelle.feature.cognitive.ThoughtReframingStore
import fr.sommelle.feature.cognitive.ModulesScreen
import fr.sommelle.feature.cognitive.eraseEveningNotepad
import fr.sommelle.feature.diary.DiaryScreen
import fr.sommelle.feature.export.ExportScreen
import fr.sommelle.feature.home.HomeScreen
import fr.sommelle.feature.home.WakeTimeScreen
import fr.sommelle.feature.night.NightScreen
import fr.sommelle.feature.onboarding.IntroScreen
import fr.sommelle.feature.onboarding.OnboardingScreen
import fr.sommelle.feature.settings.SettingsScreen
import fr.sommelle.feature.week.WeekScreen
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

private object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val WEEK = "week"
    const val NIGHT = "night"
    const val WAKE_TIME = "wake-time"
    const val DIARY = "diary/{nightOf}"
    const val EXERCISES = "exercises"
    const val EXERCISE = "exercise/{module}"
    const val REFRAME = "reframe"
    const val SETTINGS = "settings"
    const val REPORT = "report"
    const val INTRO = "intro"
    fun diary(nightOf: LocalDate) = "diary/$nightOf"
    fun exercise(module: CognitiveModule) = "exercise/${module.name}"
}

private val tabRoutes = listOf(Routes.HOME, Routes.WEEK, Routes.EXERCISES, Routes.SETTINGS)

@Composable
fun SommelleApp(repository: SommelleRepository, link: String? = null, onLinkHandled: () -> Unit = {}) {
    // null tant que l'on ne sait pas encore si le questionnaire a été rempli.
    val start by produceState<String?>(initialValue = null) {
        value = if (repository.snapshot.first() == null) Routes.ONBOARDING else Routes.HOME
    }
    val startRoute = start ?: return
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val showBar = route in tabRoutes

    // Notification ou widget : ouvrir directement le journal de la nuit ou le bilan, une fois le programme commencé.
    LaunchedEffect(link, route == null) {
        val target = link ?: return@LaunchedEffect
        // Le graphe de navigation n'est prêt qu'une fois la première destination affichée.
        if (route == null) return@LaunchedEffect
        if (startRoute == Routes.HOME) {
            when (target) {
                AppLinks.DIARY -> navController.navigate(Routes.diary(repository.today())) { launchSingleTop = true }
                AppLinks.WEEK -> navController.navigate(Routes.WEEK) {
                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                }
            }
        }
        onLinkHandled()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { if (showBar) BottomBar(navController, route) },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = remember { startRoute },
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(Routes.ONBOARDING) {
                OnboardingScreen(repository, onDone = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                })
            }
            composable(Routes.HOME) {
                HomeScreen(
                    repository = repository,
                    onFillNight = { navController.navigate(Routes.diary(it)) },
                    onChooseWakeTime = { navController.navigate(Routes.WAKE_TIME) },
                    onCantSleep = { navController.navigate(Routes.NIGHT) },
                    onOpenWeek = {
                        navController.navigate(Routes.WEEK) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(Routes.WEEK) {
                WeekScreen(
                    repository = repository,
                    onOpenReport = { navController.navigate(Routes.REPORT) },
                )
            }
            composable(Routes.EXERCISES) {
                ModulesScreen(
                    repository = repository,
                    onOpen = { navController.navigate(Routes.exercise(it)) },
                    onOpenReframe = { navController.navigate(Routes.REFRAME) },
                )
            }
            composable(
                route = Routes.EXERCISE,
                arguments = listOf(navArgument("module") { type = NavType.StringType }),
            ) { entry ->
                val module = CognitiveModule.entries.firstOrNull { it.name == entry.arguments?.getString("module") }
                if (module != null) {
                    ModuleScreen(
                        repository = repository,
                        module = module,
                        onBack = { navController.popBackStack() },
                        onOpenReframe = { navController.navigate(Routes.REFRAME) },
                    )
                }
            }
            composable(Routes.REFRAME) {
                ThoughtReframingScreen(repository = repository, onBack = { navController.popBackStack() })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    repository = repository,
                    onOpenReport = { navController.navigate(Routes.REPORT) },
                    onOpenIntro = { navController.navigate(Routes.INTRO) },
                    onErased = {
                        eraseEveningNotepad(context)
                        ThoughtReframingStore.clear(context.getSharedPreferences(ThoughtReframingStore.PREFS_NAME, android.content.Context.MODE_PRIVATE))
                        navController.navigate(Routes.ONBOARDING) { popUpTo(0) { inclusive = true } }
                        // popUpTo garde les états d'onglets enregistrés, qui réafficheraient les données effacées.
                        tabRoutes.forEach { navController.clearBackStack(it) }
                    },
                )
            }
            composable(Routes.INTRO) { IntroScreen(onBack = { navController.popBackStack() }) }
            composable(Routes.REPORT) { ExportScreen(repository, onBack = { navController.popBackStack() }) }
            composable(Routes.WAKE_TIME) { WakeTimeScreen(repository, onDone = { navController.popBackStack() }) }
            composable(Routes.NIGHT) { NightScreen(onClose = { navController.popBackStack() }) }
            composable(
                route = Routes.DIARY,
                arguments = listOf(navArgument("nightOf") { type = NavType.StringType }),
            ) { entry ->
                val nightOf = LocalDate.parse(checkNotNull(entry.arguments?.getString("nightOf")))
                DiaryScreen(repository, nightOf, onClose = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun BottomBar(navController: NavHostController, route: String?) {
    val label = stringResource(R.string.nav_label)
    NavigationBar(
        tonalElevation = 0.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.semantics { contentDescription = label },
    ) {
        val colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.onSurface,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        listOf(
            Triple(Routes.HOME, R.string.nav_home, Icons.Filled.Home),
            Triple(Routes.WEEK, R.string.nav_week, SommelleIcons.Chart),
            Triple(Routes.EXERCISES, R.string.nav_exercises, SommelleIcons.Lamp),
            Triple(Routes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings),
        ).forEach { (target, text, icon) ->
            NavigationBarItem(
                selected = route == target,
                onClick = {
                    navController.navigate(target) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(stringResource(text), style = MaterialTheme.typography.labelMedium) },
                alwaysShowLabel = true,
                colors = colors,
            )
        }
    }
}
