package com.familydynasty.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.familydynasty.game.ui.AppViewModel
import com.familydynasty.game.ui.Screen
import com.familydynasty.game.ui.screens.CreateScreen
import com.familydynasty.game.ui.screens.LoginScreen
import com.familydynasty.game.ui.screens.ProfileScreen
import com.familydynasty.game.ui.screens.TreeScreen
import com.familydynasty.game.ui.theme.FamilyDynastyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FamilyDynastyTheme {
                val vm: AppViewModel = viewModel()
                when (val s = vm.screen) {
                    Screen.Login -> LoginScreen(vm)
                    Screen.Create -> CreateScreen(vm)
                    Screen.Tree -> TreeScreen(vm)
                    is Screen.Profile -> ProfileScreen(vm, s.id)
                }
            }
        }
    }
}
