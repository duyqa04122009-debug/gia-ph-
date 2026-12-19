package com.familydynasty.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familydynasty.game.model.AgeRules
import com.familydynasty.game.model.Gender
import com.familydynasty.game.model.SchoolRules
import com.familydynasty.game.ui.AppViewModel
import com.familydynasty.game.ui.theme.Cream
import com.familydynasty.game.ui.theme.Navy

@Composable
fun ProfileScreen(vm: AppViewModel, id: String) {
    val st = vm.state ?: return
    val p = st.people.firstOrNull { it.id == id } ?: run { vm.back(); return }
    BackHandler { vm.back() }
    val age = AgeRules.ageOn(p.birth, p.death ?: st.today)
    val byId = st.people.associateBy { it.id }
    val kids = st.people.filter { it.fatherId == p.id || it.motherId == p.id }
    Column(
        Modifier.fillMaxSize().background(Cream).statusBarsPadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PortraitView(p, st.today, 140.dp, isMain = p.id == st.mainId)
        Text(p.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("${age} tuổi · ${AgeRules.stageOf(age).label}", color = Navy)
        Spacer(Modifier.height(8.dp))
        Text("Giới tính: ${if (p.gender == Gender.MALE) "Nam" else "Nữ"}", color = Navy)
        Text("Ngày sinh: ${p.birth}", color = Navy)
        if (p.adopted) Text("Con nuôi", color = Navy)
        SchoolRules.gradeOf(age)?.let { g ->
            Text("Đang học lớp $g" + if (p.gpa > 0f) " · Điểm TB: ${"%.1f".format(p.gpa)}" else "", color = Navy)
        }
        if (p.job != null) {
            Text("Nghề: ${p.job} · ${if (p.retired) "Lương hưu" else "Lương"} 🪙 ${p.salary}/tháng", color = Navy)
        }
        if (p.id == st.mainId) Text("Ngày tham gia game: ${st.joined}", color = Navy)
        Text("Cha: ${p.fatherId?.let { byId[it]?.name } ?: "—"}", color = Navy)
        Text("Mẹ: ${p.motherId?.let { byId[it]?.name } ?: "—"}", color = Navy)
        Text("Vợ/chồng: ${p.spouseId?.let { byId[it]?.name } ?: "—"}", color = Navy)
        Text("Con: ${if (kids.isEmpty()) "—" else kids.joinToString { it.name }}", color = Navy)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { vm.back() }) { Text("Về cây gia phả") }
    }
}
