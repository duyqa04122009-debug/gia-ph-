package com.familydynasty.game.model

import kotlin.random.Random

data class Venue(val name: String, val cost: Long, val desc: String)

/** Dữ liệu cân bằng game. Sau này sẽ đọc từ gameConfig trên Firebase (Milestone 4). */
object GameConfig {
    const val BIRTH_COST = 100L
    const val ADOPT_COST = 150L
    const val RING_COST = 200L
    const val DATE_COST = 50L
    const val MIN_AFFECTION_TO_PROPOSE = 60
    const val MAX_JOURNAL = 300
    const val MAX_LEDGER = 200

    // Sự kiện đời sống tự động, mỗi tháng game tung xúc xắc một lần (xác suất 0..1).
    const val MARRIAGE_MIN_AGE = 20
    const val MARRY_CHANCE = 0.08f
    const val BIRTH_CHANCE = 0.08f
    const val DIVORCE_CHANCE = 0.004f
    const val ADOPT_CHANCE = 0.01f
    const val MAX_MOTHER_AGE = 44
    const val MAX_KIDS = 6

    val venues = listOf(
        Venue("🍽 Nhà hàng gia đình", 300L, "Ấm cúng, khoảng 30 khách"),
        Venue("🏛 Sảnh tiệc Hoàng Gia", 800L, "Sang trọng, khoảng 150 khách"),
        Venue("🏖 Lễ cưới bên bờ biển", 1500L, "Lãng mạn, hoàng hôn trên biển"),
    )

    /** Xác suất số con mỗi lần sinh: 1 con 88%, sinh đôi 9%, sinh ba 2.5%, sinh tư 0.5%. */
    fun rollBirthCount(r: Random = Random.Default): Int {
        val x = r.nextFloat()
        return when {
            x < 0.88f -> 1
            x < 0.97f -> 2
            x < 0.995f -> 3
            else -> 4
        }
    }
}

object GameCalendar {
    fun isLeap(y: Int) = (y % 4 == 0 && y % 100 != 0) || y % 400 == 0

    fun daysIn(y: Int, m: Int): Int = when (m) {
        2 -> if (isLeap(y)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }

    fun next(d: GameDate): GameDate = when {
        d.day < daysIn(d.year, d.month) -> d.copy(day = d.day + 1)
        d.month < 12 -> GameDate(d.year, d.month + 1, 1)
        else -> GameDate(d.year + 1, 1, 1)
    }

    fun yearsAgo(d: GameDate, years: Int) = GameDate(d.year - years, d.month, minOf(d.day, 28))
}

object Names {
    private val maleGiven = listOf("Huy", "Xuân", "Minh", "Khôi", "Nam", "Long", "Bảo", "Đạt", "Phúc", "Tuấn")
    private val femaleGiven = listOf("Xuân", "Mai", "Linh", "Hân", "Vy", "Hà", "Châu", "Yến", "An", "Thư")
    private val femalePartner = listOf("Lan", "Hoa", "Trang", "Ngọc", "Thảo", "Hương")
    private val malePartner = listOf("Hùng", "Tuấn", "Vinh", "Phong", "Dũng", "Khang")

    fun suggestions(g: Gender, r: Random = Random.Default): List<String> {
        val pool = if (g == Gender.MALE) maleGiven else femaleGiven
        return pool.shuffled(r).take(3)
    }

    fun partnerName(g: Gender, r: Random = Random.Default): String =
        (if (g == Gender.FEMALE) femalePartner else malePartner).random(r)
}
