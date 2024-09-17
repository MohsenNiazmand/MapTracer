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
                            R.string.by_accessing_or_using_the_app_you_agree_to_be_bound_by_these_terms_and_conditions_if_you_do_not_agree_with_any_part_of_these_terms_you_may_not_use_the_app
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._2_user_registration), description = stringResource(
                            R.string.to_use_certain_features_of_the_app_you_may_be_required_to_register_for_an_account_you_agree_to_provide_accurate_current_and_complete_information_during_the_registration_process_and_to_update_such_information_to_keep_it_accurate_current_and_complete
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._3_location_tracking), description = stringResource(
                            R.string.the_app_may_collect_and_use_location_data_to_provide_location_based_services_by_using_the_app_you_consent_to_the_collection_and_use_of_your_location_information_you_can_control_the_location_tracking_settings_in_your_device
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._4_user_content), description = stringResource(
                            R.string.you_retain_ownership_of_any_content_you_submit_or_upload_to_the_app_user_content_by_submitting_user_content_you_grant_us_a_worldwide_non_exclusive_royalty_free_license_to_use_reproduce_modify_distribute_and_display_the_user_content
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._5_data_security), description = stringResource(
                            R.string.we_take_reasonable_measures_to_protect_the_data_collected_through_the_app_however_we_cannot_guarantee_the_security_of_your_information_you_acknowledge_and_agree_that_you_provide_information_at_your_own_risk
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._6_updates_and_changes), description = stringResource(
                            R.string.we_reserve_the_right_to_update_modify_or_change_these_terms_and_conditions_at_any_time_without_prior_notice_your_continued_use_of_the_app_after_such_modifications_will_constitute_your_acceptance_of_the_updated_terms
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._7_termination), description = stringResource(
                            R.string.we_reserve_the_right_to_terminate_or_suspend_your_account_and_access_to_the_app_at_our_sole_discretion_without_prior_notice_or_liability_for_any_reason
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string._8_governing_law), description = stringResource(
                            R.string.these_terms_and_conditions_are_governed_by_and_construed_in_accordance_with_the_laws_of_your_jurisdiction_any_disputes_arising_under_or_in_connection_with_these_terms_shall_be_subject_to_the_exclusive_jurisdiction_of_the_courts_in_your_jurisdiction
                        )
                        )
                        TermsAndConditionsItem(title = stringResource(R.string.contact_information), description = stringResource(
                            R.string.if_you_have_any_questions_or_concerns_regarding_these_terms_and_conditions_please_contact_us_at_insert_contact_email
                        )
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
                Text(text = stringResource(id = R.string.close), color = darkAccent)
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
