package com.elderassist.app

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.elderassist.app.feature.home.HomeViewModel
import com.elderassist.app.presentation.ElderAssistApp

class MainActivity : ComponentActivity() {

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            val allPermissionsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { perms ->
                viewModel.onAllRuntimePermissionsResult(perms)
            }

            val micLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                viewModel.onMicPermissionResult(granted)
            }

            val contactsLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { perms ->
                val contactsGranted = perms[Manifest.permission.READ_CONTACTS] ?: false
                viewModel.onContactsPermissionResult(contactsGranted)
            }

            LaunchedEffect(state.requestAllPermissionsPrompt) {
                if (state.requestAllPermissionsPrompt) {
                    allPermissionsLauncher.launch(
                        arrayOf(
                            Manifest.permission.RECORD_AUDIO,
                            Manifest.permission.READ_CONTACTS,
                            Manifest.permission.CALL_PHONE
                        )
                    )
                }
            }

            LaunchedEffect(state.requestMicPermissionPrompt) {
                if (state.requestMicPermissionPrompt) {
                    micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }

            LaunchedEffect(state.requestContactsPermissionPrompt) {
                if (state.requestContactsPermissionPrompt) {
                    contactsLauncher.launch(
                        arrayOf(
                            Manifest.permission.READ_CONTACTS,
                            Manifest.permission.CALL_PHONE
                        )
                    )
                }
            }

            ElderAssistApp(
                state = state,
                viewModel = viewModel
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshEnvironmentState()
    }
}
