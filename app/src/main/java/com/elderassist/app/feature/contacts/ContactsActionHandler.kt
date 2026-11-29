package com.elderassist.app.feature.contacts

import com.elderassist.app.core.model.ActionExecutionResult
import com.elderassist.app.core.model.AssistantAction
import com.elderassist.app.core.policy.ActionPolicy
import com.elderassist.app.execution.IntentExecutor

import com.elderassist.app.core.localization.AppLanguage
import com.elderassist.app.core.localization.AppStrings
import com.elderassist.app.core.model.ContactCandidate
import com.elderassist.app.intelligence.GeminiEntityMatcher

class ContactsActionHandler(
    private val contactsRepository: ContactsRepository,
    private val intentExecutor: IntentExecutor,
    private val geminiEntityMatcher: GeminiEntityMatcher? = null
) {

    fun openContacts(): ActionExecutionResult {
        val outcome = intentExecutor.openContactsApp()
        return if (outcome.launched) {
            ActionExecutionResult.Executed(
                message = "I've opened your Contacts app.",
                openedPackage = outcome.resolvedPackage
            )
        } else {
            ActionExecutionResult.Failed(
                userMessage = outcome.errorMessage ?: "I couldn't open Contacts on this phone."
            )
        }
    }

    fun callContact(
        recipient: String,
        confirmationGranted: Boolean = false,
        appLanguage: AppLanguage = AppLanguage.ENGLISH
    ): ActionExecutionResult {
        val clean = recipient.trim()
        val digits = clean.filter { it.isDigit() || it == '+' }

        // Raw phone number
        if (digits.length >= 7) {
            if (!confirmationGranted) {
                return ActionExecutionResult.NeedsConfirmation(
                    title = AppStrings.callConfirmationTitle(clean, appLanguage),
                    previewMessage = AppStrings.callConfirmationMessage(clean, clean, isWhatsApp = false, appLanguage),
                    action = AssistantAction.PlaceCall(clean)
                )
            }
            val outcome = intentExecutor.placeCall(clean, directCall = true)
            return if (outcome.launched) {
                ActionExecutionResult.Executed(AppStrings.callingNotification(clean, appLanguage))
            } else {
                ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not place call.")
            }
        }

        // Contact name resolution
        if (contactsRepository.hasReadPermission()) {
            val matches = contactsRepository.searchContacts(clean)

            // When confusion is present (multiple matches exist), return the list of contacts
            if (matches.size > 1) {
                val sorted = matches.sortedByDescending {
                    when {
                        it.displayName.trim().equals(clean, ignoreCase = true) -> 3
                        it.displayName.trim().equals("my $clean", ignoreCase = true) -> 2
                        it.displayName.trim().startsWith(clean, ignoreCase = true) -> 1
                        else -> 0
                    }
                }
                return ActionExecutionResult.NeedsContactSelection(
                    query = clean,
                    candidates = sorted,
                    pendingAction = AssistantAction.PlaceCall(clean)
                )
            }

            var resolvedTarget: ContactCandidate? = if (matches.size == 1) matches.first() else null

            // If still no unambiguous match, query contacts and invoke Gemini AI String Matcher
            if (resolvedTarget == null) {
                val allContacts = contactsRepository.getAllContacts(limit = 100)
                if (allContacts.isNotEmpty()) {
                    val candidateNames = allContacts.map { it.displayName }
                    val matchedName = geminiEntityMatcher?.matchContact(clean, candidateNames, appLanguage)
                    if (matchedName != null) {
                        val aiMatches = allContacts.filter {
                            it.displayName.contains(matchedName, ignoreCase = true) ||
                            matchedName.contains(it.displayName, ignoreCase = true)
                        }
                        if (aiMatches.size > 1) {
                            return ActionExecutionResult.NeedsContactSelection(
                                query = clean,
                                candidates = aiMatches,
                                pendingAction = AssistantAction.PlaceCall(clean)
                            )
                        } else if (aiMatches.isNotEmpty()) {
                            resolvedTarget = aiMatches.first()
                        } else {
                            resolvedTarget = allContacts.firstOrNull { it.displayName.equals(matchedName, ignoreCase = true) }
                        }
                    }
                }
            }

            if (resolvedTarget != null) {
                val phone = resolvedTarget.rawPhoneNumber ?: resolvedTarget.phoneHint ?: resolvedTarget.displayName
                if (!confirmationGranted) {
                    return ActionExecutionResult.NeedsConfirmation(
                        title = AppStrings.callConfirmationTitle(resolvedTarget.displayName, appLanguage),
                        previewMessage = AppStrings.callConfirmationMessage(resolvedTarget.displayName, phone, isWhatsApp = false, appLanguage),
                        action = AssistantAction.PlaceCall(phone)
                    )
                }
                val outcome = intentExecutor.placeCall(phone, directCall = true)
                return if (outcome.launched) {
                    ActionExecutionResult.Executed(AppStrings.callingNotification(resolvedTarget.displayName, appLanguage))
                } else {
                    ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not place call.")
                }
            }
        }

        // Fallback if not found in address book
        if (!confirmationGranted) {
            return ActionExecutionResult.NeedsConfirmation(
                title = AppStrings.callConfirmationTitle(clean, appLanguage),
                previewMessage = AppStrings.callConfirmationMessage(clean, clean, isWhatsApp = false, appLanguage),
                action = AssistantAction.PlaceCall(clean)
            )
        }
        val outcome = intentExecutor.placeCall(clean, directCall = true)
        return if (outcome.launched) {
            ActionExecutionResult.Executed(AppStrings.callingNotification(clean, appLanguage))
        } else {
            ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not open phone dialer.")
        }
    }

    fun callWhatsAppContact(
        recipient: String,
        isVideo: Boolean,
        confirmationGranted: Boolean = false,
        appLanguage: AppLanguage = AppLanguage.ENGLISH
    ): ActionExecutionResult {
        val clean = recipient.trim()
        val digits = clean.filter { it.isDigit() || it == '+' }
        val callType = if (isVideo) "WhatsApp video call" else "WhatsApp call"

        if (digits.length >= 7) {
            if (!confirmationGranted) {
                return ActionExecutionResult.NeedsConfirmation(
                    title = AppStrings.whatsAppCallConfirmationTitle(clean, isVideo, appLanguage),
                    previewMessage = AppStrings.whatsAppCallConfirmationMessage(clean, clean, isVideo, appLanguage),
                    action = AssistantAction.PlaceWhatsAppCall(clean, isVideo = isVideo)
                )
            }
            val outcome = intentExecutor.placeWhatsAppCall(clean, isVideo = isVideo)
            return if (outcome.launched) {
                ActionExecutionResult.Executed(AppStrings.whatsAppCallingNotification(clean, isVideo, appLanguage))
            } else {
                ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not start $callType.")
            }
        }

        if (contactsRepository.hasReadPermission()) {
            val matches = contactsRepository.searchContacts(clean)

            // When confusion is present (multiple matches exist), return the list of contacts
            if (matches.size > 1) {
                val sorted = matches.sortedByDescending {
                    when {
                        it.displayName.trim().equals(clean, ignoreCase = true) -> 3
                        it.displayName.trim().equals("my $clean", ignoreCase = true) -> 2
                        it.displayName.trim().startsWith(clean, ignoreCase = true) -> 1
                        else -> 0
                    }
                }
                return ActionExecutionResult.NeedsContactSelection(
                    query = clean,
                    candidates = sorted,
                    pendingAction = AssistantAction.PlaceWhatsAppCall(clean, isVideo = isVideo)
                )
            }

            var resolvedTarget: ContactCandidate? = if (matches.size == 1) matches.first() else null

            // If not found, use Gemini AI String Matcher
            if (resolvedTarget == null) {
                val allContacts = contactsRepository.getAllContacts(limit = 100)
                if (allContacts.isNotEmpty()) {
                    val candidateNames = allContacts.map { it.displayName }
                    val matchedName = geminiEntityMatcher?.matchContact(clean, candidateNames, appLanguage)
                    if (matchedName != null) {
                        val aiMatches = allContacts.filter {
                            it.displayName.contains(matchedName, ignoreCase = true) ||
                            matchedName.contains(it.displayName, ignoreCase = true)
                        }
                        if (aiMatches.size > 1) {
                            return ActionExecutionResult.NeedsContactSelection(
                                query = clean,
                                candidates = aiMatches,
                                pendingAction = AssistantAction.PlaceWhatsAppCall(clean, isVideo = isVideo)
                            )
                        } else if (aiMatches.isNotEmpty()) {
                            resolvedTarget = aiMatches.first()
                        } else {
                            resolvedTarget = allContacts.firstOrNull { it.displayName.equals(matchedName, ignoreCase = true) }
                        }
                    }
                }
            }

            if (resolvedTarget != null) {
                val phone = resolvedTarget.rawPhoneNumber ?: resolvedTarget.phoneHint ?: resolvedTarget.displayName
                if (!confirmationGranted) {
                    return ActionExecutionResult.NeedsConfirmation(
                        title = AppStrings.whatsAppCallConfirmationTitle(resolvedTarget.displayName, isVideo, appLanguage),
                        previewMessage = AppStrings.whatsAppCallConfirmationMessage(resolvedTarget.displayName, phone, isVideo, appLanguage),
                        action = AssistantAction.PlaceWhatsAppCall(phone, isVideo = isVideo)
                    )
                }
                val outcome = intentExecutor.placeWhatsAppCall(phone, isVideo = isVideo, contactId = resolvedTarget.contactId)
                return if (outcome.launched) {
                    ActionExecutionResult.Executed(AppStrings.whatsAppCallingNotification(resolvedTarget.displayName, isVideo, appLanguage))
                } else {
                    ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not start $callType.")
                }
            }
        }

        if (!confirmationGranted) {
            return ActionExecutionResult.NeedsConfirmation(
                title = AppStrings.whatsAppCallConfirmationTitle(clean, isVideo, appLanguage),
                previewMessage = AppStrings.whatsAppCallConfirmationMessage(clean, clean, isVideo, appLanguage),
                action = AssistantAction.PlaceWhatsAppCall(clean, isVideo = isVideo)
            )
        }
        val outcome = intentExecutor.placeWhatsAppCall(clean, isVideo = isVideo)
        return if (outcome.launched) {
            ActionExecutionResult.Executed(AppStrings.whatsAppCallingNotification(clean, isVideo, appLanguage))
        } else {
            ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not start $callType.")
        }
    }

    fun messageContact(
        recipient: String,
        messageBody: String? = null,
        confirmationGranted: Boolean = false,
        appLanguage: AppLanguage = AppLanguage.ENGLISH
    ): ActionExecutionResult {
        val clean = recipient.trim()
        val digits = clean.filter { it.isDigit() || it == '+' }

        // Raw phone number
        if (digits.length in 7..15 && clean.all { it.isDigit() || it == '+' || it == '-' || it == ' ' || it == '(' || it == ')' }) {
            val outcome = intentExecutor.launchSmsTo(clean, messageBody)
            return if (outcome.launched) {
                ActionExecutionResult.Executed("Opening Messages for $clean.")
            } else {
                ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not open Messages.")
            }
        }

        if (contactsRepository.hasReadPermission()) {
            val matches = contactsRepository.searchContacts(clean)

            // When confusion is present (multiple matches exist), return the list of contacts
            if (matches.size > 1) {
                val sorted = matches.sortedByDescending {
                    when {
                        it.displayName.trim().equals(clean, ignoreCase = true) -> 3
                        it.displayName.trim().equals("my $clean", ignoreCase = true) -> 2
                        it.displayName.trim().startsWith(clean, ignoreCase = true) -> 1
                        else -> 0
                    }
                }
                return ActionExecutionResult.NeedsContactSelection(
                    query = clean,
                    candidates = sorted,
                    pendingAction = AssistantAction.SendMessage(clean, messageBody)
                )
            }

            var resolvedTarget: ContactCandidate? = if (matches.size == 1) matches.first() else null

            // If not found, use Gemini AI String Matcher
            if (resolvedTarget == null) {
                val allContacts = contactsRepository.getAllContacts(limit = 100)
                if (allContacts.isNotEmpty()) {
                    val candidateNames = allContacts.map { it.displayName }
                    val matchedName = geminiEntityMatcher?.matchContact(clean, candidateNames, appLanguage)
                    if (matchedName != null) {
                        val aiMatches = allContacts.filter {
                            it.displayName.contains(matchedName, ignoreCase = true) ||
                            matchedName.contains(it.displayName, ignoreCase = true)
                        }
                        if (aiMatches.size > 1) {
                            return ActionExecutionResult.NeedsContactSelection(
                                query = clean,
                                candidates = aiMatches,
                                pendingAction = AssistantAction.SendMessage(clean, messageBody)
                            )
                        } else if (aiMatches.isNotEmpty()) {
                            resolvedTarget = aiMatches.first()
                        } else {
                            resolvedTarget = allContacts.firstOrNull { it.displayName.equals(matchedName, ignoreCase = true) }
                        }
                    }
                }
            }

            if (resolvedTarget != null) {
                val phone = resolvedTarget.rawPhoneNumber ?: resolvedTarget.phoneHint ?: resolvedTarget.displayName
                val outcome = intentExecutor.launchSmsTo(phone, messageBody)
                return if (outcome.launched) {
                    ActionExecutionResult.Executed("Opening Messages for ${resolvedTarget.displayName}.")
                } else {
                    ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not open Messages.")
                }
            }
        }

        val outcome = intentExecutor.launchSmsTo(clean, messageBody)
        return if (outcome.launched) {
            ActionExecutionResult.Executed("Opening Messages for $clean.")
        } else {
            ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not open Messages.")
        }
    }

        if (!confirmationGranted) {
            return ActionExecutionResult.NeedsConfirmation(
                title = AppStrings.whatsAppCallConfirmationTitle(clean, isVideo, appLanguage),
                previewMessage = AppStrings.whatsAppCallConfirmationMessage(clean, clean, isVideo, appLanguage),
                action = AssistantAction.PlaceWhatsAppCall(clean, isVideo = isVideo)
            )
        }
        val outcome = intentExecutor.placeWhatsAppCall(clean, isVideo = isVideo)
        return if (outcome.launched) {
            ActionExecutionResult.Executed(AppStrings.whatsAppCallingNotification(clean, isVideo, appLanguage))
        } else {
            ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not start $callType.")
        }
    }

    fun searchContact(query: String): ActionExecutionResult {
        if (!contactsRepository.hasReadPermission()) {
            return ActionExecutionResult.Failed(
                userMessage = "Contacts permission is needed to search for $query. You can grant it in Setup & Help, or open Contacts directly."
            )
        }

        val matches = contactsRepository.searchContacts(query)
        return when {
            matches.isEmpty() -> ActionExecutionResult.Failed(
                userMessage = "I couldn't find any contact matching $query."
            )
            matches.size == 1 -> {
                val match = matches.first()
                val phoneDetail = match.phoneHint?.let { " (phone $it)" }.orEmpty()
                ActionExecutionResult.Executed(
                    message = "Found ${match.displayName}$phoneDetail."
                )
            }
            else -> ActionExecutionResult.NeedsContactSelection(
                query = query,
                candidates = matches
            )
        }
    }

    fun createContact(action: AssistantAction.CreateContact): ActionExecutionResult {
        val outcome = intentExecutor.launchInsertContact(
            displayName = action.displayName,
            phoneNumber = action.phoneNumber
        )
        return if (outcome.launched) {
            val masked = ActionPolicy.maskPhoneLast4(action.phoneNumber)
            ActionExecutionResult.Executed(
                message = "I've opened the new contact screen for ${action.displayName} ($masked). Tap Save in Contacts to finish.",
                openedPackage = outcome.resolvedPackage
            )
        } else {
            ActionExecutionResult.Failed(
                userMessage = outcome.errorMessage ?: "Could not open the new contact screen."
            )
        }
    }

    fun prepareOrExecuteRename(
        action: AssistantAction.RenameContact,
        confirmationGranted: Boolean
    ): ActionExecutionResult {
        // Resolve the contact first if contactId wasn't already selected.
        if (action.contactId <= 0L || action.lookupKey.isBlank()) {
            if (!contactsRepository.hasReadPermission()) {
                return ActionExecutionResult.Failed(
                    userMessage = "Contacts permission is needed to find ${action.currentDisplayName} before renaming."
                )
            }
            val matches = contactsRepository.searchContacts(action.currentDisplayName)
            return when {
                matches.isEmpty() -> ActionExecutionResult.Failed(
                    userMessage = "I couldn't find a contact named ${action.currentDisplayName}."
                )
                matches.size > 1 -> ActionExecutionResult.NeedsContactSelection(
                    query = action.currentDisplayName,
                    pendingNewName = action.newDisplayName,
                    candidates = matches
                )
                else -> {
                    val exact = matches.first()
                    val resolvedAction = action.copy(
                        contactId = exact.contactId,
                        lookupKey = exact.lookupKey,
                        currentDisplayName = exact.displayName
                    )
                    if (!confirmationGranted) {
                        ActionExecutionResult.NeedsConfirmation(
                            title = "Confirm contact rename",
                            previewMessage = "Rename ${exact.displayName} to ${action.newDisplayName}?",
                            action = resolvedAction
                        )
                    } else {
                        launchRenameEditor(resolvedAction)
                    }
                }
            }
        }

        if (!confirmationGranted) {
            return ActionExecutionResult.NeedsConfirmation(
                title = "Confirm contact rename",
                previewMessage = "Rename ${action.currentDisplayName} to ${action.newDisplayName}?",
                action = action
            )
        }

        return launchRenameEditor(action)
    }

    private fun launchRenameEditor(action: AssistantAction.RenameContact): ActionExecutionResult {
        val outcome = intentExecutor.launchEditContact(
            contactId = action.contactId,
            lookupKey = action.lookupKey,
            newDisplayName = action.newDisplayName
        )
        return if (outcome.launched) {
            ActionExecutionResult.Executed(
                message = "I've opened the contact editor to rename ${action.currentDisplayName} to ${action.newDisplayName}. Tap Save to finish.",
                openedPackage = outcome.resolvedPackage
            )
        } else {
            ActionExecutionResult.Failed(
                userMessage = outcome.errorMessage ?: "Could not open the contact editor."
            )
        }
    }
}
