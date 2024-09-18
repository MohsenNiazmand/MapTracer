package com.example.eaglemap.presentation.ui.modal

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eaglemap.R
import com.example.eaglemap.data.COMPANY_EMAIL
import com.example.eaglemap.presentation.ui.theme.cyanAccent
import com.example.eaglemap.presentation.ui.theme.darkAccent
import com.example.eaglemap.presentation.ui.theme.offWhite
import com.example.eaglemap.presentation.ui.theme.primaryBlue


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyModal(onDismiss: () -> Unit) {
    val modalBottomSheetState = rememberModalBottomSheetState()



    ModalBottomSheet(
        onDismissRequest = { onDismiss() },
        sheetState = modalBottomSheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Box(
                modifier = Modifier
                    .height(250.dp)
                    .scrollable(
                        state = rememberScrollState(),
                        orientation = Orientation.Vertical
                    )
            ) {
                LazyColumn{
                    items(1){
                        Text(
                            modifier = Modifier.padding(bottom = 30.dp),
                            text = stringResource(R.string.privacy_policy),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = stringResource(R.string.privacy_policy_information),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = stringResource(R.string.information_we_collect), style = MaterialTheme.typography.titleMedium)
                        PrivacyPolicyItem(title = stringResource(R.string.p_location_information), description = stringResource(
                            R.string.p_p_1
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.p_user_profile_information), description = stringResource(
                            R.string.p_p_2
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.p_device_information), description = stringResource(
                            R.string.p_p_3
                        )
                        )
                        Text(
                            text = stringResource(R.string.p_how_we_use_your_information),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        PrivacyPolicyItem(title = stringResource(R.string._2_1_location_information), description = stringResource(
                            R.string.p_p_4
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._2_2_user_profile_information), description = stringResource(
                            R.string.p_p_5
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._2_3_communication), description = stringResource(
                            R.string.p_p_6
                        )
                        )
                        Text(
                            text = stringResource(R.string.sharing_of_information),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._3_1_with_other_users), description = stringResource(
                            R.string.p_p_7
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._3_2_service_providers), description = stringResource(
                            R.string.p_p_8
                        )
                        )
//                        PrivacyPolicyItem(title = stringResource(R.string._3_3_legal_requirements), description = stringResource(
//                            R.string.p_p_9
//                        )
//                        )
                        Text(
                            text = stringResource(R.string.your_choices),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._4_1_location_services), description = stringResource(
                            R.string.p_p_10
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._4_2_account_information), description = stringResource(
                            R.string.p_p_11
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.security), description = stringResource(
                            R.string.p_p_12
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.changes_to_this_privacy_policy), description = stringResource(
                            R.string.p_p_13
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.contact_us), description = stringResource(
                            R.string.p_p_14
                        ),
                            isEmail = true
                        )



                    }
                }


            }
            Button(
                onClick = {
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 16.dp)

            ) {
                Text(text = stringResource(R.string.close), color = offWhite)
            }
        }

    }
}

@Composable
fun PrivacyPolicyItem(title: String, description: String,isEmail : Boolean=false) {
    val mContext = LocalContext.current

    val emailUri = "mailto:$COMPANY_EMAIL"

    val annotatedString = buildAnnotatedString {
        withStyle(style = SpanStyle(fontSize = 16.sp)) {
            append(stringResource(id = R.string.p_p_14)+"  ")
        }
        withStyle(style = SpanStyle(color = cyanAccent, fontSize = 16.sp)) {
            pushStringAnnotation(tag = "EMAIL", annotation = emailUri)
            append(COMPANY_EMAIL)
            pop()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp), horizontalAlignment = Alignment.Start
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(8.dp))
        if(!isEmail)
        Text(text = description, style = MaterialTheme.typography.bodyMedium)
        else
            ClickableText(
                text = annotatedString,
                style = MaterialTheme.typography.bodyMedium,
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
