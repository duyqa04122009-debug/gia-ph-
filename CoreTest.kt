package com.familydynasty.game

import com.familydynasty.game.model.AgeRules
import com.familydynasty.game.model.AgeStage
import com.familydynasty.game.model.GameDate
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.Person
import com.familydynasty.game.model.TreeLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
