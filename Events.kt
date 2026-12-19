package com.familydynasty.game.model

import kotlin.random.Random

data class EventChoice(val label: String, val moneyDelta: Long, val log: String)
data class GameEvent(val title: String, val text: String, val choices: List<EventChoice>)

/** Sự kiện ngẫu nhiên hằng tháng (nhẹ nhàng). Sẽ mở rộng và đưa lên Firebase ở các milestone sau. */
object Events {
    val all = listOf(
        GameEvent(
            "Cuối tuần đi siêu thị", "Tủ lạnh sắp hết đồ. Bạn muốn làm gì?",
            listOf(
                EventChoice("Đi mua sắm (−80)", -80, "🛒 Đi siêu thị mua đồ cho cả nhà"),
                EventChoice("Ở nhà nghỉ ngơi", 0, "🏠 Cuối tuần ở nhà nghỉ ngơi"),
            ),
        ),
        GameEvent(
            "Rạp chiếu phim", "Có một bộ phim gia đình mới ra rạp.",
            listOf(
                EventChoice("Đi xem phim (−60)", -60, "🎬 Cả nhà đi xem phim"),
                EventChoice("Xem ở nhà", 0, "📺 Xem phim ở nhà"),
            ),
        ),
        GameEvent(
            "Chiều đẹp trời", "Thời tiết rất đẹp, công viên gần nhà đông vui.",
            listOf(
                EventChoice("Đi dạo công viên", 0, "🌳 Dạo công viên buổi chiều"),
                EventChoice("Ăn nhà hàng (−100)", -100, "🍜 Ăn tối ở nhà hàng"),
            ),
        ),
        GameEvent(
            "Tiền thưởng nhỏ", "Công việc tự do của bạn được khách hàng gửi thêm tiền cảm ơn.",
            listOf(EventChoice("Nhận (+150)", 150, "💰 Nhận tiền thưởng nhỏ")),
        ),
        GameEvent(
            "Họp mặt gia đình", "Họ hàng muốn tổ chức một bữa cơm sum họp.",
            listOf(
                EventChoice("Tổ chức tiệc (−120)", -120, "🍲 Tổ chức bữa cơm sum họp"),
                EventChoice("Gọi điện hỏi thăm", 0, "📞 Gọi điện hỏi thăm họ hàng"),
            ),
        ),
        GameEvent(
            "Hoàn tiền", "Một khoản hoàn tiền dịch vụ bất ngờ được chuyển vào tài khoản.",
            listOf(EventChoice("Nhận (+100)", 100, "💵 Nhận khoản hoàn tiền")),
        ),
        GameEvent(
            "Hàng xóm mới", "Nhà bên cạnh có người mới chuyển đến.",
            listOf(
                EventChoice("Mang quà chào hỏi (−40)", -40, "🎁 Chào hỏi hàng xóm mới"),
                EventChoice("Chào hỏi đơn giản", 0, "👋 Chào hỏi hàng xóm mới"),
            ),
        ),
    )

    fun pick(r: Random = Random.Default): GameEvent = all.random(r)
}
