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
                            text = "Privacy Policy",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "Thank you for using Eagle Map. This Privacy Policy outlines the types of information we collect, how we use and protect that information, and your choices regarding your personal data. By using the App, you consent to the practices described in this Privacy Policy.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "• Information We Collect:", style = MaterialTheme.typography.titleMedium)
                        PrivacyPolicyItem(title = "1.1 Location Information:", description = "The App collects and processes your device's location information to provide location-based services, such as tracking people on the map.")
                        PrivacyPolicyItem(title = "1.2 User Profile Information:", description = "The App may require you to create a user profile, including but not limited to your username, email address, and profile picture.")
                        PrivacyPolicyItem(title = "1.3 Device Information:", description = "We may collect information about your device, including its unique device identifier, operating system, and hardware information.")
                        Text(text = "• How We Use Your Information:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp),)

                        PrivacyPolicyItem(title = "2.1 Location Information:", description = "We use your location information to provide the core functionality of the App, including tracking people on the map and displaying location-based content.")
                        PrivacyPolicyItem(title = "2.2 User Profile Information:", description = "Your user profile information is used to personalize your experience within the App, such as displaying your username and profile picture.")
                        PrivacyPolicyItem(title = "2.3 Communication:", description = "We may use your email address to communicate with you about updates, new features, and important notices related to the App.")
                        Text(text = "• Sharing of Information:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp),)
                        PrivacyPolicyItem(title = "3.1 With Other Users:", description = "The App allows users to share their location information with others based on their preferences and settings.")
                        PrivacyPolicyItem(title = "3.2 Service Providers:", description = "We may share your information with third-party service providers who assist us in providing and improving the App, but they are obligated not to disclose or use the information for any other purpose.")
                        PrivacyPolicyItem(title = "3.3 Legal Requirements:", description = "We may disclose your information if required by law or in response to a subpoena or court order.")
                        Text(text = "• Your Choices:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp),)
                        PrivacyPolicyItem(title = "4.1 Location Services:", description = "You can control the App's access to your device's location services through your device settings.")
                        PrivacyPolicyItem(title = "4.2 Account Information:", description = "You may update or delete your user profile information within the App.")
                        PrivacyPolicyItem(title = "Security:", description = "We take reasonable measures to protect your information from unauthorized access or disclosure. However, no method of transmission over the internet or electronic storage is 100% secure.")
                        PrivacyPolicyItem(title = "Changes to This Privacy Policy:", description = "We may update this Privacy Policy from time to time. We will notify you of any changes by posting the new Privacy Policy on this page.")
                        PrivacyPolicyItem(title = "Contact Us:", description = "If you have any questions or concerns about this Privacy Policy, please contact us at [Your Contact Email].")



                    }
                }


            }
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
fun PrivacyPolicyItem(title: String, description: String) {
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
