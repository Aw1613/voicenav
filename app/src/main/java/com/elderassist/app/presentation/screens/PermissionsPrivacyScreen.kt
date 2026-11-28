package com.elderassist.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elderassist.app.core.localization.AppStrings
import com.elderassist.app.core.model.StitchIds
import com.elderassist.app.feature.home.HomeUiState
import com.elderassist.app.presentation.components.PermissionStatusCard

@Composable
fun PermissionsPrivacyScreen(
    state: HomeUiState,
    onRequestMicPermission: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenAppSettings: () -> Unit
) {
    val caps = state.capabilities
    val lang = state.preferences.appLanguage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(StitchIds.SCR_06),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = AppStrings.privacyTitle(lang),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = AppStrings.appSettingsSafeBadge(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Text(
                    text = AppStrings.privacyBannerDesc(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = AppStrings.appPermissionsHeader(lang),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = AppStrings.permissionsReadyCount(caps.readyCount, 4, lang),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }

        PermissionStatusCard(
            icon = Icons.Default.Mic,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
            title = AppStrings.permissionMicTitle(lang),
            isReady = caps.microphoneGranted,
            currentLanguage = lang,
            whyWeAsk = AppStrings.permissionMicDesc(lang),
            learnMoreText = AppStrings.permissionMicLearnMore(lang),
            howToTurnOffText = AppStrings.permissionMicTurnOff(lang),
            setupButtonLabel = AppStrings.allowMicrophoneButton(lang),
            onSetupClick = onRequestMicPermission
        )

        PermissionStatusCard(
            icon = Icons.Default.Contacts,
            iconBg = MaterialTheme.colorScheme.secondaryContainer,
            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
            title = AppStrings.permissionContactsTitle(lang),
            isReady = caps.contactsReadGranted && caps.phoneCallGranted,
            currentLanguage = lang,
            whyWeAsk = AppStrings.permissionContactsDesc(lang),
            learnMoreText = AppStrings.permissionContactsLearnMore(lang),
            howToTurnOffText = AppStrings.permissionContactsTurnOff(lang),
            setupButtonLabel = AppStrings.allowContactsButton(lang),
            onSetupClick = onRequestContactsPermission
        )

        val needsRestrictedHint = android.os.Build.VERSION.SDK_INT >= 33 && !caps.accessibilityEnabled
        PermissionStatusCard(
            icon = Icons.Default.AccessibilityNew,
            iconBg = MaterialTheme.colorScheme.tertiaryContainer,
            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
            title = AppStrings.permissionAccessibilityTitle(lang),
            isReady = caps.accessibilityEnabled,
            currentLanguage = lang,
            whyWeAsk = AppStrings.permissionAccessibilityDesc(lang),
            goodToKnow = AppStrings.permissionAccessibilityGoodToKnow(needsRestrictedHint, lang),
            learnMoreText = AppStrings.permissionAccessibilityLearnMore(lang),
            howToTurnOffText = AppStrings.permissionAccessibilityTurnOff(lang),
            setupButtonLabel = if (needsRestrictedHint) {
                AppStrings.openAppInfoStep1(lang)
            } else {
                AppStrings.setUpAccessibilityButton(lang)
            },
            onSetupClick = if (needsRestrictedHint) onOpenAppSettings else onOpenAccessibilitySettings
        )

        if (needsRestrictedHint) {
            OutlinedButton(
                onClick = onOpenAccessibilitySettings,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = AppStrings.openAccessibilityStep2(lang),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        PermissionStatusCard(
            icon = Icons.Default.Wifi,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
            title = AppStrings.permissionInternetTitle(lang),
            isReady = caps.networkAvailable && caps.geminiKeyConfigured,
            currentLanguage = lang,
            statusMissingText = if (!caps.geminiKeyConfigured) {
                AppStrings.keyMissingLabel(lang)
            } else {
                AppStrings.offlineLabel(lang)
            },
            whyWeAsk = AppStrings.permissionInternetDesc(lang),
            learnMoreText = AppStrings.permissionInternetLearnMore(lang),
            howToTurnOffText = AppStrings.permissionInternetTurnOff(lang),
            setupButtonLabel = AppStrings.openAppInfoButton(lang),
            onSetupClick = onOpenAppSettings
        )

        Spacer(modifier = Modifier.height(96.dp))
    }
}
