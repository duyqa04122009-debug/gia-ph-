package com.familydynasty.game.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import com.familydynasty.game.model.AgeRules
import com.familydynasty.game.model.AgeStage
import com.familydynasty.game.model.GameDate
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.Person
import com.familydynasty.game.ui.theme.Gold
import com.familydynasty.game.ui.theme.Navy

/** Chân dung tạm bằng code, đổi theo giai đoạn tuổi. TODO Milestone 7: thay bằng bộ ảnh vẽ tay. */
fun DrawScope.drawPortrait(c: Offset, r: Float, p: Person, today: GameDate, isMain: Boolean) {
    val stage = AgeRules.stageOf(AgeRules.ageOn(p.birth, p.death ?: today))
    val female = p.gender == Gender.FEMALE
    val bg = if (female) Color(0xFFF6D9DC) else Color(0xFFD6E4F2)
    val skin = Color(0xFFF1C9A5)
    val hair = when (stage) {
        AgeStage.ELDER -> Color(0xFFBDBDBD)
        AgeStage.BABY -> Color(0xFFC8A27A)
        else -> Color(0xFF3B2A20)
    }
    val headR = r * when (stage) {
        AgeStage.BABY -> 0.52f
        AgeStage.CHILD -> 0.48f
        AgeStage.TEEN -> 0.45f
        else -> 0.42f
    }
    val headC = Offset(c.x, c.y - r * 0.05f + if (stage == AgeStage.BABY) r * 0.08f else 0f)
    val clip = Path().apply { addOval(Rect(c, r)) }
    clipPath(clip) {
        drawCircle(bg, r, c)
        drawOval(
            if (female) Color(0xFFC95D63) else Navy,
            topLeft = Offset(c.x - r * 0.75f, c.y + r * 0.42f),
            size = Size(r * 1.5f, r * 1.1f),
        )
        if (female && stage != AgeStage.BABY) {
            drawOval(
                hair,
                topLeft = Offset(headC.x - headR * 1.2f, headC.y - headR * 1.15f),
                size = Size(headR * 2.4f, headR * 1.9f),
            )
            val lock = Size(headR * 0.5f, headR * 1.5f)
            val cr = CornerRadius(headR * 0.25f, headR * 0.25f)
            drawRoundRect(hair, topLeft = Offset(headC.x - headR * 1.2f, headC.y - headR * 0.3f), size = lock, cornerRadius = cr)
            drawRoundRect(hair, topLeft = Offset(headC.x + headR * 0.7f, headC.y - headR * 0.3f), size = lock, cornerRadius = cr)
        }
        drawCircle(skin, headR, headC)
        drawArc(
            hair, startAngle = 190f, sweepAngle = 160f, useCenter = true,
            topLeft = Offset(headC.x - headR, headC.y - headR),
            size = Size(headR * 2, headR * 2),
        )
        val eye = Color(0xFF2B2B2B)
        drawCircle(eye, headR * 0.09f, Offset(headC.x - headR * 0.38f, headC.y + headR * 0.12f))
        drawCircle(eye, headR * 0.09f, Offset(headC.x + headR * 0.38f, headC.y + headR * 0.12f))
        drawArc(
            Color(0xFFB5524A), startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(headC.x - headR * 0.3f, headC.y + headR * 0.25f),
            size = Size(headR * 0.6f, headR * 0.4f),
            style = Stroke(width = r * 0.04f),
        )
        if (p.death != null) drawCircle(Color(0x66000000), r, c)
    }
    drawCircle(Gold, r, c, style = Stroke(width = if (isMain) r * 0.1f else r * 0.06f))
}

@Composable
fun PortraitView(person: Person, today: GameDate, size: Dp, isMain: Boolean = false) {
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2f * 0.92f
        drawPortrait(Offset(this.size.width / 2f, this.size.height / 2f), r, person, today, isMain)
    }
}
