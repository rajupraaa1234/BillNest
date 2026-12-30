package com.mobile.ui.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mobile.sdk.compose.R
import com.mobile.sdk.compose.theme.Dimens
import java.util.Calendar

@Composable
private fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..11 -> stringResource(R.string.greeting_morning)
        in 12..16 -> stringResource(R.string.greeting_afternoon)
        in 17..21 -> stringResource(R.string.greeting_evening)
        else -> stringResource(R.string.greeting_night)
    }
}

@Suppress("FunctionName")
@Composable
internal fun StatusBanner(
    onEditShopClick: () -> Unit,
    shopName: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = getGreeting(),
                fontSize = Dimens.fontSizeTitle,
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(onClick = onEditShopClick),
            ) {
                Text(
                    text = shopName.ifEmpty { stringResource(R.string.default_shop_name) },
                    fontSize = Dimens.fontSizeHeadline,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1B1F),
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Edit Shop",
                    tint = Color.Gray,
                )
            }
        }

        Box(
            modifier =
                Modifier
                    .clip(RoundedCornerShape(Dimens.cornerExtraLarge))
                    .background(Color.White)
                    .clickable { /* Filter */ }
                    .padding(horizontal = Dimens.paddingMedium, vertical = Dimens.cornerSmall),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.filter_today),
                    fontSize = Dimens.fontSizeSubhead,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF673AB7),
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color(0xFF673AB7),
                )
            }
        }
    }
}
