package com.calimuun.tasky.ui

import android.util.Log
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calimuun.tasky.App
import com.calimuun.tasky.BuildConfig
import com.calimuun.tasky.R
import com.calimuun.tasky.database.TaskRepository
import com.calimuun.tasky.ui.utils.OptionRow
import com.calimuun.tasky.ui.utils.TaskyDialogPopup
import com.calimuun.tasky.ui.utils.TaskyTheme
import com.calimuun.tasky.ui.utils.TimeDatePicker
import com.calimuun.tasky.utils.AppDataStore
import com.calimuun.tasky.viewmodel.RoutineViewModel
import com.calimuun.tasky.viewmodel.RoutineViewModelFactory
import com.calimuun.tasky.viewmodel.TaskViewModel
import com.calimuun.tasky.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalTime

private enum class DialogType { TASK, ROUTINE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen() {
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
		val app = context.applicationContext as App
		val db = app.database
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

		var showDeleteAllItemsDialog by remember { mutableStateOf(false) }
		var dialogFor by remember { mutableStateOf(DialogType.TASK) }

		var showChangeUsernameDialog by remember { mutableStateOf(false) }

		var showChangeDefaultNotificationTimeDialog by remember { mutableStateOf(false) }

		// TODO: parte lógica dos botões, datastore, etc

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
					onClick = {}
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

				OptionRow(
					mainIconResId = R.drawable.ic_notifications,
					name = stringResource(id = R.string.receive_notifications_option),
					hasAsideIcon = true,
					onClick = {}
				)

				HorizontalDivider(
					color = MaterialTheme.colorScheme.surface,
				)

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

			Column() {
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

	when (dialogFor) {
		DialogType.TASK -> {
			positiveAction = {
				taskViewModel.deleteAllTasks()
				dismissAction()
			}
			dialogTitle = stringResource(R.string.delete_all_tasks_title)
			dialogMessage = stringResource(R.string.delete_all_tasks_message)
		}

		DialogType.ROUTINE -> {
			positiveAction = {
				routineViewModel.deleteAllRoutines()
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
				dataStore.setUsername(usernameState.text.toString())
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

@OptIn(ExperimentalMaterial3Api::class)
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

@Preview(
	showBackground = true
)
@Composable
fun PreviewMoreScreen() {
	TaskyTheme {
		MoreScreen()
	}
}