package com.familydynasty.game.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.familydynasty.game.data.FamilyStore
import com.familydynasty.game.model.Achievements
import com.familydynasty.game.model.AgeRules
import com.familydynasty.game.model.EventChoice
import com.familydynasty.game.model.Events
import com.familydynasty.game.model.GameCalendar
import com.familydynasty.game.model.GameConfig
import com.familydynasty.game.model.GameDate
import com.familydynasty.game.model.GameEvent
import com.familydynasty.game.model.GameState
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.JobDef
import com.familydynasty.game.model.Jobs
import com.familydynasty.game.model.JournalEntry
import com.familydynasty.game.model.Names
import com.familydynasty.game.model.Person
import com.familydynasty.game.model.SchoolRules
import com.familydynasty.game.model.addMoney
import com.familydynasty.game.model.mainPerson
import com.familydynasty.game.model.spouseOfMain
import com.familydynasty.game.model.withLog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

sealed interface Screen {
    data object Login : Screen
    data object Create : Screen
    data object Tree : Screen
    data object Family : Screen
    data object Stats : Screen
    data class Profile(val id: String) : Screen
}

data class KidDraft(val gender: Gender, val birth: GameDate, val suggestions: List<String>)
data class BirthDraft(val kids: List<KidDraft>, val adopted: Boolean)
data class WeddingDraft(val name: String, val gender: Gender, val age: Int)
data class JobOffer(val options: List<JobDef>, val reason: String)

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = FamilyStore(app.filesDir)

    var state by mutableStateOf(store.load())
        private set
    var screen by mutableStateOf<Screen>(if (state == null) Screen.Login else Screen.Tree)
        private set
    var pendingAccount by mutableStateOf("")
        private set

    /** 0 = tạm dừng, 1/3/5/10 = tốc độ. x1 = 1 ngày game mỗi giây. */
    var speed by mutableIntStateOf(1)
        private set
    var pendingEvent by mutableStateOf<GameEvent?>(null)
        private set
    var pendingBirth by mutableStateOf<BirthDraft?>(null)
        private set
    var pendingWedding by mutableStateOf<WeddingDraft?>(null)
        private set
    var pendingJob by mutableStateOf<JobOffer?>(null)
        private set
    var banner by mutableStateOf<String?>(null)
        private set

    private var visible = true
    private var jobSnooze = 0

    fun onAppVisible(v: Boolean) {
        visible = v
        if (!v) saveNow()
    }

    private fun canRun(): Boolean =
        visible && screen == Screen.Tree && state != null &&
            pendingEvent == null && pendingBirth == null && pendingWedding == null &&
            pendingJob == null && banner == null

    init {
        viewModelScope.launch {
            while (true) {
                val sp = speed
                if (sp > 0 && canRun()) {
                    delay(1000L / sp)
                    if (speed > 0 && canRun()) advanceDay()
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
        var save = logs.isNotEmpty()
        if (nd.day == 1) {
            save = true
            cur = payIncome(cur)
            cur = schoolMonth(cur)
            cur = retireAndHire(cur)
            val life = rollLifeEvent(cur)
            if (life != null) {
                cur = life
            } else {
                val career = rollCareerEvent(cur)
                if (career != null) {
                    cur = career
                } else if (Random.nextFloat() < 0.5f) {
                    pendingEvent = Events.pick()
                }
            }
            cur = checkAchievements(cur)
        }
        update(cur, save)
    }

    fun resolveEvent(c: EventChoice) {
        val s = state ?: return
        val ev = pendingEvent ?: return
        update(s.addMoney(c.moneyDelta, ev.title).withLog(c.log))
        pendingEvent = null
    }

    // ---------- Thu nhập, học tập, nghề nghiệp ----------
    private fun payIncome(s: GameState): GameState {
        var cur = s
        listOfNotNull(s.mainPerson(), s.spouseOfMain()).forEach { p ->
            if (p.salary > 0) {
                cur = cur.addMoney(p.salary, (if (p.retired) "Lương hưu " else "Lương ") + p.name)
            }
        }
        return cur
    }

    private fun schoolMonth(s: GameState): GameState {
        val month = s.today.month
        if (month != 9 && month != 6) return s
        var cur = s
        val students = s.people.filter {
            it.death == null && SchoolRules.gradeOf(AgeRules.ageOn(it.birth, s.today)) != null
        }
        if (month == 9) {
            students.forEach { p ->
                val g = SchoolRules.gradeOf(AgeRules.ageOn(p.birth, s.today)) ?: return@forEach
                cur = cur.addMoney(-SchoolRules.tuition(g), "Học phí ${p.name} (lớp $g)")
                    .withLog("📚 ${p.name} vào lớp $g")
            }
        } else {
            val updated = HashMap<String, Float>()
            students.forEach { p ->
                val g = SchoolRules.gradeOf(AgeRules.ageOn(p.birth, s.today)) ?: return@forEach
                val score = ((5f + Random.nextFloat() * 4.8f) * 10f).roundToInt() / 10f
                val avg = if (p.gpa <= 0f) score else ((p.gpa + score) / 2f * 10f).roundToInt() / 10f
                updated[p.id] = avg
                var text = "🏫 ${p.name} (lớp $g): học lực ${SchoolRules.rank(score)}, điểm $score"
                if (g == SchoolRules.LAST_GRADE) text += " — tốt nghiệp THPT 🎓"
                cur = cur.withLog(text)
            }
            cur = cur.copy(people = cur.people.map { p -> updated[p.id]?.let { p.copy(gpa = it) } ?: p })
        }
        return cur
    }

    private fun retireAndHire(s: GameState): GameState {
        var cur = s
        val people = s.people.map { p ->
            val age = AgeRules.ageOn(p.birth, s.today)
            when {
                p.death != null -> p
                p.job != null && !p.retired && age >= 60 -> {
                    cur = cur.withLog("🌅 ${p.name} nghỉ hưu, lương hưu 🪙 ${p.salary / 2}/tháng")
                    p.copy(retired = true, salary = p.salary / 2)
                }
                p.job == null && !p.retired && p.id != s.mainId && age in 18..59 -> {
                    val d = Jobs.offers(age).firstOrNull()
                    if (d != null) {
                        cur = cur.withLog("💼 ${p.name} bắt đầu làm ${d.title}")
                        p.copy(job = d.title, salary = d.salary)
                    } else {
                        p
                    }
                }
                else -> p
            }
        }
        return cur.copy(people = people)
    }

    private fun rollCareerEvent(s: GameState): GameState? {
        val me = s.mainPerson()
        val age = AgeRules.ageOn(me.birth, s.today)
        if (age !in 18..59 || me.retired) return null
        if (me.job == null) {
            if (jobSnooze > 0) {
                jobSnooze--
                return null
            }
            pendingJob = JobOffer(Jobs.offers(age), "Bạn đang tìm việc làm. Hãy chọn một công việc:")
            return s
        }
        val r = Random.nextFloat()
        if (r < 0.008f) {
            val people = s.people.map { if (it.id == me.id) it.copy(job = null, salary = 0L) else it }
            val text = "💼 Công ty cắt giảm nhân sự, bạn mất việc. Hãy tìm việc mới nhé!"
            banner = text
            return s.copy(people = people).withLog(text)
        }
        if (r < 0.033f) {
            val newSalary = me.salary * 115 / 100
            val people = s.people.map { if (it.id == me.id) it.copy(salary = newSalary) else it }
            val text = "🏅 Bạn được thăng chức! Lương tăng lên 🪙 $newSalary/tháng"
            banner = text
            return grant(s.copy(people = people).withLog(text), "promoted")
        }
        return null
    }

    fun chooseJob(def: JobDef?) {
        val s = state ?: return
        if (pendingJob == null) return
        pendingJob = null
        if (def == null) {
            jobSnooze = 3
            return
        }
        val me = s.mainPerson()
        val people = s.people.map { if (it.id == me.id) it.copy(job = def.title, salary = def.salary) else it }
        update(checkAchievements(s.copy(people = people).withLog("💼 Bạn bắt đầu làm ${def.title}, lương 🪙 ${def.salary}/tháng")))
    }

    private fun grant(s: GameState, id: String): GameState =
        if (id in s.achievements) s
        else s.copy(achievements = s.achievements + id).withLog("🏆 Thành tựu: ${Achievements.title(id)}")

    private fun checkAchievements(s: GameState): GameState {
        var cur = s
        val me = s.mainPerson()
        if (me.job != null) cur = grant(cur, "first_job")
        if (s.spouseOfMain() != null) cur = grant(cur, "married")
        if (s.people.any { it.fatherId == me.id || it.motherId == me.id }) cur = grant(cur, "first_child")
        if (s.people.size >= 8) cur = grant(cur, "big_family")
        if (s.money >= 5000) cur = grant(cur, "saver")
        if (s.people.any { it.gpa >= 8f }) cur = grant(cur, "scholar")
        if (s.people.any { it.retired }) cur = grant(cur, "retired")
        return cur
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
        jobSnooze = 0
        screen = Screen.Tree
    }

    // ---------- Sự kiện đời sống tự động ----------
    private fun rollLifeEvent(s: GameState): GameState? {
        val me = s.mainPerson()
        val sp = s.spouseOfMain()
        val myAge = AgeRules.ageOn(me.birth, s.today)
        val r = Random.nextFloat()
        if (sp == null) {
            if (myAge >= GameConfig.MARRIAGE_MIN_AGE && r < GameConfig.MARRY_CHANCE) return proposeWedding(s, me, myAge)
        } else {
            if (r < GameConfig.DIVORCE_CHANCE) return autoDivorce(s, me, sp)
            if (r < GameConfig.DIVORCE_CHANCE + GameConfig.BIRTH_CHANCE) return autoBirth(s, me, sp)
        }
        if (myAge >= 22 && s.money >= GameConfig.ADOPT_COST && Random.nextFloat() < GameConfig.ADOPT_CHANCE) {
            return autoAdopt(s)
        }
        return null
    }

    /** Có người ấy xuất hiện: hiện bảng để người chơi tự chọn địa điểm cưới. */
    private fun proposeWedding(s: GameState, me: Person, myAge: Int): GameState {
        val g = if (me.gender == Gender.MALE) Gender.FEMALE else Gender.MALE
        val age = maxOf(18, myAge + Random.nextInt(-3, 4))
        pendingWedding = WeddingDraft(Names.partnerName(g), g, age)
        return s
    }

    /** index 0..2 = địa điểm trong GameConfig.venues, -1 = cưới giản dị tại nhà (miễn phí). */
    fun chooseVenue(index: Int) {
        val s = state ?: return
        val w = pendingWedding ?: return
        val venue = GameConfig.venues.getOrNull(index)
        val cost = if (venue == null) 0L else GameConfig.RING_COST + venue.cost
        if (cost > s.money) return
        val venueName = venue?.name ?: "nhà (đám cưới giản dị)"
        val me = s.mainPerson()
        val job = Jobs.offers(w.age).firstOrNull()
        val sp = Person(
            id = newId(), name = w.name, gender = w.gender,
            birth = GameCalendar.yearsAgo(s.today, w.age), spouseId = me.id,
            job = job?.title, salary = job?.salary ?: 0L,
        )
        val people = s.people.map { if (it.id == me.id) it.copy(spouseId = sp.id) else it } + sp
        val text = "💍 Bạn kết hôn với ${w.name} tại $venueName"
        pendingWedding = null
        banner = text
        update(checkAchievements(s.copy(people = people).addMoney(-cost, "Đám cưới: $venueName").withLog(text)))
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
        return s.addMoney(-GameConfig.BIRTH_COST, "Chi phí sinh con")
    }

    private fun autoAdopt(s: GameState): GameState {
        val g = if (Random.nextBoolean()) Gender.MALE else Gender.FEMALE
        val birth = GameCalendar.yearsAgo(s.today, Random.nextInt(0, 6))
        pendingBirth = BirthDraft(listOf(KidDraft(g, birth, Names.suggestions(g))), adopted = true)
        return s.addMoney(-GameConfig.ADOPT_COST, "Nhận con nuôi")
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
        update(checkAchievements(s.copy(people = s.people + kids).withLog(text)))
        pendingBirth = null
        banner = text
    }

    fun dismissBanner() {
        banner = null
    }

    // ---------- Điều hướng ----------
    fun openProfile(id: String) { screen = Screen.Profile(id) }
    fun openFamily() { screen = Screen.Family }
    fun openStats() { screen = Screen.Stats }
    fun back() { screen = Screen.Tree }
    fun logout() { screen = Screen.Login }

    fun resetAll() {
        store.clear()
        state = null
        speed = 1
        jobSnooze = 0
        pendingEvent = null
        pendingBirth = null
        pendingWedding = null
        pendingJob = null
        banner = null
        screen = Screen.Login
    }
}
