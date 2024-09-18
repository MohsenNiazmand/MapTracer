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
fun TermsAndConditionsModal(onDismiss: () -> Unit) {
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
//            verticalArrangement= Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

//            Column(
//                modifier = Modifier
//                    .fillMaxWidth(), horizontalAlignment = Alignment.Start
//            ) {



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
                            text = stringResource(R.string.terms_and_conditions),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = stringResource(R.string.terms_and_conditions_info),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TermsAndConditionsItem(title = stringResource(R.string._1_acceptance_of_terms), description = stringResource(
                            R.string.t_and_c_1
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._2_user_registration), description = stringResource(
                            R.string.t_and_c_2
                        )
                        )

                        TermsAndConditionsItem(title = stringResource(R.string._3_user_content), description = stringResource(
                            R.string.t_and_c_3
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._4_data_security), description = stringResource(
                            R.string.t_and_c_4
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._5_updates_and_changes), description = stringResource(
                            R.string.t_and_c_5
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._6_termination), description = stringResource(
                            R.string.t_and_c_6
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._7_governing_law), description = stringResource(
                            R.string.t_and_c_7
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string.contact_information), description = stringResource(
                            R.string.t_and_c_8
                        ),
                            isEmail = true
                        )

                    }
                }

            }
//
//                Column (  modifier = Modifier
//                    .weight(1f)
//                    .verticalScroll(rememberScrollState()),
//                   ){
//
//                }



//            }
            Button(
                onClick = {
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 16.dp)

            ) {
                Text(text = stringResource(id = R.string.close), color = offWhite)
            }
        }

    }
}

@Composable
fun TermsAndConditionsItem(title: String, description: String,isEmail : Boolean=false) {
    val mContext = LocalContext.current

    val emailUri = "mailto:$COMPANY_EMAIL"

    val annotatedString = buildAnnotatedString {
        withStyle(style = SpanStyle(fontSize = 16.sp)) {
            append(stringResource(id = R.string.t_and_c_8)+"  ")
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
        Text(text = description, style = MaterialTheme.typography.bodyMedium,)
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
