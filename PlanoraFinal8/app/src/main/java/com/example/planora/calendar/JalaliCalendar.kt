package com.example.planora.calendar

import java.time.LocalDate
import kotlin.math.floor

object JalaliCalendar {
    private val breaks = intArrayOf(-61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178)

    fun toJalali(date: LocalDate): JalaliDate {
        val jy = date.year - 621
        val r = jalCal(jy)
        val jdn = gregorianToJdn(date.year, date.monthValue, date.dayOfMonth)
        val jdn1f = gregorianToJdn(date.year, 3, r.march)
        var k = jdn - jdn1f
        return if (k >= 0) {
            if (k <= 185) JalaliDate(jy, 1 + k / 31, 1 + k % 31)
            else { k -= 186; JalaliDate(jy, 7 + k / 30, 1 + k % 30) }
        } else {
            val previousYear = jy - 1
            k += 179 + if (isLeapYear(previousYear)) 1 else 0
            JalaliDate(previousYear, 7 + k / 30, 1 + k % 30)
        }
    }

    fun toGregorian(date: JalaliDate): LocalDate {
        val r = jalCal(date.year)
        val jdn = gregorianToJdn(r.gy, 3, r.march) +
            (date.month - 1) * 31 - (date.month / 7) * (date.month - 7) + date.day - 1
        return jdnToGregorian(jdn)
    }

    fun isLeapYear(year: Int): Boolean = jalCal(year).leap == 0

    fun daysInMonth(year: Int, month: Int): Int = when (month) {
        in 1..6 -> 31
        in 7..11 -> 30
        12 -> if (isLeapYear(year)) 30 else 29
        else -> error("Month must be in 1..12")
    }

    private data class JalCalResult(val leap: Int, val gy: Int, val march: Int)

    private fun jalCal(jy: Int): JalCalResult {
        require(jy >= breaks.first() && jy < breaks.last()) { "Jalali year out of supported range: $jy" }
        val gy = jy + 621
        var leapJ = -14
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += jump / 33 * 8 + jump % 33 / 4
            jp = jm
        }
        var n = jy - jp
        leapJ += n / 33 * 8 + (n % 33 + 3) / 4
        if (jump % 33 == 4 && jump - n == 4) leapJ++
        val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG
        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = ((n + 1) % 33 - 1) % 4
        if (leap == -1) leap = 4
        return JalCalResult(leap, gy, march)
    }

    private fun gregorianToJdn(gy: Int, gm: Int, gd: Int): Int {
        var d = ((gy + (gm - 8) / 6 + 100100) * 1461) / 4 +
            (153 * ((gm + 9) % 12) + 2) / 5 + gd - 34840408
        d -= (((gy + 100100 + (gm - 8) / 6) / 100) * 3) / 4 - 752
        return d
    }

    private fun jdnToGregorian(jdn: Int): LocalDate {
        var j = 4 * jdn + 139361631
        j += (((4 * jdn + 183187720) / 146097) * 3) / 4 * 4 - 3908
        val i = ((j % 1461) / 4) * 5 + 308
        val gd = (i % 153) / 5 + 1
        val gm = (i / 153) % 12 + 1
        val gy = j / 1461 - 100100 + (8 - gm) / 6
        return LocalDate.of(gy, gm, gd)
    }
}
