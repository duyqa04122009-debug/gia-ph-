package com.familydynasty.game.model

import kotlin.random.Random

data class JobDef(val title: String, val salary: Long, val minAge: Int = 18)

object Jobs {
    val all = listOf(
        JobDef("Nhân viên văn phòng", 180),
        JobDef("Giáo viên", 170),
        JobDef("Kỹ sư phần mềm", 260, 21),
        JobDef("Đầu bếp", 160),
        JobDef("Công nhân", 140),
        JobDef("Y tá", 190, 20),
        JobDef("Bác sĩ", 330, 26),
        JobDef("Nhân viên bán hàng", 130),
        JobDef("Nghệ sĩ tự do", 120),
        JobDef("Kế toán", 200, 21),
    )

    fun offers(age: Int, r: Random = Random.Default): List<JobDef> =
        all.filter { it.minAge <= age }.shuffled(r).take(3)
}

object SchoolRules {
    const val FIRST_AGE = 5
    const val LAST_GRADE = 12

    /** Tuổi 5..16 học lớp 1..12; ngoài khoảng đó trả về null. */
    fun gradeOf(age: Int): Int? =
        if (age in FIRST_AGE until (FIRST_AGE + LAST_GRADE)) age - FIRST_AGE + 1 else null

    fun tuition(grade: Int): Long = when {
        grade <= 5 -> 40L
        grade <= 9 -> 60L
        else -> 90L
    }

    fun rank(score: Float): String = when {
        score >= 8f -> "Giỏi"
        score >= 6.5f -> "Khá"
        else -> "Trung bình"
    }
}

object Achievements {
    val all: Map<String, String> = linkedMapOf(
        "first_job" to "Công việc đầu tiên",
        "promoted" to "Được thăng chức",
        "married" to "Kết hôn",
        "first_child" to "Làm cha/mẹ",
        "big_family" to "Đại gia đình (8 thành viên)",
        "scholar" to "Học sinh giỏi",
        "saver" to "Tích lũy 5000 xu",
        "retired" to "Nghỉ hưu êm ấm",
    )

    fun title(id: String): String = all[id] ?: id
}

object FamilyStats {
    /** Số thế hệ = độ sâu lớn nhất của cây (người không có cha mẹ trong gia phả là thế hệ 1). */
    fun generations(people: List<Person>): Int {
        val byId = people.associateBy { it.id }
        val memo = HashMap<String, Int>()
        fun depth(p: Person, guard: Int): Int {
            memo[p.id]?.let { return it }
            if (guard > 50) return 1
            val f = p.fatherId?.let { byId[it] }?.let { depth(it, guard + 1) } ?: 0
            val m = p.motherId?.let { byId[it] }?.let { depth(it, guard + 1) } ?: 0
            val d = 1 + maxOf(f, m)
            memo[p.id] = d
            return d
        }
        return people.maxOfOrNull { depth(it, 0) } ?: 0
    }
}
