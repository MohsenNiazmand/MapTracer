package com.mohsen.niazmand.maptracer.presentation.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.mohsen.niazmand.maptracer.R
import com.mohsen.niazmand.maptracer.presentation.ui.theme.errorRed
import com.mohsen.niazmand.maptracer.presentation.ui.theme.offWhite

@Composable
fun InternetWarning() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.three_dots_animation))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = errorRed)
            .height(32.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "No Internet Connection",
            style = MaterialTheme.typography.bodySmall.copy(color = offWhite)
        )
        Spacer(modifier = Modifier.width(4.dp))
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever, // Infinite loop
            modifier = Modifier.size(30.dp), // Adjust size
        )
    }
}