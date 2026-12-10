package com.calimuun.tasky

import android.Manifest
import android.app.AlarmManager
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.calimuun.tasky.ui.OnboardingScreen
import com.calimuun.tasky.ui.utils.TaskyTheme
import com.calimuun.tasky.utils.AppDataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
* This defines the fragment "Onboarding Screen" logic
* Layout: ui/OnboardingScreen.kt
* */
class OnboardingScreenFragment : Fragment() {
	// launches the permission request and receives the result of the request (in this case, does nothing with the result)
	private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		val dataStore = AppDataStore(requireContext())

		val onOnboardingFinish: (String) -> Unit = { username ->
			viewLifecycleOwner.lifecycleScope.launch {
				val realUsername = username.ifBlank { getString(R.string.user_placeholder) }

				dataStore.setUsername(realUsername.trim())
				dataStore.setFirstTime(false)

				(activity as? MainActivity)?.setGreetingText(", $realUsername!")

				delay(300)

				parentFragmentManager.beginTransaction()
					.setCustomAnimations(
						android.R.anim.fade_in,
						android.R.anim.fade_out,
						android.R.anim.fade_in,
						android.R.anim.fade_out
					)
					.replace(R.id.fragment_container, TaskFragment())
					.commit()
			}
		}

		val onRequestNotificationPermission: () -> Unit = {
			when {
				// the permission is already granted
				ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED -> {
					Toast.makeText(requireContext(), getString(R.string.permission_already_granted), Toast.LENGTH_SHORT).show()
				}

				// the permission was previously denied, so show an explanation before asking again
				ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(), Manifest.permission.POST_NOTIFICATIONS) -> {
					showPermissionRequestExplanationDialog()
				}

				// the permission was never asked before, so ask for it
				else -> {
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
						requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
					}
				}
			}
		}

		// "Schedule Exact Alarm" it's not request by an overlay like other permissions, so we need to redirect the user to settings to manually allow
		val onRequestAlarmPermission: () -> Unit = {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
				val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
				if (!alarmManager.canScheduleExactAlarms()) {
					val intent = Intent().apply {
						action = Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
					}
					startActivity(intent)
				} else {
					Toast.makeText(requireContext(), getString(R.string.permission_already_granted), Toast.LENGTH_SHORT).show()
				}
			}
		}

		return ComposeView(requireContext()).apply {
			setContent {
				TaskyTheme {
					OnboardingScreen(
						onOnboardingFinish = onOnboardingFinish,
						onRequestNotificationPermission = onRequestNotificationPermission,
						onRequestAlarmPermission = onRequestAlarmPermission
					)
				}
			}
		}
	}

	private fun showPermissionRequestExplanationDialog() {
		AlertDialog.Builder(requireActivity())
			.setTitle(getString(R.string.notifications_permission))
			.setMessage(getString(R.string.notifications_permission_rationale))
			.setPositiveButton(getString(R.string.notifications_permission_rationale_positive)) { _, _ ->
				requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
			}
			.setNegativeButton(getString(R.string.notifications_permission_rationale_negative)) { _, _ -> }
			.show()
	}

	override fun onResume() {
		super.onResume()
		(activity as? MainActivity)?.setUIVisibility(false)
	}

	override fun onStop() {
		super.onStop()
		(activity as? MainActivity)?.setUIVisibility(true)
	}
}