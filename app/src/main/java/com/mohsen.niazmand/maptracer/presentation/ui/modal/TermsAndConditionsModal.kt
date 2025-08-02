package com.mohsen.niazmand.maptracer.presentation.ui.modal

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mohsen.niazmand.maptracer.R
import com.mohsen.niazmand.maptracer.data.COMPANY_EMAIL
import com.mohsen.niazmand.maptracer.presentation.ui.theme.primaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsAndConditionsModal(onDismiss: () -> Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = modalBottomSheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                modifier = Modifier.padding(bottom = 24.dp),
                text = stringResource(R.string.terms_and_conditions),
                style = MaterialTheme.typography.headlineSmall,
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 16.dp)
            ) {
                item {
                    Text(
                        text = stringResource(R.string.terms_and_conditions_info),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Instead of creating a list of TermItem objects with stringResources directly,
                // we'll pass the resource IDs and resolve them inside the items lambda.
                val termResourceIds = listOf(
                    Pair(R.string._1_acceptance_of_terms, R.string.t_and_c_1),
                    Pair(R.string._2_user_registration, R.string.t_and_c_2),
                    Pair(R.string._3_user_content, R.string.t_and_c_3),
                    Pair(R.string._4_data_security, R.string.t_and_c_4),
                    Pair(R.string._5_updates_and_changes, R.string.t_and_c_5),
                    Pair(R.string._6_termination, R.string.t_and_c_6),
                    Pair(R.string._7_governing_law, R.string.t_and_c_7)
                )

                items(termResourceIds) { (titleResId, descriptionResId) ->
                    TermsAndConditionsItem(
                        title = stringResource(titleResId),
                        description = stringResource(descriptionResId),
                        isEmail = false // These are not email items
                    )
                }

                // Handle the contact information item separately since it has special logic
                item {
                    TermsAndConditionsItem(
                        title = stringResource(R.string.contact_information),
                        description = stringResource(R.string.t_and_c_8), // t_and_c_8 contains the prefix for email
                        isEmail = true
                    )
                }
            }

            Button(
                onClick = {
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 16.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(text = stringResource(id = R.string.close), color = Color.White)
            }
        }
    }
}

@Composable
fun TermsAndConditionsItem(title: String, description: String, isEmail: Boolean = false) {
    val mContext = LocalContext.current

    val emailUri = "mailto:$COMPANY_EMAIL"

    val annotatedString = buildAnnotatedString {
        withStyle(style = SpanStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)) {
            // The 'description' parameter for the email item will now hold the prefix text
            append("$description ")
        }
        withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)) {
            pushStringAnnotation(tag = "EMAIL", annotation = emailUri)
            append(COMPANY_EMAIL)
            pop()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(8.dp))
        if (!isEmail)
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
        else
            ClickableText(
                text = annotatedString,
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                onClick = { offset ->
                    annotatedString.getStringAnnotations(tag = "EMAIL", start = offset, end = offset)
                        .firstOrNull()?.let { annotation ->
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse(annotation.item)
                            }
                            mContext.startActivity(intent)
                        }
                }
            )
    }
}