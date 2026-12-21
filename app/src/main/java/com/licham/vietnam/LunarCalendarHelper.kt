package com.licham.vietnam

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

data class LunarDateInfo(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
    val yearCanChi: String,
    val dayCanChi: String
) {
    fun formatShort(): String {
        val d = day.toString().padStart(2, '0')
        val m = month.toString().padStart(2, '0')
        val leapStr = if (isLeap) "N" else ""
        return "$d - T.$m$leapStr"
    }
}

object LunarCalendarHelper {
    private val CAN = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    private val CHI = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

    fun getVietnameseWeekday(dayOfWeek: DayOfWeek): String {
        return when (dayOfWeek) {
            DayOfWeek.MONDAY -> "THỨ 2"
            DayOfWeek.TUESDAY -> "THỨ 3"
            DayOfWeek.WEDNESDAY -> "THỨ 4"
            DayOfWeek.THURSDAY -> "THỨ 5"
            DayOfWeek.FRIDAY -> "THỨ 6"
            DayOfWeek.SATURDAY -> "THỨ 7"
            DayOfWeek.SUNDAY -> "CHỦ NHẬT"
        }
    }

    fun getUpcomingEvent(solar: LocalDate, lunar: LunarDateInfo): String {
        return when {
            lunar.day == 1 -> "Mùng 1 Âm lịch"
            lunar.day == 15 -> "Ngày Rằm"
            lunar.day == 23 && lunar.month == 12 -> "Ông Công Ông Táo"
            lunar.day == 1 && lunar.month == 1 -> "Mùng 1 Tết Nguyên Đán"
            lunar.day == 10 && lunar.month == 3 -> "Giỗ Tổ Hùng Vương"
            lunar.day == 15 && lunar.month == 8 -> "Tết Trung Thu"
            solar.dayOfMonth == 1 && solar.monthValue == 1 -> "Tết Dương Lịch"
            solar.dayOfMonth == 30 && solar.monthValue == 4 -> "Giải phóng miền Nam"
            solar.dayOfMonth == 1 && solar.monthValue == 5 -> "Quốc tế Lao động"
            solar.dayOfMonth == 2 && solar.monthValue == 9 -> "Quốc khánh 2/9"
            else -> "Sự kiện sắp diễn ra"
        }
    }

    fun convertSolarToLunar(date: LocalDate, timeZone: Double = 7.0): LunarDateInfo {
        val jd = jdFromDate(date.dayOfMonth, date.monthValue, date.year)
        val k = floor((jd - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, timeZone)
        if (monthStart > jd) {
            monthStart = getNewMoonDay(k, timeZone)
        }
        var a11 = getLunarMonth11(date.year, timeZone)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = date.year
            a11 = getLunarMonth11(date.year - 1, timeZone)
        } else {
            lunarYear = date.year + 1
            b11 = getLunarMonth11(date.year + 1, timeZone)
        }
        val lunarDay = jd - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) lunarLeap = true
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12
        if (lunarMonth >= 11 && diff < 4) lunarYear -= 1

        val yearCanChi = "${CAN[(lunarYear + 6) % 10]} ${CHI[(lunarYear + 8) % 12]}"
        val dayCanChi = "${CAN[(jd + 9) % 10]} ${CHI[(jd + 1) % 12]}"

        return LunarDateInfo(lunarDay, lunarMonth, lunarYear, lunarLeap, yearCanChi, dayCanChi)
    }

    private fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    private fun getNewMoonDay(k: Int, timeZone: Double): Int {
        val T = k / 1236.85
        val T2 = T * T
        val T3 = T2 * T
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * T2 - 0.000000155 * T3
        jd1 += 0.00033 * sin((166.56 + 132.87 * T - 0.009173 * T2) * dr)
        val M = 359.2242 + 29.10535608 * k - 0.0000333 * T2 - 0.00000347 * T3
        val Mpr = 306.0253 + 385.81691806 * k + 0.0107306 * T2 + 0.00001236 * T3
        val F = 21.2964 + 390.67050646 * k - 0.0016528 * T2 - 0.00000239 * T3
        var c1 = (0.1734 - 0.000393 * T) * sin(M * dr) + 0.0021 * sin(2 * dr * M)
        c1 = c1 - 0.4068 * sin(Mpr * dr) + 0.0161 * sin(dr * 2 * Mpr) - 0.0004 * sin(dr * 3 * Mpr)
        c1 = c1 + 0.0104 * sin(dr * 2 * F) - 0.0051 * sin(dr * (M + Mpr)) - 0.0074 * sin(dr * (M - Mpr))
        c1 = c1 + 0.0004 * sin(dr * (2 * F + M)) - 0.0004 * sin(dr * (2 * F - M)) - 0.0006 * sin(dr * (2 * F + Mpr))
        c1 = c1 + 0.0010 * sin(dr * (2 * F - Mpr)) + 0.0005 * sin(dr * (2 * Mpr + M))
        val deltaT = if (T < -11) {
            0.001 + 0.000839 * T + 0.0002261 * T2 - 0.00000845 * T3 - 0.000000081 * T * T3
        } else {
            -0.000278 + 0.000265 * T + 0.000262 * T2
        }
        return floor(jd1 + c1 - deltaT + 0.5 + timeZone / 24.0).toInt()
    }

    private fun getSunLongitude(jdn: Int, timeZone: Double): Int {
        val T = (jdn - 2451545.5 - timeZone / 24.0) / 36525.0
        val T2 = T * T
        val dr = PI / 180.0
        val M = 357.52910 + 35999.05030 * T - 0.0001559 * T2 - 0.00000048 * T * T2
        val L0 = 280.46645 + 36000.76983 * T + 0.0003032 * T2
        var dl = (1.914600 - 0.004817 * T - 0.000014 * T2) * sin(dr * M)
        dl += (0.019993 - 0.000101 * T) * sin(dr * 2 * M) + 0.000290 * sin(dr * 3 * M)
        var L = (L0 + dl) * dr
        L -= PI * 2 * floor(L / (PI * 2))
        return floor(L / PI * 6).toInt()
    }

    private fun getLunarMonth11(yy: Int, timeZone: Double): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitude(nm, timeZone)
        if (sunLong >= 9) nm = getNewMoonDay(k - 1, timeZone)
        return nm
    }

    private fun getLeapMonthOffset(a11: Int, timeZone: Double): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }
}
