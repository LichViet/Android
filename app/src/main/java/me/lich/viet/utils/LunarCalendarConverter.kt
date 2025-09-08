package me.lich.viet.utils

import android.util.LruCache

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean = false,
    val jd: Int? = null,
    val canChi: CanChiInfo? = null,
    val monthLength: Int? = null
)

data class CanChiInfo(
    val yearCanChi: String,
    val monthCanChi: String,
    val dayCanChi: String,
    val hourCanChi: String
)

data class LunarMonthInfo(
    val month: Int,
    val length: Int,
    val jd: Int,
    val isLeapMonth: Boolean,
    val isLeapYear: Boolean
)

object LunarCalendarConverter {
    
    // Can Chi arrays for Am Lich
    private val CAN = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    private val CHI = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    
    // Zodiac animals corresponding to CHI
    private val ZODIAC_ANIMALS = arrayOf("Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn", "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Heo")
    
    // Lucky hours pattern for each day
    private val LUCKY_HOURS = arrayOf(
        "110100101100", "001101001011", "110011010010", 
        "101100110100", "001011001101", "010010110011"
    )

    // Cache for Can Chi calculations (limit to 1000 entries)
    private val canChiCache = object : LruCache<Int, CanChiInfo>(1000) {
        override fun sizeOf(key: Int, value: CanChiInfo): Int {
            return 1
        }
    }
    
    // Year codes for lunar calendar calculations (from lunar-date constants)
    private val C20 = arrayOf(
        0x3c4bd8, 0x624ae0, 0x4ca570, 0x3854d5, 0x5cd260, 0x44d950, 0x315554, 0x5656a0, 0x409ad0, 0x2a55d2,
        0x504ae0, 0x3aa5b6, 0x60a4d0, 0x48d250, 0x33d255, 0x58b540, 0x42d6a0, 0x2cada2, 0x5295b0, 0x3f4977,
        0x644970, 0x4ca4b0, 0x36b4b5, 0x5c6a50, 0x466d50, 0x312b54, 0x562b60, 0x409570, 0x2c52f2, 0x504970,
        0x3a6566, 0x5ed4a0, 0x48ea50, 0x336a95, 0x585ad0, 0x442b60, 0x2f86e3, 0x5292e0, 0x3dc8d7, 0x62c950,
        0x4cd4a0, 0x35d8a6, 0x5ab550, 0x4656a0, 0x31a5b4, 0x5625d0, 0x4092d0, 0x2ad2b2, 0x50a950, 0x38b557,
        0x5e6ca0, 0x48b550, 0x355355, 0x584da0, 0x42a5b0, 0x2f4573, 0x5452b0, 0x3ca9a8, 0x60e950, 0x4c6aa0,
        0x36aea6, 0x5aab50, 0x464b60, 0x30aae4, 0x56a570, 0x405260, 0x28f263, 0x4ed940, 0x38db47, 0x5cd6a0,
        0x4896d0, 0x344dd5, 0x5a4ad0, 0x42a4d0, 0x2cd4b4, 0x52b250, 0x3cd558, 0x60b540, 0x4ab5a0, 0x3755a6,
        0x5c95b0, 0x4649b0, 0x30a974, 0x56a4b0, 0x40aa50, 0x29aa52, 0x4e6d20, 0x39ad47, 0x5eab60, 0x489370,
        0x344af5, 0x5a4970, 0x4464b0, 0x2c74a3, 0x50ea50, 0x3d6a58, 0x6256a0, 0x4aaad0, 0x3696d5, 0x5c92e0
    )
    
