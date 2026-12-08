package com.calimuun.tasky.ui.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun TaskyDialogPopup(
	title: String,
	icon: Painter? = null,
	positiveButtonText: String,
	positiveButtonAction: () -> Unit,
	negativeButtonText: String? = null,
	negativeButtonAction: () -> Unit,
	onDismissRequest: () -> Unit,
	content: @Composable () -> Unit
) {
	Dialog(
        onDismissRequest = onDismissRequest
    ) {
		Card(
			modifier = Modifier
				.fillMaxWidth()
				.wrapContentHeight(),
			shape = RoundedCornerShape(16.dp),
			colors = CardDefaults.cardColors(
				containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
			)
		) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.wrapContentHeight()
					.padding(16.dp),
				verticalArrangement = Arrangement.Center,
				horizontalAlignment = Alignment.CenterHorizontally
			) {
				if (icon != null) {
					Icon(
						painter = icon,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.primary,
						modifier = Modifier.size(30.dp)
					)
				}

				Text(
					text = title,
					fontSize = 20.sp,
					color = MaterialTheme.colorScheme.onSurface,
					modifier = Modifier
						.padding(
							top = 20.dp,
							bottom = 16.dp
						)
				)

				content()

				FilledTonalButton(
					onClick = positiveButtonAction,
					modifier = Modifier
						.fillMaxWidth()
						.padding(
							top = 24.dp
						)
				) {
					Text(
						text = positiveButtonText,
					)
				}

				if (negativeButtonText != null) {
					TextButton(
						onClick = negativeButtonAction,
						modifier = Modifier.fillMaxWidth()
					) {
						Text(negativeButtonText)
					}
				}
			}
		}
	}
}