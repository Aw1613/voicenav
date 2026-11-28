package com.elderassist.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiTethering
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.elderassist.app.core.localization.AppLanguage
import com.elderassist.app.core.localization.AppStrings
import com.elderassist.app.core.model.ActionId
import com.elderassist.app.core.model.AssistantAction
import com.elderassist.app.core.model.SettingDestination
import com.elderassist.app.core.model.StitchIds

private data class SettingShortcutRow(
    val actionId: ActionId?,
    val destination: SettingDestination,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val useWarmBadge: Boolean
)

@Composable
fun SettingsNavigationScreen(
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onOpenSetting: (SettingDestination) -> Unit,
    onGlobalNav: (AssistantAction) -> Unit
) {
    val rows = listOf(
        SettingShortcutRow(
            ActionId.OPEN_WIFI,
            SettingDestination.WIFI,
            AppStrings.settingTitle(SettingDestination.WIFI, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.WIFI, currentLanguage),
            Icons.Default.Wifi,
            false
        ),
        SettingShortcutRow(
            ActionId.OPEN_BLUETOOTH,
            SettingDestination.BLUETOOTH,
            AppStrings.settingTitle(SettingDestination.BLUETOOTH, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.BLUETOOTH, currentLanguage),
            Icons.Default.Bluetooth,
            false
        ),
        SettingShortcutRow(
            null,
            SettingDestination.MOBILE_DATA,
            AppStrings.settingTitle(SettingDestination.MOBILE_DATA, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.MOBILE_DATA, currentLanguage),
            Icons.Default.SignalCellularAlt,
            true
        ),
        SettingShortcutRow(
            ActionId.OPEN_HOTSPOT,
            SettingDestination.HOTSPOT,
            AppStrings.settingTitle(SettingDestination.HOTSPOT, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.HOTSPOT, currentLanguage),
            Icons.Default.WifiTethering,
            true
        ),
        SettingShortcutRow(
            null,
            SettingDestination.AIRPLANE_MODE,
            AppStrings.settingTitle(SettingDestination.AIRPLANE_MODE, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.AIRPLANE_MODE, currentLanguage),
            Icons.Default.AirplanemodeActive,
            false
        ),
        SettingShortcutRow(
            ActionId.OPEN_DISPLAY,
            SettingDestination.DISPLAY,
            AppStrings.settingTitle(SettingDestination.DISPLAY, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.DISPLAY, currentLanguage),
            Icons.Default.Brightness6,
            true
        ),
        SettingShortcutRow(
            ActionId.OPEN_SOUND,
            SettingDestination.SOUND,
            AppStrings.settingTitle(SettingDestination.SOUND, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.SOUND, currentLanguage),
            Icons.AutoMirrored.Filled.VolumeUp,
            false
        ),
        SettingShortcutRow(
            ActionId.OPEN_ACCESSIBILITY,
            SettingDestination.ACCESSIBILITY,
            AppStrings.settingTitle(SettingDestination.ACCESSIBILITY, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.ACCESSIBILITY, currentLanguage),
            Icons.Default.AccessibilityNew,
            true
        ),
        SettingShortcutRow(
            ActionId.OPEN_BATTERY,
            SettingDestination.BATTERY,
            AppStrings.settingTitle(SettingDestination.BATTERY, currentLanguage),
            AppStrings.settingSubtitle(SettingDestination.BATTERY, currentLanguage),
            Icons.Default.BatteryChargingFull,
            true
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(StitchIds.SCR_03),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = AppStrings.quickSettingsTitle(currentLanguage),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = AppStrings.navSettings(currentLanguage),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        rows.forEach { item ->
            val badgeBg = if (item.useWarmBadge) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            val badgeTint = if (item.useWarmBadge) {
                MaterialTheme.colorScheme.onTertiaryContainer
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenSetting(item.destination) }
                    .testTag(item.actionId?.code ?: "SETTING_${item.destination.name}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = badgeTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // System Navigation (ACT-13, ACT-14, ACT-15)
        Text(
            text = AppStrings.navigationControlsTitle(currentLanguage),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val navButtons = listOf(
                Triple(AssistantAction.GoHome, Icons.Default.Home, AppStrings.goHome(currentLanguage)) to ActionId.GO_HOME.code,
                Triple(AssistantAction.GoBack, Icons.AutoMirrored.Filled.ArrowBack, AppStrings.goBack(currentLanguage)) to ActionId.GO_BACK.code,
                Triple(AssistantAction.OpenRecents, Icons.Default.ViewCarousel, AppStrings.recentApps(currentLanguage)) to ActionId.OPEN_RECENTS.code
            )
            navButtons.forEach { (item, tag) ->
                val (action, icon, label) = item
                OutlinedButton(
                    onClick = { onGlobalNav(action) },
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(70.dp)
                        .testTag(tag)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = androidx.compose.ui.unit.TextUnit(12f, androidx.compose.ui.unit.TextUnitType.Sp)),
                            maxLines = 1,
                            softWrap = false,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(96.dp))
    }
}