    // Extended data for other centuries
    private val C19 = arrayOf(
        0x30baa3, 0x56ab50, 0x422ba0, 0x2cab61, 0x52a370, 0x3c51e8, 0x60d160, 0x4ae4b0, 0x376926, 0x58daa0,
        0x445b50, 0x3116d2, 0x562ae0, 0x3ea2e0, 0x28e2d2, 0x4ec950, 0x38d556, 0x5cb520, 0x46b690, 0x325da4,
        0x5855d0, 0x4225d0, 0x2ca5b3, 0x52a2b0, 0x3da8b7, 0x60a950, 0x4ab4a0, 0x35b2a5, 0x5aad50, 0x4455b0,
        0x302b74, 0x562570, 0x4052f9, 0x6452b0, 0x4e6950, 0x386d56, 0x5e5aa0, 0x46ab50, 0x3256d4, 0x584ae0,
        0x42a570, 0x2d4553, 0x50d2a0, 0x3be8a7, 0x60d550, 0x4a5aa0, 0x34ada5, 0x5a95d0, 0x464ae0, 0x2eaab4,
        0x54a4d0, 0x3ed2b8, 0x64b290, 0x4cb550, 0x385757, 0x5e2da0, 0x4895d0, 0x324d75, 0x5849b0, 0x42a4b0,
        0x2da4b3, 0x506a90, 0x3aad98, 0x606b50, 0x4c2b60, 0x359365, 0x5a9370, 0x464970, 0x306964, 0x52e4a0,
        0x3cea6a, 0x62da90, 0x4e5ad0, 0x392ad6, 0x5e2ae0, 0x4892e0, 0x32cad5, 0x56c950, 0x40d4a0, 0x2bd4a3,
        0x50b690, 0x3a57a7, 0x6055b0, 0x4c25d0, 0x3695b5, 0x5a92b0, 0x44a950, 0x2ed954, 0x54b4a0, 0x3cb550,
        0x286b52, 0x4e55b0, 0x3a2776, 0x5e2570, 0x4852b0, 0x32aaa5, 0x56e950, 0x406aa0, 0x2abaa3, 0x50ab50
    )
    
    private val C21 = arrayOf(
        0x46c960, 0x2ed954, 0x54d4a0, 0x3eda50, 0x2a7552, 0x4e56a0, 0x38a7a7, 0x5ea5d0, 0x4a92b0, 0x32aab5,
        0x58a950, 0x42b4a0, 0x2cbaa4, 0x50ad50, 0x3c55d9, 0x624ba0, 0x4ca5b0, 0x375176, 0x5c5270, 0x466930,
        0x307934, 0x546aa0, 0x3ead50, 0x2a5b52, 0x504b60, 0x38a6e6, 0x5ea4e0, 0x48d260, 0x32ea65, 0x56d520,
        0x40daa0, 0x2d56a3, 0x5256d0, 0x3c4afb, 0x6249d0, 0x4ca4d0, 0x37d0b6, 0x5ab250, 0x44b520, 0x2edd25,
        0x54b5a0, 0x3e55d0, 0x2a55b2, 0x5049b0, 0x3aa577, 0x5ea4b0, 0x48aa50, 0x33b255, 0x586d20, 0x40ad60,
        0x2d4b63, 0x525370, 0x3e49e8, 0x60c970, 0x4c54b0, 0x3768a6, 0x5ada50, 0x445aa0, 0x2fa6a4, 0x54aad0,
        0x4052e0, 0x28d2e3, 0x4ec950, 0x38d557, 0x5ed4a0, 0x46d950, 0x325d55, 0x5856a0, 0x42a6d0, 0x2c55d4,
        0x5252b0, 0x3ca9b8, 0x62a930, 0x4ab490, 0x34b6a6, 0x5aad50, 0x4655a0, 0x2eab64, 0x54a570, 0x4052b0,
        0x2ab173, 0x4e6930, 0x386b37, 0x5e6aa0, 0x48ad50, 0x332ad5, 0x582b60, 0x42a570, 0x2e52e4, 0x50d160,
        0x3ae958, 0x60d520, 0x4ada90, 0x355aa6, 0x5a56d0, 0x462ae0, 0x30a9d4, 0x54a2d0, 0x3ed150, 0x28e952
    )

