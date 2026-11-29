package com.elderassist.app.intelligence

import com.elderassist.app.core.model.AssistantAction
import com.elderassist.app.core.model.ClarificationOption
import com.elderassist.app.core.model.SettingDestination
import com.elderassist.app.core.model.SupportedApp

sealed interface ParseOutcome {
    data object Empty : ParseOutcome
    data class Matched(
        val action: AssistantAction,
        val summaryForUser: String
    ) : ParseOutcome

    data class Ambiguous(
        val question: String,
        val options: List<ClarificationOption>
    ) : ParseOutcome

    data class ProhibitedOrUnsupported(
        val message: String,
        val fallbackDestination: SettingDestination? = null
    ) : ParseOutcome

    data class Unmatched(val normalizedTranscript: String) : ParseOutcome
}

class CommandParser {

    fun normalize(rawTranscript: String): String {
        return rawTranscript
            .trim()
            .lowercase()
            .replace(Regex("""[?!.,;:'"]+"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun stripPolitePrefix(text: String): String {
        var result = text
        val prefixes = listOf(
            "hey elderassist ",
            "ok elderassist ",
            "kripya ",
            "krupaya ",
            "कृपया ",
            "jara ",
            "जरा ",
            "thoda ",
            "thoda sa ",
            "please ",
            "kindly ",
            "can you ",
            "could you ",
            "would you ",
            "help me ",
            "i want to ",
            "i would like to ",
            "take me to ",
            "show me ",
            "open the ",
            "open "
        )
        var changed = true
        while (changed) {
            changed = false
            for (prefix in prefixes) {
                if (result.startsWith(prefix)) {
                    result = result.removePrefix(prefix).trim()
                    changed = true
                }
            }
        }
        return result
    }

    fun parse(rawTranscript: String): ParseOutcome {
        val normalized = normalize(rawTranscript)
        if (normalized.isEmpty()) return ParseOutcome.Empty

        // 1. Cancellation phrases always take top priority.
        if (isCancelCommand(normalized)) {
            return ParseOutcome.Matched(
                action = AssistantAction.Cancel,
                summaryForUser = "Cancelled."
            )
        }

        // 2. Prohibited / high-risk safety checks before any entity matching.
        checkProhibitedOrUnsupported(normalized)?.let { return it }

        // 3. Ambiguous connection / generic requests.
        checkAmbiguous(normalized)?.let { return it }

        // 4. System navigation commands.
        parseSystemNavigation(normalized)?.let { return it }

        // 5. Contacts commands (create, rename, search, open).
        parseContactsCommand(normalized)?.let { return it }

        // 6. Seven supported Settings destinations + general settings.
        parseSettingsCommand(normalized)?.let { return it }

        // 7. Open any installed app (e.g. WhatsApp, Messages, Call Log, Camera, YouTube).
        parseAppCommand(normalized)?.let { return it }

        return ParseOutcome.Unmatched(normalized)
    }

    private fun isCancelCommand(text: String): Boolean {
        val exactCancels = setOf(
            "stop",
            "cancel",
            "never mind",
            "nevermind",
            "abort",
            "stop doing that",
            "cancel task",
            "cancel that",
            "stop it",
            "ruk jao",
            "ruko",
            "band karo",
            "roko",
            "rahne do",
            "rehne do",
            "hatao",
            "thamba",
            "thamb",
            "band kara",
            "radda kara",
            "थांबा",
            "रोका",
            "बंद करा",
            "रद्द करा",
            "मागे घ्या",
            "रुक जाओ",
            "बंद करो",
            "हटाओ"
        )
        if (text in exactCancels) return true
        return text.startsWith("stop ") && (text.contains("task") || text.contains("doing"))
    }

    private fun checkProhibitedOrUnsupported(text: String): ParseOutcome.ProhibitedOrUnsupported? {
        if (Regex("""\b(delete|remove|erase|wipe)\b""").containsMatchIn(text)) {
            return ParseOutcome.ProhibitedOrUnsupported(
                message = "Deleting contacts or data is not supported in ElderAssist for your safety."
            )
        }

        if (Regex("""\b(pay|payment|upi|gpay|phonepe|paytm|bank|banking|transfer money|send money)\b""")
                .containsMatchIn(text)
        ) {
            return ParseOutcome.ProhibitedOrUnsupported(
                message = "Banking and payment actions are blocked in ElderAssist for your safety."
            )
        }

        if (Regex("""\b(transfer|copy|move)\b.*\b(data|phone|everything)\b""").containsMatchIn(text)) {
            return ParseOutcome.ProhibitedOrUnsupported(
                message = "Full phone data transfer is not supported yet. I can open general Settings if you'd like.",
                fallbackDestination = SettingDestination.GENERAL_SETTINGS
            )
        }

        return null
    }

    private fun checkAmbiguous(text: String): ParseOutcome.Ambiguous? {
        val connectionPhrases = setOf(
            "turn on the connection",
            "turn on connection",
            "enable connection",
            "open connection",
            "open the connection",
            "connect",
            "turn off the connection",
            "turn off connection"
        )
        if (text in connectionPhrases) {
            return ParseOutcome.Ambiguous(
                question = "Do you mean Wi-Fi or Bluetooth?",
                options = listOf(
                    ClarificationOption("Open Wi-Fi settings", "open wifi settings"),
                    ClarificationOption("Open Bluetooth settings", "open bluetooth settings")
                )
            )
        }
        return null
    }

    private fun parseSystemNavigation(text: String): ParseOutcome.Matched? {
        val stripped = stripPolitePrefix(text)
        return when {
            text == "go home" ||
                text == "home" ||
                text == "home screen" ||
                text.contains("home screen") ||
                text.contains("take me home") ||
                text.contains("ghar screen") ||
                text == "ghar jao" ||
                text == "ghar chalo" ||
                text == "ghari ja" ||
                text == "घर जाओ" ||
                text == "घरी जा" ||
                text == "होम स्क्रीन" ||
                stripped == "home" ||
                stripped == "go home" ||
                stripped == "ghar jao" ||
                stripped == "ghari ja" -> ParseOutcome.Matched(
                action = AssistantAction.GoHome,
                summaryForUser = "Going to the home screen."
            )

            text == "go back" ||
                text == "back" ||
                text.contains("previous screen") ||
                text.contains("return to previous") ||
                text == "peeche jao" ||
                text == "wapas jao" ||
                text == "mage ja" ||
                text == "parat ja" ||
                text == "पीछे जाओ" ||
                text == "वापस जाओ" ||
                text == "मागे जा" ||
                text == "परत जा" ||
                stripped == "go back" ||
                stripped == "back" ||
                stripped == "peeche jao" ||
                stripped == "mage ja" -> ParseOutcome.Matched(
                action = AssistantAction.GoBack,
                summaryForUser = "Going back to the previous screen."
            )

            text.contains("recent apps") ||
                text.contains("recent applications") ||
                text == "recents" ||
                text == "show recents" ||
                text.contains("chaloo apps") ||
                text.contains("चालू ॲप्स") ||
                text.contains("सध्याचे ॲप्स") ||
                stripped == "recents" -> ParseOutcome.Matched(
                action = AssistantAction.OpenRecents,
                summaryForUser = "Opening your recent apps."
            )

            else -> null
        }
    }

    private fun parseContactsCommand(text: String): ParseOutcome? {
        // Rename contact: "rename Rahul to Rahul Sharma" / "change Rahul name to Rahul Sharma"
        val renameMatch = Regex(
            """^(?:please |can you |could you )?(?:rename|change)(?: contact)? (.+?) (?:name )?to (.+)$"""
        ).find(text)
        if (renameMatch != null) {
            val currentName = renameMatch.groupValues[1]
                .removePrefix("this contact")
                .trim()
                .toTitleCase()
            val newName = renameMatch.groupValues[2].trim().toTitleCase()
            if (currentName.isNotEmpty() && newName.isNotEmpty() &&
                !currentName.contains("text") && !currentName.contains("font") &&
                !currentName.contains("brightness") && !currentName.contains("volume")
            ) {
                return ParseOutcome.Matched(
                    action = AssistantAction.RenameContact(
                        currentDisplayName = currentName,
                        newDisplayName = newName
                    ),
                    summaryForUser = "Preparing to rename $currentName to $newName."
                )
            }
        }

        // Create contact: "save number 9876543210 as Rahul" or "add Rahul phone number 9876543210"
        val saveAsMatch = Regex(
            """^(?:please |can you )?(?:add|save|create)(?: contact| this number| number)? ([+\d][\d\s\-]{5,}) (?:as|for|named) ([a-zA-Z][a-zA-Z\s]{0,40})$"""
        ).find(text)
        if (saveAsMatch != null) {
            val phone = saveAsMatch.groupValues[1].replace(Regex("""\s+"""), "")
            val name = saveAsMatch.groupValues[2].trim().toTitleCase()
            return ParseOutcome.Matched(
                action = AssistantAction.CreateContact(displayName = name, phoneNumber = phone),
                summaryForUser = "Preparing to save contact $name."
            )
        }

        val addNameNumberMatch = Regex(
            """^(?:please |can you )?(?:add|save|create)(?: contact)? ([a-zA-Z][a-zA-Z\s]{0,40}?) (?:with |phone |number |phone number )*([+\d][\d\s\-]{5,})$"""
        ).find(text)
        if (addNameNumberMatch != null) {
            val name = addNameNumberMatch.groupValues[1].trim().toTitleCase()
            val phone = addNameNumberMatch.groupValues[2].replace(Regex("""\s+"""), "")
            return ParseOutcome.Matched(
                action = AssistantAction.CreateContact(displayName = name, phoneNumber = phone),
                summaryForUser = "Preparing to save contact $name."
            )
        }

        // Incomplete create contact -> ask clarification
        val incompleteAdd = Regex(
            """^(?:please |can you )?(?:add|save|create)(?: new)? contact(?: named| for)? ?([a-zA-Z\s]*)$"""
        ).find(text)
        if (incompleteAdd != null) {
            val possibleName = incompleteAdd.groupValues[1].trim().toTitleCase()
            val question = if (possibleName.isNotEmpty()) {
                "What phone number should I save for $possibleName?"
            } else {
                "Please tell me the contact name and phone number, for example: Add Rahul 9876543210."
            }
            return ParseOutcome.Ambiguous(question = question, options = emptyList())
        }

        // Open contacts: "open contacts", "show my phonebook"
        if (text == "contacts" ||
            text == "open contacts" ||
            text == "show contacts" ||
            text.contains("phonebook") ||
            text.contains("phone book") ||
            text.contains("open my contacts") ||
            text.contains("show my contacts")
        ) {
            return ParseOutcome.Matched(
                action = AssistantAction.OpenApp(SupportedApp.CONTACTS),
                summaryForUser = "Opening Contacts."
            )
        }

        // Search contact: "find Rahul", "search for Mom", "look up Rahul"
        val searchMatch = Regex(
            """^(?:please |can you |could you )?(?:find|search(?: for)?|look up|locate)(?: contact)? ([a-zA-Z][a-zA-Z\s]{0,40}?)(?: in(?: my)? contacts)?$"""
        ).find(text)
        if (searchMatch != null) {
            val query = searchMatch.groupValues[1].trim().toTitleCase()
            if (query.isNotEmpty() && !isSettingKeyword(query.lowercase())) {
                return ParseOutcome.Matched(
                    action = AssistantAction.SearchContact(query),
                    summaryForUser = "Searching your contacts for $query."
                )
            }
        }

        // WhatsApp Call / Video Call in Hindi/Marathi (Subject first: "bhaskar ko whatsapp call karo" / "bhaskar la video call kara")
        val waSubjectFirstMatch = Regex(
            """^(?:kripya |jara |please |can you )?([a-zA-Z0-9\u0900-\u097F+\s\-]{2,40}?)(?: ko| la| को| ला) (?:whatsapp (?:video )?call|video call|audio call|व्हॉट्सॲप कॉल|व्हाट्सएप कॉल|व्हिडिओ कॉल|वीडियो कॉल)(?: karo| kara| lagao| lava| करो| करा| लगाओ| लावा)?$"""
        ).find(text)
        if (waSubjectFirstMatch != null) {
            val target = waSubjectFirstMatch.groupValues[1].trim()
            val isVideo = text.contains("video") || text.contains("व्हिडिओ") || text.contains("वीडियो")
            val callType = if (isVideo) "WhatsApp video call" else "WhatsApp call"
            if (target.isNotEmpty() && !isSettingKeyword(target.lowercase())) {
                return ParseOutcome.Matched(
                    action = AssistantAction.PlaceWhatsAppCall(target, isVideo = isVideo),
                    summaryForUser = "Starting $callType with $target."
                )
            }
        }

        // WhatsApp Call / Video Call in English/Verb first: "whatsapp call Mom", "whatsapp video call Mom", "video call Rahul"
        val waCallMatch = Regex(
            """^(?:please |can you |could you |kripya )?(?:whatsapp (?:video )?call|video call on whatsapp|call on whatsapp|video call|व्हॉट्सॲप कॉल|व्हाट्सएप कॉल|व्हिडिओ कॉल|वीडियो कॉल)(?: to| ko| la| को| ला)? ([a-zA-Z0-9\u0900-\u097F+\s\-]{2,40})$"""
        ).find(text)
        if (waCallMatch != null) {
            val target = waCallMatch.groupValues[1].trim()
            val isVideo = text.contains("video") || text.contains("व्हिडिओ") || text.contains("वीडियो")
            val callType = if (isVideo) "WhatsApp video call" else "WhatsApp call"
            if (target.isNotEmpty() && !isSettingKeyword(target.lowercase())) {
                return ParseOutcome.Matched(
                    action = AssistantAction.PlaceWhatsAppCall(target, isVideo = isVideo),
                    summaryForUser = "Starting $callType with $target."
                )
            }
        }

        // Direct Call in Hindi/Marathi (Subject first: "bhaskar ko call karo" / "bhaskar la call kara" / "bhaskar ko phone lagao" / "bhaskar la phone lava")
        val callSubjectFirstMatch = Regex(
            """^(?:kripya |jara |please |can you )?([a-zA-Z0-9\u0900-\u097F+\s\-]{2,40}?)(?: ko| la| को| ला) (?:call|phone|कॉल|फोन)(?: karo| kara| lagao| lava| करो| करा| लगाओ| लावा)?$"""
        ).find(text)
        if (callSubjectFirstMatch != null) {
            val target = callSubjectFirstMatch.groupValues[1].trim()
            if (target.isNotEmpty() && !isSettingKeyword(target.lowercase())) {
                return ParseOutcome.Matched(
                    action = AssistantAction.PlaceCall(target),
                    summaryForUser = "Calling $target."
                )
            }
        }

        // Direct Call in English/Verb first: "call Rahul", "call Mom", "call 9876543210", "make a call to John", "कॉल करो राहुल"
        val callMatch = Regex(
            """^(?:please |can you |could you |kripya )?(?:call|phone|dial|make a call to|कॉल करो|कॉल करा|फोन करो|फोन लावा) ([a-zA-Z0-9\u0900-\u097F+\s\-]{2,40})$"""
        ).find(text)
        if (callMatch != null) {
            val target = callMatch.groupValues[1].trim()
            if (target.isNotEmpty() && !isSettingKeyword(target.lowercase())) {
                return ParseOutcome.Matched(
                    action = AssistantAction.PlaceCall(target),
                    summaryForUser = "Calling $target."
                )
            }
        }

        // Messaging in Hindi/Marathi (Subject first): "bhaskar ko message karo" / "bhaskar la message kara" / "bhaskar ko text karo" / "bhaskar ko sms karo"
        val msgSubjectFirstMatch = Regex(
            """^(?:kripya |jara |please |can you )?([a-zA-Z0-9\u0900-\u097F+\s\-]{2,40}?)(?: ko| la| को| ला) (?:message|text|sms|मैसेज|मेसेज|संदेश)(?: karo| kara| bhejo| pathva| पाठवा| भेजो| करो| करा)?$"""
        ).find(text)
        if (msgSubjectFirstMatch != null) {
            val target = msgSubjectFirstMatch.groupValues[1].trim()
            if (target.isNotEmpty() && !isSettingKeyword(target.lowercase())) {
                return ParseOutcome.Matched(
                    action = AssistantAction.SendMessage(target),
                    summaryForUser = "Sending message to $target."
                )
            }
        }

        // Messaging in English/Verb first: "message Mom", "text Rahul", "sms John", "send message to Rahul", "send a message to Mom", "मैसेज करो राहुल"
        val msgMatch = Regex(
            """^(?:please |can you |could you |kripya )?(?:send (?:a )?(?:message|text|sms) to|message|text|sms|मैसेज करो|मेसेज करा|संदेश पाठवा)(?: to| ko| la| को| ला)? ([a-zA-Z0-9\u0900-\u097F+\s\-]{2,40})$"""
        ).find(text)
        if (msgMatch != null) {
            val target = msgMatch.groupValues[1].trim()
            if (target.isNotEmpty() && !isSettingKeyword(target.lowercase())) {
                return ParseOutcome.Matched(
                    action = AssistantAction.SendMessage(target),
                    summaryForUser = "Sending message to $target."
                )
            }
        }

        return null
    }

    private fun parseSettingsCommand(text: String): ParseOutcome.Matched? {
        return when {
            text.contains("mobile data") ||
                text.contains("cellular data") ||
                text.contains("data setting") ||
                text.contains("data usage") ||
                text.contains("cellular") ||
                text.contains("sim card") ||
                text.contains("mobile network") ||
                text.contains("net on") ||
                text.contains("data on") ||
                text.contains("net chalu") ||
                text.contains("data chalu") ||
                text.contains("net suru") ||
                text.contains("data suru") ||
                text.contains("net open") ||
                text.contains("data open") ||
                text.contains("डेटा चालू") ||
                text.contains("डेटा सुरू") ||
                text.contains("नेट चालू") ||
                text.contains("नेट सुरू") ||
                text.contains("डेटा ऑन") ||
                text.contains("नेट ऑन") ||
                text.contains("मोबाइल डेटा") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.MOBILE_DATA),
                summaryForUser = "Opening mobile data settings."
            )

            text.contains("airplane mode") ||
                text.contains("aeroplane mode") ||
                text.contains("flight mode") ||
                text == "airplane" ||
                text == "aeroplane" ||
                text.contains("turn on airplane") ||
                text.contains("open airplane") ||
                text.contains("विमान मोड") ||
                text.contains("फ्लाइट मोड") ||
                text.contains("एरोप्लेन मोड") ||
                text.contains("हवाई मोड") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.AIRPLANE_MODE),
                summaryForUser = "Opening airplane mode settings."
            )

            text.contains("wifi") ||
                text.contains("wi-fi") ||
                text.contains("wi fi") ||
                text.contains("wireless") ||
                text.contains("connect to internet") ||
                text.contains("connect to wifi") ||
                text.contains("hotel wifi") ||
                text.contains("wireless network") ||
                text.contains("वायफाय") ||
                text.contains("वाईफाई") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.WIFI),
                summaryForUser = "Opening Wi-Fi settings."
            )

            text.contains("bluetooth") ||
                text.contains("blue tooth") ||
                text.contains("headphone") ||
                text.contains("hearing aid") ||
                text.contains("earbud") ||
                text.contains("ब्लूटूथ") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.BLUETOOTH),
                summaryForUser = "Opening Bluetooth settings."
            )

            text.contains("hotspot") ||
                text.contains("hot spot") ||
                text.contains("tether") ||
                text.contains("share my internet") ||
                text.contains("connect another phone to my internet") ||
                text.contains("हॉटस्पॉट") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.HOTSPOT),
                summaryForUser = "Opening hotspot and tethering settings."
            )

            text.contains("accessibility") ||
                text.contains("talkback") ||
                text.contains("screen reader") ||
                text.contains("magnifier") ||
                text.contains("make text bigger") ||
                text.contains("make the text bigger") ||
                text.contains("make writing bigger") ||
                text.contains("make the writing bigger") ||
                text.contains("larger text") ||
                text.contains("bada text") ||
                text.contains("mottha akshar") ||
                text.contains("मोठे अक्षर") ||
                text.contains("बड़ा टेक्स्ट") ||
                text.contains("एक्सेसिबिलिटी") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.ACCESSIBILITY),
                summaryForUser = "Opening Accessibility settings."
            )

            text.contains("display") ||
                text.contains("brightness") ||
                text.contains("text size") ||
                text.contains("font size") ||
                text.contains("screen size") ||
                text.contains("dark mode") ||
                text.contains("cant see") ||
                text.contains("can't see") ||
                text.contains("cannot see") ||
                text.contains("screen is too") ||
                text.contains("screen too") ||
                text.contains("unable to read") ||
                text.contains("read the text") ||
                text.contains("make screen") ||
                text.contains("hurt my eyes") ||
                text.contains("hurting my eyes") ||
                text.contains("dikhaayi nahi") ||
                text.contains("deekh nahi") ||
                text.contains("roshni badhao") ||
                text.contains("chamak") ||
                text.contains("disat nahi") ||
                text.contains("ujed") ||
                text.contains("वाचता येत नाही") ||
                text.contains("दिसत नाही") ||
                text.contains("उजेड") ||
                text.contains("रोशनी") ||
                text.contains("ब्राइटनेस") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.DISPLAY),
                summaryForUser = "Opening Display settings to adjust screen brightness and readability."
            )

            text.contains("sound") ||
                text.contains("volume") ||
                text.contains("ringtone") ||
                text.contains("ringer") ||
                text.contains("loudness") ||
                text.contains("cant hear") ||
                text.contains("can't hear") ||
                text.contains("cannot hear") ||
                text.contains("too quiet") ||
                text.contains("too soft") ||
                text.contains("awaaz") ||
                text.contains("aawaz") ||
                text.contains("sunayi nahi") ||
                text.contains("aikaat yet nahi") ||
                text.contains("आवाज") ||
                text.contains("सुनाई नहीं") ||
                text.contains("ऐकू येत नाही") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.SOUND),
                summaryForUser = "Opening Sound settings to adjust volume."
            )

            text.contains("battery") ||
                text.contains("power saver") ||
                text.contains("phone is dying") ||
                text.contains("save battery") ||
                text.contains("low battery") ||
                text.contains("बैटरी") ||
                text.contains("चार्जिंग") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.BATTERY),
                summaryForUser = "Opening Battery settings."
            )

            text == "settings" ||
                text == "open settings" ||
                text == "show settings" ||
                text.contains("phone settings") ||
                text.contains("device settings") ||
                text.contains("सेटिंग्स") ||
                text.contains("सेटिंग्ज") -> ParseOutcome.Matched(
                action = AssistantAction.OpenSetting(SettingDestination.GENERAL_SETTINGS),
                summaryForUser = "Opening phone settings."
            )

            else -> null
        }
    }

    private fun parseAppCommand(text: String): ParseOutcome.Matched? {
        val normalized = text
            .replace("what's app", "whatsapp")
            .replace("whats app", "whatsapp")
            .replace("what app", "whatsapp")
            .replace("you tube", "youtube")
            .replace("u tube", "youtube")
            .replace("call logs", "call log")
            .replace("call history", "call log")
            .trim()

        // 1. Direct standalone app mentions: "whatsapp", "youtube", "camera", etc.
        val directApps = mapOf(
            "whatsapp" to "WhatsApp",
            "व्हाट्सएप" to "WhatsApp",
            "व्हॉट्सॲप" to "WhatsApp",
            "youtube" to "YouTube",
            "यूट्यूब" to "YouTube",
            "messages" to "Messages",
            "message" to "Messages",
            "sms" to "Messages",
            "मैसेज" to "Messages",
            "मेसेज" to "Messages",
            "संदेश" to "Messages",
            "call log" to "Call Log",
            "कॉल लॉग" to "Call Log",
            "camera" to "Camera",
            "कैमरा" to "Camera",
            "कॅमेरा" to "Camera",
            "gallery" to "Photos",
            "photos" to "Photos",
            "गैलरी" to "Photos",
            "गॅलरी" to "Photos",
            "chrome" to "Chrome",
            "browser" to "Browser",
            "play store" to "Play Store",
            "calculator" to "Calculator"
        )
        if (directApps.containsKey(normalized)) {
            val displayName = directApps[normalized]!!
            return ParseOutcome.Matched(
                action = AssistantAction.OpenNamedApp(normalized),
                summaryForUser = "Opening $displayName."
            )
        }

        // 2. Hindi / Marathi phrased app requests: "[app] kholo", "[app] ughada", "[app] chalu karo", "[app] suru kara"
        val hindiMarathiAppMatch = Regex(
            """^(?:kripya |jara |please )?([a-zA-Z0-9\u0900-\u097F\s]{2,30}?)(?: ko| la| को| ला)? (?:kholo|ughada|chalu karo|suru kara|खोलो|उघडा|चालू करो|सुरू करा)$"""
        ).find(normalized)
        if (hindiMarathiAppMatch != null) {
            val appCandidate = hindiMarathiAppMatch.groupValues[1].trim()
            if (!isSettingKeyword(appCandidate) &&
                appCandidate != "settings" &&
                appCandidate != "home" &&
                appCandidate != "recents" &&
                appCandidate != "back"
            ) {
                if (appCandidate == "contacts" || appCandidate == "phonebook" || appCandidate == "संपर्क") {
                    return ParseOutcome.Matched(
                        action = AssistantAction.OpenApp(SupportedApp.CONTACTS),
                        summaryForUser = "Opening Contacts."
                    )
                }
                val prettyName = directApps[appCandidate] ?: appCandidate.toTitleCase()
                return ParseOutcome.Matched(
                    action = AssistantAction.OpenNamedApp(appCandidate),
                    summaryForUser = "Opening $prettyName."
                )
            }
        }

        // 3. Phrased app requests: "open whatsapp", "can you launch youtube please", "open the camera"
        val openAppMatch = Regex(
            """^(?:please |can you |could you |kindly |help me )?(?:open|launch|start|show|go to)(?: the| my)? ([a-zA-Z0-9\u0900-\u097F\s]{2,30}?)(?: for me| please)?$"""
        ).find(normalized)
        if (openAppMatch != null) {
            val appCandidate = openAppMatch.groupValues[1].trim()
            if (!isSettingKeyword(appCandidate) &&
                appCandidate != "settings" &&
                appCandidate != "home" &&
                appCandidate != "recents" &&
                appCandidate != "back"
            ) {
                if (appCandidate == "contacts" || appCandidate == "phonebook" || appCandidate == "संपर्क") {
                    return ParseOutcome.Matched(
                        action = AssistantAction.OpenApp(SupportedApp.CONTACTS),
                        summaryForUser = "Opening Contacts."
                    )
                }
                val prettyName = directApps[appCandidate] ?: appCandidate.toTitleCase()
                return ParseOutcome.Matched(
                    action = AssistantAction.OpenNamedApp(appCandidate),
                    summaryForUser = "Opening $prettyName."
                )
            }
        }
        return null
    }

    private fun isSettingKeyword(word: String): Boolean {
        val keywords = setOf(
            "wifi", "wi-fi", "bluetooth", "hotspot", "tethering",
            "mobile data", "data", "cellular", "airplane", "aeroplane", "flight",
            "display", "brightness", "sound", "volume", "accessibility",
            "battery", "settings"
        )
        return keywords.any { word.contains(it) }
    }

    private fun String.toTitleCase(): String {
        return split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { ch ->
                    if (ch.isLowerCase()) ch.titlecase() else ch.toString()
                }
            }
    }
}
