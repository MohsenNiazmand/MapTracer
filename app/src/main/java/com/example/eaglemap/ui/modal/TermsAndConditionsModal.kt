package com.example.eaglemap.ui.modal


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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eaglemap.ui.theme.blacky
import com.example.eaglemap.ui.theme.yellow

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
                            text = "Terms and Conditions",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "Welcome to Eagle Map. By using the App, you agree to comply with and be bound by the following terms and conditions. Please read these terms carefully before using the App.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TermsAndConditionsItem(title = "1. Acceptance of Terms", description = "By accessing or using the App, you agree to be bound by these terms and conditions. If you do not agree with any part of these terms, you may not use the App.")
                        TermsAndConditionsItem(title = "2. User Registration", description = "To use certain features of the App, you may be required to register for an account. You agree to provide accurate, current, and complete information during the registration process and to update such information to keep it accurate, current, and complete")
                        TermsAndConditionsItem(title = "3. Location Tracking", description = "The App may collect and use location data to provide location-based services. By using the App, you consent to the collection and use of your location information. You can control the location tracking settings in your device.")
                        TermsAndConditionsItem(title = "4. User Content", description = "You retain ownership of any content you submit or upload to the App (\"User Content\"). By submitting User Content, you grant us a worldwide, non-exclusive, royalty-free license to use, reproduce, modify, distribute, and display the User Content.")
                        TermsAndConditionsItem(title = "5. Data Security", description = "We take reasonable measures to protect the data collected through the App. However, we cannot guarantee the security of your information. You acknowledge and agree that you provide information at your own risk.")
                        TermsAndConditionsItem(title = "6. Updates and Changes", description = "We reserve the right to update, modify, or change these terms and conditions at any time without prior notice. Your continued use of the App after such modifications will constitute your acceptance of the updated terms.")
                        TermsAndConditionsItem(title = "7. Termination", description = "We reserve the right to terminate or suspend your account and access to the App at our sole discretion, without prior notice or liability, for any reason.")
                        TermsAndConditionsItem(title = "8. Governing Law", description = "These terms and conditions are governed by and construed in accordance with the laws of [Your Jurisdiction]. Any disputes arising under or in connection with these terms shall be subject to the exclusive jurisdiction of the courts in [Your Jurisdiction].")
                        TermsAndConditionsItem(title = "Contact Information:", description = "If you have any questions or concerns regarding these terms and conditions, please contact us at [insert contact email]")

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
                colors = ButtonDefaults.buttonColors(yellow),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = 16.dp)

            ) {
                Text(text = "Close", color = blacky)
            }
        }

    }
}

@Composable
fun TermsAndConditionsItem(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp), horizontalAlignment = Alignment.Start
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = description, style = MaterialTheme.typography.bodyMedium)

    }
}
