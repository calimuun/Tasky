package com.calimuun.tasky

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calimuun.tasky.database.TaskRepository
import com.calimuun.tasky.utils.OptionRow
import com.calimuun.tasky.utils.TaskyDialogPopup
import com.calimuun.tasky.utils.TaskyTheme
import com.calimuun.tasky.utils.TimeDatePicker
import com.calimuun.tasky.utils.AppDataStore
import com.calimuun.tasky.viewmodel.RoutineViewModel
import com.calimuun.tasky.viewmodel.RoutineViewModelFactory
import com.calimuun.tasky.viewmodel.TaskViewModel
import com.calimuun.tasky.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.launch
import java.time.LocalTime
import android.app.AlarmManager
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.calimuun.tasky.utils.AlarmScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class DialogType { TASK, ROUTINE }

@Composable
fun MoreScreen(
	goToCompletedTasksFragment: () -> Unit
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background)
			.padding(
				end = 10.dp,
				start = 10.dp
			)
	) {
		val context = LocalContext.current
		val db = (context.applicationContext as App).database
		val dataStore = remember { AppDataStore(context) }

		val taskViewModel: TaskViewModel = viewModel(
			factory = TaskViewModelFactory(
				db.taskDao(),
				TaskRepository(
					db,
					db.taskDao(),
					db.taskCompletedDao()
				)
			)
		)

		val routineViewModel: RoutineViewModel = viewModel(
			factory = RoutineViewModelFactory(db.routineDao())
		)

		val lifecycleOwner = LocalLifecycleOwner.current
		var permissionCheckTrigger by remember { mutableIntStateOf(0) }

		DisposableEffect(lifecycleOwner) {
			val observer = LifecycleEventObserver { _, event ->
				if (event == Lifecycle.Event.ON_RESUME) {
					permissionCheckTrigger++
				}
			}
			lifecycleOwner.lifecycle.addObserver(observer)
			onDispose {
				lifecycleOwner.lifecycle.removeObserver(observer)
			}
		}

		val showReceiveNotificationsOption = remember(permissionCheckTrigger) {
			!hasNotificationPermission(context) || needsAlarmPermission(context)
		}

		var showPermissionRationaleDialog by remember { mutableStateOf(false) }

		// launches the permission request and receives the result of the request
		val notificationPermissionLauncher = rememberLauncherForActivityResult(
			contract = ActivityResultContracts.RequestPermission()
		) { isGranted ->
			if (isGranted) {
				if (needsAlarmPermission(context)) {
					openExactAlarmSettings(context)
				}
			}
		}

		val onReceiveNotificationsClick = {
			val hasNotificationPermission = hasNotificationPermission(context)
			val needsAlarm = needsAlarmPermission(context)

			if (!hasNotificationPermission) {
				val activity = context as? Activity
				if (activity != null && ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)) {
					showPermissionRationaleDialog = true
				} else {
					notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
				}
			} else if (needsAlarm) {
				openExactAlarmSettings(context)
			}
		}

		var showDeleteAllItemsDialog by remember { mutableStateOf(false) }
		var dialogFor by remember { mutableStateOf(DialogType.TASK) }

		var showChangeUsernameDialog by remember { mutableStateOf(false) }

		var showChangeDefaultNotificationTimeDialog by remember { mutableStateOf(false) }

		Header()

		Card(
			modifier = Modifier.fillMaxWidth(),
			colors = CardDefaults.cardColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainer
			),
			border = null
		) {
			Column {
				OptionRow(
					mainIconResId = R.drawable.ic_done,
					name = stringResource(id = R.string.completed_tasks_option),
					hasAsideIcon = true,
					onClick = goToCompletedTasksFragment
				)

				HorizontalDivider(
					color = MaterialTheme.colorScheme.surface
				)

				OptionRow(
					mainIconResId = R.drawable.ic_person,
					name = stringResource(id = R.string.change_username_option),
					hasAsideIcon = true,
					onClick = { showChangeUsernameDialog = true }
				)

				HorizontalDivider(
					color = MaterialTheme.colorScheme.surface
				)

				OptionRow(
					mainIconResId = R.drawable.ic_clock,
					name = stringResource(id = R.string.change_default_notification_time_option),
					hasAsideIcon = true,
					onClick = { showChangeDefaultNotificationTimeDialog = true }
				)

				HorizontalDivider(
					color = MaterialTheme.colorScheme.surface
				)

				if (showReceiveNotificationsOption) {
					OptionRow(
						mainIconResId = R.drawable.ic_notifications,
						name = stringResource(id = R.string.receive_notifications_option),
						hasAsideIcon = true,
						onClick = onReceiveNotificationsClick
					)

					HorizontalDivider(
						color = MaterialTheme.colorScheme.surface,
					)
				}

				OptionRow(
					mainIconResId = R.drawable.ic_delete_forever,
					name = stringResource(id = R.string.delete_all_tasks_option),
					onClick = {
						showDeleteAllItemsDialog = true
						dialogFor = DialogType.TASK
					}
				)

				HorizontalDivider(
					color = MaterialTheme.colorScheme.surface
				)

				OptionRow(
					mainIconResId = R.drawable.ic_delete_forever,
					name = stringResource(id = R.string.delete_all_routines_option),
					onClick = {
						showDeleteAllItemsDialog = true
						dialogFor = DialogType.ROUTINE
					}
				)
			}
		}

		if (showDeleteAllItemsDialog) {
			ShowDeleteAllItemsDialog(
				dialogFor = dialogFor,
				taskViewModel = taskViewModel,
				routineViewModel = routineViewModel,
				dismissAction = { showDeleteAllItemsDialog = false }
			)
		}

		if (showChangeUsernameDialog) {
			ShowChangeUsernameDialog(
				dataStore = dataStore,
				dismissAction = { showChangeUsernameDialog = false }
			)
		}
		
		if (showChangeDefaultNotificationTimeDialog) {
			val dismissAction = {
				showChangeDefaultNotificationTimeDialog = false
			}

			ShowChangeNotificationTimeDialog(
				dataStore = dataStore,
				dismissAction = dismissAction
			)
		}

		if (showPermissionRationaleDialog) {
			TaskyDialogPopup(
				title = stringResource(R.string.notifications_permission),
				icon = painterResource(id = R.drawable.ic_notifications),
				positiveButtonText = stringResource(R.string.notifications_permission_rationale_positive),
				positiveButtonAction = {
					showPermissionRationaleDialog = false
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
						notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
					}
				},
				negativeButtonText = stringResource(R.string.notifications_permission_rationale_negative),
				negativeButtonAction = { showPermissionRationaleDialog = false },
				onDismissRequest = { showPermissionRationaleDialog = false }
			) {
				Text(text = stringResource(R.string.notifications_permission_rationale))
			}
		}
	}
}

