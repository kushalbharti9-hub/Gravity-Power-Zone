package com.gravitypowerzone.gym

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun todayEpoch(): Long = LocalDate.now().toEpochDay()

fun fmtDate(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))

fun tsToDate(ts: Long): LocalDate = Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()).toLocalDate()

fun money(v: Double): String =
    "₹" + if (v % 1.0 == 0.0) v.toLong().toString() else String.format(Locale.US, "%.2f", v)

fun copyPhoto(ctx: Context, uri: Uri): String? = try {
    val dir = File(ctx.filesDir, "photos").apply { mkdirs() }
    val f = File(dir, "p${System.currentTimeMillis()}.jpg")
    ctx.contentResolver.openInputStream(uri)?.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
    f.absolutePath
} catch (e: Exception) { null }

@Composable
fun rememberPhoto(path: String?): ImageBitmap? = remember(path) {
    path?.let {
        runCatching {
            val o = BitmapFactory.Options().apply { inSampleSize = 8 }
            BitmapFactory.decodeFile(it, o)?.asImageBitmap()
        }.getOrNull()
    }
}
