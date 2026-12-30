package com.mobile.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mobile.core.data.model.InventoryItem
import com.mobile.sdk.compose.R
import com.mobile.sdk.compose.theme.Dimens
import com.mobile.ui.viewmodel.LowStockAlertViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("FunctionName")
@Composable
fun LowStockAlertScreen(
    viewModel: LowStockAlertViewModel,
    onBackClick: () -> Unit,
    onEditItemClick: (Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.title_low_stock),
                            fontSize = Dimens.fontSizeHeadline,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1C1B1F),
                        )
                        Text(
                            text = stringResource(R.string.subtitle_low_stock_threshold, uiState.lowStockItems.size),
                            fontSize = Dimens.fontSizeSmall,
                            color = Color(0xFFC62828),
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF1C1B1F),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF8F9FE))
                    .padding(innerPadding),
        ) {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFC62828))
                }
            } else if (uiState.lowStockItems.isEmpty()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(Dimens.paddingHuge),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .size(Dimens.iconSizeHuge)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(Dimens.iconSizeExtraLarge),
                            )
                        }
                        Spacer(modifier = Modifier.height(Dimens.paddingMedium))
                        Text(
                            text = stringResource(R.string.empty_low_stock_title),
                            fontSize = Dimens.fontSizeHeader,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32),
                        )
                        Spacer(modifier = Modifier.height(Dimens.paddingExtraSmall))
                        Text(
                            text = stringResource(R.string.empty_low_stock_subtitle),
                            fontSize = Dimens.fontSizeBody,
                            color = Color.Gray,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding =
                        androidx.compose.foundation.layout
                            .PaddingValues(Dimens.paddingLarge),
                    verticalArrangement = Arrangement.spacedBy(Dimens.cornerMedium),
                ) {
                    items(
                        items = uiState.lowStockItems,
                        key = { it.id },
                    ) { item ->
                        LowStockItemCard(
                            item = item,
                            onRefillClick = { addQty -> viewModel.refillStock(item, addQty) },
                            onEditClick = { onEditItemClick(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun LowStockItemCard(
    item: InventoryItem,
    onRefillClick: (Double) -> Unit,
    onEditClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimens.cornerLarge),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(Dimens.cornerLarge),
            verticalArrangement = Arrangement.spacedBy(Dimens.cornerMedium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        fontSize = Dimens.fontSizeTitle,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F),
                    )
                    Text(
                        text = "${stringResource(R.string.label_category, item.category)} • ${stringResource(R.string.label_price_unit, String.format(Locale.getDefault(), "%.2f", item.sellingPrice))}",
                        fontSize = Dimens.fontSizeSmall,
                        color = Color.Gray,
                    )
                }

                // Alert Badge
                Box(
                    modifier =
                        Modifier
                            .clip(RoundedCornerShape(Dimens.cornerSmall))
                            .background(Color(0xFFFFEBEE))
                            .padding(horizontal = Dimens.paddingSmall, vertical = Dimens.paddingExtraSmall),
                ) {
                    Text(
                        text = stringResource(R.string.badge_low_stock),
                        fontSize = Dimens.fontSizeCaption,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828),
                    )
                }
            }

            // Stock Breakdown Row
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.cornerSmall))
                        .background(Color(0xFFFFF3E0))
                        .padding(Dimens.cornerMedium),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(stringResource(R.string.label_current_stock), fontSize = Dimens.fontSizeCaption, color = Color.Gray)
                    Text(
                        text = "${item.quantity} ${item.unit}",
                        fontSize = Dimens.fontSizeTitle,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(stringResource(R.string.label_min_alert_threshold), fontSize = Dimens.fontSizeCaption, color = Color.Gray)
                    Text(
                        text = "${item.minStockThreshold} ${item.unit}",
                        fontSize = Dimens.fontSizeTitle,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray,
                    )
                }
            }

            // Quick Refill Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.cornerSmall)) {
                    Button(
                        onClick = { onRefillClick(5.0) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                        shape = RoundedCornerShape(Dimens.cornerSmall),
                        contentPadding =
                            androidx.compose.foundation.layout
                                .PaddingValues(horizontal = Dimens.cornerMedium, vertical = Dimens.paddingTiny),
                    ) {
                        Text(
                            "+5 ${item.unit}",
                            fontSize = Dimens.fontSizeSmall,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Button(
                        onClick = { onRefillClick(10.0) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                        shape = RoundedCornerShape(Dimens.cornerSmall),
                        contentPadding =
                            androidx.compose.foundation.layout
                                .PaddingValues(horizontal = Dimens.cornerMedium, vertical = Dimens.paddingTiny),
                    ) {
                        Text(
                            "+10 ${item.unit}",
                            fontSize = Dimens.fontSizeSmall,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                OutlinedButton(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(Dimens.cornerSmall),
                    contentPadding =
                        androidx.compose.foundation.layout
                            .PaddingValues(horizontal = Dimens.cornerMedium, vertical = Dimens.paddingTiny),
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(Dimens.iconSizeSmall))
                    Spacer(modifier = Modifier.width(Dimens.paddingExtraSmall))
                    Text(stringResource(R.string.btn_edit_item), fontSize = Dimens.fontSizeSmall)
                }
            }
        }
    }
}
