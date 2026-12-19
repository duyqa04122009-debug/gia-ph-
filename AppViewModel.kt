package com.familydynasty.game.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.familydynasty.game.data.FamilyStore
import com.familydynasty.game.model.GameDate
import com.familydynasty.game.model.GameState
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.Person
import java.util.UUID

sealed interface Screen {
    data object Login : Screen
    data object Create : Screen
    data object Tree : Screen
    data class Profile(val id: String) : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = FamilyStore(app.filesDir)

    var state by mutableStateOf(store.load())
        private set
    var screen by mutableStateOf<Screen>(if (state == null) Screen.Login else Screen.Tree)
        private set
    var pendingAccount by mutableStateOf("")
        private set

    private fun update(s: GameState) {
        state = s
        store.save(s)
    }

    private fun newId() = UUID.randomUUID().toString()

    fun continueFromLogin(email: String) {
        pendingAccount = email.trim().ifEmpty { "khach" }
        screen = if (state == null) Screen.Create else Screen.Tree
    }

    fun createCharacter(name: String, familyName: String, gender: Gender) {
        val start = GameDate(2026, 1, 1)
        val me = Person(newId(), name.trim(), gender, GameDate(2006, 1, 1))
        update(
            GameState(
                account = pendingAccount.ifEmpty { "khach" },
                familyName = familyName.trim(),
                mainId = me.id,
                today = start,
                joined = start,
                money = 1000,
                diamonds = 0,
                people = listOf(me),
            )
        )
        screen = Screen.Tree
    }

    /** Dữ liệu mẫu để thử cây nhiều thế hệ (sẽ thay bằng cơ chế sinh/cưới thật ở Milestone 2). */
    fun addDemoFamily() {
        val s = state ?: return
        if (s.people.size > 1) return
        val me = s.people.first { it.id == s.mainId }
        val fam = s.familyName
        val dad = Person(newId(), "Ông $fam Văn Nam", Gender.MALE, GameDate(1978, 3, 12))
        val mom = Person(newId(), "Bà Lê Thị Hoa", Gender.FEMALE, GameDate(1980, 7, 2))
        val sis = Person(newId(), "$fam Thị Mai", Gender.FEMALE, GameDate(2009, 5, 20),
            fatherId = dad.id, motherId = mom.id)
        val spouse = Person(newId(), "Trần Thị Lan", Gender.FEMALE, GameDate(2006, 9, 9))
        val kid = Person(newId(), "$fam Gia Bảo", Gender.MALE, GameDate(2026, 1, 1),
            fatherId = me.id, motherId = spouse.id)
        val dad2 = dad.copy(spouseId = mom.id)
        val mom2 = mom.copy(spouseId = dad.id)
        val me2 = me.copy(fatherId = dad.id, motherId = mom.id, spouseId = spouse.id)
        val spouse2 = spouse.copy(spouseId = me.id)
        update(s.copy(people = listOf(dad2, mom2, me2, sis, spouse2, kid)))
    }

    fun openProfile(id: String) { screen = Screen.Profile(id) }
    fun back() { screen = Screen.Tree }
    fun logout() { screen = Screen.Login }

    fun resetAll() {
        store.clear()
        state = null
        screen = Screen.Login
    }
}
