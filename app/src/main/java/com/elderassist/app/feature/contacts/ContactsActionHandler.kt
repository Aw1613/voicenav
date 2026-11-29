package com.elderassist.app.feature.contacts

import com.elderassist.app.core.model.ActionExecutionResult
import com.elderassist.app.core.model.AssistantAction
import com.elderassist.app.core.policy.ActionPolicy
import com.elderassist.app.execution.IntentExecutor

import com.elderassist.app.core.localization.AppLanguage
import com.elderassist.app.core.localization.AppStrings
import com.elderassist.app.core.model.ContactCandidate
import com.elderassist.app.intelligence.ContactMatchResult
import com.elderassist.app.intelligence.GeminiEntityMatcher
import com.elderassist.app.intelligence.HeuristicMatcher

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
        val rawInput = recipient.trim()
        val cleanQuery = HeuristicMatcher.cleanContactSpokenQuery(rawInput)
        val digits = cleanQuery.filter { it.isDigit() || it == '+' }
        val isNumericOnly = cleanQuery.all { it.isDigit() || it == '+' || it == '-' || it == ' ' || it == '(' || it == ')' }

        // 1. Phone number length safety guard (stops 20-30 digit hallucinated or corrupt numbers)
        if (digits.length > 15) {
            return ActionExecutionResult.Failed("Invalid phone number: too many digits.")
        }

        // 2. Direct phone number provided by user (e.g. "call 9876543210")
        if (isNumericOnly && digits.length in 3..15) {
            if (!confirmationGranted) {
                return ActionExecutionResult.NeedsConfirmation(
                    title = AppStrings.callConfirmationTitle(cleanQuery, appLanguage),
                    previewMessage = AppStrings.callConfirmationMessage(cleanQuery, cleanQuery, isWhatsApp = false, appLanguage),
                    action = AssistantAction.PlaceCall(cleanQuery)
                )
            }
            val outcome = intentExecutor.placeCall(cleanQuery, directCall = true)
            return if (outcome.launched) {
                ActionExecutionResult.Executed(AppStrings.callingNotification(cleanQuery, appLanguage))
            } else {
                ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not place call.")
            }
        }

        // 3. Contact name resolution using HeuristicMatcher (100% offline, zero-API)
        if (contactsRepository.hasReadPermission()) {
            val allContacts = contactsRepository.getAllContacts(limit = 250)
            if (allContacts.isNotEmpty()) {
                val matchResult = HeuristicMatcher.matchContact(cleanQuery, allContacts)

                when (matchResult) {
                    is ContactMatchResult.SingleMatch -> {
                        val target = matchResult.candidate
                        val phone = target.rawPhoneNumber ?: contactsRepository.fetchRawPhoneNumber(target.contactId)
                        if (phone.isNullOrBlank()) {
                            return ActionExecutionResult.Failed("No phone number saved for ${target.displayName}.")
                        }
                        if (!confirmationGranted) {
                            return ActionExecutionResult.NeedsConfirmation(
                                title = AppStrings.callConfirmationTitle(target.displayName, appLanguage),
                                previewMessage = AppStrings.callConfirmationMessage(target.displayName, phone, isWhatsApp = false, appLanguage),
                                action = AssistantAction.PlaceCall(phone)
                            )
                        }
                        val outcome = intentExecutor.placeCall(phone, directCall = true)
                        return if (outcome.launched) {
                            ActionExecutionResult.Executed(AppStrings.callingNotification(target.displayName, appLanguage))
                        } else {
                            ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not place call.")
                        }
                    }

                    is ContactMatchResult.MultipleMatches -> {
                        return ActionExecutionResult.NeedsContactSelection(
                            query = cleanQuery,
                            candidates = matchResult.candidates,
                            pendingAction = AssistantAction.PlaceCall(cleanQuery)
                        )
                    }

                    ContactMatchResult.NoMatch -> {
                        // If offline heuristic found no match, optionally check Gemini AI if configured
                        var aiResolved: ContactCandidate? = null
                        if (geminiEntityMatcher != null) {
                            val candidateNames = allContacts.map { it.displayName }
                            val aiMatchedName = geminiEntityMatcher.matchContact(cleanQuery, candidateNames, appLanguage)
                            if (aiMatchedName != null) {
                                aiResolved = allContacts.firstOrNull { it.displayName.equals(aiMatchedName, ignoreCase = true) }
                            }
                        }

                        if (aiResolved != null) {
                            val phone = aiResolved.rawPhoneNumber ?: contactsRepository.fetchRawPhoneNumber(aiResolved.contactId)
                            if (phone.isNullOrBlank()) {
                                return ActionExecutionResult.Failed("No phone number saved for ${aiResolved.displayName}.")
                            }
                            if (!confirmationGranted) {
                                return ActionExecutionResult.NeedsConfirmation(
                                    title = AppStrings.callConfirmationTitle(aiResolved.displayName, appLanguage),
                                    previewMessage = AppStrings.callConfirmationMessage(aiResolved.displayName, phone, isWhatsApp = false, appLanguage),
                                    action = AssistantAction.PlaceCall(phone)
                                )
                            }
                            val outcome = intentExecutor.placeCall(phone, directCall = true)
                            return if (outcome.launched) {
                                ActionExecutionResult.Executed(AppStrings.callingNotification(aiResolved.displayName, appLanguage))
                            } else {
                                ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not place call.")
                            }
                        }

                        return ActionExecutionResult.Failed("Could not find \"$cleanQuery\" in your contacts.")
                    }
                }
            }
        }

        return ActionExecutionResult.Failed("Could not find \"$cleanQuery\" in your contacts.")
    }

    fun callWhatsAppContact(
        recipient: String,
        isVideo: Boolean,
        confirmationGranted: Boolean = false,
        appLanguage: AppLanguage = AppLanguage.ENGLISH
    ): ActionExecutionResult {
        val rawInput = recipient.trim()
        val cleanQuery = HeuristicMatcher.cleanContactSpokenQuery(rawInput)
        val digits = cleanQuery.filter { it.isDigit() || it == '+' }
        val isNumericOnly = cleanQuery.all { it.isDigit() || it == '+' || it == '-' || it == ' ' || it == '(' || it == ')' }
        val callType = if (isVideo) "WhatsApp video call" else "WhatsApp call"

        // 1. Phone number length safety guard
        if (digits.length > 15) {
            return ActionExecutionResult.Failed("Invalid phone number: too many digits.")
        }

        // 2. Direct phone number
        if (isNumericOnly && digits.length in 3..15) {
            if (!confirmationGranted) {
                return ActionExecutionResult.NeedsConfirmation(
                    title = AppStrings.whatsAppCallConfirmationTitle(cleanQuery, isVideo, appLanguage),
                    previewMessage = AppStrings.whatsAppCallConfirmationMessage(cleanQuery, cleanQuery, isVideo, appLanguage),
                    action = AssistantAction.PlaceWhatsAppCall(cleanQuery, isVideo = isVideo)
                )
            }
            val outcome = intentExecutor.placeWhatsAppCall(cleanQuery, isVideo = isVideo)
            return if (outcome.launched) {
                ActionExecutionResult.Executed(AppStrings.whatsAppCallingNotification(cleanQuery, isVideo, appLanguage))
            } else {
                ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not start $callType.")
            }
        }

        // 3. Contact name resolution using HeuristicMatcher
        if (contactsRepository.hasReadPermission()) {
            val allContacts = contactsRepository.getAllContacts(limit = 250)
            if (allContacts.isNotEmpty()) {
                val matchResult = HeuristicMatcher.matchContact(cleanQuery, allContacts)

                when (matchResult) {
                    is ContactMatchResult.SingleMatch -> {
                        val target = matchResult.candidate
                        val phone = target.rawPhoneNumber ?: contactsRepository.fetchRawPhoneNumber(target.contactId)
                        if (phone.isNullOrBlank()) {
                            return ActionExecutionResult.Failed("No phone number saved for ${target.displayName}.")
                        }
                        if (!confirmationGranted) {
                            return ActionExecutionResult.NeedsConfirmation(
                                title = AppStrings.whatsAppCallConfirmationTitle(target.displayName, isVideo, appLanguage),
                                previewMessage = AppStrings.whatsAppCallConfirmationMessage(target.displayName, phone, isVideo, appLanguage),
                                action = AssistantAction.PlaceWhatsAppCall(phone, isVideo = isVideo)
                            )
                        }
                        val outcome = intentExecutor.placeWhatsAppCall(phone, isVideo = isVideo, contactId = target.contactId)
                        return if (outcome.launched) {
                            ActionExecutionResult.Executed(AppStrings.whatsAppCallingNotification(target.displayName, isVideo, appLanguage))
                        } else {
                            ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not start $callType.")
                        }
                    }

                    is ContactMatchResult.MultipleMatches -> {
                        return ActionExecutionResult.NeedsContactSelection(
                            query = cleanQuery,
                            candidates = matchResult.candidates,
                            pendingAction = AssistantAction.PlaceWhatsAppCall(cleanQuery, isVideo = isVideo)
                        )
                    }

                    ContactMatchResult.NoMatch -> {
                        var aiResolved: ContactCandidate? = null
                        if (geminiEntityMatcher != null) {
                            val candidateNames = allContacts.map { it.displayName }
                            val aiMatchedName = geminiEntityMatcher.matchContact(cleanQuery, candidateNames, appLanguage)
                            if (aiMatchedName != null) {
                                aiResolved = allContacts.firstOrNull { it.displayName.equals(aiMatchedName, ignoreCase = true) }
                            }
                        }

                        if (aiResolved != null) {
                            val phone = aiResolved.rawPhoneNumber ?: contactsRepository.fetchRawPhoneNumber(aiResolved.contactId)
                            if (phone.isNullOrBlank()) {
                                return ActionExecutionResult.Failed("No phone number saved for ${aiResolved.displayName}.")
                            }
                            if (!confirmationGranted) {
                                return ActionExecutionResult.NeedsConfirmation(
                                    title = AppStrings.whatsAppCallConfirmationTitle(aiResolved.displayName, isVideo, appLanguage),
                                    previewMessage = AppStrings.whatsAppCallConfirmationMessage(aiResolved.displayName, phone, isVideo, appLanguage),
                                    action = AssistantAction.PlaceWhatsAppCall(phone, isVideo = isVideo)
                                )
                            }
                            val outcome = intentExecutor.placeWhatsAppCall(phone, isVideo = isVideo, contactId = aiResolved.contactId)
                            return if (outcome.launched) {
                                ActionExecutionResult.Executed(AppStrings.whatsAppCallingNotification(aiResolved.displayName, isVideo, appLanguage))
                            } else {
                                ActionExecutionResult.Failed(outcome.errorMessage ?: "Could not start $callType.")
                            }
                        }

                        return ActionExecutionResult.Failed("Could not find \"$cleanQuery\" in your contacts.")
                    }
                }
            }
        }

        return ActionExecutionResult.Failed("Could not find \"$cleanQuery\" in your contacts.")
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
