package com.licham.vietnam

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        MidnightUpdateReceiver.scheduleNextMidnight(this)
        MidnightUpdateReceiver.updateAllWidgets(this)

        val today = LocalDate.now()
        val lunar = LunarCalendarHelper.convertSolarToLunar(today)

        findViewById<TextView>(R.id.tv_main_month_year).text =
            "THÁNG ${today.monthValue.toString().padStart(2, '0')} - ${today.year}"
        findViewById<TextView>(R.id.tv_main_weekday).text =
            LunarCalendarHelper.getVietnameseWeekday(today.dayOfWeek)
        findViewById<TextView>(R.id.tv_main_solar_day).text =
            today.dayOfMonth.toString().padStart(2, '0')
        findViewById<TextView>(R.id.tv_main_lunar_full).text =
            "Ngày ${lunar.day} Tháng ${lunar.month}${if (lunar.isLeap) " (Nhuận)" else ""} Âm Lịch"
        findViewById<TextView>(R.id.tv_main_canchi).text =
            "Năm ${lunar.yearCanChi} • Ngày ${lunar.dayCanChi}"
    }
}
