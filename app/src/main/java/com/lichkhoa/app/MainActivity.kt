package com.lichkhoa.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LockCalendarScreen()
        }
    }
}

@Composable
fun LockCalendarScreen() {
    val context = LocalContext.current
    var config by remember { mutableStateOf(WallpaperPrefs.load(context)) }
    val info = remember { LunarCalendar.fromCalendar() }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            config = config.copy(customImageUri = uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F2EC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tờ lịch màn hình khóa", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(config.bgColor))
                .padding(20.dp),
            contentAlignment = if (config.position == VerticalPosition.BOTTOM) Alignment.BottomCenter else Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFFFFAF5),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("THÁNG ${info.solarMonth} • ${info.solarYear}", color = Color(0xFFB71C1C), fontWeight = FontWeight.Bold)
                    Text("${info.solarDay}", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = Color(0xFF181818))
                    Text(info.weekdayLabel, fontWeight = FontWeight.SemiBold, color = Color(0xFF444444))
                    if (config.mode == DisplayMode.FULL) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Âm lịch: ${info.lunarDay}/${info.lunarMonth}${if (info.isLeapMonth) " nhuận" else ""} • ${info.canChiYear}",
                            color = Color(0xFFB71C1C),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = config.mode == DisplayMode.FULL,
                onClick = { config = config.copy(mode = DisplayMode.FULL) },
                label = { Text("Tờ lịch đầy đủ") }
            )
            FilterChip(
                selected = config.mode == DisplayMode.MINIMAL,
                onClick = { config = config.copy(mode = DisplayMode.MINIMAL) },
                label = { Text("Tối giản") }
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LockWallpaperRenderer.PRESET_COLORS.forEach { (_, colorInt) ->
                val selected = config.customImageUri == null && config.bgColor == colorInt
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(colorInt))
                        .border(if (selected) 3.dp else 1.dp, if (selected) Color.Black else Color.Gray, CircleShape)
                        .clickable { config = config.copy(bgColor = colorInt, customImageUri = null) }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { imagePicker.launch(arrayOf("image/*")) }) {
                Text(if (config.customImageUri == null) "Ảnh của bạn" else "Đổi ảnh nền")
            }
            FilterChip(
                selected = config.position == VerticalPosition.BOTTOM,
                onClick = { config = config.copy(position = VerticalPosition.BOTTOM) },
                label = { Text("Phía dưới") }
            )
            FilterChip(
                selected = config.position == VerticalPosition.CENTER,
                onClick = { config = config.copy(position = VerticalPosition.CENTER) },
                label = { Text("Giữa màn hình") }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tự đổi mỗi ngày", fontWeight = FontWeight.Medium)
            Switch(
                checked = config.autoUpdateDaily,
                onCheckedChange = { config = config.copy(autoUpdateDaily = it) }
            )
        }

        Button(
            onClick = {
                WallpaperPrefs.save(context, config)
                val ok = applyLockWallpaperNow(context, config)
                if (config.autoUpdateDaily) scheduleDailyWallpaperUpdate(context)
                Toast.makeText(
                    context,
                    if (ok) "Đã đặt màn hình khóa" else "Không thể đặt màn hình khóa",
                    Toast.LENGTH_SHORT
                ).show()
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C))
        ) {
            Text("Đặt màn hình khóa")
        }
    }
}
