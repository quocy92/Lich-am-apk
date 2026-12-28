package com.lichkhoa.app

import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.TimeUnit

object WallpaperPrefs {
    private const val PREF_NAME = "lock_wallpaper_prefs"

    fun save(context: Context, config: WallpaperConfig) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString("mode", config.mode.name)
            .putString("position", config.position.name)
            .putInt("bgColor", config.bgColor)
            .putString("customImageUri", config.customImageUri)
            .putBoolean("autoUpdateDaily", config.autoUpdateDaily)
            .apply()
    }

    fun load(context: Context): WallpaperConfig {
        val p = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return WallpaperConfig(
            mode = DisplayMode.valueOf(p.getString("mode", DisplayMode.FULL.name)!!),
            position = VerticalPosition.valueOf(p.getString("position", VerticalPosition.BOTTOM.name)!!),
            bgColor = p.getInt("bgColor", Color.parseColor("#8B1E1E")),
            customImageUri = p.getString("customImageUri", null),
            autoUpdateDaily = p.getBoolean("autoUpdateDaily", true)
        )
    }
}

fun applyLockWallpaperNow(context: Context, config: WallpaperConfig): Boolean {
    return try {
        val bmp = LockWallpaperRenderer.render(context, config)
        val wm = WallpaperManager.getInstance(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_LOCK)
        } else {
            wm.setBitmap(bmp)
        }
        bmp.recycle()
        true
    } catch (_: Exception) {
        false
    }
}

fun scheduleDailyWallpaperUpdate(context: Context) {
    val now = Calendar.getInstance()
    val nextMidnight = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 5)
        set(Calendar.SECOND, 0)
    }
    val initialDelayMs = (nextMidnight.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)

    val request = PeriodicWorkRequestBuilder<DailyWallpaperWorker>(24, TimeUnit.HOURS)
        .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
        .build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "daily_lock_wallpaper",
        ExistingPeriodicWorkPolicy.UPDATE,
        request
    )
}

class DailyWallpaperWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val config = WallpaperPrefs.load(applicationContext)
        if (!config.autoUpdateDaily) return Result.success()
        val ok = applyLockWallpaperNow(applicationContext, config)
        return if (ok) Result.success() else Result.retry()
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val config = WallpaperPrefs.load(context)
            if (config.autoUpdateDaily) {
                scheduleDailyWallpaperUpdate(context)
                applyLockWallpaperNow(context, config)
            }
        }
    }
}
