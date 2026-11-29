package com.elderassist.app.presentation.screens

import com.elderassist.app.core.localization.AppLanguage
import com.elderassist.app.core.localization.AppStrings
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.elderassist.app.core.model.StitchIds

private data class VoiceExampleItem(
    val icon: ImageVector,
    val phrase: String
)

private data class GuideItem(
    val icon: ImageVector,
    val badgeBg: Color,
    val badgeTint: Color,
    val title: String,
    val body: String
)

@Composable
fun HelpTutorialsScreen(
    currentLanguage: AppLanguage = AppLanguage.ENGLISH,
    onListenExample: (String) -> Unit,
    onTryCommand: (String) -> Unit
) {
    var activeGuide by remember { mutableStateOf<GuideItem?>(null) }

    val examples = when (currentLanguage) {
        AppLanguage.ENGLISH -> listOf(
            VoiceExampleItem(Icons.Default.Bluetooth, "Open my Bluetooth settings."),
            VoiceExampleItem(Icons.Default.Wifi, "Take me to Wi-Fi."),
            VoiceExampleItem(Icons.Default.Contacts, "Call Rahul."),
            VoiceExampleItem(Icons.Default.FormatSize, "Make text bigger.")
        )
        AppLanguage.HINDI -> listOf(
            VoiceExampleItem(Icons.Default.Bluetooth, "ब्लूटूथ सेटिंग्स खोलो।"),
            VoiceExampleItem(Icons.Default.Wifi, "वाई-फ़ाई चालू करो।"),
            VoiceExampleItem(Icons.Default.Contacts, "राहुल को कॉल करो।"),
            VoiceExampleItem(Icons.Default.FormatSize, "अक्षर बड़े करो।")
        )
        AppLanguage.MARATHI -> listOf(
            VoiceExampleItem(Icons.Default.Bluetooth, "ब्लूटूथ सेटिंग्ज उघडा."),
            VoiceExampleItem(Icons.Default.Wifi, "वाय-फाय सुरू करा."),
            VoiceExampleItem(Icons.Default.Contacts, "राहुल यांना कॉल करा."),
            VoiceExampleItem(Icons.Default.FormatSize, "अक्षरे मोठी करा.")
        )
    }

    val guides = when (currentLanguage) {
        AppLanguage.ENGLISH -> listOf(
            GuideItem(
                icon = Icons.Default.RecordVoiceOver,
                badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
                badgeTint = MaterialTheme.colorScheme.onTertiaryContainer,
                title = "How to talk to ElderAssist",
                body = "1. Tap Ask ElderAssist at the bottom of any screen.\n2. Speak clearly at your normal pace.\n3. You can also tap the keyboard button next to Ask ElderAssist to type a command anytime."
            ),
            GuideItem(
                icon = Icons.Default.SmartToy,
                badgeBg = MaterialTheme.colorScheme.primaryContainer,
                badgeTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = "Set up Master AI",
                body = "Open the left menu and choose Master AI.\n• Standard commands like Wi-Fi, Bluetooth, and Home work locally without internet.\n• Master AI helps interpret unfamiliar phrases when online."
            ),
            GuideItem(
                icon = Icons.Default.AccessibilityNew,
                badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                badgeTint = MaterialTheme.colorScheme.onSecondaryContainer,
                title = "All-in-one permissions",
                body = "1. When ElderAssist launches, tap Allow All Permissions to grant Microphone, Contacts, and Phone access together.\n2. You can review or manage permissions anytime under Permissions & Privacy in the left menu."
            ),
            GuideItem(
                icon = Icons.Default.Build,
                badgeBg = MaterialTheme.colorScheme.surfaceContainerHigh,
                badgeTint = MaterialTheme.colorScheme.onSurfaceVariant,
                title = "Troubleshooting",
                body = "• Voice not heard? Check Microphone permission in Permissions & Privacy or use the keyboard input.\n• Hotspot page looks different? Some phone makers place Hotspot inside Wireless or Network settings.\n• Want to stop? Tap the red Stop button anytime."
            )
        )
        AppLanguage.HINDI -> listOf(
            GuideItem(
                icon = Icons.Default.RecordVoiceOver,
                badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
                badgeTint = MaterialTheme.colorScheme.onTertiaryContainer,
                title = "ElderAssist से कैसे बात करें",
                body = "1. किसी भी स्क्रीन के नीचे 'ElderAssist से पूछें' दबाएँ।\n2. सामान्य गति से स्पष्ट बोलें।\n3. कभी भी टाइप करने के लिए कीबोर्ड बटन दबा सकते हैं।"
            ),
            GuideItem(
                icon = Icons.Default.SmartToy,
                badgeBg = MaterialTheme.colorScheme.primaryContainer,
                badgeTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = "Master AI सेटअप",
                body = "बाएँ मेनू से Master AI चुनें।\n• Wi-Fi, Bluetooth और होम जैसे सामान्य निर्देश बिना इंटरनेट के चलते हैं।\n• ऑनलाइन होने पर Master AI अनजान वाक्यों को समझने में मदद करता है।"
            ),
            GuideItem(
                icon = Icons.Default.AccessibilityNew,
                badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                badgeTint = MaterialTheme.colorScheme.onSecondaryContainer,
                title = "सभी अनुमतियाँ एक साथ",
                body = "1. ऐप खुलते ही माइक्रोफ़ोन, संपर्क और फ़ोन कॉल के लिए 'सभी अनुमतियाँ दें' दबाएँ।\n2. आप कभी भी बाएँ मेनू के 'गोपनीयता और अनुमतियाँ' से इन्हें देख सकते हैं।"
            ),
            GuideItem(
                icon = Icons.Default.Build,
                badgeBg = MaterialTheme.colorScheme.surfaceContainerHigh,
                badgeTint = MaterialTheme.colorScheme.onSurfaceVariant,
                title = "समस्या निवारण",
                body = "• आवाज़ नहीं सुनाई दे रही? अनुमतियाँ और गोपनीयता में माइक्रोफ़ोन अनुमति जांचें या कीबोर्ड से लिखें।\n• हॉटस्पॉट पेज अलग दिखता है? कुछ फ़ोनों में यह वायरलेस या नेटवर्क सेटिंग्स में होता है।\n• रोकना चाहते हैं? कभी भी लाल रोकें बटन दबाएँ।"
            )
        )
        AppLanguage.MARATHI -> listOf(
            GuideItem(
                icon = Icons.Default.RecordVoiceOver,
                badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
                badgeTint = MaterialTheme.colorScheme.onTertiaryContainer,
                title = "ElderAssist शी कसे बोलावे",
                body = "1. कोणत्याही स्क्रीनच्या तळाशी 'ElderAssist ला विचारा' दाबा.\n2. तुमच्या नेहमीच्या वेगाने स्पष्ट बोला.\n3. तुम्ही कधीही कीबोर्ड बटणावर टॅप करून टाइप करू शकता."
            ),
            GuideItem(
                icon = Icons.Default.SmartToy,
                badgeBg = MaterialTheme.colorScheme.primaryContainer,
                badgeTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = "Master AI सेटअप",
                body = "डाव्या मेनूमधून Master AI निवडा.\n• Wi-Fi, Bluetooth आणि होम सारखे नेहमीचे आदेश इंटरनेटशिवाय चालतात.\n• ऑनलाइन असताना Master AI अनोळखी वाक्ये समजण्यास मदत करतो."
            ),
            GuideItem(
                icon = Icons.Default.AccessibilityNew,
                badgeBg = MaterialTheme.colorScheme.secondaryContainer,
                badgeTint = MaterialTheme.colorScheme.onSecondaryContainer,
                title = "सर्व परवानग्या एकत्र",
                body = "1. ॲप सुरू झाल्यावर मायक्रोफोन, संपर्क आणि कॉलसाठी 'सर्व परवानग्या द्या' दाबा.\n2. तुम्ही कधीही डाव्या मेनूमधील 'गोपनीयता आणि परवानग्या' मधून त्या तपासू शकता."
            ),
            GuideItem(
                icon = Icons.Default.Build,
                badgeBg = MaterialTheme.colorScheme.surfaceContainerHigh,
                badgeTint = MaterialTheme.colorScheme.onSurfaceVariant,
                title = "समस्या निवारण",
                body = "• आवाज ऐकू येत नाही? परवानग्या आणि गोपनीयता मध्ये मायक्रोफोन परवानगी तपासा किंवा कीबोर्ड वापरा.\n• हॉटस्पॉट पेज वेगळे दिसते का? काही फोनमध्ये ते वायरलेस किंवा नेटवर्क सेटिंग्जमध्ये असते.\n• थांबवायचे आहे का? कधीही लाल थांबवा बटण दाबा."
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(StitchIds.SCR_08),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.helpTitle(currentLanguage),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = AppStrings.helpSubtitle(currentLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = AppStrings.trySayingTitle(currentLanguage),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = AppStrings.voiceExamplesBadge(currentLanguage),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        examples.forEach { ex ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onTryCommand(ex.phrase) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ex.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        text = "\"${ex.phrase}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = { onListenExample(ex.phrase) },
                        shape = CircleShape,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AppStrings.listenButton(currentLanguage),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        Text(
            text = AppStrings.guidesTitle(currentLanguage),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        guides.forEach { guide ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { activeGuide = guide }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(guide.badgeBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = guide.icon,
                            contentDescription = null,
                            tint = guide.badgeTint
                        )
                    }

                    Text(
                        text = guide.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(96.dp))
    }

    activeGuide?.let { guide ->
        AlertDialog(
            onDismissRequest = { activeGuide = null },
            title = { Text(guide.title, style = MaterialTheme.typography.headlineSmall) },
            text = { Text(guide.body, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                Button(onClick = { activeGuide = null }) {
                    Text(AppStrings.gotItButton(currentLanguage), maxLines = 1, softWrap = false)
                }
            }
        )
    }
}
