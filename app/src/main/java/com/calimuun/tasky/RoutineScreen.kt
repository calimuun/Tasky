package com.calimuun.tasky

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.calimuun.tasky.database.RoutineEntity
import com.calimuun.tasky.ui.AddRoutineBottomSheet
import com.calimuun.tasky.ui.EditItemBottomSheet
import com.calimuun.tasky.ui.EmptyWarning
import com.calimuun.tasky.ui.TaskRoutineCard
import com.calimuun.tasky.utils.AlarmScheduler
import com.calimuun.tasky.utils.formatTaskDateTime
import com.calimuun.tasky.utils.isDelayed
import com.calimuun.tasky.utils.rememberCurrentDateTime
import com.calimuun.tasky.viewmodel.RoutineViewModel
import com.calimuun.tasky.viewmodel.RoutineViewModelFactory
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.rememberKonfettiState
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.emitter.Emitter
import nl.dionsegijn.konfetti.core.models.Shape
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

@Composable
fun RoutineScreen(
	viewModel: RoutineViewModel = run {
		val db = (LocalContext.current.applicationContext as App).database
		viewModel(
			factory = RoutineViewModelFactory(
				db.routineDao()
			)
		)
	}
) {
	val routines by viewModel.allRoutines.collectAsState()
	val context = LocalContext.current
	val party = remember {
		Party(
			speed = 0f,
			maxSpeed = 30f,
			damping = 0.9f,
			spread = 360,
			colors = listOf(0x5248cf, 0x1b155b, 0x03002d, 0x958dfd),
			emitter = Emitter(duration = 100, TimeUnit.MILLISECONDS).max(100),
			shapes = listOf(Shape.Polygon.STAR)
		)
	}
	val konfettiState = rememberKonfettiState()
	var showBottomSheet by remember { mutableStateOf(false) }
	var showEditBottomSheet by remember { mutableStateOf(false) }
	var routineToEdit: RoutineEntity? by remember { mutableStateOf(null) }
	val currentDateTime = rememberCurrentDateTime()

	val lazyListState = rememberLazyListState()
	var isFabVisible by remember { mutableStateOf(true) }

	LaunchedEffect(lazyListState) {
		var previousIndex = lazyListState.firstVisibleItemIndex
		var previousScrollOffset = lazyListState.firstVisibleItemScrollOffset

		snapshotFlow {
			lazyListState.firstVisibleItemIndex to lazyListState.firstVisibleItemScrollOffset
		}.collect { [currentIndex, currentOffset] ->
			if (currentIndex > previousIndex || (currentIndex == previousIndex && currentOffset > previousScrollOffset + 10)) {
				isFabVisible = false
			} else if (currentIndex < previousIndex || currentOffset < previousScrollOffset - 10) {
				isFabVisible = true
			}
			previousIndex = currentIndex
			previousScrollOffset = currentOffset
		}
	}

	Scaffold(
		contentWindowInsets = WindowInsets(0, 0, 0, 0),
		floatingActionButton = {
			AnimatedVisibility(
				visible = isFabVisible,
				enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
				exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
			) {
				FloatingActionButton(
					onClick = { showBottomSheet = true }
				) {
					Icon(
						painter = painterResource(R.drawable.ic_add),
						contentDescription = stringResource(R.string.content_desc_add_routine)
					)
				}
			}
		},
		modifier = Modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background)
	) { innerPadding ->
		if (routines.isEmpty()) {
			EmptyWarning(
				text = stringResource(R.string.no_routines_set),
				subtitle = stringResource(R.string.tap_plus_to_add)
			)
		} else {
			LazyColumn(
				state = lazyListState,
				modifier = Modifier
					.fillMaxSize()
					.padding(horizontal = 10.dp),
				contentPadding = PaddingValues(
					bottom = innerPadding.calculateBottomPadding() + 10.dp
				),
				verticalArrangement = Arrangement.spacedBy(10.dp)
			) {
				val sortedRoutines = routines.sortedBy { routine ->
					LocalDateTime.of(routine.date, routine.time)
				}

				items(
					items = sortedRoutines,
					key = { it.id }
				) { routine ->
					val dateText = remember(routine.date, routine.time) {
						formatTaskDateTime(routine.date, routine.time)
					}
					val isDelayed = remember(routine, currentDateTime) {
						routine.isDelayed(currentDateTime)
					}

					TaskRoutineCard(
						title = routine.title,
						description = routine.description,
						date = dateText,
						isEnabled = isDelayed,
						onClick = {
							showEditBottomSheet = true
							routineToEdit = routine
						},
						cardColor =
							if (!isDelayed)
								MaterialTheme.colorScheme.surfaceContainer
							else
								MaterialTheme.colorScheme.errorContainer,
						onCheckedChange = {
							val today = LocalDate.now()
							val routinesForToday = routines.filter { it.date <= today }

							if (routinesForToday.size == 1 && routinesForToday.contains(routine)) {
								konfettiState.start(party)
							}

							val updatedRoutine = routine.copy(date = LocalDate.now().plusDays(1))
							viewModel.updateRoutine(updatedRoutine)
							AlarmScheduler.cancelRoutine(context, updatedRoutine.id)
						}
					)
				}
			}
		}

		if (showBottomSheet) {
			AddRoutineBottomSheet(
				onDismiss = { showBottomSheet = false },
				viewModel = viewModel
			)
		}

		if (showEditBottomSheet) {
			EditItemBottomSheet(
				onDismiss = { showEditBottomSheet = false },
				isRoutine = true,
				itemId = routineToEdit!!.id,
				itemTitle = routineToEdit!!.title,
				itemDescription = routineToEdit!!.description,
				itemDate = routineToEdit!!.date,
				itemTime = routineToEdit!!.time,
				viewModel = viewModel
			)
		}
	}

	KonfettiView(
		state = konfettiState,
		modifier = Modifier.fillMaxSize()
	)
}