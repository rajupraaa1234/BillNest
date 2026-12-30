package com.mobile.ui.compose

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mobile.sdk.compose.R
import com.mobile.sdk.compose.theme.Dimens

@Suppress("FunctionName")
@Composable
fun DeleteConfirmationDialog(
    title: String = stringResource(R.string.dialog_delete_title),
    message: String,
    confirmButtonText: String = stringResource(R.string.btn_delete),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontSize = Dimens.fontSizeHeadline,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C1B1F),
            )
        },
        text = {
            Text(
                text = message,
                fontSize = Dimens.fontSizeTitle,
                color = Color.DarkGray,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
            ) {
                Text(
                    text = confirmButtonText,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.btn_cancel))
            }
        },
    )
}
