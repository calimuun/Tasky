package com.calimuun.tasky

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.calimuun.tasky.ui.MoreScreen
import com.calimuun.tasky.ui.OnboardingScreen
import com.calimuun.tasky.ui.RoutineScreen
import com.calimuun.tasky.ui.TaskCompletedScreen
import com.calimuun.tasky.ui.TaskScreen
import com.calimuun.tasky.ui.utils.TaskyTheme
import com.calimuun.tasky.utils.AppDataStore
import kotlinx.coroutines.launch
import java.time.LocalTime

enum class MainTab { TASK, ROUTINE, MORE, COMPLETED_TASKS }

class MainActivity : ComponentActivity() {
	override fun onCreate(savedInstanceState: Bundle?) {
		installSplashScreen()
		super.onCreate(savedInstanceState)

		setContent {
			TaskyTheme {
				MainApp()
			}
		}
	}
}

@Composable
fun MainApp() {
	val context = LocalContext.current
	val dataStore = remember { AppDataStore(context) }
	val coroutineScope = rememberCoroutineScope()
	val userPlaceholder = stringResource(R.string.user_placeholder)

	val isFirstTime by dataStore.isFirstTime().collectAsState(initial = null)

	when (isFirstTime) {
		null -> {}
		true -> {
			OnboardingScreen(
				onOnboardingFinish = { username ->
					coroutineScope.launch {
						val realName = username.ifBlank { userPlaceholder }
						dataStore.setUsername(realName)
						dataStore.setFirstTime(false)
					}
				}
			)
		}
		false -> {
			MainContent(dataStore = dataStore)
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(dataStore: AppDataStore) {
	var currentTab by remember { mutableStateOf(MainTab.TASK) }

	val username by dataStore.getUsername().collectAsState(initial = "")
	val goodNightText = stringResource(R.string.good_night)
	val goodAfternoonText = stringResource(R.string.good_afternoon)
	val goodMorningText = stringResource(R.string.good_morning)
	val userPlaceholder = stringResource(R.string.user_placeholder)

	val greetingText = remember(username) {
		val now = LocalTime.now()
		val baseGreeting = when {
			now.hour >= 18 -> goodNightText
			now.hour >= 12 -> goodAfternoonText
			else -> goodMorningText
		}
		val nameToShow = username.ifBlank { userPlaceholder }
		"$baseGreeting, $nameToShow!"
	}

	Scaffold(
		topBar = {
			TopAppBar(
				title = {
					Text(
						text = greetingText,
						style = MaterialTheme.typography.headlineLarge
					)
				}
			)
		},
		bottomBar = {
			NavigationBar {
				NavigationBarItem(
					selected = currentTab == MainTab.TASK,
					onClick = { currentTab = MainTab.TASK },
					icon = {
						Icon(
							painter = painterResource(R.drawable.ic_task),
							contentDescription = stringResource(R.string.task_title)
						)
					},
					label = { Text(stringResource(R.string.task_title)) }
				)

				NavigationBarItem(
					selected = currentTab == MainTab.ROUTINE,
					onClick = { currentTab = MainTab.ROUTINE },
					icon = {
						Icon(
							painter = painterResource(R.drawable.ic_routine),
							contentDescription = stringResource(R.string.routine_title)
						)
					},
					label = { Text(stringResource(R.string.routine_title)) }
				)

				NavigationBarItem(
					selected = currentTab == MainTab.MORE || currentTab == MainTab.COMPLETED_TASKS,
					onClick = { currentTab = MainTab.MORE },
					icon = {
						Icon(
							painter = painterResource(R.drawable.ic_more),
							contentDescription = stringResource(R.string.more_title)
						)
					},
					label = { Text(stringResource(R.string.more_title)) }
				)
			}
		}
	) { innerPadding ->
		Box(
			modifier = Modifier
				.fillMaxSize()
				.padding(innerPadding)
		) {
			when (currentTab) {
				MainTab.TASK -> TaskScreen()
				MainTab.ROUTINE -> RoutineScreen()
				MainTab.MORE -> MoreScreen(
					goToCompletedTasksFragment = {
						currentTab = MainTab.COMPLETED_TASKS
					}
				)
				MainTab.COMPLETED_TASKS -> TaskCompletedScreen()
			}
		}
	}
}