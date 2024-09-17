package com.example.eaglemap.presentation.ui.modal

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.eaglemap.R
import com.example.eaglemap.presentation.ui.theme.darkAccent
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
                            R.string.the_app_collects_and_processes_your_device_s_location_information_to_provide_location_based_services_such_as_tracking_people_on_the_map
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.p_user_profile_information), description = stringResource(
                            R.string.the_app_may_require_you_to_create_a_user_profile_including_but_not_limited_to_your_username_email_address_and_profile_picture
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.p_device_information), description = stringResource(
                            R.string.we_may_collect_information_about_your_device_including_its_unique_device_identifier_operating_system_and_hardware_information
                        )
                        )
                        Text(
                            text = stringResource(R.string.p_how_we_use_your_information),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        PrivacyPolicyItem(title = stringResource(R.string._2_1_location_information), description = stringResource(
                            R.string.we_use_your_location_information_to_provide_the_core_functionality_of_the_app_including_tracking_people_on_the_map_and_displaying_location_based_content
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._2_2_user_profile_information), description = stringResource(
                            R.string.your_user_profile_information_is_used_to_personalize_your_experience_within_the_app_such_as_displaying_your_username_and_profile_picture
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._2_3_communication), description = stringResource(
                            R.string.we_may_use_your_email_address_to_communicate_with_you_about_updates_new_features_and_important_notices_related_to_the_app
                        )
                        )
                        Text(
                            text = stringResource(R.string.sharing_of_information),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._3_1_with_other_users), description = stringResource(
                            R.string.the_app_allows_users_to_share_their_location_information_with_others_based_on_their_preferences_and_settings
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._3_2_service_providers), description = stringResource(
                            R.string.we_may_share_your_information_with_third_party_service_providers_who_assist_us_in_providing_and_improving_the_app_but_they_are_obligated_not_to_disclose_or_use_the_information_for_any_other_purpose
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._3_3_legal_requirements), description = stringResource(
                            R.string.we_may_disclose_your_information_if_required_by_law_or_in_response_to_a_subpoena_or_court_order
                        )
                        )
                        Text(
                            text = stringResource(R.string.your_choices),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._4_1_location_services), description = stringResource(
                            R.string.you_can_control_the_app_s_access_to_your_device_s_location_services_through_your_device_settings
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string._4_2_account_information), description = stringResource(
                            R.string.you_may_update_or_delete_your_user_profile_information_within_the_app
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.security), description = stringResource(
                            R.string.we_take_reasonable_measures_to_protect_your_information_from_unauthorized_access_or_disclosure_however_no_method_of_transmission_over_the_internet_or_electronic_storage_is_100_secure
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.changes_to_this_privacy_policy), description = stringResource(
                            R.string.we_may_update_this_privacy_policy_from_time_to_time_we_will_notify_you_of_any_changes_by_posting_the_new_privacy_policy_on_this_page
                        )
                        )
                        PrivacyPolicyItem(title = stringResource(R.string.contact_us), description = stringResource(
                            R.string.if_you_have_any_questions_or_concerns_about_this_privacy_policy_please_contact_us_at_your_contact_email
                        )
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
                Text(text = stringResource(R.string.close), color = darkAccent)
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
