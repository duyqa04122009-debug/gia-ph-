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

    val venues = listOf(
        Venue("Nhà hàng gia đình", 300L, "Ấm cúng, khoảng 30 khách"),
        Venue("Sảnh tiệc Hoàng Gia", 800L, "Sang trọng, khoảng 150 khách"),
        Venue("Lễ cưới bên bờ biển", 1500L, "Lãng mạn, hoàng hôn trên biển"),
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
    private val maleGiven = listOf("Gia Bảo", "Minh Khôi", "Đức Anh", "Quốc Huy", "Tuấn Kiệt", "Bảo Long", "Hoàng Nam", "Thành Đạt")
    private val femaleGiven = listOf("Ngọc Anh", "Bảo Châu", "Minh Thư", "Khánh Linh", "Thu Hà", "Gia Hân", "Phương Vy", "Hải Yến")
    private val surnames = listOf("Nguyễn", "Trần", "Lê", "Phạm", "Võ", "Đặng")
    private val femalePartner = listOf("Thị Lan", "Thị Hoa", "Thu Trang", "Mỹ Linh", "Ngọc Mai")
    private val malePartner = listOf("Văn Hùng", "Minh Tuấn", "Quang Vinh", "Đình Phong")

    fun suggestions(family: String, g: Gender, r: Random = Random.Default): List<String> {
        val pool = if (g == Gender.MALE) maleGiven else femaleGiven
        return pool.shuffled(r).take(3).map { "$family $it" }
    }

    fun partnerName(g: Gender, r: Random = Random.Default): String {
        val given = if (g == Gender.FEMALE) femalePartner else malePartner
        return "${surnames.random(r)} ${given.random(r)}"
    }
}
