package com.mobile.ui.compose

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import java.util.Locale

fun generateQrCodeBitmap(
    content: String,
    size: Int = 400,
): Bitmap? =
    try {
        val writer = QRCodeWriter()
        val bitMatrix: BitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                val isBlack = bitMatrix.get(x, y)
                bitmap.setPixel(x, y, if (isBlack) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        bitmap
    } catch (_: Exception) {
        null
    }

@Composable
fun UpiQrCodeView(
    upiId: String,
    shopName: String,
    amount: Double,
    billNumber: String,
    modifier: Modifier = Modifier,
) {
    if (upiId.isBlank() || amount <= 0) return

    val upiUri =
        remember(upiId, shopName, amount, billNumber) {
            val encodedShop = Uri.encode(shopName)
            val amountStr = String.format(Locale.US, "%.2f", amount)
            val note = Uri.encode("Bill_$billNumber")
            "upi://pay?pa=$upiId&pn=$encodedShop&am=$amountStr&cu=INR&tn=$note"
        }

    val qrBitmap =
        remember(upiUri) {
            generateQrCodeBitmap(upiUri, 400)
        }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                .padding(8.dp),
    ) {
        Text(
            text = "SCAN & PAY VIA UPI",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF673AB7),
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (qrBitmap != null) {
            Image(
                bitmap = qrBitmap.asImageBitmap(),
                contentDescription = "UPI Payment QR Code",
                modifier = Modifier.size(110.dp),
            )
        } else {
            Box(
                modifier =
                    Modifier
                        .size(110.dp)
                        .background(Color.LightGray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("QR Code Error", fontSize = 10.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "UPI: $upiId",
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.DarkGray,
        )

        Text(
            text = "Amount: ₹${String.format(Locale.getDefault(), "%.2f", amount)}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32),
        )
    }
}
