package com.mobile.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mobile.core.data.model.Bill
import com.mobile.core.data.model.CartItem
import com.mobile.sdk.compose.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private fun formatReceiptQuantity(cartItem: CartItem): String {
    val qty = cartItem.quantity
    val unitStr = cartItem.product.unit
    val unitLower = unitStr.lowercase()
    val isVolume = unitLower.contains("ltr") || unitLower.contains("liter") || unitLower == "l"
    val isWeight = unitLower.contains("kg") || unitLower == "g" || unitLower.contains("gram") || isVolume

    return if (isWeight && qty < 1.0) {
        val smallUnit = if (isVolume) "ml" else "g"
        "${(qty * 1000).roundToInt()} $smallUnit"
    } else if (qty % 1.0 == 0.0) {
        "${qty.toInt()} $unitStr"
    } else {
        val formattedNumber =
            String
                .format(Locale.US, "%.3f", qty)
                .replace(Regex("0+$"), "")
                .replace(Regex("\\.$"), "")
        "$formattedNumber $unitStr"
    }
}

@Composable
fun BillReceiptDialog(
    bill: Bill,
    shopName: String,
    upiId: String = stringResource(R.string.upId),
    onPrintClick: () -> Unit,
    onSaveWithoutPrint: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val formattedDate = remember(bill.createdAt) { dateFormat.format(Date(bill.createdAt)) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header Banner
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
                                    .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(24.dp),
                            )
                        }

                        Column {
                            Text(
                                text = "Bill Generated",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F),
                            )
                            Text(
                                text = bill.billNumber,
                                fontSize = 12.sp,
                                color = Color.Gray,
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Thermal Paper Receipt Simulation Box
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFFDE7))
                            .border(1.dp, Color(0xFFFFE082), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                ) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        // Shop Name
                        Text(
                            text = shopName.ifBlank { "BILLNEST STORE" },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                        )

                        Text(
                            text = "RECEIPT / TAX INVOICE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray,
                            fontFamily = FontFamily.Monospace,
                        )

                        Text(
                            text = "--------------------------------",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace,
                        )

                        // Meta details
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Bill No : ${bill.billNumber}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Black,
                            )
                            Text(
                                text = "Date    : $formattedDate",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Black,
                            )
                            if (bill.customerName.isNotBlank() && bill.customerName != "Walk-in Customer") {
                                Text(
                                    text = "Cust    : ${bill.customerName}",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.Black,
                                )
                            }
                        }

                        Text(
                            text = "--------------------------------",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace,
                        )

                        // Items Table Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "ITEM",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(1.3f),
                            )
                            Text(
                                text = "QTY",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(0.9f),
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "RATE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(0.8f),
                                textAlign = TextAlign.End,
                            )
                            Text(
                                text = "AMT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(0.9f),
                                textAlign = TextAlign.End,
                            )
                        }

                        Text(
                            text = "--------------------------------",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace,
                        )

                        // Item Rows
                        bill.items.forEach { cartItem ->
                            val qtyDisplay = formatReceiptQuantity(cartItem)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = cartItem.product.name,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.weight(1.3f),
                                    color = Color.Black,
                                )
                                Text(
                                    text = qtyDisplay,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.weight(0.9f),
                                    textAlign = TextAlign.Center,
                                    color = Color.Black,
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f", cartItem.product.sellingPrice),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.weight(0.8f),
                                    textAlign = TextAlign.End,
                                    color = Color.Black,
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f", cartItem.itemTotal),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.weight(0.9f),
                                    textAlign = TextAlign.End,
                                    color = Color.Black,
                                )
                            }
                        }

                        Text(
                            text = "--------------------------------",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace,
                        )

                        // Totals
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Subtotal: Rs.${String.format(Locale.getDefault(), "%.2f", bill.subtotal)}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.DarkGray,
                            )
                            if (bill.discount > 0) {
                                Text(
                                    text = "Discount: -Rs.${String.format(Locale.getDefault(), "%.2f", bill.discount)}",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFC62828),
                                )
                            }
                            if (bill.tax > 0) {
                                Text(
                                    text = "Tax: +Rs.${String.format(Locale.getDefault(), "%.2f", bill.tax)}",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.DarkGray,
                                )
                            }
                            Text(
                                text = "TOTAL: Rs.${String.format(Locale.getDefault(), "%.2f", bill.totalAmount)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Black,
                            )
                            Text(
                                text = "Paid via: ${bill.paymentMode}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray,
                            )
                        }

                        Text(
                            text = "--------------------------------",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontFamily = FontFamily.Monospace,
                        )

                        // UPI Payment QR Code for Customer Scanning
                        UpiQrCodeView(
                            upiId = upiId,
                            shopName = shopName,
                            amount = bill.totalAmount,
                            billNumber = bill.billNumber,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )

                        Text(
                            text = "Thank You! Visit Again",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Black,
                        )
                    }
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding =
                            androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 4.dp,
                                vertical = 8.dp,
                            ),
                    ) {
                        Text("Close", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = onSaveWithoutPrint,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding =
                            androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 4.dp,
                                vertical = 8.dp,
                            ),
                    ) {
                        Text("Save Only", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onPrintClick,
                        modifier = Modifier.weight(1.4f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                        contentPadding =
                            androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 4.dp,
                                vertical = 8.dp,
                            ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Print,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Print & Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
