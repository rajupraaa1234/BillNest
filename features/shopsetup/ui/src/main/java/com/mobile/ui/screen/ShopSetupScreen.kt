package com.mobile.ui.screen

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mobile.core.data.repository.DataBackupEntryPoint
import com.mobile.core.data.repository.DataBackupRepository
import com.mobile.sdk.compose.R
import com.mobile.sdk.compose.components.ShopLogoImage
import com.mobile.sdk.compose.theme.Dimens
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BusinessTypeItem(
    val name: String,
    val icon: ImageVector,
)

@Suppress("FunctionName")
@Composable
fun ShopSetupScreen(
    initialShopName: String = "",
    initialLogoUri: String? = null,
    initialBusinessType: String = "Grocery",
    dataBackupRepository: DataBackupRepository? = null,
    onSetupComplete: (shopName: String, logoUri: String?, businessType: String) -> Unit,
) {
    var shopName by remember { mutableStateOf(initialShopName) }
    var selectedLogoUri by remember { mutableStateOf(initialLogoUri) }
    var selectedBusinessType by remember { mutableStateOf(initialBusinessType) }
    var isError by remember { mutableStateOf(false) }

    val businessTypes =
        remember {
            listOf(
                BusinessTypeItem("Grocery", Icons.Default.ShoppingBag),
                BusinessTypeItem("General", Icons.Default.Store),
                BusinessTypeItem("Medical", Icons.Default.LocalHospital),
                BusinessTypeItem("Clothing", Icons.Default.Checkroom),
                BusinessTypeItem("Electronics", Icons.Default.Devices),
                BusinessTypeItem("Other", Icons.Default.MoreHoriz),
            )
        }

    val imagePickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
        ) { uri: Uri? ->
            uri?.let {
                selectedLogoUri = it.toString()
            }
        }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val backupRepository =
        remember(context, dataBackupRepository) {
            dataBackupRepository ?: try {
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
                                shopName = summary.shopName
                                onSetupComplete(summary.shopName, selectedLogoUri, selectedBusinessType)
                            }.onFailure { err ->
                                Toast.makeText(context, "Import failed: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                    }
                }
            }
        }

    Scaffold { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = Dimens.paddingExtraLarge)
                    .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(Dimens.paddingExtraLarge))

            Box(
                modifier =
                    Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(Dimens.cornerExtraLarge))
                        .background(Color(0xFF673AB7)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Storefront,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp),
                )
            }

            Spacer(modifier = Modifier.height(Dimens.paddingLarge))

            Text(
                text = "Set Up Your Shop",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(Dimens.cornerSmall))

            Text(
                text = "A few details to personalize your BillNest experience.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Logo Box
            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier =
                    Modifier.clickable {
                        imagePickerLauncher.launch("image/*")
                    },
            ) {
                ShopLogoImage(
                    logoUri = selectedLogoUri,
                    size = 90.dp,
                )

                Box(
                    modifier =
                        Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF673AB7)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Choose Logo",
                        tint = Color.White,
                        modifier = Modifier.size(Dimens.iconSizeSmall),
                    )
                }
            }

            TextButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier.padding(top = Dimens.paddingExtraSmall),
            ) {
                Text(
                    text = if (selectedLogoUri == null) "Upload Shop Logo" else "Change Logo",
                    fontSize = Dimens.fontSizeSubhead,
                    color = Color(0xFF673AB7),
                )
            }

            Spacer(modifier = Modifier.height(Dimens.paddingLarge))

            // Shop Name Field
            OutlinedTextField(
                value = shopName,
                onValueChange = {
                    shopName = it
                    if (it.isNotBlank()) isError = false
                },
                label = { Text("Shop / Mart Name *") },
                placeholder = { Text(stringResource(R.string.default_shop_name)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = null,
                    )
                },
                isError = isError,
                supportingText = {
                    if (isError) {
                        Text(
                            text = "Shop name is required",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(Dimens.paddingExtraLarge))

            // Business Type Section
            Text(
                text = "Business Type",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(Dimens.paddingMedium))

            // Grid of Business Types (2 columns x 3 rows)
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.cornerMedium)) {
                for (i in businessTypes.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.cornerMedium),
                    ) {
                        val item1 = businessTypes[i]
                        val isSelected1 = item1.name == selectedBusinessType

                        BusinessTypeCard(
                            item = item1,
                            isSelected = isSelected1,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedBusinessType = item1.name },
                        )

                        if (i + 1 < businessTypes.size) {
                            val item2 = businessTypes[i + 1]
                            val isSelected2 = item2.name == selectedBusinessType

                            BusinessTypeCard(
                                item = item2,
                                isSelected = isSelected2,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedBusinessType = item2.name },
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimens.paddingHuge))

            // Continue Button
            Button(
                onClick = {
                    if (shopName.isBlank()) {
                        isError = true
                    } else {
                        onSetupComplete(shopName.trim(), selectedLogoUri, selectedBusinessType)
                    }
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(Dimens.buttonHeightLarge),
                shape = RoundedCornerShape(Dimens.cornerPill),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
            ) {
                Text(
                    text = "Continue  →",
                    fontSize = Dimens.fontSizeHeadline,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(Dimens.paddingExtraLarge))

            // Offline Data Backup & Migration Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Dimens.cornerLarge),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FE)),
                border = androidx.compose.foundation.BorderStroke(Dimens.paddingTiny / 2, Color.LightGray.copy(alpha = 0.5f)),
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.paddingLarge),
                    verticalArrangement = Arrangement.spacedBy(Dimens.paddingMedium),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.paddingSmall),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            tint = Color(0xFF673AB7),
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.title_backup_restore),
                                fontSize = Dimens.fontSizeTitle,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F),
                            )
                            Text(
                                text = stringResource(R.string.subtitle_backup_restore),
                                fontSize = Dimens.fontSizeSmall,
                                color = Color.Gray,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.cornerMedium),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                                exportLauncher.launch("BillNest_Backup_$timestamp.json")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(Dimens.cornerMedium),
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = null,
                                modifier = Modifier.size(Dimens.iconSizeSmall),
                            )
                            Spacer(modifier = Modifier.width(Dimens.paddingExtraSmall))
                            Text(stringResource(R.string.btn_export_backup), fontSize = Dimens.fontSizeBody, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(Dimens.cornerMedium),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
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
            }

            Spacer(modifier = Modifier.height(Dimens.paddingExtraLarge))
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun BusinessTypeCard(
    item: BusinessTypeItem,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val borderColor = if (isSelected) Color(0xFF673AB7) else Color.LightGray.copy(alpha = 0.4f)
    val backgroundColor = if (isSelected) Color(0xFF673AB7) else Color(0xFFF8F9FE)
    val contentColor = if (isSelected) Color.White else Color.DarkGray

    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(Dimens.cornerMedium))
                .background(backgroundColor)
                .border(Dimens.paddingTiny / 2, borderColor, RoundedCornerShape(Dimens.cornerMedium))
                .clickable(onClick = onClick)
                .padding(vertical = Dimens.cornerLarge, horizontal = Dimens.paddingMedium),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.name,
                    tint = contentColor,
                    modifier = Modifier.size(Dimens.iconSizeLarge),
                )
                if (isSelected) {
                    Box(
                        modifier =
                            Modifier
                                .size(Dimens.iconSizeSmall)
                                .clip(CircleShape)
                                .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF673AB7),
                            modifier = Modifier.size(Dimens.iconSizeTiny),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimens.cornerSmall))

            Text(
                text = item.name,
                fontSize = Dimens.fontSizeSubhead,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
            )
        }
    }
}
