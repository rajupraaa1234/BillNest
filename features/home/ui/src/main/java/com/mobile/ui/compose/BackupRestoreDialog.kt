package com.mobile.ui.compose

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import com.mobile.core.data.repository.DataBackupEntryPoint
import com.mobile.sdk.compose.R
import com.mobile.sdk.compose.theme.Dimens
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupRestoreDialog(
    onDismiss: () -> Unit,
    onImportSuccess: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val backupRepository =
        remember(context) {
            try {
                dagger.hilt.android.EntryPointAccessors
                    .fromApplication(
                        context.applicationContext,
                        DataBackupEntryPoint::class.java,
                    ).dataBackupRepository()
            } catch (_: Exception) {
                null
            }
        }

    val exportLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json"),
        ) { uri: Uri? ->
            uri?.let { destUri ->
                if (backupRepository != null) {
                    scope.launch {
                        val res = backupRepository.exportDataToJson(context, destUri)
                        res
                            .onSuccess { summary ->
                                Toast
                                    .makeText(
                                        context,
                                        "Backup exported! ${summary.productsCount} products & ${summary.billsCount} bills saved.",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                onDismiss()
                            }.onFailure { err ->
                                Toast.makeText(context, "Export failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                    }
                }
            }
        }

    val importLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri: Uri? ->
            uri?.let { srcUri ->
                if (backupRepository != null) {
                    scope.launch {
                        val res = backupRepository.importDataFromJson(context, srcUri)
                        res
                            .onSuccess { summary ->
                                Toast
                                    .makeText(
                                        context,
                                        "Data imported! Restored ${summary.productsCount} products & ${summary.billsCount} bills for ${summary.shopName}.",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                onImportSuccess()
                                onDismiss()
                            }.onFailure { err ->
                                Toast.makeText(context, "Import failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                    }
                }
            }
        }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(Dimens.cornerExtraLarge),
            color = Color.White,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(Dimens.paddingSmall),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(Dimens.paddingLarge),
                verticalArrangement = Arrangement.spacedBy(Dimens.paddingLarge),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.paddingMedium),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(Dimens.iconSizeExtraLarge)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEDE7F6)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                tint = Color(0xFF673AB7),
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(R.string.title_backup_restore),
                                fontSize = Dimens.fontSizeHeader,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F),
                            )
                            Text(
                                text = stringResource(R.string.subtitle_backup_restore),
                                fontSize = Dimens.fontSizeBody,
                                color = Color.Gray,
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = stringResource(R.string.btn_close))
                    }
                }

                HorizontalDivider()

                Text(
                    text = stringResource(R.string.subtitle_backup_restore),
                    fontSize = Dimens.fontSizeBody,
                    color = Color.DarkGray,
                )

                // Export Card Action
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Dimens.cornerMedium),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FE)),
                    border = androidx.compose.foundation.BorderStroke(Dimens.paddingTiny, Color.LightGray.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(Dimens.paddingMedium),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.btn_export_backup),
                                fontSize = Dimens.fontSizeSubhead,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F),
                            )
                        }

                        Button(
                            onClick = {
                                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                                exportLauncher.launch("BillNest_Backup_$timestamp.json")
                            },
                            shape = RoundedCornerShape(Dimens.cornerMedium),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = null,
                                modifier = Modifier.size(Dimens.iconSizeSmall),
                            )
                            Spacer(modifier = Modifier.width(Dimens.paddingExtraSmall))
                            Text(stringResource(R.string.btn_export_backup), fontSize = Dimens.fontSizeBody, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Import Card Action
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Dimens.cornerMedium),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    border = androidx.compose.foundation.BorderStroke(Dimens.paddingTiny, Color(0xFFA5D6A7)),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(Dimens.paddingMedium),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.btn_import_backup),
                                fontSize = Dimens.fontSizeSubhead,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B5E20),
                            )
                        }

                        Button(
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            shape = RoundedCornerShape(Dimens.cornerMedium),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                modifier = Modifier.size(Dimens.iconSizeSmall),
                            )
                            Spacer(modifier = Modifier.width(Dimens.paddingExtraSmall))
                            Text(stringResource(R.string.btn_import_backup), fontSize = Dimens.fontSizeBody, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(Dimens.cornerMedium),
                ) {
                    Text(stringResource(R.string.btn_close))
                }
            }
        }
    }
}
