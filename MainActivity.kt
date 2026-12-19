package com.familydynasty.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.familydynasty.game.ui.AppViewModel
import com.familydynasty.game.ui.Screen
import com.familydynasty.game.ui.screens.CreateScreen
import com.familydynasty.game.ui.screens.FamilyScreen
import com.familydynasty.game.ui.screens.LoginScreen
import com.familydynasty.game.ui.screens.ProfileScreen
import com.familydynasty.game.ui.screens.StatsScreen
import com.familydynasty.game.ui.screens.TreeScreen
import com.familydynasty.game.ui.theme.FamilyDynastyTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FamilyDynastyTheme {
                when (val s = vm.screen) {
                    Screen.Login -> LoginScreen(vm)
                    Screen.Create -> CreateScreen(vm)
                    Screen.Tree -> TreeScreen(vm)
                    Screen.Family -> FamilyScreen(vm)
                    Screen.Stats -> StatsScreen(vm)
                    is Screen.Profile -> ProfileScreen(vm, s.id)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        vm.onAppVisible(true)
    }

    override fun onStop() {
        super.onStop()
        vm.onAppVisible(false)
    }
}
