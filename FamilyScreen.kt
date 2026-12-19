package com.familydynasty.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familydynasty.game.model.AgeRules
import com.familydynasty.game.model.GameConfig
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.mainPerson
import com.familydynasty.game.model.spouseOfMain
import com.familydynasty.game.ui.AppViewModel
import com.familydynasty.game.ui.theme.Cream
import com.familydynasty.game.ui.theme.Navy

@Composable
fun FamilyScreen(vm: AppViewModel) {
    val st = vm.state ?: return
    BackHandler { vm.back() }
    val spouse = st.spouseOfMain()
    val dating = st.dating
    var showVenues by remember { mutableStateOf(false) }
    var confirmDivorce by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().background(Cream).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { vm.back() }) { Text("← Cây") }
            Spacer(Modifier.weight(1f))
            Text("🪙 ${st.money}", fontWeight = FontWeight.Bold, color = Navy)
        }
        Text("Gia đình", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)

        if (spouse != null) {
            val age = AgeRules.ageOn(spouse.birth, st.today)
            Text("Vợ/chồng: ${spouse.name} ($age tuổi)", color = Navy)
            Button(
                onClick = { vm.startBirth() },
                enabled = st.money >= GameConfig.BIRTH_COST,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Sinh con (🪙 ${GameConfig.BIRTH_COST})") }
            OutlinedButton(
                onClick = { vm.startAdopt() },
                enabled = st.money >= GameConfig.ADOPT_COST,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Nhận con nuôi (🪙 ${GameConfig.ADOPT_COST})") }
            OutlinedButton(onClick = { confirmDivorce = true }, modifier = Modifier.fillMaxWidth()) { Text("Ly hôn") }
        } else if (dating != null) {
            Text("Đang tìm hiểu: ${dating.name} (${dating.age} tuổi)", color = Navy)
            Text("Tình cảm: ${dating.affection}/100", color = Navy, fontSize = 13.sp)
            LinearProgressIndicator(
                progress = { dating.affection / 100f },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { vm.dateOut() },
                enabled = st.money >= GameConfig.DATE_COST,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Hẹn hò (🪙 ${GameConfig.DATE_COST})") }
            Button(
                onClick = { showVenues = true },
                enabled = dating.affection >= GameConfig.MIN_AFFECTION_TO_PROPOSE,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Cầu hôn (cần tình cảm ≥ ${GameConfig.MIN_AFFECTION_TO_PROPOSE})") }
            OutlinedButton(onClick = { vm.breakUp() }, modifier = Modifier.fillMaxWidth()) { Text("Chia tay") }
            OutlinedButton(
                onClick = { vm.startAdopt() },
                enabled = st.money >= GameConfig.ADOPT_COST,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Nhận con nuôi (🪙 ${GameConfig.ADOPT_COST})") }
        } else {
            Text("Bạn đang độc thân.", color = Navy)
            Button(onClick = { vm.findPartner() }, modifier = Modifier.fillMaxWidth()) { Text("Tìm người để tìm hiểu") }
            OutlinedButton(
                onClick = { vm.startAdopt() },
                enabled = st.money >= GameConfig.ADOPT_COST,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Nhận con nuôi (🪙 ${GameConfig.ADOPT_COST})") }
        }

        Spacer(Modifier.height(8.dp))
        Text("Nhật ký", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy)
        st.journal.takeLast(30).reversed().forEach { e ->
            Text("${e.date} — ${e.text}", fontSize = 13.sp, color = Navy)
        }
        Spacer(Modifier.height(24.dp))
    }

    if (showVenues && dating != null) {
        AlertDialog(
            onDismissRequest = { showVenues = false },
            title = { Text("Chọn địa điểm cưới") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nhẫn cưới: 🪙 ${GameConfig.RING_COST}", fontSize = 13.sp)
                    GameConfig.venues.forEachIndexed { i, v ->
                        val total = GameConfig.RING_COST + v.cost
                        Button(
                            onClick = { showVenues = false; vm.propose(i) },
                            enabled = st.money >= total,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("${v.name} · 🪙 $total") }
                        Text(v.desc, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showVenues = false }) { Text("Đóng") } },
        )
    }

    if (confirmDivorce) {
        AlertDialog(
            onDismissRequest = { confirmDivorce = false },
            title = { Text("Ly hôn?") },
            text = { Text("Các con vẫn ở lại trong gia phả. Bạn chắc chắn chứ?") },
            confirmButton = { TextButton(onClick = { confirmDivorce = false; vm.divorce() }) { Text("Đồng ý") } },
            dismissButton = { TextButton(onClick = { confirmDivorce = false }) { Text("Hủy") } },
        )
    }

    val draft = vm.pendingBirth
    if (draft != null) {
        val names = remember(draft) {
            mutableStateListOf<String>().apply { addAll(draft.kids.map { it.suggestions.first() }) }
        }
        AlertDialog(
            onDismissRequest = {},
            title = { Text(if (draft.adopted) "Nhận con nuôi" else "Chào đón em bé") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    draft.kids.forEachIndexed { i, k ->
                        Text("Bé ${i + 1} (${if (k.gender == Gender.MALE) "trai" else "gái"})", fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = names[i], onValueChange = { names[i] = it },
                            singleLine = true, modifier = Modifier.fillMaxWidth(),
                        )
                        k.suggestions.forEach { sug ->
                            TextButton(onClick = { names[i] = sug }) { Text(sug, fontSize = 12.sp) }
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { vm.confirmBirth(names.toList()) }) { Text("Xác nhận") } },
        )
    }

    val msg = vm.banner
    if (msg != null) {
        AlertDialog(
            onDismissRequest = { vm.dismissBanner() },
            title = { Text("🎉") },
            text = { Text(msg) },
            confirmButton = { TextButton(onClick = { vm.dismissBanner() }) { Text("Tuyệt vời") } },
        )
    }
}
