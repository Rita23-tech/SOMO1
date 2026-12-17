package com.example.somo1.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.somo1.ui.screens.adminscreens.AdminHomeScreen
import com.example.somo1.ui.screens.authenticationscreens.LoginScreen
import com.example.somo1.ui.screens.authenticationscreens.SignUpScreen
import com.example.somo1.ui.screens.lecturerscreens.LecturerHomeScreen
import com.example.somo1.ui.screens.studentscreens.FeesScreen
import com.example.somo1.ui.screens.studentscreens.StudentHomeScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUT_LOGIN//this decides which screen comes first.
) {

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {

        composable(ROUT_SIGNUP) { SignUpScreen(navController) }
        composable(ROUT_LOGIN) { LoginScreen(navController) }
        composable(ROUT_STUDENT_HOME) { StudentHomeScreen(navController) }
        composable(ROUT_LECTURER_HOME) { LecturerHomeScreen(navController) }
        composable(ROUT_ADMIN_HOME) { AdminHomeScreen(navController) }
        composable(ROUT_FEES) { FeesScreen(navController) }

        }


}