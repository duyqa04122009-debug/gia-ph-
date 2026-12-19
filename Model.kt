package com.familydynasty.game.model

data class GameDate(val year: Int, val month: Int, val day: Int) : Comparable<GameDate> {
    override fun compareTo(other: GameDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })

    override fun toString(): String = "%02d/%02d/%04d".format(day, month, year)
}

enum class Gender { MALE, FEMALE }

enum class AgeStage(val label: String) {
    BABY("Em bé"), CHILD("Trẻ em"), TEEN("Thiếu niên"), ADULT("Trưởng thành"), ELDER("Cao tuổi")
}

data class Person(
    val id: String,
    val name: String,
    val gender: Gender,
    val birth: GameDate,
    val death: GameDate? = null,
    val fatherId: String? = null,
    val motherId: String? = null,
    val spouseId: String? = null,
)

data class GameState(
    val account: String,
    val familyName: String,
    val mainId: String,
    val today: GameDate,
    val joined: GameDate,
    val money: Long,
    val diamonds: Long,
    val people: List<Person>,
)

object AgeRules {
    fun ageOn(birth: GameDate, on: GameDate): Int {
        var a = on.year - birth.year
        if (on.month < birth.month || (on.month == birth.month && on.day < birth.day)) a--
        return a.coerceAtLeast(0)
    }

    fun stageOf(age: Int): AgeStage = when {
        age < 3 -> AgeStage.BABY
        age < 12 -> AgeStage.CHILD
        age < 18 -> AgeStage.TEEN
        age < 60 -> AgeStage.ADULT
        else -> AgeStage.ELDER
    }
}
