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
    val adopted: Boolean = false,
    val job: String? = null,
    val salary: Long = 0L,
    val gpa: Float = 0f,
    val retired: Boolean = false,
)

data class JournalEntry(val date: GameDate, val text: String)

data class LedgerEntry(val date: GameDate, val text: String, val amount: Long)

/** Người đang trong giai đoạn tìm hiểu (chưa vào cây gia phả cho tới khi cưới). */
data class Dating(val name: String, val gender: Gender, val age: Int, val affection: Int)

data class GameState(
    val account: String,
    val familyName: String,
    val mainId: String,
    val today: GameDate,
    val joined: GameDate,
    val money: Long,
    val diamonds: Long,
    val people: List<Person>,
    val journal: List<JournalEntry> = emptyList(),
    val dating: Dating? = null,
    val ledger: List<LedgerEntry> = emptyList(),
    val achievements: List<String> = emptyList(),
)

fun GameState.mainPerson(): Person = people.first { it.id == mainId }

fun GameState.spouseOfMain(): Person? {
    val sid = mainPerson().spouseId ?: return null
    return people.firstOrNull { it.id == sid }
}

fun GameState.withLog(text: String): GameState =
    copy(journal = (journal + JournalEntry(today, text)).takeLast(GameConfig.MAX_JOURNAL))

/** Thay đổi tiền có ghi sổ thu chi. Không cho tiền âm: số tiền trừ tối đa bằng số đang có. */
fun GameState.addMoney(delta: Long, reason: String): GameState {
    val actual = if (delta < 0) -minOf(-delta, money) else delta
    if (actual == 0L) return this
    return copy(
        money = money + actual,
        ledger = (ledger + LedgerEntry(today, reason, actual)).takeLast(GameConfig.MAX_LEDGER),
    )
}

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
