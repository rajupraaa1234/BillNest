package com.mobile.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mobile.core.data.printer.BluetoothPrinterDevice
import com.mobile.core.data.printer.PrinterConnectionState
import com.mobile.ui.R

@Composable
fun PrinterSelectionDialog(
    connectionState: PrinterConnectionState,
    connectedDevice: BluetoothPrinterDevice?,
    pairedDevices: List<BluetoothPrinterDevice>,
    onRefreshClick: () -> Unit,
    onConnectDevice: (BluetoothPrinterDevice) -> Unit,
    onDisconnectClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEDE7F6)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = null,
                                tint = Color(0xFF673AB7),
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(R.string.printer_dialog_title),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F),
                            )
                            Text(
                                text = stringResource(R.string.printer_dialog_subtitle),
                                fontSize = 12.sp,
                                color = Color.Gray,
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = stringResource(R.string.btn_close))
                    }
                }

                // Status Banner
                val bannerBg =
                    when (connectionState) {
                        PrinterConnectionState.CONNECTED -> Color(0xFFE8F5E9)
                        PrinterConnectionState.CONNECTING -> Color(0xFFFFF3E0)
                        PrinterConnectionState.ERROR -> Color(0xFFFFEBEE)
                        PrinterConnectionState.DISCONNECTED -> Color(0xFFF5F5F5)
                    }

                val bannerText =
                    when (connectionState) {
                        PrinterConnectionState.CONNECTED -> stringResource(R.string.printer_connected, connectedDevice?.name ?: "Niyama BT-58")
                        PrinterConnectionState.CONNECTING -> stringResource(R.string.printer_connecting)
                        PrinterConnectionState.ERROR -> stringResource(R.string.printer_failed)
                        PrinterConnectionState.DISCONNECTED -> stringResource(R.string.printer_disconnected)
                    }

                val bannerIcon =
                    when (connectionState) {
                        PrinterConnectionState.CONNECTED -> Icons.Default.BluetoothConnected
                        PrinterConnectionState.CONNECTING -> Icons.Default.Bluetooth
                        PrinterConnectionState.ERROR -> Icons.Default.BluetoothDisabled
                        PrinterConnectionState.DISCONNECTED -> Icons.Default.Bluetooth
                    }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = bannerBg),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            if (connectionState == PrinterConnectionState.CONNECTING) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFFE65100),
                                )
                            } else {
                                Icon(
                                    imageVector = bannerIcon,
                                    contentDescription = null,
                                    tint =
                                        if (connectionState ==
                                            PrinterConnectionState.CONNECTED
                                        ) {
                                            Color(0xFF2E7D32)
                                        } else {
                                            Color.DarkGray
                                        },
                                    modifier = Modifier.size(20.dp),
                                )
                            }

                            Text(
                                text = bannerText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1C1B1F),
                            )
                        }

                        if (connectionState == PrinterConnectionState.CONNECTED) {
                            OutlinedButton(
                                onClick = onDisconnectClick,
                                modifier = Modifier.height(32.dp),
                                contentPadding =
                                    androidx.compose.foundation.layout
                                        .PaddingValues(horizontal = 8.dp),
                            ) {
                                Text(stringResource(R.string.btn_disconnect), fontSize = 11.sp, color = Color.Red)
                            }
                        }
                    }
                }

                // Title & Refresh
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.printer_paired_devices),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray,
                    )

                    IconButton(onClick = onRefreshClick, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Devices",
                            tint = Color(0xFF673AB7),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // Device List
                if (pairedDevices.isEmpty()) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.printer_no_devices),
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(pairedDevices) { device ->
                            val isCurrent =
                                connectedDevice?.address == device.address &&
                                    connectionState == PrinterConnectionState.CONNECTED

                            Card(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { onConnectDevice(device) },
                                shape = RoundedCornerShape(10.dp),
                                colors =
                                    CardDefaults.cardColors(
                                        containerColor = if (isCurrent) Color(0xFFEDE7F6) else Color(0xFFF8F9FE),
                                    ),
                            ) {
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            text = device.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1C1B1F),
                                        )
                                        Text(
                                            text = device.address,
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                        )
                                    }

                                    if (isCurrent) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Connected",
                                            tint = Color(0xFF2E7D32),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    } else {
                                        Button(
                                            onClick = { onConnectDevice(device) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(32.dp),
                                            contentPadding =
                                                androidx.compose.foundation.layout.PaddingValues(
                                                    horizontal = 12.dp,
                                                ),
                                        ) {
                                            Text(stringResource(R.string.btn_connect), fontSize = 11.sp, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
