package com.example.eaglemap.presentation.ui.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun ResetPasswordScreen(navController: NavController, token: String?) {
    Column {
        Text("Reset Password Screen")
        token?.let { Text("Token: $it") }
        // Add your reset password UI elements here
        Button(onClick = { navController.popBackStack() }) {
            Text("Back to Home")
        }
    }
}