package com.calimuun.tasky

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.calimuun.tasky.ui.MoreScreen
import com.calimuun.tasky.ui.utils.TaskyTheme
import com.google.android.material.transition.MaterialSharedAxis

/*
* This defines the fragment "More" logic
* Layout: ui/MoreScreen.kt
* */
class MoreFragment : Fragment() {
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		exitTransition = MaterialSharedAxis(MaterialSharedAxis.X, true)
		reenterTransition = MaterialSharedAxis(MaterialSharedAxis.X, false)
	}

	override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
		return ComposeView(requireContext()).apply {
			setContent {
				TaskyTheme {
					MoreScreen {
						parentFragmentManager.beginTransaction()
							.setReorderingAllowed(true)
							.replace(R.id.fragment_container, TaskCompletedFragment())
							.addToBackStack(null)
							.commit()
					}
				}
			}
		}
	}
}