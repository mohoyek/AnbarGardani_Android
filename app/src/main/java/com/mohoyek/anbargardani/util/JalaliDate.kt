package com.mohoyek.anbargardani.util

import java.util.Calendar
import java.util.Locale

fun formatQty(value: Double): String {
    if (value == value.toLong().toDouble()) return value.toLong().toString()
    return String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
}

object JalaliDate {

    /** Today's date from the device clock, in Jalali format YYYY/MM/DD. */
    fun today(): String {
        val cal = Calendar.getInstance()
        val j = gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
        return String.format(Locale.US, "%04d/%02d/%02d", j[0], j[1], j[2])
    }

    private fun gregorianToJalali(gyIn: Int, gm: Int, gd: Int): IntArray {
        val gDM = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        var jy = if (gyIn <= 1600) 0 else 979
        val gy = if (gyIn <= 1600) gyIn - 621 else gyIn - 1600
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 - 80 +
            gd + gDM[gm - 1]
        jy += 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        jy += (days - 1) / 365
        if (days > 365) days = (days - 1) % 365
        val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
        val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30
        return intArrayOf(jy, jm, jd)
    }
}
