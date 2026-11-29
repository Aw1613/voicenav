package com.elderassist.app.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.elderassist.app.core.localization.AppLanguage
import com.elderassist.app.core.localization.AppStrings
import com.elderassist.app.core.model.ClarificationOption
import com.elderassist.app.core.model.ContactCandidate
import com.elderassist.app.core.model.SettingDestination
import com.elderassist.app.core.model.StitchIds
import com.elderassist.app.core.model.TaskStatus
import com.elderassist.app.feature.home.HomeUiState
import com.elderassist.app.feature.home.PendingClarification
import com.elderassist.app.feature.home.PendingContactChoice
import kotlinx.coroutines.delay

/**
 * 11-stop warm conversational gradient from the provided HTML design specification.
 */
private val WarmConversationalGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF7D3B1E),
        Color(0xFF844423),
        Color(0xFF91542A),
        Color(0xFFA16533),
        Color(0xFFB37C43),
        Color(0xFFBE8A49),
        Color(0xFFC59C67),
        Color(0xFFCFB692),
        Color(0xFFD0C5B1),
        Color(0xFFD2D3D3),
        Color(0xFFD0D9E4)
    )
)

@Composable
fun HomeScreen(
    state: HomeUiState,
    onMenuClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onQuickSetting: (SettingDestination) -> Unit,
    onGoHome: () -> Unit,
    onProposeCreateContact: (String, String) -> Unit,
    onRetryTranscript: () -> Unit,
    onStopCancel: () -> Unit,
    onSelectClarification: (ClarificationOption) -> Unit,
    onSelectContact: (ContactCandidate) -> Unit,
    onDismissContactChoice: () -> Unit,
    onOpenPermissions: () -> Unit,
    onLanguageClick: () -> Unit,
    onMicClick: () -> Unit,
    onToggleText: (Boolean) -> Unit,
    onManualInputChange: (String) -> Unit,
    onSubmitManual: () -> Unit
) {
    var showCreateContactDialog by remember { mutableStateOf(false) }
    var cardDismissedManually by remember { mutableStateOf(false) }
    val currentLanguage = state.preferences.appLanguage

    // Determine if dynamic message card should be visible
    val hasActiveContent = state.isListening ||
        state.transcript.isNotBlank() ||
        state.statusDetail != null ||
        state.lastAssistantReply != null ||
        state.lastError != null ||
        state.pendingContactChoice != null ||
        state.pendingClarification != null ||
        state.status == TaskStatus.RUNNING

    val showDynamicCard = !cardDismissedManually && hasActiveContent

    // Persistence: Keep the card visible for > 30 seconds (35 seconds) after speaking/actions finish
    LaunchedEffect(
        state.isListening,
        state.transcript,
        state.statusDetail,
        state.lastAssistantReply,
        state.lastError,
        state.pendingContactChoice,
        state.pendingClarification
    ) {
        if (state.isListening || state.pendingContactChoice != null || state.pendingClarification != null) {
            cardDismissedManually = false
        } else if (state.transcript.isNotBlank() || state.statusDetail != null || state.lastAssistantReply != null || state.lastError != null) {
            cardDismissedManually = false
            // Keep card visible for 35 seconds before auto-dismissing
            delay(35_000L)
            cardDismissedManually = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmConversationalGradient)
            .testTag(StitchIds.SCR_01)
    ) {
        // 1. Procedural Animated Orbital Canvas (Arcs, Orbs, and Sparkles)
        OrbitalBackgroundCanvas(
            modifier = Modifier.fillMaxSize()
        )

        // 2. Invisible backdrop to dismiss the dynamic message card on outside tap
        if (showDynamicCard) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        cardDismissedManually = true
                    }
            )
        }

        // 3. Main Content Column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Header: Menu on left, Tune/Settings on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = Color.White.copy(alpha = 0.95f),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Assistant Settings",
                        tint = Color.White.copy(alpha = 0.95f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Upper middle Hero Title area: "Elder\nAssist"
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "Elder\nAssist",
                    color = Color.White,
                    fontSize = 54.sp,
                    lineHeight = 56.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.2).sp,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.35f),
                            offset = Offset(0f, 4f),
                            blurRadius = 12f
                        )
                    ),
                    modifier = Modifier.semantics { heading() }
                )
            }

            // Preset Action Chips (Hotspot, Bluetooth, Take me Home, Add Contact)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // 1. Turn on Hotspot (Primary Blue Pill)
                ActionChip(
                    text = AppStrings.hotspot(currentLanguage),
                    icon = Icons.Default.WifiTethering,
                    containerColor = Color(0xFF005BB2),
                    contentColor = Color.White,
                    borderColor = Color.White.copy(alpha = 0.25f),
                    onClick = { onQuickSetting(SettingDestination.HOTSPOT) }
                )

                // 2. Bluetooth Settings (Glass Pill)
                ActionChip(
                    text = AppStrings.bluetooth(currentLanguage),
                    icon = Icons.Default.Bluetooth,
                    containerColor = Color.White.copy(alpha = 0.82f),
                    contentColor = Color(0xFF2A1408),
                    iconTint = Color(0xFF424752),
                    borderColor = Color.White.copy(alpha = 0.45f),
                    onClick = { onQuickSetting(SettingDestination.BLUETOOTH) }
                )

                // 3. Take me Home (Glass Pill)
                ActionChip(
                    text = AppStrings.home(currentLanguage),
                    icon = Icons.Default.Home,
                    containerColor = Color.White.copy(alpha = 0.82f),
                    contentColor = Color(0xFF2A1408),
                    iconTint = Color(0xFF424752),
                    borderColor = Color.White.copy(alpha = 0.45f),
                    onClick = onGoHome
                )

                // 4. Add a Contact (Glass Pill)
                ActionChip(
                    text = AppStrings.addContact(currentLanguage),
                    icon = Icons.Default.PersonAdd,
                    containerColor = Color.White.copy(alpha = 0.82f),
                    contentColor = Color(0xFF2A1408),
                    iconTint = Color(0xFF424752),
                    borderColor = Color.White.copy(alpha = 0.45f),
                    onClick = { showCreateContactDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dynamic Message & Error Box (Sits directly above the pill bar, dynamically expands, stays > 30s)
            AnimatedVisibility(
                visible = showDynamicCard,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 3 })
            ) {
                DynamicMessageBox(
                    state = state,
                    currentLanguage = currentLanguage,
                    onClose = { cardDismissedManually = true },
                    onRetryTranscript = onRetryTranscript,
                    onSelectContact = onSelectContact,
                    onDismissContactChoice = onDismissContactChoice,
                    onSelectClarification = onSelectClarification,
                    onOpenPermissions = onOpenPermissions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            // Bottom Pill Bar with Language Toggle inside (ENG / HIN / MAR)
            BottomControlPillBar(
                isListening = state.isListening,
                isTextOpen = state.isTextSheetOpen,
                manualInput = state.manualInput,
                currentLanguage = currentLanguage,
                onLanguageClick = onLanguageClick,
                onMicClick = onMicClick,
                onToggleText = onToggleText,
                onManualInputChange = onManualInputChange,
                onSubmitManual = onSubmitManual,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }

    // Add Contact Dialog
    if (showCreateContactDialog) {
        AddContactDialog(
            currentLanguage = currentLanguage,
            onDismiss = { showCreateContactDialog = false },
            onSubmit = { name, phone ->
                showCreateContactDialog = false
                onProposeCreateContact(name, phone)
            }
        )
    }
}

/**
 * Tactical Action Chip pill matching the HTML styling.
 */
@Composable
private fun ActionChip(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    iconTint: Color = contentColor,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 3.dp,
        modifier = Modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = text,
                color = contentColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Dynamic message card sitting directly above the pill bar.
 * Pure black `#000000`, rounded 28.dp, border `#2E2E2E`, shadow 16.dp.
 * Dynamically expands when transcripts, replies, candidate lists, or errors are present.
 */
@Composable
private fun DynamicMessageBox(
    state: HomeUiState,
    currentLanguage: AppLanguage,
    onClose: () -> Unit,
    onRetryTranscript: () -> Unit,
    onSelectContact: (ContactCandidate) -> Unit,
    onDismissContactChoice: () -> Unit,
    onSelectClarification: (ClarificationOption) -> Unit,
    onOpenPermissions: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF000000)),
        border = BorderStroke(1.dp, Color(0xFF2E2E2E)),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
        modifier = modifier
            .animateContentSize()
            .heightIn(max = 420.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status row with animated waveform + dismiss close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isListening) {
                        AudioEqualizerWaveform()
                        Text(
                            text = AppStrings.listeningNow(currentLanguage),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = state.statusHeadline,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Live user transcript: "You asked: <transcript>"
            if (state.transcript.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.youAskedLabel(currentLanguage),
                            color = Color.White.copy(alpha = 0.60f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "\"${state.transcript}\"",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 24.sp
                        )
                    }
                    IconButton(
                        onClick = onRetryTranscript,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Retry",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Assistant reply / status detail
            state.statusDetail?.let { detail ->
                Text(
                    text = detail,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 24.sp
                )
            }

            // Error display
            if (state.lastError != null || state.status == TaskStatus.FAILED) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFFFB4AB),
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.lastError ?: "An unexpected issue occurred.",
                            color = Color(0xFFFFDAD6),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (!state.hasMicPermission || !state.hasContactsPermission || !state.hasPhoneCallPermission) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onOpenPermissions,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, Color(0xFFFFB4AB)),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text(
                                    text = AppStrings.checkPermissionsButton(currentLanguage),
                                    color = Color(0xFFFFDAD6),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Multiple Contact Selection (disambiguation when confusion is present)
            state.pendingContactChoice?.let { choice ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = AppStrings.multipleContactsFound(choice.candidates.size, choice.query, currentLanguage),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap a contact below to call or message directly:",
                        color = Color.White.copy(alpha = 0.70f),
                        fontSize = 13.sp
                    )

                    choice.candidates.forEach { candidate ->
                        val initials = candidate.displayName
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.first().uppercase() }
                            .ifEmpty { "?" }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1E1E1E),
                            border = BorderStroke(1.dp, Color(0xFF383838)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectContact(candidate) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF005BB2)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = candidate.displayName,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                    candidate.phoneHint?.let { hint ->
                                        Text(
                                            text = AppStrings.phoneHintLabel(hint, currentLanguage),
                                            fontSize = 13.sp,
                                            color = Color.White.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onDismissContactChoice,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text(
                            text = AppStrings.cancel(currentLanguage),
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Clarification Options
            state.pendingClarification?.let { clarification ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = clarification.question,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    clarification.options.forEach { option ->
                        Button(
                            onClick = { onSelectClarification(option) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005BB2)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = option.label,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Bottom Pill Bar containing the Language Toggle button (ENG/HIN/MAR) inside alongside the Speak button.
 */
@Composable
private fun BottomControlPillBar(
    isListening: Boolean,
    isTextOpen: Boolean,
    manualInput: String,
    currentLanguage: AppLanguage,
    onLanguageClick: () -> Unit,
    onMicClick: () -> Unit,
    onToggleText: (Boolean) -> Unit,
    onManualInputChange: (String) -> Unit,
    onSubmitManual: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.60f)),
        shadowElevation = 10.dp,
        modifier = modifier
    ) {
        if (!isTextOpen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Language Selection Button inside the pill
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF6F3EE),
                    modifier = Modifier.size(52.dp)
                ) {
                    IconButton(
                        onClick = onLanguageClick,
                        modifier = Modifier
                            .size(52.dp)
                            .semantics { contentDescription = "Change Language" }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = null,
                                tint = Color(0xFF1C1C19),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = currentLanguage.badgeLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF005BB2)
                            )
                        }
                    }
                }

                // Center Speak button
                Button(
                    onClick = onMicClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isListening) Color(0xFFFE9572) else Color(0xFF99462A),
                        contentColor = if (isListening) Color(0xFF762C12) else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isListening) {
                            AppStrings.listeningNow(currentLanguage)
                        } else {
                            AppStrings.tapToSpeak(currentLanguage)
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Keyboard Toggle Button
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFF6F3EE),
                    modifier = Modifier.size(52.dp)
                ) {
                    IconButton(
                        onClick = { onToggleText(true) },
                        modifier = Modifier
                            .size(52.dp)
                            .semantics { contentDescription = "Type command" }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Keyboard,
                            contentDescription = null,
                            tint = Color(0xFF1C1C19),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        } else {
            // Text input mode inside the pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Switch back to voice
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFFDBD0),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = { onToggleText(false) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Switch to Voice",
                            tint = Color(0xFF390B00),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Text field input
                BasicTextField(
                    value = manualInput,
                    onValueChange = onManualInputChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color(0xFF1C1C19),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = { onSubmitManual() }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    decorationBox = { innerTextField ->
                        if (manualInput.isEmpty()) {
                            Text(
                                text = AppStrings.askElderAssist(currentLanguage),
                                color = Color(0xFF727783),
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                )

                // Submit button
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF005BB2),
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = onSubmitManual,
                        enabled = manualInput.isNotBlank(),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 4-Bar procedural Equalizer Waveform animation matching HTML audio equalizer.
 */
@Composable
private fun AudioEqualizerWaveform(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "audioEq")
    val h1 by transition.animateFloat(
        initialValue = 6f, targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h1"
    )
    val h2 by transition.animateFloat(
        initialValue = 16f, targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(550, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h2"
    )
    val h3 by transition.animateFloat(
        initialValue = 8f, targetValue = 22f,
        animationSpec = infiniteRepeatable(tween(850, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h3"
    )
    val h4 by transition.animateFloat(
        initialValue = 18f, targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(620, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h4"
    )

    Row(
        modifier = modifier.height(24.dp),
        horizontalArrangement = Arrangement.spacedBy(3.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(h1, h2, h3, h4).forEach { heightVal ->
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(heightVal.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

/**
 * Hardware-accelerated Canvas drawing 6 orbital arcs, travelling glowing orbs, and star sparkles.
 */
@Composable
private fun OrbitalBackgroundCanvas(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "orbits")
    val orbitProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitProgress"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val sparklePulse by transition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparklePulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val scaleX = w / 400f
        val scaleY = h / 880f

        // 6 SVG arcs converted to quadratic bezier curves
        val arcs = listOf(
            Triple(Offset(-120f, 490f), Offset(200f, 420f), Offset(520f, 440f)) to Pair(0.34f, 1.0f),
            Triple(Offset(-100f, 420f), Offset(200f, 350f), Offset(500f, 370f)) to Pair(0.38f, 1.1f),
            Triple(Offset(-80f, 340f), Offset(200f, 290f), Offset(480f, 310f)) to Pair(0.36f, 1.0f),
            Triple(Offset(-60f, 270f), Offset(200f, 230f), Offset(460f, 260f)) to Pair(0.32f, 0.9f),
            Triple(Offset(-80f, 570f), Offset(200f, 500f), Offset(480f, 520f)) to Pair(0.34f, 1.0f),
            Triple(Offset(-90f, 650f), Offset(200f, 580f), Offset(490f, 610f)) to Pair(0.28f, 0.9f)
        )

        arcs.forEachIndexed { index, (pts, strokeInfo) ->
            val (p0, p1, p2) = pts
            val (alpha, strokeW) = strokeInfo
            val path = Path().apply {
                moveTo(p0.x * scaleX, p0.y * scaleY)
                quadraticBezierTo(p1.x * scaleX, p1.y * scaleY, p2.x * scaleX, p2.y * scaleY)
            }
            drawPath(
                path = path,
                color = Color.White.copy(alpha = alpha),
                style = Stroke(width = strokeW * scaleX, cap = StrokeCap.Round)
            )

            // Traveling orb position
            val offsetT = (orbitProgress + index * 0.16f) % 1f
            val omt = 1f - offsetT
            val orbX = (omt * omt * p0.x + 2 * omt * offsetT * p1.x + offsetT * offsetT * p2.x) * scaleX
            val orbY = (omt * omt * p0.y + 2 * omt * offsetT * p1.y + offsetT * offsetT * p2.y) * scaleY

            // Soft edge fade out
            val edgeFade = when {
                offsetT < 0.08f -> offsetT / 0.08f
                offsetT > 0.92f -> (1f - offsetT) / 0.08f
                else -> 1f
            }

            // Outer soft glow halo
            drawCircle(
                color = Color.White.copy(alpha = (pulse * 0.60f * edgeFade).coerceIn(0f, 1f)),
                radius = 9f * scaleX,
                center = Offset(orbX, orbY)
            )
            // Inner core dot
            drawCircle(
                color = Color.White.copy(alpha = edgeFade),
                radius = 3f * scaleX,
                center = Offset(orbX, orbY)
            )
        }

        // 4-point star sparkles
        listOf(Offset(310f, 395f), Offset(85f, 290f)).forEachIndexed { idx, centerPt ->
            val cx = centerPt.x * scaleX
            val cy = centerPt.y * scaleY
            val sAlpha = if (idx == 0) sparklePulse else (1.15f - sparklePulse).coerceIn(0f, 1f)
            val starR = 8f * scaleX

            val starPath = Path().apply {
                moveTo(cx, cy - starR)
                quadraticBezierTo(cx, cy, cx + starR, cy)
                quadraticBezierTo(cx, cy, cx, cy + starR)
                quadraticBezierTo(cx, cy, cx - starR, cy)
                quadraticBezierTo(cx, cy, cx, cy - starR)
                close()
            }
            drawPath(
                path = starPath,
                color = Color.White.copy(alpha = sAlpha * 0.90f)
            )
            drawCircle(
                color = Color.White.copy(alpha = sAlpha * 0.35f),
                radius = starR * 1.6f,
                center = Offset(cx, cy)
            )
        }
    }
}

/**
 * Add Contact Dialog
 */
@Composable
fun AddContactDialog(
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = AppStrings.addContactTitle(currentLanguage),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(AppStrings.nameLabel(currentLanguage)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(AppStrings.phoneLabel(currentLanguage)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                error?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(AppStrings.cancel(currentLanguage))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                error = AppStrings.pleaseEnterValidName(currentLanguage)
                            } else if (phone.isBlank()) {
                                error = AppStrings.pleaseEnterValidPhone(currentLanguage)
                            } else {
                                onSubmit(name.trim(), phone.trim())
                            }
                        },
                        shape = CircleShape
                    ) {
                        Text(AppStrings.saveContact(currentLanguage))
                    }
                }
            }
        }
    }
}
