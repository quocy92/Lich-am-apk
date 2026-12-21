package com.licham.vietnam

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.YearMonth

abstract class BaseLunarWidgetProvider : AppWidgetProvider() {
    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        MidnightUpdateReceiver.scheduleNextMidnight(context)
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        MidnightUpdateReceiver.scheduleNextMidnight(context)
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    protected fun getLaunchPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    abstract fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int)
}

class Widget2x1Provider : BaseLunarWidgetProvider() {
    override fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val today = LocalDate.now()
        val lunar = LunarCalendarHelper.convertSolarToLunar(today)
        val views = RemoteViews(context.packageName, R.layout.widget_2x1)

        views.setTextViewText(R.id.tv_weekday, LunarCalendarHelper.getVietnameseWeekday(today.dayOfWeek))
        views.setTextViewText(R.id.tv_solar_day, today.dayOfMonth.toString().padStart(2, '0'))
        views.setTextViewText(R.id.tv_lunar_date, lunar.formatShort())
        views.setOnClickPendingIntent(R.id.widget_root, getLaunchPendingIntent(context))

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}

class Widget2x2Provider : BaseLunarWidgetProvider() {
    override fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val today = LocalDate.now()
        val lunar = LunarCalendarHelper.convertSolarToLunar(today)
        val views = RemoteViews(context.packageName, R.layout.widget_2x2)

        views.setTextViewText(R.id.tv_month_year, "THÁNG ${today.monthValue.toString().padStart(2, '0')} - ${today.year}")
        views.setTextViewText(R.id.tv_weekday, LunarCalendarHelper.getVietnameseWeekday(today.dayOfWeek))
        views.setTextViewText(R.id.tv_solar_day, today.dayOfMonth.toString().padStart(2, '0'))
        views.setTextViewText(R.id.tv_lunar_date, lunar.formatShort())
        views.setTextViewText(R.id.tv_event, LunarCalendarHelper.getUpcomingEvent(today, lunar))
        views.setOnClickPendingIntent(R.id.widget_root, getLaunchPendingIntent(context))

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}

class Widget4x2Provider : BaseLunarWidgetProvider() {
    override fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val today = LocalDate.now()
        val lunar = LunarCalendarHelper.convertSolarToLunar(today)
        val views = RemoteViews(context.packageName, R.layout.widget_4x2)

        views.setTextViewText(R.id.tv_month_year, "THÁNG ${today.monthValue.toString().padStart(2, '0')} - ${today.year}")
        views.setTextViewText(R.id.tv_weekday, LunarCalendarHelper.getVietnameseWeekday(today.dayOfWeek))
        views.setTextViewText(R.id.tv_solar_day, today.dayOfMonth.toString().padStart(2, '0'))
        views.setTextViewText(R.id.tv_lunar_date, lunar.formatShort())
        views.setTextViewText(R.id.tv_event, LunarCalendarHelper.getUpcomingEvent(today, lunar))
        views.setTextViewText(R.id.tv_year_canchi, "Năm ${lunar.yearCanChi}")
        views.setTextViewText(R.id.tv_day_canchi, "Ngày ${lunar.dayCanChi}")
        views.setOnClickPendingIntent(R.id.widget_root, getLaunchPendingIntent(context))

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}

class Widget4x4Provider : BaseLunarWidgetProvider() {
    override fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val today = LocalDate.now()
        val lunarToday = LunarCalendarHelper.convertSolarToLunar(today)
        val views = RemoteViews(context.packageName, R.layout.widget_4x4)

        views.setTextViewText(R.id.tv_month_year, "THÁNG ${today.monthValue.toString().padStart(2, '0')} - ${today.year}")
        views.setTextViewText(R.id.tv_today_lunar, "Hôm nay: ${lunarToday.day}/${lunarToday.month} ÂL")
        views.setOnClickPendingIntent(R.id.widget_root, getLaunchPendingIntent(context))

        val yearMonth = YearMonth.of(today.year, today.monthValue)
        val firstDayOfMonth = yearMonth.atDay(1)
        val startOffset = firstDayOfMonth.dayOfWeek.value - 1 // Monday = 0 ... Sunday = 6
        val daysInMonth = yearMonth.lengthOfMonth()

        for (i in 1..42) {
            val cellId = context.resources.getIdentifier("cell_%02d".format(i), "id", context.packageName)
            val solarId = context.resources.getIdentifier("solar_%02d".format(i), "id", context.packageName)
            val lunarId = context.resources.getIdentifier("lunar_%02d".format(i), "id", context.packageName)

            val dayNum = i - startOffset
            if (dayNum in 1..daysInMonth) {
                val cellDate = yearMonth.atDay(dayNum)
                val cellLunar = LunarCalendarHelper.convertSolarToLunar(cellDate)
                val isToday = cellDate == today
                val isSunday = cellDate.dayOfWeek.value == 7

                views.setTextViewText(solarId, dayNum.toString())
                val lunarLabel = if (cellLunar.day == 1) "${cellLunar.day}/${cellLunar.month}" else cellLunar.day.toString()
                views.setTextViewText(lunarId, lunarLabel)

                if (isToday) {
                    views.setInt(cellId, "setBackgroundColor", Color.parseColor("#B80000"))
                    views.setTextColor(solarId, Color.WHITE)
                    views.setTextColor(lunarId, Color.WHITE)
                } else {
                    views.setInt(cellId, "setBackgroundColor", Color.TRANSPARENT)
                    views.setTextColor(solarId, if (isSunday) Color.parseColor("#B80000") else Color.BLACK)
                    views.setTextColor(lunarId, Color.parseColor("#666666"))
                }
            } else {
                views.setTextViewText(solarId, "")
                views.setTextViewText(lunarId, "")
                views.setInt(cellId, "setBackgroundColor", Color.TRANSPARENT)
            }
        }

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}
