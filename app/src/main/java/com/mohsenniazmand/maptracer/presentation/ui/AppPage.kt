package com.mohsenniazmand.maptracer.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.IconButton
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mohsenniazmand.maptracer.presentation.ui.theme.offWhite

@Composable
fun AppPage(
    onBackClick: (() -> Unit)? = null,
    appBarTitle:String?,
    loading:Boolean?=false,
    content: @Composable () -> Unit,


) {
    Scaffold(
        topBar = {
            if(appBarTitle!=null)
            TopAppBar(
                modifier = Modifier.height(56.dp),

                title = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .height(90.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center

                        ) {
                            Text(
                                text = appBarTitle?:"",
                                style = MaterialTheme.typography.titleLarge,

                                )

                        }
                        if (onBackClick != null) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                IconButton(onClick = onBackClick) {
                                    Icon(
                                        imageVector = Icons. AutoMirrored. Filled. ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        }

                    }


                },
                backgroundColor = offWhite,
                elevation = 1.dp
            )
        },
        content = { paddingValues -> // Handles content padding from Scaffold
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Column {
                    if(loading == true)
                    { LinearProgressIndicator(Modifier.fillMaxWidth())} else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                        )
                    }

                    content()
                }

            }
        }
    )
}