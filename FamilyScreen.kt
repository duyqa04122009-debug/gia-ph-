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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familydynasty.game.model.Gender
import com.familydynasty.game.ui.AppViewModel
import com.familydynasty.game.ui.theme.Cream
import com.familydynasty.game.ui.theme.Navy

/** Màn Nhật ký: lịch sử các sự kiện của gia đình (sinh nhật, cưới, sinh con, sự kiện tháng...). */
@Composable
fun FamilyScreen(vm: AppViewModel) {
    val st = vm.state ?: return
    BackHandler { vm.back() }
    Column(
        Modifier.fillMaxSize().background(Cream).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { vm.back() }) { Text("← Cây") }
            Spacer(Modifier.weight(1f))
            Text("🪙 ${st.money}", fontWeight = FontWeight.Bold, color = Navy)
        }
        Text("Nhật ký gia đình", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
        if (st.journal.isEmpty()) Text("Chưa có sự kiện nào.", color = Navy)
        st.journal.takeLast(60).reversed().forEach { e ->
            Text("${e.date} — ${e.text}", fontSize = 13.sp, color = Navy)
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Bảng chọn tên khi có em bé (sinh hoặc nhận nuôi). Tên ngắn để không bị cắt trên cây. */
@Composable
fun BirthDialog(vm: AppViewModel) {
    val draft = vm.pendingBirth ?: return
    val names = remember(draft) {
        mutableStateListOf<String>().apply { addAll(draft.kids.map { it.suggestions.first() }) }
    }
    AlertDialog(
        onDismissRequest = {},
        title = { Text(if (draft.adopted) "Nhận con nuôi" else "Gia đình có em bé!") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                draft.kids.forEachIndexed { i, k ->
                    Text("Bé ${i + 1} (${if (k.gender == Gender.MALE) "trai" else "gái"})", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = names[i], onValueChange = { if (it.length <= 12) names[i] = it },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        k.suggestions.forEach { sug ->
                            TextButton(onClick = { names[i] = sug }) { Text(sug, fontSize = 13.sp) }
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { vm.confirmBirth(names.toList()) }) { Text("Xác nhận") } },
    )
}

/** Hộp chúc mừng / thông báo sự kiện lớn (cưới, ly hôn, sinh con). */
@Composable
fun BannerDialog(vm: AppViewModel) {
    val msg = vm.banner ?: return
    AlertDialog(
        onDismissRequest = { vm.dismissBanner() },
        title = { Text("Sự kiện gia đình") },
        text = { Text(msg) },
        confirmButton = { TextButton(onClick = { vm.dismissBanner() }) { Text("OK") } },
    )
}
