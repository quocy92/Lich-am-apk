package com.lichkhoa.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri

enum class DisplayMode { FULL, MINIMAL }
enum class VerticalPosition { BOTTOM, CENTER }

data class WallpaperConfig(
    val mode: DisplayMode = DisplayMode.FULL,
    val position: VerticalPosition = VerticalPosition.BOTTOM,
    val bgColor: Int = Color.parseColor("#8B1E1E"),
    val customImageUri: String? = null,
    val autoUpdateDaily: Boolean = true
)

object LockWallpaperRenderer {
    val PRESET_COLORS = listOf(
        "Đỏ son" to Color.parseColor("#8B1E1E"),
        "Đỏ Tết" to Color.parseColor("#C62828"),
        "Đêm" to Color.parseColor("#1D1A18"),
        "Giấy đỏ" to Color.parseColor("#6E261E"),
        "Ngọc bích" to Color.parseColor("#164A41"),
        "Biển" to Color.parseColor("#153E66"),
        "Kem" to Color.parseColor("#F5EFE6")
    )

    fun render(
        context: Context,
        config: WallpaperConfig,
        width: Int = 1080,
        height: Int = 2400
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        var drewImage = false
        config.customImageUri?.let { uriStr ->
            try {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                    val src = BitmapFactory.decodeStream(stream)
                    if (src != null) {
                        val scale = maxOf(width.toFloat() / src.width, height.toFloat() / src.height)
                        val dw = src.width * scale
                        val dh = src.height * scale
                        val dst = RectF(
                            (width - dw) / 2f,
                            (height - dh) / 2f,
                            (width + dw) / 2f,
                            (height + dh) / 2f
                        )
                        canvas.drawBitmap(src, null, dst, null)
                        src.recycle()
                        drewImage = true
                    }
                }
            } catch (_: Exception) {
            }
        }
        if (!drewImage) {
            canvas.drawColor(config.bgColor)
        } else {
            val scrim = Paint().apply { color = Color.argb(120, 0, 0, 0) }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrim)
        }

        val info = LunarCalendar.fromCalendar()
        val isLightBg = !drewImage && Color.luminance(config.bgColor) > 0.5f

        val cardWidth = width * 0.88f
        val cardHeight = if (config.mode == DisplayMode.FULL) height * 0.34f else height * 0.16f
        val left = (width - cardWidth) / 2f
        val top = when (config.position) {
            VerticalPosition.BOTTOM -> height - cardHeight - height * 0.13f
            VerticalPosition.CENTER -> (height - cardHeight) / 2f
        }

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isLightBg) Color.argb(235, 255, 255, 255) else Color.argb(225, 255, 250, 245)
        }
        canvas.drawRoundRect(RectF(left, top, left + cardWidth, top + cardHeight), 44f, 44f, cardPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#B71C1C") }
        canvas.drawRoundRect(RectF(left, top, left + cardWidth, top + 96f), 44f, 44f, headerPaint)
        canvas.drawRect(RectF(left, top + 52f, left + cardWidth, top + 96f), headerPaint)

        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            isFakeBoldText = true
        }
        canvas.drawText("THÁNG ${info.solarMonth}", left + 36f, top + 62f, headerTextPaint)
        val yearText = "${info.solarYear}"
        val yearW = headerTextPaint.measureText(yearText)
        canvas.drawText(yearText, left + cardWidth - yearW - 36f, top + 62f, headerTextPaint)

        if (config.mode == DisplayMode.MINIMAL) {
            val minPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#222222")
                textSize = 68f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#B71C1C")
                textSize = 46f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Dương ${info.solarDay}/${info.solarMonth}", width / 2f, top + 205f, minPaint)
            val leap = if (info.isLeapMonth) " (nhuận)" else ""
            canvas.drawText("Âm ${info.lunarDay}/${info.lunarMonth}$leap • ${info.canChiYear}", width / 2f, top + 275f, subPaint)
        } else {
            val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#181818")
                textSize = 210f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("${info.solarDay}", width / 2f, top + 305f, dayPaint)

            val weekPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#444444")
                textSize = 42f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(info.weekdayLabel, width / 2f, top + 365f, weekPaint)

            val lunarBig = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#B71C1C")
                textSize = 96f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("${info.lunarDay}", width / 2f, top + 510f, lunarBig)

            val lunarSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#333333")
                textSize = 36f
                textAlign = Paint.Align.CENTER
            }
            val leap = if (info.isLeapMonth) " (nhuận)" else ""
            canvas.drawText("Âm lịch: Tháng ${info.lunarMonth}$leap • Năm ${info.canChiYear}", width / 2f, top + 585f, lunarSub)
            canvas.drawText("Ngày ${info.canChiDay}", width / 2f, top + 640f, lunarSub)
        }

        return bitmap
    }
}
