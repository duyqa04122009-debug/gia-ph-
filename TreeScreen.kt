package com.familydynasty.game.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familydynasty.game.model.AgeRules
import com.familydynasty.game.model.Pt
import com.familydynasty.game.model.mainPerson
import com.familydynasty.game.model.TreeLayout
import com.familydynasty.game.ui.AppViewModel
import com.familydynasty.game.ui.theme.Cream
import com.familydynasty.game.ui.theme.Gold
import com.familydynasty.game.ui.theme.Navy
import com.familydynasty.game.ui.theme.Rose
import kotlin.math.hypot

@Composable
fun TreeScreen(vm: AppViewModel) {
    val st = vm.state ?: return
    val ctx = LocalContext.current
    val positions = remember(st.people) { TreeLayout.compute(st.people) }
    val posNow by rememberUpdatedState(positions)

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    var inited by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    val tm = rememberTextMeasurer()

    fun centerOn(id: String) {
        val p = positions[id] ?: return
        offset = Offset(size.width / 2f - p.x * scale, size.height / 2f - p.y * scale)
    }
    LaunchedEffect(size) {
        if (!inited && size.width > 0) {
            centerOn(st.mainId)
            inited = true
        }
    }

    Box(Modifier.fillMaxSize().background(Cream)) {
        Canvas(
            Modifier.fillMaxSize()
                .onSizeChanged { size = it }
                .pointerInput(Unit) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val ns = (scale * zoom).coerceIn(0.3f, 3f)
                        offset = (offset - centroid) * (ns / scale) + centroid + pan
                        scale = ns
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val hit = posNow.entries.firstOrNull { (_, p) ->
                            val sx = p.x * scale + offset.x
                            val sy = p.y * scale + offset.y
                            hypot(tap.x - sx, tap.y - sy) <= TreeLayout.RADIUS * scale
                        }
                        hit?.let { vm.openProfile(it.key) }
                    }
                }
        ) {
            fun sp(p: Pt) = Offset(p.x * scale + offset.x, p.y * scale + offset.y)
            val r = TreeLayout.RADIUS * scale
            val lineW = (3f * scale).coerceIn(1.5f, 6f)

            // Đường huyết thống: từ trung điểm cha mẹ xuống con.
            st.people.forEach { c ->
                val me = posNow[c.id] ?: return@forEach
                val pa = c.fatherId?.let { posNow[it] }
                val ma = c.motherId?.let { posNow[it] }
                val anchor = when {
                    pa != null && ma != null -> Pt((pa.x + ma.x) / 2f, (pa.y + ma.y) / 2f)
                    pa != null -> pa
                    ma != null -> ma
                    else -> return@forEach
                }
                val a = sp(anchor)
                val b = sp(me)
                val midY = (a.y + r + b.y - r) / 2f
                val path = Path().apply {
                    moveTo(a.x, a.y + r)
                    lineTo(a.x, midY)
                    lineTo(b.x, midY)
                    lineTo(b.x, b.y - r)
                }
                drawPath(path, Navy.copy(alpha = 0.45f), style = Stroke(lineW, cap = StrokeCap.Round))
            }
            // Đường hôn nhân + trái tim.
            st.people.forEach { p ->
                val sid = p.spouseId ?: return@forEach
                if (p.id >= sid) return@forEach
                val a = posNow[p.id]?.let { sp(it) } ?: return@forEach
                val b = posNow[sid]?.let { sp(it) } ?: return@forEach
                drawLine(Rose, a, b, strokeWidth = lineW * 1.3f, cap = StrokeCap.Round)
                val heart = tm.measure(
                    text = "♥",
                    style = TextStyle(color = Rose, fontSize = (20f * scale.coerceIn(0.6f, 1.6f)).sp),
                )
                drawText(
                    heart,
                    topLeft = Offset(
                        (a.x + b.x) / 2f - heart.size.width / 2f,
                        (a.y + b.y) / 2f - heart.size.height / 2f,
                    ),
                )
            }
            // Nhân vật (bỏ qua nút ngoài màn hình để cây lớn vẫn mượt).
            val labelStyle = TextStyle(
                color = Navy, fontSize = (12f * scale.coerceIn(0.7f, 1.5f)).sp, fontWeight = FontWeight.SemiBold,
            )
            posNow.forEach { (id, pt) ->
                val c = sp(pt)
                if (c.x < -r * 2 || c.x > this.size.width + r * 2 || c.y < -r * 2 || c.y > this.size.height + r * 2) return@forEach
                val person = st.people.firstOrNull { it.id == id } ?: return@forEach
                drawPortrait(c, r, person, st.today, id == st.mainId)
                val age = AgeRules.ageOn(person.birth, person.death ?: st.today)
                val label = tm.measure(
                    text = "${person.name}\n$age tuổi",
                    style = labelStyle,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    constraints = Constraints(maxWidth = (TreeLayout.UNIT * 0.95f * scale).toInt().coerceAtLeast(10)),
                )
                drawText(label, topLeft = Offset(c.x - label.size.width / 2f, c.y + r + 6f * scale))
            }
        }

        Column(Modifier.align(Alignment.TopCenter).fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp)
                    .clip(RoundedCornerShape(16.dp)).background(Navy.copy(alpha = 0.93f)).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.clip(CircleShape).clickable { vm.openProfile(st.mainId) }) {
                    st.people.firstOrNull { it.id == st.mainId }?.let { PortraitView(it, st.today, 40.dp, true) }
                }
                Spacer(Modifier.weight(1f))
                Currency("🪙 ${st.money}") { Toast.makeText(ctx, "Cửa hàng tiền: Milestone 5", Toast.LENGTH_SHORT).show() }
                Spacer(Modifier.width(12.dp))
                Currency("💎 ${st.diamonds}") { Toast.makeText(ctx, "Cửa hàng kim cương: Milestone 5", Toast.LENGTH_SHORT).show() }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showSettings = true }) {
                    Icon(Icons.Default.Settings, contentDescription = "Cài đặt", tint = Cream)
                }
            }
            run {
                val me = st.mainPerson()
                val age = AgeRules.ageOn(me.birth, st.today)
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.92f)).padding(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "📅 ${st.today} · $age tuổi · ${AgeRules.stageOf(age).label}",
                            fontSize = 12.sp, color = Navy, modifier = Modifier.weight(1f),
                        )
                        SpeedChip("⏸", vm.speed == 0) { vm.changeSpeed(0) }
                        SpeedChip("x1", vm.speed == 1) { vm.changeSpeed(1) }
                        SpeedChip("x3", vm.speed == 3) { vm.changeSpeed(3) }
                        SpeedChip("x5", vm.speed == 5) { vm.changeSpeed(5) }
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (age / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            if (showSearch) {
                Card(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                    Column(Modifier.padding(8.dp)) {
                        OutlinedTextField(
                            value = query, onValueChange = { query = it },
                            label = { Text("Tìm nhân vật") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (query.isNotBlank()) {
                            st.people.filter { it.name.contains(query, ignoreCase = true) }.take(5).forEach { m ->
                                TextButton(onClick = {
                                    centerOn(m.id)
                                    showSearch = false
                                    query = ""
                                }) { Text(m.name) }
                            }
                        }
                    }
                }
            }
        }

        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(width = 22.dp, height = 3.dp).background(Rose))
                Text(" Hôn nhân    ", fontSize = 11.sp, color = Navy)
                Box(Modifier.size(width = 22.dp, height = 3.dp).background(Navy.copy(alpha = 0.45f)))
                Text(" Cha mẹ – con", fontSize = 11.sp, color = Navy)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { centerOn(st.mainId) }, modifier = Modifier.weight(1f)) { Text("Về tôi", fontSize = 12.sp) }
                OutlinedButton(onClick = { showSearch = !showSearch }, modifier = Modifier.weight(1f)) { Text("Tìm", fontSize = 12.sp) }
                Button(
                    onClick = { vm.openFamily() },
                    modifier = Modifier.weight(1.4f),
                ) { Text("Gia đình", fontSize = 12.sp) }
            }
        }
    }

    val ev = vm.pendingEvent
    if (ev != null) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(ev.title) },
            text = { Text(ev.text) },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ev.choices.forEach { c ->
                        Button(
                            onClick = { vm.resolveEvent(c) },
                            enabled = st.money + c.moneyDelta >= 0,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(c.label) }
                    }
                }
            },
        )
    }

    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("Cài đặt") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tự động lưu: bật (lưu trên máy).", fontSize = 13.sp)
                    OutlinedButton(onClick = { showSettings = false; vm.logout() }, modifier = Modifier.fillMaxWidth()) { Text("Đăng xuất") }
                    OutlinedButton(onClick = { showSettings = false; vm.resetAll() }, modifier = Modifier.fillMaxWidth()) { Text("Xóa dữ liệu & chơi lại") }
                }
            },
            confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Đóng") } },
        )
    }
}

@Composable
private fun Currency(label: String, onPlus: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Cream, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(Gold).clickable(onClick = onPlus),
            contentAlignment = Alignment.Center,
        ) { Text("+", color = Navy, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun SpeedChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.padding(start = 4.dp).clip(RoundedCornerShape(8.dp))
            .background(if (selected) Navy else Color(0xFFE6E0D0))
            .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(label, color = if (selected) Cream else Navy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
