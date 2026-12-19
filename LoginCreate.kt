package com.familydynasty.game.ui.screens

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
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familydynasty.game.model.Gender
import com.familydynasty.game.ui.AppViewModel
import com.familydynasty.game.ui.theme.Champagne
import com.familydynasty.game.ui.theme.Cream
import com.familydynasty.game.ui.theme.Navy

@Composable
fun LoginScreen(vm: AppViewModel) {
    var email by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(Navy).statusBarsPadding().padding(28.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("FAMILY DYNASTY", color = Champagne, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Viết nên lịch sử dòng họ của bạn", color = Cream, fontSize = 15.sp)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email (tuỳ chọn)") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Đăng nhập mẫu: dữ liệu chỉ lưu trên máy. Đăng nhập thật (Firebase) ở Milestone 4.",
            color = Cream, fontSize = 12.sp,
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = { vm.continueFromLogin(email) }, modifier = Modifier.fillMaxWidth()) {
            Text("Bắt đầu")
        }
    }
}

@Composable
fun CreateScreen(vm: AppViewModel) {
    var family by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf(Gender.MALE) }
    Column(
        Modifier.fillMaxSize().background(Cream).statusBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Tạo nhân vật đầu tiên", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Navy)
        Text("Bạn bắt đầu ở tuổi 20.", fontSize = 14.sp, color = Navy)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = family, onValueChange = { family = it },
            label = { Text("Họ / tên gia đình") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Tên nhân vật") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = gender == Gender.MALE, onClick = { gender = Gender.MALE },
                label = { Text("Nam") },
            )
            FilterChip(
                selected = gender == Gender.FEMALE, onClick = { gender = Gender.FEMALE },
                label = { Text("Nữ") },
            )
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { vm.createCharacter(name, family, gender) },
            enabled = name.isNotBlank() && family.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Vào game") }
    }
}