    /**
     * Convert from Solar to Julian Date Number
     */
    private fun solarToJdn(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        var jd = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        
        if (jd < 2299161) {
            jd = day + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /**
     * Convert from Julian Date Number to Solar Date
     */
    private fun jdnToSolar(jd: Int): Triple<Int, Int, Int> {
        val a: Int
        val b: Int
        val c: Int
        
        if (jd > 2299160) {
            a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - (b * 146097) / 4
        } else {
            b = 0
            c = jd + 32082
        }
        
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = b * 100 + d - 4800 + m / 10
        
        return Triple(day, month, year)
    }

    /**
     * Get year code for the given year
     */
    private fun getYearCode(year: Int): Long {
        return when {
            year in 1800..1899 -> C19[year - 1800].toLong()
            year in 1900..1999 -> C20[year - 1900].toLong()
            year in 2000..2099 -> C21[year - 2000].toLong()
            else -> throw IllegalArgumentException("Year $year is not supported")
        }
    }

    /**
     * Generate Julian Date of Lunar New Year
     */
    private fun generateJdOfNewYear(year: Int, yearCode: Long): Int {
        val offsetOfTet = (yearCode shr 17).toInt()
        return solarToJdn(year, 1, 1) + offsetOfTet
    }

    /**
     * Decode lunar year to get list of lunar months
     */
    private fun decodeLunarYear(year: Int, yearCode: Long): List<LunarMonthInfo> {
        val lunarMonths = mutableListOf<LunarMonthInfo>()
        val monthLen = arrayOf(29, 30)
        val regMonthLens = IntArray(12)
        
        val leapMonth = (yearCode and 0xf).toInt()
        val leapMonthLength = monthLen[(yearCode shr 16 and 0x1).toInt()]
        var currentJD = generateJdOfNewYear(year, yearCode)
        
        // Build list of length of 12 regular months
        var j = (yearCode shr 4).toInt()
        for (i in 0 until 12) {
            regMonthLens[12 - i - 1] = monthLen[j and 0x1]
            j = j shr 1
        }
        
        // Build list of info of each month in the year
        for (month in 1..12) {
            val normalMonth = LunarMonthInfo(
                month = month,
                length = regMonthLens[month - 1],
                jd = currentJD,
                isLeapMonth = false,
                isLeapYear = leapMonth != 0
            )
            lunarMonths.add(normalMonth)
            
            currentJD += regMonthLens[month - 1]
            
            // Add leap month if this is the leap month
            if (leapMonth == month) {
                val leapLunarMonth = LunarMonthInfo(
                    month = month,
                    length = leapMonthLength,
                    jd = currentJD,
                    isLeapMonth = true,
                    isLeapYear = true
                )
                lunarMonths.add(leapLunarMonth)
                currentJD += leapMonthLength
            }
        }
        
        return lunarMonths
    }

    /**
     * Find the exact lunar date from jd and lunar months
     */
    private fun findLunarDate(jd: Int, lunarMonths: List<LunarMonthInfo>, lunarYear: Int): LunarDate {
        if (lunarMonths[0].jd > jd) {
            throw IllegalArgumentException("Out of calculation range")
        }
        
        var index = lunarMonths.size - 1
        while (jd < lunarMonths[index].jd) {
            index--
        }
        
        val offset = jd - lunarMonths[index].jd
        val monthInfo = lunarMonths[index]
        
        return LunarDate(
            day = 1 + offset,
            month = monthInfo.month,
            year = lunarYear,
            isLeapMonth = monthInfo.isLeapMonth
        )
    }

    /**
     * Convert Solar Calendar to Lunar Calendar
     */
    fun convertSolar2Lunar(dd: Int, mm: Int, yy: Int, timeZone: Double = 7.0): LunarDate {
        var yearCode = getYearCode(yy)
        var lunarMonths = decodeLunarYear(yy, yearCode)
        val jd = solarToJdn(yy, mm, dd)
        var lunarYear = yy
        
        // If solar date is before lunar new year, use previous year
        if (jd < lunarMonths[0].jd) {
            lunarYear = yy - 1
            yearCode = getYearCode(lunarYear)
            lunarMonths = decodeLunarYear(lunarYear, yearCode)
        }
        
        val basicLunar = findLunarDate(jd, lunarMonths, lunarYear)
        
        // Get month length
        val monthLength = lunarMonths.find { 
            it.month == basicLunar.month && it.isLeapMonth == basicLunar.isLeapMonth 
        }?.length ?: 30
        
        // Get Can Chi information
        val canChi = getCanChiInfo(basicLunar.year, basicLunar.month, basicLunar.day, jd, basicLunar.isLeapMonth)
        
        return LunarDate(
            day = basicLunar.day,
            month = basicLunar.month,
            year = basicLunar.year,
            isLeapMonth = basicLunar.isLeapMonth,
            jd = jd,
            canChi = canChi,
            monthLength = monthLength
        )
    }

    /**
     * Convert Lunar Calendar to Solar Calendar
     */
    fun convertLunar2Solar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        lunarLeap: Boolean,
        timeZone: Double = 7.0
    ): Triple<Int, Int, Int> {
        val yearCode = getYearCode(lunarYear)
        val lunarMonths = decodeLunarYear(lunarYear, yearCode)
        
        // Find the matching month
        for (monthInfo in lunarMonths) {
            if (monthInfo.month == lunarMonth && monthInfo.isLeapMonth == lunarLeap) {
                if (lunarDay > monthInfo.length) {
                    return Triple(0, 0, 0) // Invalid date
                }
                val jd = monthInfo.jd + lunarDay - 1
                return jdnToSolar(jd)
            }
        }
        
        return Triple(0, 0, 0) // Date not found
    }
    
    /**
     * Get Can Chi information for a lunar date
     */
    private fun getCanChiInfo(lunarYear: Int, lunarMonth: Int, lunarDay: Int, jd: Int, isLeapMonth: Boolean): CanChiInfo {
        // Create a cache key from the parameters
        val cacheKey =
            lunarYear * 1000000 + lunarMonth * 10000 + lunarDay * 100 + (if (isLeapMonth) 1 else 0)

        return canChiCache.get(cacheKey) ?: run {
            // Year Can Chi
            val yearCanChi = CAN[(lunarYear + 6) % 10] + " " + CHI[(lunarYear + 8) % 12]

            // Month Can Chi
            val monthCanChi =
                CAN[(lunarYear * 12 + lunarMonth + 3) % 10] + " " + CHI[(lunarMonth + 1) % 12] +
                        if (isLeapMonth) " (nhuận)" else ""

            // Day Can Chi
            val dayCanChi = CAN[(jd + 9) % 10] + " " + CHI[(jd + 1) % 12]

            // Hour Can Chi (defaults to current hour, can be customized)
            val hourCanChi = getHourCanChi(jd, 0) // Default to 0 hour

            val result = CanChiInfo(yearCanChi, monthCanChi, dayCanChi, hourCanChi)
            canChiCache.put(cacheKey, result)
            result
        }
    }
    
    /**
     * Get Hour Can Chi for a specific hour of the day
     */
    private fun getHourCanChi(jd: Int, hour: Int): String {
        val hourIndex = (hour + 1) / 2 % 12
        val dayCanIndex = (jd + 9) % 10
        
        val hourCanIndex = when (CAN[dayCanIndex]) {
            "Giáp", "Kỷ" -> hourIndex % 10
            "Ất", "Canh" -> (hourIndex + 2) % 10
            "Bính", "Tân" -> (hourIndex + 4) % 10
            "Đinh", "Nhâm" -> (hourIndex + 6) % 10
            "Mậu", "Quý" -> (hourIndex + 8) % 10
            else -> 0
        }
        
        return CAN[hourCanIndex] + " " + CHI[hourIndex]
    }

    // Cache for zodiac animals (limit to 200 entries)
    private val zodiacCache = object : LruCache<Int, String>(200) {
        override fun sizeOf(key: Int, value: String): Int {
            return 1
        }
    }
    
    /**
     * Get zodiac animal for a lunar year
     */
    fun getZodiacAnimal(lunarYear: Int): String {
        return zodiacCache.get(lunarYear) ?: run {
            val result = ZODIAC_ANIMALS[(lunarYear + 8) % 12]
            zodiacCache.put(lunarYear, result)
            result
        }
    }

    // Cache for lucky hours (limit to 1000 entries)
    private val luckyHoursCache = object : LruCache<Int, List<Pair<String, IntRange>>>(1000) {
        override fun sizeOf(key: Int, value: List<Pair<String, IntRange>>): Int {
            return 1
        }
    }
    
    /**
     * Get lucky hours for a specific day
     */
    fun getLuckyHours(jd: Int): List<Pair<String, IntRange>> {
        return luckyHoursCache.get(jd) ?: run {
            val chiOfDay = (jd + 1) % 12
            val gioHD = LUCKY_HOURS[chiOfDay % 6]
            val luckyHours = mutableListOf<Pair<String, IntRange>>()

            for (i in 0 until 12) {
                if (gioHD[i] == '1') {
                    val hourName = CHI[i]
                    val startHour = (i * 2 + 23) % 24
                    val endHour = (i * 2 + 1) % 24
                    luckyHours.add(Pair(hourName, startHour..endHour))
                }
            }

            val result = luckyHours.toList()
            luckyHoursCache.put(jd, result)
            result
        }
    }
    

}