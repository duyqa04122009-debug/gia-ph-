package com.familydynasty.game.data

import com.familydynasty.game.model.Dating
import com.familydynasty.game.model.GameDate
import com.familydynasty.game.model.GameState
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.JournalEntry
import com.familydynasty.game.model.Person
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Lưu local dạng JSON có phiên bản. Ghi file tạm rồi đổi tên để tránh hỏng dữ liệu khi app bị tắt đột ngột. */
class FamilyStore(private val dir: File) {
    private val file get() = File(dir, "save_v1.json")

    fun load(): GameState? = try {
        if (!file.exists()) null else parse(JSONObject(file.readText()))
    } catch (e: Exception) {
        null
    }

    fun save(s: GameState) {
        try {
            val tmp = File(dir, "save_v1.json.tmp")
            tmp.writeText(toJson(s).toString())
            if (!tmp.renameTo(file)) {
                file.writeText(tmp.readText())
                tmp.delete()
            }
        } catch (e: Exception) {
            // Milestone 4 sẽ thêm báo lỗi đồng bộ/lưu.
        }
    }

    fun clear() {
        file.delete()
    }

    private fun d(x: GameDate) = "${x.year}-${x.month}-${x.day}"
    private fun pd(s: String): GameDate {
        val a = s.split("-")
        return GameDate(a[0].toInt(), a[1].toInt(), a[2].toInt())
    }

    private fun JSONObject.str(k: String): String? = if (isNull(k)) null else getString(k)

    private fun toJson(s: GameState) = JSONObject().apply {
        put("version", 1)
        put("account", s.account)
        put("familyName", s.familyName)
        put("mainId", s.mainId)
        put("today", d(s.today))
        put("joined", d(s.joined))
        put("money", s.money)
        put("diamonds", s.diamonds)
        put("people", JSONArray().also { arr ->
            s.people.forEach { p ->
                arr.put(JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("gender", p.gender.name)
                    put("birth", d(p.birth))
                    put("death", p.death?.let { d(it) } ?: JSONObject.NULL)
                    put("fatherId", p.fatherId ?: JSONObject.NULL)
                    put("motherId", p.motherId ?: JSONObject.NULL)
                    put("spouseId", p.spouseId ?: JSONObject.NULL)
                    put("adopted", p.adopted)
                })
            }
        })
        put("journal", JSONArray().also { arr ->
            s.journal.forEach { e ->
                arr.put(JSONObject().apply {
                    put("d", d(e.date))
                    put("t", e.text)
                })
            }
        })
        s.dating?.let { dt ->
            put("dating", JSONObject().apply {
                put("name", dt.name)
                put("gender", dt.gender.name)
                put("age", dt.age)
                put("affection", dt.affection)
            })
        }
    }

    private fun parse(o: JSONObject): GameState {
        val arr = o.getJSONArray("people")
        val people = (0 until arr.length()).map { i ->
            val p = arr.getJSONObject(i)
            Person(
                id = p.getString("id"),
                name = p.getString("name"),
                gender = Gender.valueOf(p.getString("gender")),
                birth = pd(p.getString("birth")),
                death = p.str("death")?.let { pd(it) },
                fatherId = p.str("fatherId"),
                motherId = p.str("motherId"),
                spouseId = p.str("spouseId"),
                adopted = p.optBoolean("adopted", false),
            )
        }
        val journal = o.optJSONArray("journal")?.let { ja ->
            (0 until ja.length()).map { i ->
                val e = ja.getJSONObject(i)
                JournalEntry(pd(e.getString("d")), e.getString("t"))
            }
        } ?: emptyList()
        val dating = o.optJSONObject("dating")?.let { dj ->
            Dating(
                name = dj.getString("name"),
                gender = Gender.valueOf(dj.getString("gender")),
                age = dj.getInt("age"),
                affection = dj.getInt("affection"),
            )
        }
        return GameState(
            account = o.getString("account"),
            familyName = o.getString("familyName"),
            mainId = o.getString("mainId"),
            today = pd(o.getString("today")),
            joined = pd(o.getString("joined")),
            money = o.getLong("money"),
            diamonds = o.getLong("diamonds"),
            people = people,
            journal = journal,
            dating = dating,
        )
    }
}
