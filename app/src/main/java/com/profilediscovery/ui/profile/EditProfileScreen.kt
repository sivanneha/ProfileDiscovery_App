package com.profilediscovery.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.profilediscovery.ui.components.AppPrimaryButton
import com.profilediscovery.ui.components.AppTextField
import com.profilediscovery.ui.components.ProfileAvatar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.onProfileImageSelected(it.toString()) } }

    LaunchedEffect(state.saveSuccess) {
        if (state.saveSuccess) {
            viewModel.consumeSaveSuccess()
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.hasExistingProfile) "Edit Profile" else "Create Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                ProfileAvatar(imageUrl = state.profileImageUri, size = 110.dp)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = "Upload profile picture",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Tap the camera icon to upload a profile picture",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(24.dp))

            AppTextField(
                value = state.fullName,
                onValueChange = viewModel::onFullNameChange,
                label = "Full Name",
                isError = state.fullNameError != null,
                errorText = state.fullNameError
            )
            Spacer(modifier = Modifier.height(14.dp))
            AppTextField(
                value = state.age,
                onValueChange = viewModel::onAgeChange,
                label = "Age",
                isError = state.ageError != null,
                errorText = state.ageError,
                keyboardType = KeyboardType.Number
            )
            Spacer(modifier = Modifier.height(14.dp))
            AppTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = "Email Address",
                isError = state.emailError != null,
                errorText = state.emailError,
                keyboardType = KeyboardType.Email
            )
            Spacer(modifier = Modifier.height(14.dp))
            AppTextField(
                value = state.phoneNumber,
                onValueChange = viewModel::onPhoneChange,
                label = "Phone Number",
                isError = state.phoneError != null,
                errorText = state.phoneError,
                keyboardType = KeyboardType.Phone
            )
            Spacer(modifier = Modifier.height(14.dp))
            AppTextField(
                value = state.occupation,
                onValueChange = viewModel::onOccupationChange,
                label = "Occupation"
            )
            Spacer(modifier = Modifier.height(14.dp))
            AppTextField(
                value = state.location,
                onValueChange = viewModel::onLocationChange,
                label = "Location"
            )
            Spacer(modifier = Modifier.height(14.dp))
            AppTextField(
                value = state.aboutMe,
                onValueChange = viewModel::onAboutMeChange,
                label = "About Me",
                singleLine = false,
                minLines = 3
            )

            state.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            AppPrimaryButton(text = "Save Profile", onClick = viewModel::saveProfile, isLoading = state.isSaving)
        }
    }
}