@Composable
private fun Header() {
	Card(
		modifier = Modifier
			.fillMaxWidth()
			.padding(bottom = 10.dp),
		colors = CardDefaults.cardColors(
			containerColor = MaterialTheme.colorScheme.surfaceContainer
		),
		border = null
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(10.dp)
		) {
			Image(
				painter = painterResource(id = R.drawable.notification_icon),
				contentDescription = null,
				colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.inverseOnSurface),
				modifier = Modifier
					.width(90.dp)
					.height(70.dp)
					.padding(end = 20.dp)
					.background(
						color = MaterialTheme.colorScheme.onSurface,
						shape = CircleShape
					)
					.padding(10.dp)
			)

			Column {
				Text(
					text = stringResource(R.string.app_name),
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold,
					color = MaterialTheme.colorScheme.onSurface,
					modifier = Modifier.padding(bottom = 2.dp)
				)

				Text(
					text = stringResource(R.string.app_description),
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurface,
					modifier = Modifier.padding(bottom = 1.dp)
				)

				Text(
					text = stringResource(R.string.version, BuildConfig.VERSION_NAME),
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurface
				)
			}
		}
	}
}

@Composable
private fun ShowDeleteAllItemsDialog(
	dialogFor: DialogType,
	taskViewModel: TaskViewModel,
	routineViewModel: RoutineViewModel,
	dismissAction: () -> Unit
) {
	var positiveAction: () -> Unit
	var dialogTitle: String
	var dialogMessage: String
	val deletionCompletedText = stringResource(R.string.deletion_completed)
	val coroutineScope = rememberCoroutineScope()
	val context = LocalContext.current
	val db = (context.applicationContext as App).database

	when (dialogFor) {
		DialogType.TASK -> {
			positiveAction = {
				coroutineScope.launch {
					taskViewModel.deleteAllTasks()

					withContext(Dispatchers.IO) {
						AlarmScheduler.rescheduleNext(context, db)
					}
					Toast.makeText(context, deletionCompletedText, Toast.LENGTH_LONG).show()
				}
				dismissAction()
			}
			dialogTitle = stringResource(R.string.delete_all_tasks_title)
			dialogMessage = stringResource(R.string.delete_all_tasks_message)
		}

		DialogType.ROUTINE -> {
			positiveAction = {
				coroutineScope.launch {
					routineViewModel.deleteAllRoutines()

					withContext(Dispatchers.IO) {
						AlarmScheduler.rescheduleNext(context, db)
					}
					Toast.makeText(context, deletionCompletedText, Toast.LENGTH_LONG).show()
				}
				dismissAction()
			}
			dialogTitle = stringResource(R.string.delete_all_routines_title)
			dialogMessage = stringResource(R.string.delete_all_routines_message)
		}
	}

	TaskyDialogPopup(
		title = dialogTitle,
		positiveButtonText = stringResource(R.string.delete),
		negativeButtonText = stringResource(R.string.cancel),
		icon = painterResource(id = R.drawable.ic_delete_forever),

		positiveButtonAction = positiveAction,
		negativeButtonAction = dismissAction,
		onDismissRequest = dismissAction
	) {
		Text(text = dialogMessage)
	}
}

