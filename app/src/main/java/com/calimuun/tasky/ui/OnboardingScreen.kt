package com.calimuun.tasky.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.calimuun.tasky.R
import com.calimuun.tasky.ui.utils.OptionRow
import com.calimuun.tasky.ui.utils.TaskyTheme
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
	onOnboardingFinish: (String) -> Unit,
	onRequestAlarmPermission: () -> Unit,
	onRequestNotificationPermission: () -> Unit
) {
	val pagerState = rememberPagerState(pageCount = { 5 })
	val username = rememberTextFieldState()
	val coroutineScope = rememberCoroutineScope()

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background)
			.padding(
				start = 10.dp,
				end = 10.dp
			)
	) {
		HorizontalPager(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth(),
			state = pagerState
		) { page ->
			when (page) {
				0 -> NormalOnboardingPage(
					title = stringResource(R.string.app_name),
					description = stringResource(R.string.onboard_1_description),
					iconResId = R.drawable.notification_icon
				)

				1 -> NormalOnboardingPage(
					title = stringResource(R.string.onboard_2_title),
					description = stringResource(R.string.onboard_2_description),
					iconResId = R.drawable.ic_task
				)

				2 -> NormalOnboardingPage(
					title = stringResource(R.string.onboard_3_title),
					description = stringResource(R.string.onboard_3_description),
					iconResId = R.drawable.ic_routine
				)

				3 -> PermissionOnboardingPage(
					onRequestNotificationPermission,
					onRequestAlarmPermission
				)

				4 -> FinalOnboardingPage(
					onOnboardingFinish = { onOnboardingFinish(username.text.toString()) },
					username = username
				)
			}
		}

		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(vertical = 16.dp),
			horizontalArrangement = Arrangement.Center,
			verticalAlignment = Alignment.CenterVertically
		) {
			Row(
				horizontalArrangement = Arrangement.spacedBy(8.dp),
				verticalAlignment = Alignment.CenterVertically
			) {
				repeat(5) { index ->
					val isSelected = pagerState.currentPage == index
					Box(
						modifier = Modifier
							.size(if (isSelected) 12.dp else 8.dp)
							.background(
								color = if (isSelected) MaterialTheme.colorScheme.primary
								else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
								shape = CircleShape
							)
							.clickable(onClick = {
								coroutineScope.launch {
									pagerState.animateScrollToPage(
										page = index
									)
								}
							})
					)
				}
			}
		}
	}
}

@Composable
fun NormalOnboardingPage(
	title: String,
	description: String,
	iconResId: Int
) {
	Column(
		modifier = Modifier.fillMaxSize(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center
	) {
		Image(
			painter = painterResource(id = iconResId),
			contentDescription = null,
			colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
			modifier = Modifier
				.width(200.dp)
				.height(200.dp)
		)

		Text(
			text = title,
			style = MaterialTheme.typography.displaySmall,
			color = MaterialTheme.colorScheme.onSurface,
			fontWeight = FontWeight.Bold
		)

		Text(
			text = description,
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurface
		)
	}
}

@Composable
fun PermissionOnboardingPage(
	onRequestNotificationPermission: () -> Unit,
	onRequestAlarmPermission: () -> Unit
) {
	Column(
		modifier = Modifier
			.fillMaxSize(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center
	) {
		Text(
			text = stringResource(R.string.onboard_permission_page_text),
			style = MaterialTheme.typography.bodyLarge,
			color = MaterialTheme.colorScheme.onSurface,
			modifier = Modifier.padding(bottom = 15.dp)
		)

		Card(
			modifier = Modifier.fillMaxWidth(),
			colors = CardDefaults.cardColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainer
			),
			border = null
		) {
			Column {
				OptionRow(
					mainIconResId = R.drawable.ic_notifications,
					name = stringResource(id = R.string.notifications_permission),
					hasAsideIcon = true,
					onClick = onRequestNotificationPermission
				)

				HorizontalDivider(
					color = MaterialTheme.colorScheme.surface
				)

				OptionRow(
					mainIconResId = R.drawable.ic_alarm_clock,
					name = stringResource(id = R.string.alarms_permission),
					hasAsideIcon = true,
					onClick = onRequestAlarmPermission
				)
			}
		}
	}
}

@Composable
fun FinalOnboardingPage(
	onOnboardingFinish: () -> Unit,
	username: TextFieldState
) {
	Column(
		modifier = Modifier.fillMaxSize(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center
	) {
		Text(
			text = stringResource(R.string.onboard_last_page_text),
			style = MaterialTheme.typography.displaySmall,
			modifier = Modifier.padding(bottom = 16.dp),
			color = MaterialTheme.colorScheme.onBackground
		)

		TextField(
			state = username,
			placeholder = { Text(text = stringResource(R.string.onboard_last_page_input_hint)) },
			modifier = Modifier.fillMaxWidth()
		)

		Spacer(Modifier.height(32.dp))

		Button(
			onClick = onOnboardingFinish
		) {
			Text(text = stringResource(R.string.onboard_last_page_button_text))
		}
	}
}

@Preview(
	showBackground = true
)
@Composable
fun PreviewOnboarding() {
	TaskyTheme {
		OnboardingScreen(
			onOnboardingFinish = {},
			onRequestNotificationPermission = {},
			onRequestAlarmPermission = {}
		)
	}
}