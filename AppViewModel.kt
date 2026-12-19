package com.familydynasty.game.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.familydynasty.game.data.FamilyStore
import com.familydynasty.game.model.AgeRules
import com.familydynasty.game.model.Dating
import com.familydynasty.game.model.EventChoice
import com.familydynasty.game.model.Events
import com.familydynasty.game.model.GameCalendar
import com.familydynasty.game.model.GameConfig
import com.familydynasty.game.model.GameDate
import com.familydynasty.game.model.GameEvent
import com.familydynasty.game.model.GameState
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.JournalEntry
import com.familydynasty.game.model.Names
import com.familydynasty.game.model.Person
import com.familydynasty.game.model.mainPerson
import com.familydynasty.game.model.spouseOfMain
import com.familydynasty.game.model.withLog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

sealed interface Screen {
    data object Login : Screen
    data object Create : Screen
    data object Tree : Screen
    data object Family : Screen
    data class Profile(val id: String) : Screen
}

data class KidDraft(val gender: Gender, val birth: GameDate, val suggestions: List<String>)
data class BirthDraft(val kids: List<KidDraft>, val adopted: Boolean)

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = FamilyStore(app.filesDir)

    var state by mutableStateOf(store.load())
        private set
    var screen by mutableStateOf<Screen>(if (state == null) Screen.Login else Screen.Tree)
        private set
    var pendingAccount by mutableStateOf("")
        private set

    /** 0 = tạm dừng, 1/3/5 = tốc độ. x1 = 1 ngày game mỗi giây. */
    var speed by mutableIntStateOf(1)
        private set
    var pendingEvent by mutableStateOf<GameEvent?>(null)
        private set
    var pendingBirth by mutableStateOf<BirthDraft?>(null)
        private set
    var banner by mutableStateOf<String?>(null)
        private set

    private var visible = true

    fun onAppVisible(v: Boolean) {
        visible = v
        if (!v) saveNow()
    }

    init {
        viewModelScope.launch {
            while (true) {
                val sp = speed
                if (sp > 0 && visible && screen == Screen.Tree && pendingEvent == null && pendingBirth == null && banner == null && state != null) {
                    delay(1000L / sp)
                    if (speed > 0 && visible && screen == Screen.Tree && pendingEvent == null && pendingBirth == null && banner == null) advanceDay()
                } else {
                    delay(200)
                }
            }
        }
    }

    private fun update(s: GameState, save: Boolean = true) {
        state = s
        if (save) store.save(s)
    }

    fun saveNow() {
        state?.let { store.save(it) }
    }

    private fun newId() = UUID.randomUUID().toString()

    // ---------- Thời gian ----------
    fun changeSpeed(v: Int) {
        speed = v
    }

    private fun advanceDay() {
        val s = state ?: return
        val nd = GameCalendar.next(s.today)
        val logs = mutableListOf<JournalEntry>()
        s.people.forEach { p ->
            if (p.death == null && p.birth.month == nd.month && p.birth.day == nd.day && nd.year > p.birth.year) {
                logs += JournalEntry(nd, "🎂 ${p.name} tròn ${AgeRules.ageOn(p.birth, nd)} tuổi")
            }
        }
        var cur = s.copy(
            today = nd,
            journal = (s.journal + logs).takeLast(GameConfig.MAX_JOURNAL),
        )
        val monthStart = nd.day == 1
        var save = monthStart || logs.isNotEmpty()
        if (monthStart) {
            val life = rollLifeEvent(cur)
            if (life != null) {
                cur = life
                save = true
            } else if (Random.nextFloat() < 0.5f) {
                pendingEvent = Events.pick()
            }
        }
        update(cur, save)
    }

    fun resolveEvent(c: EventChoice) {
        val s = state ?: return
        if (pendingEvent == null) return
        val money = (s.money + c.moneyDelta).coerceAtLeast(0)
        update(s.copy(money = money).withLog(c.log))
        pendingEvent = null
    }

    // ---------- Đăng nhập / tạo nhân vật ----------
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
            ).withLog("🌟 Bắt đầu hành trình của dòng họ ${familyName.trim()}")
        )
        speed = 1
        screen = Screen.Tree
    }

    // ---------- Sự kiện đời sống tự động ----------
    private fun rollLifeEvent(s: GameState): GameState? {
        val me = s.mainPerson()
        val sp = s.spouseOfMain()
        val myAge = AgeRules.ageOn(me.birth, s.today)
        val r = Random.nextFloat()
        if (sp == null) {
            if (myAge >= GameConfig.MARRIAGE_MIN_AGE && r < GameConfig.MARRY_CHANCE) return autoMarry(s, me, myAge)
        } else {
            if (r < GameConfig.DIVORCE_CHANCE) return autoDivorce(s, me, sp)
            if (r < GameConfig.DIVORCE_CHANCE + GameConfig.BIRTH_CHANCE) return autoBirth(s, me, sp)
        }
        if (myAge >= 22 && s.money >= GameConfig.ADOPT_COST && Random.nextFloat() < GameConfig.ADOPT_CHANCE) {
            return autoAdopt(s)
        }
        return null
    }

    private fun autoMarry(s: GameState, me: Person, myAge: Int): GameState {
        val g = if (me.gender == Gender.MALE) Gender.FEMALE else Gender.MALE
        val age = maxOf(18, myAge + Random.nextInt(-3, 4))
        val name = Names.partnerName(g)
        val options = GameConfig.venues.filter { s.money >= GameConfig.RING_COST + it.cost }
        val venueName: String
        val cost: Long
        if (options.isEmpty()) {
            venueName = "nhà (đám cưới giản dị)"
            cost = 0L
        } else {
            val v = options.random()
            venueName = v.name
            cost = GameConfig.RING_COST + v.cost
        }
        val sp = Person(
            id = newId(), name = name, gender = g,
            birth = GameCalendar.yearsAgo(s.today, age), spouseId = me.id,
        )
        val people = s.people.map { if (it.id == me.id) it.copy(spouseId = sp.id) else it } + sp
        val text = "💍 Bạn kết hôn với $name tại $venueName"
        banner = text
        return s.copy(money = s.money - cost, people = people).withLog(text)
    }

    private fun autoDivorce(s: GameState, me: Person, sp: Person): GameState {
        val people = s.people.map { if (it.id == me.id || it.id == sp.id) it.copy(spouseId = null) else it }
        val text = "💔 Bạn và ${sp.name} ly hôn"
        banner = text
        return s.copy(people = people).withLog(text)
    }

    private fun autoBirth(s: GameState, me: Person, sp: Person): GameState? {
        val mother = if (me.gender == Gender.FEMALE) me else sp
        if (AgeRules.ageOn(mother.birth, s.today) > GameConfig.MAX_MOTHER_AGE) return null
        val kidsCount = s.people.count { k ->
            !k.adopted && (k.fatherId == me.id || k.fatherId == sp.id) && (k.motherId == me.id || k.motherId == sp.id)
        }
        if (kidsCount >= GameConfig.MAX_KIDS) return null
        val n = GameConfig.rollBirthCount()
        val kids = List(n) {
            val g = if (Random.nextBoolean()) Gender.MALE else Gender.FEMALE
            KidDraft(g, s.today, Names.suggestions(g))
        }
        pendingBirth = BirthDraft(kids, adopted = false)
        return s.copy(money = (s.money - GameConfig.BIRTH_COST).coerceAtLeast(0))
    }

    private fun autoAdopt(s: GameState): GameState {
        val g = if (Random.nextBoolean()) Gender.MALE else Gender.FEMALE
        val birth = GameCalendar.yearsAgo(s.today, Random.nextInt(0, 6))
        pendingBirth = BirthDraft(listOf(KidDraft(g, birth, Names.suggestions(g))), adopted = true)
        return s.copy(money = s.money - GameConfig.ADOPT_COST)
    }

    fun confirmBirth(names: List<String>) {
        val s = state ?: return
        val draft = pendingBirth ?: return
        val me = s.mainPerson()
        val sp = s.spouseOfMain()
        val fatherId: String?
        val motherId: String?
        if (me.gender == Gender.MALE) {
            fatherId = me.id
            motherId = sp?.id
        } else {
            fatherId = sp?.id
            motherId = me.id
        }
        val kids = draft.kids.mapIndexed { i, k ->
            val typed = names.getOrNull(i)?.trim()
            val name = if (typed.isNullOrEmpty()) k.suggestions.first() else typed
            Person(
                id = newId(), name = name, gender = k.gender, birth = k.birth,
                fatherId = fatherId, motherId = motherId, adopted = draft.adopted,
            )
        }
        val list = kids.joinToString { it.name }
        val text = when {
            draft.adopted -> "👶 Gia đình nhận con nuôi: $list"
            kids.size == 1 -> "👶 Em bé chào đời: $list"
            kids.size == 2 -> "👶 Sinh đôi: $list"
            kids.size == 3 -> "👶 Sinh ba: $list"
            else -> "👶 Sinh tư: $list"
        }
        update(s.copy(people = s.people + kids).withLog(text))
        pendingBirth = null
        banner = text
    }

    fun dismissBanner() {
        banner = null
    }

    // ---------- Điều hướng ----------
    fun openProfile(id: String) { screen = Screen.Profile(id) }
    fun openFamily() { screen = Screen.Family }
    fun back() { screen = Screen.Tree }
    fun logout() { screen = Screen.Login }

    fun resetAll() {
        store.clear()
        state = null
        speed = 1
        pendingEvent = null
        pendingBirth = null
        banner = null
        screen = Screen.Login
    }
}