@Composable
private fun ShowChangeUsernameDialog(
	dataStore: AppDataStore,
	dismissAction: () -> Unit
) {
	val coroutineScope = rememberCoroutineScope()
	val usernameOnDataStore by dataStore.getUsername().collectAsState(
		initial = ""
	)
	val usernameState = rememberTextFieldState()

	LaunchedEffect(usernameOnDataStore) {
		if (usernameOnDataStore.isNotEmpty() && usernameState.text.isEmpty()) {
			usernameState.setTextAndPlaceCursorAtEnd(usernameOnDataStore)
		}
	}

	val isError = usernameState.text.isBlank()

	val positiveAction = {
		if (!isError) {
			coroutineScope.launch {
				dataStore.setUsername(usernameState.text.toString().trim())
				dismissAction()
			}
		}
	}

	TaskyDialogPopup(
        title = stringResource(R.string.change_username_option),
        icon = painterResource(id = R.drawable.ic_person),
        positiveButtonText = stringResource(R.string.change),
		isPositiveButtonEnabled = !isError,
        positiveButtonAction = positiveAction,
        negativeButtonText = stringResource(R.string.cancel),
        negativeButtonAction = dismissAction,
        onDismissRequest = dismissAction
    ) {
		TextField(
			modifier = Modifier.fillMaxWidth(),
			state = usernameState,
			label = { Text(stringResource(R.string.onboard_last_page_input_hint)) },
			isError = isError,
			supportingText = {
				if (isError) {
					Text(
						text = stringResource(R.string.required_input_error),
						color = MaterialTheme.colorScheme.error
					)
				} else {
					Text(stringResource(R.string.required_input))
				}
			}
		)
	}
}

@Composable
private fun ShowChangeNotificationTimeDialog(
	dataStore: AppDataStore,
	dismissAction: () -> Unit
) {
	val coroutineScope = rememberCoroutineScope()
	val timeOnDataStore by dataStore.getDefaultAlarmTime().collectAsState(
		initial = null
	)

	if (timeOnDataStore != null) {
		val initialTime = remember(timeOnDataStore) {
			try {
				LocalTime.parse(timeOnDataStore)
			} catch (_: Exception) {
				LocalTime.of(9, 0)
			}
		}

		TimeDatePicker.TimePicker(
			onConfirm = { state ->
				val selectedTime = LocalTime.of(state.hour, state.minute).toString()

				coroutineScope.launch {
					dataStore.setDefaultAlarmTime(selectedTime)
					dismissAction()
				}
			},
			onDismiss = dismissAction,
			initialTime = initialTime
		)
	}
}

private fun hasNotificationPermission(context: Context): Boolean {
	return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
			(ContextCompat.checkSelfPermission(
        context,Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED)
}

private fun needsAlarmPermission(context: Context): Boolean {
	return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
		val alarmManager = context.getSystemService(AlarmManager::class.java)
		alarmManager != null && !alarmManager.canScheduleExactAlarms()
	} else {
		false
	}
}

// "Schedule Exact Alarm" it's not request by an overlay like other permissions, so we need to redirect the user to settings to manually allow
private fun openExactAlarmSettings(context: Context) {
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
		val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
		context.startActivity(intent)
	}
}

@Preview(
	showBackground = true
)
@Composable
fun PreviewMoreScreen() {
	TaskyTheme {
		MoreScreen {}
	}
}