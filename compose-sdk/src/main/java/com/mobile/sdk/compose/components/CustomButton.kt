package com.mobile.sdk.compose.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.mobile.sdk.compose.theme.Dimens

@Suppress("FunctionName")
@Composable
fun CustomButton(
    onClick: () -> Unit,
    buttonText: String,
) {
    Button(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(Dimens.buttonHeightLarge),
        shape = RoundedCornerShape(Dimens.cornerPill),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            tint = Color.White,
        )
        Spacer(modifier = Modifier.width(Dimens.paddingSmall))
        Text(
            text = buttonText,
            fontSize = Dimens.fontSizeHeader,
            fontWeight = FontWeight.Bold,
        )
    }
}
