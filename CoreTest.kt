package com.familydynasty.game

import com.familydynasty.game.model.AgeRules
import com.familydynasty.game.model.FamilyStats
import com.familydynasty.game.model.GameState
import com.familydynasty.game.model.Jobs
import com.familydynasty.game.model.SchoolRules
import com.familydynasty.game.model.addMoney
import com.familydynasty.game.model.AgeStage
import com.familydynasty.game.model.GameCalendar
import com.familydynasty.game.model.GameConfig
import com.familydynasty.game.model.GameDate
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.Person
import com.familydynasty.game.model.TreeLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CoreTest {
    @Test fun ageBeforeAndAfterBirthday() {
        val b = GameDate(2006, 6, 15)
        assertEquals(19, AgeRules.ageOn(b, GameDate(2026, 6, 14)))
        assertEquals(20, AgeRules.ageOn(b, GameDate(2026, 6, 15)))
    }

    @Test fun stages() {
        assertEquals(AgeStage.BABY, AgeRules.stageOf(0))
        assertEquals(AgeStage.CHILD, AgeRules.stageOf(5))
        assertEquals(AgeStage.TEEN, AgeRules.stageOf(15))
        assertEquals(AgeStage.ADULT, AgeRules.stageOf(20))
        assertEquals(AgeStage.ELDER, AgeRules.stageOf(60))
    }

    @Test fun calendarRollsOver() {
        assertEquals(GameDate(2026, 2, 1), GameCalendar.next(GameDate(2026, 1, 31)))
        assertEquals(GameDate(2028, 2, 29), GameCalendar.next(GameDate(2028, 2, 28)))
        assertEquals(GameDate(2027, 3, 1), GameCalendar.next(GameDate(2027, 2, 28)))
        assertEquals(GameDate(2027, 1, 1), GameCalendar.next(GameDate(2026, 12, 31)))
    }

    @Test fun birthCountDistribution() {
        val r = Random(42)
        val rolls = List(10000) { GameConfig.rollBirthCount(r) }
        assertTrue(rolls.all { it in 1..4 })
        assertTrue(rolls.count { it == 1 } > 8000)
        assertTrue(rolls.any { it >= 2 })
    }

    @Test fun schoolGradesAndRanks() {
        assertEquals(null, SchoolRules.gradeOf(4))
        assertEquals(1, SchoolRules.gradeOf(5))
        assertEquals(12, SchoolRules.gradeOf(16))
        assertEquals(null, SchoolRules.gradeOf(17))
        assertEquals("Giỏi", SchoolRules.rank(8.5f))
        assertEquals("Khá", SchoolRules.rank(7f))
        assertEquals("Trung bình", SchoolRules.rank(5.5f))
    }

    @Test fun moneyNeverGoesNegativeAndIsLogged() {
        val me = Person("a", "A", Gender.MALE, GameDate(2006, 1, 1))
        val st = GameState("x", "F", "a", GameDate(2026, 1, 1), GameDate(2026, 1, 1), 100L, 0L, listOf(me))
        val after = st.addMoney(-150L, "test")
        assertEquals(0L, after.money)
        assertEquals(-100L, after.ledger.last().amount)
        assertEquals(st, st.addMoney(0L, "none"))
    }

    @Test fun jobOffersRespectAge() {
        val offers = Jobs.offers(18)
        assertTrue(offers.size in 1..3)
        assertTrue(offers.all { it.minAge <= 18 })
    }

    @Test fun generationsCount() {
        val g1 = Person("g1", "Ong", Gender.MALE, GameDate(1950, 1, 1))
        val g2 = Person("g2", "Cha", Gender.MALE, GameDate(1980, 1, 1), fatherId = "g1")
        val g3 = Person("g3", "Con", Gender.MALE, GameDate(2010, 1, 1), fatherId = "g2")
        assertEquals(3, FamilyStats.generations(listOf(g3, g1, g2)))
    }

    @Test fun coupleAndChildLayout() {
        val dad = Person("d", "Dad", Gender.MALE, GameDate(1980, 1, 1), spouseId = "m")
        val mom = Person("m", "Mom", Gender.FEMALE, GameDate(1982, 1, 1), spouseId = "d")
        val kid = Person("k", "Kid", Gender.MALE, GameDate(2010, 1, 1), fatherId = "d", motherId = "m")
        val pos = TreeLayout.compute(listOf(kid, mom, dad))
        assertEquals(3, pos.size)
        assertTrue(pos["d"]!!.x < pos["m"]!!.x)
        assertEquals((pos["d"]!!.x + pos["m"]!!.x) / 2f, pos["k"]!!.x, 0.01f)
        assertEquals(pos["d"]!!.y + TreeLayout.GEN_H, pos["k"]!!.y, 0.01f)
    }

    @Test fun marriedInSpouseStaysOnSameGeneration() {
        val dad = Person("d", "Dad", Gender.MALE, GameDate(1950, 1, 1), spouseId = "m")
        val mom = Person("m", "Mom", Gender.FEMALE, GameDate(1952, 1, 1), spouseId = "d")
        val son = Person("s", "Son", Gender.MALE, GameDate(1980, 1, 1), fatherId = "d", motherId = "m", spouseId = "w")
        val wife = Person("w", "Wife", Gender.FEMALE, GameDate(1981, 1, 1), spouseId = "s")
        val pos = TreeLayout.compute(listOf(dad, mom, son, wife))
        assertEquals(4, pos.size)
        assertEquals(pos["s"]!!.y, pos["w"]!!.y, 0.01f)
    }
}
