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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mobile.core.data.model.InventoryItem
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WeightSelectionDialog(
    product: InventoryItem,
    maxAvailableStock: Double,
    initialQuantity: Double = 0.5,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit,
) {
    val isVolume = product.unit.lowercase().let { it.contains("ltr") || it.contains("liter") || it == "l" }
    val baseUnitName = if (isVolume) "Liter" else product.unit
    val smallUnitName = if (isVolume) "ml" else "g"

    // Mode: 0 for Grams/ml, 1 for Kg/Liter
    var selectedUnitMode by remember { mutableStateOf(if (initialQuantity > 0 && initialQuantity < 1.0) 0 else 1) }

    // Text inputs
    var weightGramsInput by remember {
        mutableStateOf(
            if (initialQuantity > 0 && initialQuantity < 1.0) {
                (initialQuantity * 1000).roundToInt().toString()
            } else if (initialQuantity >= 1.0) {
                (initialQuantity * 1000).roundToInt().toString()
            } else {
                "200"
            },
        )
    }

    var weightKgInput by remember {
        mutableStateOf(
            if (initialQuantity >= 1.0) {
                String.format(Locale.US, "%.3f", initialQuantity).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")
            } else if (initialQuantity > 0) {
                String.format(Locale.US, "%.3f", initialQuantity).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")
            } else {
                "0.2"
            },
        )
    }

    // Calculated quantity in primary unit (kg/litre)
    val currentQtyKg: Double =
        remember(selectedUnitMode, weightGramsInput, weightKgInput) {
            if (selectedUnitMode == 0) {
                val grams = weightGramsInput.toDoubleOrNull() ?: 0.0
                grams / 1000.0
            } else {
                weightKgInput.toDoubleOrNull() ?: 0.0
            }
        }

    val calculatedTotal = currentQtyKg * product.sellingPrice
    val isStockSufficient = currentQtyKg <= maxAvailableStock && currentQtyKg > 0.0

    // Quick weight presets
    val quickPresets =
        listOf(
            50 to "50 $smallUnitName",
            100 to "100 $smallUnitName",
            200 to "200 $smallUnitName",
            250 to "250 $smallUnitName",
            500 to "500 $smallUnitName",
            1000 to "1 $baseUnitName",
            2000 to "2 $baseUnitName",
        )

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun hideKeyboard() {
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    fun selectPreset(grams: Int) {
        hideKeyboard()
        if (grams >= 1000) {
            selectedUnitMode = 1
            weightKgInput =
                String.format(Locale.US, "%.3f", grams / 1000.0).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")
            weightGramsInput = grams.toString()
        } else {
            selectedUnitMode = 0
            weightGramsInput = grams.toString()
            weightKgInput =
                String.format(Locale.US, "%.3f", grams / 1000.0).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(8.dp),
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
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
                                    .background(Color(0xFFE0F2F1)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Scale,
                                contentDescription = null,
                                tint = Color(0xFF00796B),
                            )
                        }

                        Column {
                            Text(
                                text = product.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F),
                            )
                            Text(
                                text = "Rate: ₹${String.format(
                                    Locale.getDefault(),
                                    "%.2f",
                                    product.sellingPrice,
                                )} / ${product.unit}",
                                fontSize = 12.sp,
                                color = Color(0xFF00796B),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                // Available Stock Info
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF8F9FE))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Available Stock:", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        text = "${String.format(
                            Locale.getDefault(),
                            "%.3f",
                            maxAvailableStock,
                        ).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")} ${product.unit}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (maxAvailableStock <= 0) Color.Red else Color.DarkGray,
                    )
                }

                // Quick Preset Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Quick Weight Selection:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        quickPresets.take(4).forEach { (grams, label) ->
                            val isSelected =
                                (selectedUnitMode == 0 && weightGramsInput == grams.toString()) ||
                                    (selectedUnitMode == 1 && (grams / 1000.0).toString() == weightKgInput)
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFF00796B) else Color(0xFFEDE7F6))
                                        .clickable { selectPreset(grams) }
                                        .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color(0xFF673AB7),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        quickPresets.drop(4).forEach { (grams, label) ->
                            val isSelected =
                                if (grams >= 1000) {
                                    selectedUnitMode == 1 && (grams / 1000.0).toString() == weightKgInput
                                } else {
                                    selectedUnitMode == 0 && weightGramsInput == grams.toString()
                                }
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFF00796B) else Color(0xFFEDE7F6))
                                        .clickable { selectPreset(grams) }
                                        .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color(0xFF673AB7),
                                )
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Custom Input Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Custom Quantity Input:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray,
                        )

                        // Mode Selector (Grams vs Kilograms)
                        Row(
                            modifier =
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF8F9FE))
                                    .padding(2.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedUnitMode == 0) Color(0xFF00796B) else Color.Transparent)
                                        .clickable {
                                            selectedUnitMode = 0
                                            if (weightKgInput.isNotBlank()) {
                                                val kg = weightKgInput.toDoubleOrNull() ?: 0.0
                                                if (kg > 0) {
                                                    weightGramsInput = (kg * 1000).roundToInt().toString()
                                                }
                                            }
                                        }.padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = smallUnitName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedUnitMode == 0) Color.White else Color.Gray,
                                )
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedUnitMode == 1) Color(0xFF00796B) else Color.Transparent)
                                        .clickable {
                                            selectedUnitMode = 1
                                            if (weightGramsInput.isNotBlank()) {
                                                val g = weightGramsInput.toDoubleOrNull() ?: 0.0
                                                if (g > 0) {
                                                    weightKgInput =
                                                        String
                                                            .format(
                                                                Locale.US,
                                                                "%.3f",
                                                                g / 1000.0,
                                                            ).replace(Regex("0+$"), "")
                                                            .replace(Regex("\\.$"), "")
                                                }
                                            }
                                        }.padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = baseUnitName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedUnitMode == 1) Color.White else Color.Gray,
                                )
                            }
                        }
                    }

                    if (selectedUnitMode == 0) {
                        OutlinedTextField(
                            value = weightGramsInput,
                            onValueChange = { input ->
                                weightGramsInput = input.filter { c -> c.isDigit() }
                                val g = weightGramsInput.toDoubleOrNull() ?: 0.0
                                weightKgInput =
                                    String
                                        .format(
                                            Locale.US,
                                            "%.3f",
                                            g / 1000.0,
                                        ).replace(Regex("0+$"), "")
                                        .replace(Regex("\\.$"), "")
                            },
                            label = { Text("Quantity in $smallUnitName (e.g. 50, 200, 350)") },
                            suffix = { Text(smallUnitName) },
                            singleLine = true,
                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done,
                                ),
                            keyboardActions =
                                KeyboardActions(
                                    onDone = { hideKeyboard() },
                                ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        OutlinedTextField(
                            value = weightKgInput,
                            onValueChange = { input ->
                                weightKgInput = input
                                val kg = weightKgInput.toDoubleOrNull() ?: 0.0
                                weightGramsInput = (kg * 1000).roundToInt().toString()
                            },
                            label = { Text("Quantity in $baseUnitName (e.g. 0.05, 0.2, 0.5, 1.25)") },
                            suffix = { Text(product.unit) },
                            singleLine = true,
                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done,
                                ),
                            keyboardActions =
                                KeyboardActions(
                                    onDone = { hideKeyboard() },
                                ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                // Calculated Price Display Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            val displayWeightStr =
                                if (currentQtyKg < 1.0) {
                                    "${(currentQtyKg * 1000).roundToInt()} $smallUnitName"
                                } else {
                                    "${String.format(
                                        Locale.getDefault(),
                                        "%.3f",
                                        currentQtyKg,
                                    ).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")} ${product.unit}"
                                }

                            Text("Calculated Weight/Qty:", fontSize = 11.sp, color = Color(0xFF004D40))
                            Text(
                                text = displayWeightStr,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF004D40),
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Price:", fontSize = 11.sp, color = Color(0xFF004D40))
                            Text(
                                text = "₹${String.format(Locale.getDefault(), "%.2f", calculatedTotal)}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00796B),
                            )
                        }
                    }
                }

                if (!isStockSufficient && currentQtyKg > 0.0) {
                    Text(
                        text = "Exceeds available stock (${String.format(
                            Locale.getDefault(),
                            "%.3f",
                            maxAvailableStock,
                        ).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")} ${product.unit})!",
                        fontSize = 12.sp,
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                    )
                }

                // Confirm Action Button
                val formattedQtyLabel =
                    if (currentQtyKg <
                        1.0
                    ) {
                        "${(currentQtyKg * 1000).roundToInt()}$smallUnitName"
                    } else {
                        "${String.format(
                            Locale.getDefault(),
                            "%.3f",
                            currentQtyKg,
                        ).replace(Regex("0+$"), "").replace(Regex("\\.$"), "")}${product.unit}"
                    }
                Button(
                    onClick = {
                        if (isStockSufficient) {
                            onConfirm(currentQtyKg)
                        }
                    },
                    enabled = isStockSufficient,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add $formattedQtyLabel to Bill (₹${String.format(
                            Locale.getDefault(),
                            "%.2f",
                            calculatedTotal,
                        )})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}
