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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familydynasty.game.model.Achievements
import com.familydynasty.game.model.FamilyStats
import com.familydynasty.game.model.mainPerson
import com.familydynasty.game.model.spouseOfMain
import com.familydynasty.game.ui.AppViewModel
import com.familydynasty.game.ui.theme.Cream
import com.familydynasty.game.ui.theme.Navy

/** Thống kê gia đình, thu chi gần đây và thành tựu. */
@Composable
fun StatsScreen(vm: AppViewModel) {
    val st = vm.state ?: return
    BackHandler { vm.back() }
    val income = listOfNotNull(st.mainPerson(), st.spouseOfMain()).sumOf { it.salary }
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
        Text("Thống kê", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("Thành viên: ${st.people.count { it.death == null }} · Số thế hệ: ${FamilyStats.generations(st.people)}", color = Navy)
        Text("Thu nhập gia đình: 🪙 $income/tháng", color = Navy)

        Spacer(Modifier.height(8.dp))
        Text("Thành tựu (${st.achievements.size}/${Achievements.all.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy)
        Achievements.all.forEach { (id, title) ->
            Text(if (id in st.achievements) "🏆 $title" else "🔒 $title", fontSize = 13.sp, color = Navy)
        }

        Spacer(Modifier.height(8.dp))
        Text("Thu chi gần đây", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Navy)
        if (st.ledger.isEmpty()) Text("Chưa có giao dịch nào.", fontSize = 13.sp, color = Navy)
        st.ledger.takeLast(40).reversed().forEach { e ->
            val sign = if (e.amount >= 0) "+" else ""
            Text("${e.date}  $sign${e.amount}  ${e.text}", fontSize = 13.sp, color = Navy)
        }
        Spacer(Modifier.height(24.dp))
    }
}
