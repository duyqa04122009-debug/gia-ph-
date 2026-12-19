package com.familydynasty.game.model

data class Pt(val x: Float, val y: Float)

/** Bố cục cây gia phả: mỗi cặp vợ chồng là một "đơn vị", con cái nằm dưới và căn giữa. */
object TreeLayout {
    const val UNIT = 170f
    const val GEN_H = 230f
    const val RADIUS = 52f

    fun compute(people: List<Person>): Map<String, Pt> {
        val byId = people.associateBy { it.id }
        val result = LinkedHashMap<String, Pt>()
        val memo = HashMap<String, Float>()

        fun spouseOf(p: Person): Person? = p.spouseId?.let { byId[it] }
        fun hasParents(p: Person) = p.fatherId != null || p.motherId != null

        fun childrenOf(p: Person): List<Person> {
            val ids = listOfNotNull(p.id, p.spouseId).toSet()
            return people.filter { c ->
                (c.fatherId != null && c.fatherId in ids) || (c.motherId != null && c.motherId in ids)
            }.sortedBy { it.birth }
        }

        fun measure(p: Person, depth: Int): Float {
            memo[p.id]?.let { return it }
            val unitW = if (spouseOf(p) != null) 2 * UNIT else UNIT
            val kidsW = if (depth > 30) 0f else childrenOf(p).sumOf { measure(it, depth + 1).toDouble() }.toFloat()
            val w = maxOf(unitW, kidsW)
            memo[p.id] = w
            return w
        }

        fun place(p: Person, x0: Float, gen: Int, depth: Int) {
            if (p.id in result || depth > 30) return
            val total = measure(p, 0)
            val kids = childrenOf(p)
            val kidsW = kids.sumOf { measure(it, 0).toDouble() }.toFloat()
            val center = x0 + total / 2f
            val y = gen * GEN_H
            val sp = spouseOf(p)
            if (sp == null) {
                result[p.id] = Pt(center, y)
            } else {
                val left = if (p.gender == Gender.FEMALE && sp.gender == Gender.MALE) sp else p
                val right = if (left === p) sp else p
                result[left.id] = Pt(center - UNIT / 2f, y)
                result[right.id] = Pt(center + UNIT / 2f, y)
            }
            var cx = x0 + (total - kidsW) / 2f
            for (k in kids) {
                place(k, cx, gen + 1, depth + 1)
                cx += measure(k, 0)
            }
        }

        var x = 0f
        val roots = people.filter { p ->
            !hasParents(p) && (spouseOf(p)?.let { !hasParents(it) } ?: true)
        }
        for (r in roots) {
            if (r.id in result) continue
            place(r, x, 0, 0)
            x += measure(r, 0)
        }
        // Dữ liệu lệch (không có gốc): đặt phần còn lại thành gốc riêng để không mất nhân vật.
        for (p in people) {
            if (p.id in result) continue
            place(p, x, 0, 0)
            x += measure(p, 0)
        }
        return result
    }
}
