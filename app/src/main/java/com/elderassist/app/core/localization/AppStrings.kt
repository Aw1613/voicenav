package com.elderassist.app.core.localization

import com.elderassist.app.core.model.ElderAssistRoute
import com.elderassist.app.core.model.SettingDestination
import com.elderassist.app.settings.AppTextScale
import com.elderassist.app.settings.AppThemeMode
import com.elderassist.app.settings.FeedbackLevel
import com.elderassist.app.settings.SpeechSpeed

object AppStrings {

    // Top Bar & App Title
    fun appTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice Guide"
        AppLanguage.HINDI -> "वॉइस गाइड"
        AppLanguage.MARATHI -> "व्हॉइस गाइड"
    }

    fun voiceGuide(lang: AppLanguage): String = appTitle(lang)

    fun routeTitle(route: ElderAssistRoute, lang: AppLanguage): String = when (route) {
        ElderAssistRoute.HOME -> voiceGuide(lang)
        ElderAssistRoute.MASTER_AI -> navMasterAi(lang)
        ElderAssistRoute.SETTINGS_NAV -> navSettings(lang)
        ElderAssistRoute.CONTACTS -> navContacts(lang)
        ElderAssistRoute.VOICE_LANGUAGE -> navVoiceLanguage(lang)
        ElderAssistRoute.PRIVACY -> navPrivacy(lang)
        ElderAssistRoute.HISTORY -> navHistory(lang)
        ElderAssistRoute.HELP -> navHelp(lang)
        ElderAssistRoute.APP_SETTINGS -> navAppSettings(lang)
    }

    // Home Screen
    fun greeting(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Hello! How can I help you today?"
        AppLanguage.HINDI -> "नमस्ते! आज मैं आपकी क्या मदद कर सकता हूँ?"
        AppLanguage.MARATHI -> "नमस्कार! आज मी तुम्हाला कशी मदत करू शकतो?"
    }

    fun greetingSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Tap a helpful shortcut below, or press the microphone to ask me anything."
        AppLanguage.HINDI -> "नीचे दिए गए शॉर्टकट पर टैप करें, या मुझसे कुछ भी पूछने के लिए माइक दबाएँ।"
        AppLanguage.MARATHI -> "खाली दिलेल्या शॉर्टकटवर टॅप करा किंवा मला काहीही विचारण्यासाठी माइक दाबा."
    }

    fun readyToHelp(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Ready to help"
        AppLanguage.HINDI -> "मदद के लिए तैयार"
        AppLanguage.MARATHI -> "मदतीसाठी तयार"
    }

    fun listeningNow(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Listening now"
        AppLanguage.HINDI -> "सुन रहा हूँ..."
        AppLanguage.MARATHI -> "ऐकत आहे..."
    }

    fun paused(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Paused"
        AppLanguage.HINDI -> "रुका हुआ"
        AppLanguage.MARATHI -> "थांबवले"
    }

    fun stopCancel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Stop / Cancel"
        AppLanguage.HINDI -> "रोकें / रद्द करें"
        AppLanguage.MARATHI -> "थांबवा / रद्द करा"
    }

    fun cancel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Cancel"
        AppLanguage.HINDI -> "रद्द करें"
        AppLanguage.MARATHI -> "रद्द करा"
    }

    fun confirm(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Confirm"
        AppLanguage.HINDI -> "पुष्टि करें"
        AppLanguage.MARATHI -> "पुष्टी करा"
    }

    // Quick Shortcuts
    fun hotspot(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Turn on Hotspot"
        AppLanguage.HINDI -> "हॉटस्पॉट चालू करें"
        AppLanguage.MARATHI -> "हॉटस्पॉट सुरू करा"
    }

    fun bluetooth(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Bluetooth Settings"
        AppLanguage.HINDI -> "ब्लूटूथ सेटिंग्स"
        AppLanguage.MARATHI -> "ब्लूटूथ सेटिंग्ज"
    }

    fun home(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Take me Home"
        AppLanguage.HINDI -> "होम स्क्रीन पर जाएँ"
        AppLanguage.MARATHI -> "होम स्क्रीनवर जा"
    }

    fun addContact(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Add a Contact"
        AppLanguage.HINDI -> "नया संपर्क जोड़ें"
        AppLanguage.MARATHI -> "नवीन संपर्क जोडा"
    }

    fun shortcutRecents(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Recent Applications"
        AppLanguage.HINDI -> "हाल के ऐप्स"
        AppLanguage.MARATHI -> "अलीकडील ॲप्स"
    }

    fun shortcutTextLarger(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Make Text Larger"
        AppLanguage.HINDI -> "अक्षर बड़े करें"
        AppLanguage.MARATHI -> "अक्षरे मोठी करा"
    }

    fun shortcutAdjustVolume(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Adjust Volume"
        AppLanguage.HINDI -> "आवाज़ बदलें"
        AppLanguage.MARATHI -> "आवाज बदला"
    }

    fun shortcutMobileData(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Mobile Data"
        AppLanguage.HINDI -> "मोबाइल डेटा"
        AppLanguage.MARATHI -> "मोबाइल डेटा"
    }

    fun shortcutAirplaneMode(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Airplane Mode"
        AppLanguage.HINDI -> "एरोप्लेन मोड"
        AppLanguage.MARATHI -> "एरोप्लेन मोड"
    }

    // Assistant Bar
    fun tapToSpeak(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Tap to Speak"
        AppLanguage.HINDI -> "बोलने के लिए टैप करें"
        AppLanguage.MARATHI -> "बोलण्यासाठी टॅप करा"
    }

    fun askElderAssist(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Ask ElderAssist"
        AppLanguage.HINDI -> "एल्डरअसिस्ट से पूछें"
        AppLanguage.MARATHI -> "एल्डरअसिस्टला विचारा"
    }

    fun listeningTapToStop(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Listening... Tap to Stop"
        AppLanguage.HINDI -> "सुन रहा हूँ... रोकने के लिए टैप करें"
        AppLanguage.MARATHI -> "ऐकत आहे... थांबवण्यासाठी टॅप करा"
    }

    fun typeCommand(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Type a command"
        AppLanguage.HINDI -> "लिखकर आदेश दें"
        AppLanguage.MARATHI -> "आदेश टाइप करा"
    }

    fun typePlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Type your request here..."
        AppLanguage.HINDI -> "अपना अनुरोध यहाँ लिखें..."
        AppLanguage.MARATHI -> "तुमची विनंती येथे टाइप करा..."
    }

    // Language Popup
    fun selectLanguage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Choose Language"
        AppLanguage.HINDI -> "भाषा चुनें"
        AppLanguage.MARATHI -> "भाषा निवडा"
    }

    fun selectLanguageSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice commands & interface language"
        AppLanguage.HINDI -> "आवाज़ आदेश और इंटरफ़ेस भाषा"
        AppLanguage.MARATHI -> "व्हॉइस आदेश आणि इंटरफेस भाषा"
    }

    // Drawer Navigation Items
    fun navHome(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice Guide"
        AppLanguage.HINDI -> "वॉइस गाइड (होम)"
        AppLanguage.MARATHI -> "व्हॉइस गाइड (होम)"
    }

    fun navSettings(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Settings & Navigation"
        AppLanguage.HINDI -> "सेटिंग्स और नेविगेशन"
        AppLanguage.MARATHI -> "सेटिंग्ज आणि नेव्हिगेशन"
    }

    fun navContacts(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Contacts"
        AppLanguage.HINDI -> "संपर्क सूची"
        AppLanguage.MARATHI -> "संपर्क यादी"
    }

    fun navHistory(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Activity History"
        AppLanguage.HINDI -> "गतिविधि इतिहास"
        AppLanguage.MARATHI -> "हालचालींचा इतिहास"
    }

    fun navMasterAi(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Master AI"
        AppLanguage.HINDI -> "मास्टर एआई"
        AppLanguage.MARATHI -> "मास्टर एआय"
    }

    fun navVoiceLanguage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice & Language"
        AppLanguage.HINDI -> "आवाज़ और भाषा"
        AppLanguage.MARATHI -> "आवाज आणि भाषा"
    }

    fun navPrivacy(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Permissions & Privacy"
        AppLanguage.HINDI -> "गोपनीयता और अनुमतियाँ"
        AppLanguage.MARATHI -> "गोपनीयता आणि परवानग्या"
    }

    fun navHelp(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Help & Tutorials"
        AppLanguage.HINDI -> "मदद और निर्देश"
        AppLanguage.MARATHI -> "मदत आणि सूचना"
    }

    fun navAppSettings(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "App Settings"
        AppLanguage.HINDI -> "ऐप सेटिंग्स"
        AppLanguage.MARATHI -> "ॲप सेटिंग्ज"
    }

    // Calling & WhatsApp Confirmation (Crucial for elder safety)
    fun callConfirmationTitle(name: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Call $name?"
        AppLanguage.HINDI -> "क्या $name को कॉल करें?"
        AppLanguage.MARATHI -> "$name यांना कॉल करायचा का?"
    }

    fun callConfirmationMessage(name: String, phone: String, isWhatsApp: Boolean, lang: AppLanguage): String {
        val phonePart = if (phone.isNotBlank()) " ($phone)" else ""
        return when (lang) {
            AppLanguage.ENGLISH -> if (isWhatsApp) "Do you want to start a WhatsApp call with $name$phonePart?" else "Do you want to call $name$phonePart?"
            AppLanguage.HINDI -> if (isWhatsApp) "क्या आप $name$phonePart को व्हाट्सएप कॉल करना चाहते हैं?" else "क्या आप $name$phonePart को कॉल करना चाहते हैं?"
            AppLanguage.MARATHI -> if (isWhatsApp) "तुम्ही $name$phonePart यांच्याशी व्हॉट्सॲप कॉल करू इच्छिता का?" else "तुम्ही $name$phonePart यांना कॉल करू इच्छिता का?"
        }
    }

    fun whatsAppCallConfirmationTitle(name: String, isVideo: Boolean, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> if (isVideo) "WhatsApp Video Call $name?" else "WhatsApp Call $name?"
        AppLanguage.HINDI -> if (isVideo) "क्या $name को व्हाट्सएप वीडियो कॉल करें?" else "क्या $name को व्हाट्सएप कॉल करें?"
        AppLanguage.MARATHI -> if (isVideo) "$name यांना व्हॉट्सॲप व्हिडिओ कॉल करायचा का?" else "$name यांना व्हॉट्सॲप कॉल करायचा का?"
    }

    fun whatsAppCallConfirmationMessage(name: String, phone: String, isVideo: Boolean, lang: AppLanguage): String {
        val phonePart = if (phone.isNotBlank()) " ($phone)" else ""
        return when (lang) {
            AppLanguage.ENGLISH -> if (isVideo) "Start a WhatsApp video call with $name$phonePart?" else "Start a WhatsApp audio call with $name$phonePart?"
            AppLanguage.HINDI -> if (isVideo) "क्या आप $name$phonePart के साथ व्हाट्सएप वीडियो कॉल शुरू करना चाहते हैं?" else "क्या आप $name$phonePart के साथ व्हाट्सएप कॉल शुरू करना चाहते हैं?"
            AppLanguage.MARATHI -> if (isVideo) "तुम्ही $name$phonePart यांच्यासोबत व्हॉट्सॲप व्हिडिओ कॉल सुरू करू इच्छिता का?" else "तुम्ही $name$phonePart यांच्यासोबत व्हॉट्सॲप ऑडिओ कॉल सुरू करू इच्छिता का?"
        }
    }

    fun callConfirmationNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "The call will not start unless you tap Confirm."
        AppLanguage.HINDI -> "जब तक आप पुष्टि नहीं करेंगे, कॉल नहीं लगेगी।"
        AppLanguage.MARATHI -> "तुम्ही पुष्टी करेपर्यंत कॉल लागणार नाही."
    }

    fun nothingSavedNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Nothing is saved unless you tap Confirm."
        AppLanguage.HINDI -> "जब तक आप पुष्टि नहीं करेंगे, कुछ भी सहेजा नहीं जाएगा।"
        AppLanguage.MARATHI -> "तुम्ही पुष्टी करेपर्यंत काहीही जतन केले जाणार नाही."
    }

    fun callingNotification(name: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Calling $name."
        AppLanguage.HINDI -> "$name को कॉल कर रहा हूँ।"
        AppLanguage.MARATHI -> "$name यांना कॉल करत आहे."
    }

    fun whatsAppCallingNotification(name: String, isVideo: Boolean, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> if (isVideo) "Starting WhatsApp video call with $name." else "Starting WhatsApp call with $name."
        AppLanguage.HINDI -> if (isVideo) "$name के साथ व्हाट्सएप वीडियो कॉल शुरू कर रहा हूँ।" else "$name के साथ व्हाट्सएप कॉल शुरू कर रहा हूँ।"
        AppLanguage.MARATHI -> if (isVideo) "$name यांच्याशी व्हॉट्सॲप व्हिडिओ कॉल सुरू करत आहे." else "$name यांच्याशी व्हॉट्सॲप कॉल सुरू करत आहे."
    }

    // App Settings Screen Strings
    fun appSettingsSafeBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Safe & Reversible"
        AppLanguage.HINDI -> "सुरक्षित और परिवर्तनीय"
        AppLanguage.MARATHI -> "सुरक्षित आणि बदलण्याजोगे"
    }

    fun appSettingsSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "App-only preferences. These do not change your phone settings."
        AppLanguage.HINDI -> "केवल ऐप की प्राथमिकताएँ। ये आपके फ़ोन की सेटिंग्स को नहीं बदलतीं।"
        AppLanguage.MARATHI -> "केवळ ॲपच्या प्राधान्यता. या तुमच्या फोनच्या सेटिंग्ज बदलत नाहीत."
    }

    fun appearance(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Appearance"
        AppLanguage.HINDI -> "दिखावट"
        AppLanguage.MARATHI -> "देखावा"
    }

    fun theme(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Theme"
        AppLanguage.HINDI -> "थीम"
        AppLanguage.MARATHI -> "थीम"
    }

    fun themeLabel(mode: AppThemeMode, lang: AppLanguage): String = when (mode) {
        AppThemeMode.SYSTEM -> when (lang) {
            AppLanguage.ENGLISH -> "System"
            AppLanguage.HINDI -> "सिस्टम अनुसार"
            AppLanguage.MARATHI -> "सिस्टमनुसार"
        }
        AppThemeMode.LIGHT -> when (lang) {
            AppLanguage.ENGLISH -> "Light"
            AppLanguage.HINDI -> "हल्का (लाइट)"
            AppLanguage.MARATHI -> "हलका (लाइट)"
        }
        AppThemeMode.DARK -> when (lang) {
            AppLanguage.ENGLISH -> "Dark"
            AppLanguage.HINDI -> "गहरा (डार्क)"
            AppLanguage.MARATHI -> "गडद (डार्क)"
        }
    }

    fun textSize(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Text Size"
        AppLanguage.HINDI -> "अक्षरों का आकार"
        AppLanguage.MARATHI -> "अक्षरांचा आकार"
    }

    fun textScaleLabel(scale: AppTextScale, lang: AppLanguage): String = when (scale) {
        AppTextScale.DEFAULT -> when (lang) {
            AppLanguage.ENGLISH -> "Default"
            AppLanguage.HINDI -> "सामान्य"
            AppLanguage.MARATHI -> "प्रमाणित"
        }
        AppTextScale.LARGE -> when (lang) {
            AppLanguage.ENGLISH -> "Large"
            AppLanguage.HINDI -> "बड़ा"
            AppLanguage.MARATHI -> "मोठा"
        }
        AppTextScale.EXTRA_LARGE -> when (lang) {
            AppLanguage.ENGLISH -> "Extra Large"
            AppLanguage.HINDI -> "बहुत बड़ा"
            AppLanguage.MARATHI -> "खूप मोठा"
        }
    }

    fun spokenFeedback(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Spoken Feedback (TTS)"
        AppLanguage.HINDI -> "बोलकर उत्तर देना (TTS)"
        AppLanguage.MARATHI -> "बोलून प्रतिसाद देणे (TTS)"
    }

    fun spokenFeedbackSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Read assistant responses out loud"
        AppLanguage.HINDI -> "सहायक के उत्तर बोलकर सुनाएँ"
        AppLanguage.MARATHI -> "मदतनीसाची उत्तरे मोठ्याने वाचून दाखवा"
    }

    fun vibration(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Vibration / Haptic"
        AppLanguage.HINDI -> "कंपन (वाइब्रेशन)"
        AppLanguage.MARATHI -> "कंपन (व्हायब्रेशन)"
    }

    fun vibrationSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Vibrate gently on button taps and confirmations"
        AppLanguage.HINDI -> "बटन दबाने और पुष्टि करने पर हल्का कंपन करें"
        AppLanguage.MARATHI -> "बटन दाबल्यावर आणि पुष्टी करताना हलके कंपन करा"
    }

    fun notifications(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Helpful Tips & Notifications"
        AppLanguage.HINDI -> "उपयोगी सुझाव और सूचनाएं"
        AppLanguage.MARATHI -> "उपयुक्त टिप्स आणि सूचना"
    }

    fun notificationsSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Show reminders and helpful guidance"
        AppLanguage.HINDI -> "रिमाइंडर और उपयोगी मार्गदर्शन दिखाएँ"
        AppLanguage.MARATHI -> "स्मरणपत्रे आणि उपयुक्त मार्गदर्शन दाखवा"
    }

    fun resetPreferences(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Reset All Preferences"
        AppLanguage.HINDI -> "सभी प्राथमिकताएँ रीसेट करें"
        AppLanguage.MARATHI -> "सर्व प्राधान्यता रीसेट करा"
    }

    fun resetPreferencesSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Restore default font, theme, and feedback settings"
        AppLanguage.HINDI -> "डिफ़ॉल्ट फ़ॉन्ट, थीम और फ़ीडबैक सेटिंग्स पुनर्स्थापित करें"
        AppLanguage.MARATHI -> "डीफॉल्ट फॉन्ट, थीम आणि फीडबॅक सेटिंग्ज पूर्ववत करा"
    }

    fun resetDialogTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Reset Preferences?"
        AppLanguage.HINDI -> "क्या प्राथमिकताएँ रीसेट करें?"
        AppLanguage.MARATHI -> "प्राधान्यता रीसेट करायची का?"
    }

    fun resetDialogMessage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "This will return appearance, voice speeds, and feedback options back to default settings."
        AppLanguage.HINDI -> "यह दिखावट, आवाज़ की गति और फ़ीडबैक विकल्पों को वापस मूल सेटिंग्स पर ले जाएगा।"
        AppLanguage.MARATHI -> "हे देखावा, आवाजाचा वेग आणि फीडबॅक पर्याय परत मूळ सेटिंग्जवर नेईल."
    }

    // Contacts Screen Strings
    fun contactsTitle(lang: AppLanguage): String = navContacts(lang)

    fun contactsSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Find family and friends with voice or search"
        AppLanguage.HINDI -> "आवाज़ या खोज से परिवार और दोस्तों को ढूँढें"
        AppLanguage.MARATHI -> "आवाज किंवा शोधाद्वारे कुटुंब आणि मित्रांना शोधा"
    }

    fun searchContactsPlaceholder(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Search contacts or say 'Call Rahul'..."
        AppLanguage.HINDI -> "संपर्क खोजें या कहें 'राहुल को कॉल करो'..."
        AppLanguage.MARATHI -> "संपर्क शोधा किंवा म्हणा 'राहुल यांना कॉल करा'..."
    }

    fun openContactsAppButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open Phone Contacts"
        AppLanguage.HINDI -> "फ़ोन संपर्क खोलें"
        AppLanguage.MARATHI -> "फोन संपर्क उघडा"
    }

    fun permissionRequiredTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Contacts Permission Needed"
        AppLanguage.HINDI -> "संपर्क अनुमति आवश्यक है"
        AppLanguage.MARATHI -> "संपर्क परवानगी आवश्यक आहे"
    }

    fun permissionRequiredDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allow ElderAssist to access contacts so you can call or find people easily."
        AppLanguage.HINDI -> "एल्डरअसिस्ट को संपर्कों तक पहुँचने की अनुमति दें ताकि आप आसानी से कॉल या खोज कर सकें।"
        AppLanguage.MARATHI -> "एल्डरअसिस्टला संपर्कांमध्ये प्रवेश करण्याची अनुमती द्या जेणेकरून तुम्ही सहज कॉल किंवा शोधू शकाल."
    }

    fun grantPermission(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Grant Permission"
        AppLanguage.HINDI -> "अनुमति दें"
        AppLanguage.MARATHI -> "परवानगी द्या"
    }

    // Voice & Language Screen
    fun speechEngine(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Speech Recognition Engine"
        AppLanguage.HINDI -> "वाक् पहचान इंजन (Speech Engine)"
        AppLanguage.MARATHI -> "व्हॉइस ओळख इंजिन (Speech Engine)"
    }

    fun micTestTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Microphone Test"
        AppLanguage.HINDI -> "माइक परीक्षण"
        AppLanguage.MARATHI -> "माइक चाचणी"
    }

    fun micTestDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Check if your microphone hears your voice clearly"
        AppLanguage.HINDI -> "जाँचें कि क्या आपका माइक आपकी आवाज़ साफ़ सुन रहा है"
        AppLanguage.MARATHI -> "तुमचा माइक तुमचा आवाज स्पष्ट ऐकत आहे का ते तपासा"
    }

    fun testMicButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Test Microphone"
        AppLanguage.HINDI -> "माइक का परीक्षण करें"
        AppLanguage.MARATHI -> "माइकची चाचणी घ्या"
    }

    fun speakingSpeed(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Speaking Speed"
        AppLanguage.HINDI -> "बोलने की गति"
        AppLanguage.MARATHI -> "बोलण्याचा वेग"
    }

    fun speedLabel(speed: SpeechSpeed, lang: AppLanguage): String = when (speed) {
        SpeechSpeed.SLOW -> when (lang) {
            AppLanguage.ENGLISH -> "Slow & Clear"
            AppLanguage.HINDI -> "धीमी और स्पष्ट"
            AppLanguage.MARATHI -> "हळू आणि स्पष्ट"
        }
        SpeechSpeed.NORMAL -> when (lang) {
            AppLanguage.ENGLISH -> "Normal"
            AppLanguage.HINDI -> "सामान्य"
            AppLanguage.MARATHI -> "सामान्य"
        }
    }

    fun feedbackLevelTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice Feedback Level"
        AppLanguage.HINDI -> "आवाज़ फ़ीडबैक स्तर"
        AppLanguage.MARATHI -> "व्हॉइस फीडबॅक पातळी"
    }

    fun feedbackLevelLabel(level: FeedbackLevel, lang: AppLanguage): String = when (level) {
        FeedbackLevel.EVERY_ACTION -> when (lang) {
            AppLanguage.ENGLISH -> "Every action"
            AppLanguage.HINDI -> "प्रत्येक क्रिया"
            AppLanguage.MARATHI -> "प्रत्येक कृती"
        }
        FeedbackLevel.IMPORTANT_ONLY -> when (lang) {
            AppLanguage.ENGLISH -> "Important only"
            AppLanguage.HINDI -> "केवल ज़रूरी"
            AppLanguage.MARATHI -> "फक्त महत्त्वाचे"
        }
    }

    // Settings & Navigation Screen
    fun quickSettingsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Quick Settings"
        AppLanguage.HINDI -> "त्वरित सेटिंग्स"
        AppLanguage.MARATHI -> "जलद सेटिंग्ज"
    }

    fun navigationControlsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Navigation Controls"
        AppLanguage.HINDI -> "नेविगेशन नियंत्रण"
        AppLanguage.MARATHI -> "नेव्हिगेशन नियंत्रणे"
    }

    fun goHome(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Go Home"
        AppLanguage.HINDI -> "होम स्क्रीन पर जाएँ"
        AppLanguage.MARATHI -> "होमवर जा"
    }

    fun goBack(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Go Back"
        AppLanguage.HINDI -> "पीछे जाएँ"
        AppLanguage.MARATHI -> "मागे जा"
    }

    fun recentApps(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Recent Apps"
        AppLanguage.HINDI -> "हाल के ऐप्स"
        AppLanguage.MARATHI -> "अलीकडील ॲप्स"
    }

    fun settingTitle(destination: SettingDestination, lang: AppLanguage): String = when (destination) {
        SettingDestination.WIFI -> when (lang) {
            AppLanguage.ENGLISH -> "Wi-Fi"
            AppLanguage.HINDI -> "वाई-फ़ाई (Wi-Fi)"
            AppLanguage.MARATHI -> "वाय-फाय (Wi-Fi)"
        }
        SettingDestination.BLUETOOTH -> when (lang) {
            AppLanguage.ENGLISH -> "Bluetooth"
            AppLanguage.HINDI -> "ब्लूटूथ"
            AppLanguage.MARATHI -> "ब्लूटूथ"
        }
        SettingDestination.HOTSPOT -> when (lang) {
            AppLanguage.ENGLISH -> "Hotspot"
            AppLanguage.HINDI -> "हॉटस्पॉट"
            AppLanguage.MARATHI -> "हॉटस्पॉट"
        }
        SettingDestination.MOBILE_DATA -> when (lang) {
            AppLanguage.ENGLISH -> "Mobile Data"
            AppLanguage.HINDI -> "मोबाइल डेटा"
            AppLanguage.MARATHI -> "मोबाइल डेटा"
        }
        SettingDestination.AIRPLANE_MODE -> when (lang) {
            AppLanguage.ENGLISH -> "Airplane Mode"
            AppLanguage.HINDI -> "एरोप्लेन मोड"
            AppLanguage.MARATHI -> "एरोप्लेन मोड"
        }
        SettingDestination.DISPLAY -> when (lang) {
            AppLanguage.ENGLISH -> "Display & Brightness"
            AppLanguage.HINDI -> "स्क्रीन चमक (Display)"
            AppLanguage.MARATHI -> "स्क्रीन तेज (Display)"
        }
        SettingDestination.SOUND -> when (lang) {
            AppLanguage.ENGLISH -> "Sound & Vibration"
            AppLanguage.HINDI -> "ध्वनि और आवाज़ (Sound)"
            AppLanguage.MARATHI -> "आवाज आणि कंपन (Sound)"
        }
        SettingDestination.ACCESSIBILITY -> when (lang) {
            AppLanguage.ENGLISH -> "Accessibility"
            AppLanguage.HINDI -> "सुलभता (Accessibility)"
            AppLanguage.MARATHI -> "सुलभता (Accessibility)"
        }
        SettingDestination.BATTERY -> when (lang) {
            AppLanguage.ENGLISH -> "Battery"
            AppLanguage.HINDI -> "बैटरी"
            AppLanguage.MARATHI -> "बॅटरी"
        }
        SettingDestination.GENERAL_SETTINGS -> when (lang) {
            AppLanguage.ENGLISH -> "Phone Settings"
            AppLanguage.HINDI -> "फ़ोन सेटिंग्स"
            AppLanguage.MARATHI -> "फोन सेटिंग्ज"
        }
    }

    fun settingSubtitle(destination: SettingDestination, lang: AppLanguage): String = when (destination) {
        SettingDestination.WIFI -> when (lang) {
            AppLanguage.ENGLISH -> "Connect to home or office wireless network"
            AppLanguage.HINDI -> "घर या कार्यालय के वायरलेस नेटवर्क से जुड़ें"
            AppLanguage.MARATHI -> "घरातील किंवा कार्यालयातील वायरलेस नेटवर्कशी कनेक्ट करा"
        }
        SettingDestination.BLUETOOTH -> when (lang) {
            AppLanguage.ENGLISH -> "Pair headphones, speakers, or car audio"
            AppLanguage.HINDI -> "ईयरफ़ोन, स्पीकर या कार से जोड़ें"
            AppLanguage.MARATHI -> "हेडफोन, स्पीकर किंवा कार ऑडिओ पेअर करा"
        }
        SettingDestination.HOTSPOT -> when (lang) {
            AppLanguage.ENGLISH -> "Share phone internet with other devices"
            AppLanguage.HINDI -> "दूसरे उपकरणों के साथ इंटरनेट साझा करें"
            AppLanguage.MARATHI -> "इतर उपकरणांसह फोनचे इंटरनेट शेअर करा"
        }
        SettingDestination.MOBILE_DATA -> when (lang) {
            AppLanguage.ENGLISH -> "Turn cellular data on or manage SIM network"
            AppLanguage.HINDI -> "मोबाइल इंटरनेट चालू करें या सिम नेटवर्क प्रबंधित करें"
            AppLanguage.MARATHI -> "मोबाइल डेटा सुरू करा किंवा सिम नेटवर्क व्यवस्थापित करा"
        }
        SettingDestination.AIRPLANE_MODE -> when (lang) {
            AppLanguage.ENGLISH -> "Disconnect all wireless radios safely"
            AppLanguage.HINDI -> "सभी वायरलेस कनेक्शन तुरंत बंद करें"
            AppLanguage.MARATHI -> "सर्व वायरलेस नेटवर्क सुरक्षितपणे बंद करा"
        }
        SettingDestination.DISPLAY -> when (lang) {
            AppLanguage.ENGLISH -> "Screen brightness, text size, and sleep timer"
            AppLanguage.HINDI -> "स्क्रीन की चमक, लिखावट का आकार और स्लीप टाइमर"
            AppLanguage.MARATHI -> "स्क्रीनचा प्रकाश, मजकूराचा आकार आणि स्लीप टाइमर"
        }
        SettingDestination.SOUND -> when (lang) {
            AppLanguage.ENGLISH -> "Ringtone, call volume, and notifications"
            AppLanguage.HINDI -> "रिंगटोन, कॉल आवाज़ और सूचना ध्वनि"
            AppLanguage.MARATHI -> "रिंगटोन, कॉलचा आवाज आणि सूचना ध्वनी"
        }
        SettingDestination.ACCESSIBILITY -> when (lang) {
            AppLanguage.ENGLISH -> "Large text, TalkBack, and assistive services"
            AppLanguage.HINDI -> "बड़े अक्षर, टॉकबैक और सहायक सेवाएँ"
            AppLanguage.MARATHI -> "मोठा मजकूर, टॉकबॅक आणि सहाय्यक सेवा"
        }
        SettingDestination.BATTERY -> when (lang) {
            AppLanguage.ENGLISH -> "Battery percentage and battery saver"
            AppLanguage.HINDI -> "बैटरी प्रतिशत और बैटरी सेवर चालू करें"
            AppLanguage.MARATHI -> "बॅटरी टक्केवारी आणि बॅटरी सेव्हर सुरू करा"
        }
        SettingDestination.GENERAL_SETTINGS -> when (lang) {
            AppLanguage.ENGLISH -> "Main Android system settings"
            AppLanguage.HINDI -> "फ़ोन की मुख्य सिस्टम सेटिंग्स"
            AppLanguage.MARATHI -> "फोनच्या मुख्य सिस्टम सेटिंग्ज"
        }
    }

    // Permissions & Privacy Screen
    fun privacyTitle(lang: AppLanguage): String = navPrivacy(lang)

    fun privacyBannerDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "ElderAssist processes your voice commands to help you navigate your phone safely. We never sell your personal data."
        AppLanguage.HINDI -> "एल्डरअसिस्ट आपके आदेशों को केवल आपके फ़ोन के उपयोग को सरल बनाने के लिए संसाधित करता है। आपकी गोपनीयता पूरी तरह सुरक्षित है।"
        AppLanguage.MARATHI -> "एल्डरअसिस्ट तुमच्या फोनचा वापर सुलभ करण्यासाठी तुमच्या आवाजाच्या आदेशांवर प्रक्रिया करते. तुमची गोपनीयता पूर्णपणे सुरक्षित आहे."
    }

    fun permissionMicTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Microphone"
        AppLanguage.HINDI -> "माइक्रोफ़ोन"
        AppLanguage.MARATHI -> "मायक्रोफोन"
    }

    fun permissionMicDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Used only when you tap Speak or test your mic"
        AppLanguage.HINDI -> "केवल तभी उपयोग किया जाता है जब आप बोलने के लिए टैप करते हैं"
        AppLanguage.MARATHI -> "केवळ तुम्ही बोलण्यासाठी टॅप करता तेव्हाच वापरले जाते"
    }

    fun permissionContactsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Contacts"
        AppLanguage.HINDI -> "संपर्क सूची"
        AppLanguage.MARATHI -> "संपर्क यादी"
    }

    fun permissionContactsDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Finds and calls family and friends by name"
        AppLanguage.HINDI -> "नाम लेकर परिवार और मित्रों को कॉल और खोजने में मदद करता है"
        AppLanguage.MARATHI -> "नावाने कुटुंब आणि मित्रांना शोधण्यात आणि कॉल करण्यात मदत करते"
    }

    fun permissionAccessibilityTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Accessibility Service"
        AppLanguage.HINDI -> "सुलभता सेवा (Accessibility)"
        AppLanguage.MARATHI -> "सुलभता सेवा (Accessibility)"
    }

    fun permissionAccessibilityDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allows Home, Back, and Recents navigation on your behalf"
        AppLanguage.HINDI -> "आपकी ओर से होम, बैक और हाल के ऐप्स खोलने की अनुमति देता है"
        AppLanguage.MARATHI -> "तुमच्या वतीने होम, मागे आणि अलीकडील ॲप्स उघडण्याची परवानगी देतो"
    }

    fun permissionGrantedBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Granted"
        AppLanguage.HINDI -> "अनुमति प्राप्त"
        AppLanguage.MARATHI -> "परवानगी दिली"
    }

    fun permissionNeededBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Action Needed"
        AppLanguage.HINDI -> "अनुमति आवश्यक"
        AppLanguage.MARATHI -> "परवानगी आवश्यक"
    }

    // Activity History Screen
    fun historyTitle(lang: AppLanguage): String = navHistory(lang)

    fun clearHistoryButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Clear History"
        AppLanguage.HINDI -> "इतिहास साफ़ करें"
        AppLanguage.MARATHI -> "इतिहास पुसा"
    }

    fun emptyHistoryMessage(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "No activity recorded yet."
        AppLanguage.HINDI -> "अभी तक कोई गतिविधि दर्ज नहीं हुई है।"
        AppLanguage.MARATHI -> "अद्याप कोणतीही हालचाल नोंदवलेली नाही."
    }

    fun emptyHistorySubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Your voice commands and navigation actions will appear here."
        AppLanguage.HINDI -> "आपके आवाज़ आदेश और नेविगेशन क्रियाएँ यहाँ दिखाई देंगी।"
        AppLanguage.MARATHI -> "तुमचे व्हॉइस आदेश आणि नेव्हिगेशन कृती येथे दिसतील."
    }

    // Help & Tutorials Screen
    fun helpTitle(lang: AppLanguage): String = navHelp(lang)

    fun helpSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Practice with these helpful voice phrases"
        AppLanguage.HINDI -> "इन उपयोगी वाक्यांशों के साथ अभ्यास करें"
        AppLanguage.MARATHI -> "या उपयुक्त वाक्यांसह सराव करा"
    }

    // Master AI Screen
    fun masterAiTitle(lang: AppLanguage): String = navMasterAi(lang)

    fun masterAiToggleTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Enable Master AI"
        AppLanguage.HINDI -> "मास्टर एआई चालू करें"
        AppLanguage.MARATHI -> "मास्टर एआय सुरू करा"
    }

    fun masterAiToggleSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Powered by Google Gemini for smart understanding"
        AppLanguage.HINDI -> "सटीक समझ के लिए गूगल जेमिनी द्वारा संचालित"
        AppLanguage.MARATHI -> "अचूक समजासाठी गुगल जेमिनीद्वारे समर्थित"
    }

    fun experimentalNavTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Experimental Guided Navigation"
        AppLanguage.HINDI -> "प्रायोगिक निर्देशित नेविगेशन"
        AppLanguage.MARATHI -> "प्रायोगिक मार्गदर्शित नेव्हिगेशन"
    }

    fun experimentalNavSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Safely helps open menus and settings step-by-step"
        AppLanguage.HINDI -> "चरण-दर-चरण सुरक्षित रूप से मेनू और सेटिंग्स खोलने में मदद करता है"
        AppLanguage.MARATHI -> "टप्प्याटप्प्याने मेनू आणि सेटिंग्ज सुरक्षितपणे उघडण्यास मदत करतो"
    }

    // Complete localization additions across all screens & dialogs
    fun homeReadyPrompt(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Tap the microphone and tell me what you want to do."
        AppLanguage.HINDI -> "माइक दबाएँ और बताएं कि आप क्या करना चाहते हैं।"
        AppLanguage.MARATHI -> "माइक दाबा आणि तुम्हाला काय करायचे आहे ते सांगा."
    }

    fun youAskedLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "You asked:"
        AppLanguage.HINDI -> "आपने कहा:"
        AppLanguage.MARATHI -> "तुम्ही विचारले:"
    }

    fun retryLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Retry"
        AppLanguage.HINDI -> "फिर प्रयास करें"
        AppLanguage.MARATHI -> "पुन्हा प्रयत्न करा"
    }

    fun checkPermissionsButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Check Permissions & Setup"
        AppLanguage.HINDI -> "अनुमतियाँ और सेटअप जाँचें"
        AppLanguage.MARATHI -> "परवानग्या आणि सेटअप तपासा"
    }

    fun multipleContactsFound(count: Int, query: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "We found $count people matching \"$query\". Which one?"
        AppLanguage.HINDI -> "\"$query\" से मिलते $count संपर्क मिले। किसे चुनें?"
        AppLanguage.MARATHI -> "\"$query\" नावाचे $count संपर्क सापडले. कोणता निवडावा?"
    }

    fun phoneHintLabel(hint: String, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Phone $hint"
        AppLanguage.HINDI -> "फ़ोन $hint"
        AppLanguage.MARATHI -> "फोन $hint"
    }

    // Master AI additional labels
    fun masterAiCapabilitiesTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "What ElderAssist can help with"
        AppLanguage.HINDI -> "एल्डरअसिस्ट किसमें मदद कर सकता है"
        AppLanguage.MARATHI -> "एल्डरअसिस्ट कशात मदत करू शकतो"
    }

    fun capVoiceCommands(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice commands"
        AppLanguage.HINDI -> "आवाज़ आदेश"
        AppLanguage.MARATHI -> "आवाजाचे आदेश"
    }

    fun capPhoneSettings(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Phone settings"
        AppLanguage.HINDI -> "फ़ोन सेटिंग्स"
        AppLanguage.MARATHI -> "फोन सेटिंग्ज"
    }

    fun capScreenGuidance(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Screen guidance"
        AppLanguage.HINDI -> "स्क्रीन मार्गदर्शन"
        AppLanguage.MARATHI -> "स्क्रीन मार्गदर्शन"
    }

    fun availableBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Available"
        AppLanguage.HINDI -> "उपलब्ध"
        AppLanguage.MARATHI -> "उपलब्ध"
    }

    fun typeModeBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Type mode"
        AppLanguage.HINDI -> "टाइप मोड"
        AppLanguage.MARATHI -> "टाइप मोड"
    }

    fun setupNeededBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Needs setup"
        AppLanguage.HINDI -> "सेटअप ज़रूरी"
        AppLanguage.MARATHI -> "सेटअप आवश्यक"
    }

    fun startAssistantLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Start assistant"
        AppLanguage.HINDI -> "सहायक शुरू करें"
        AppLanguage.MARATHI -> "सहाय्यक सुरू करा"
    }

    fun howItBehavesTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "How it behaves"
        AppLanguage.HINDI -> "यह कैसे काम करता है"
        AppLanguage.MARATHI -> "हे कसे काम करते"
    }

    fun howItBehavesRules(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.ENGLISH -> listOf(
            "Explains actions",
            "Asks before changing contacts or calling",
            "Stops when uncertain",
            "Lets you stop anytime"
        )
        AppLanguage.HINDI -> listOf(
            "हर काम आसान भाषा में समझाता है",
            "संपर्क बदलने या कॉल करने से पहले पूछता है",
            "संदेह होने पर तुरंत रुक जाता है",
            "आप कभी भी रोक सकते हैं"
        )
        AppLanguage.MARATHI -> listOf(
            "प्रत्येक कृती सोप्या भाषेत समजावतो",
            "संपर्क बदलण्यापूर्वी किंवा कॉल करण्यापूर्वी विचारतो",
            "शंका आल्यास लगेच थांबतो",
            "तुम्ही कधीही थांबवू शकता"
        )
    }

    fun experimentalBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Experimental"
        AppLanguage.HINDI -> "प्रायोगिक"
        AppLanguage.MARATHI -> "प्रायोगिक"
    }

    fun enableAccessibilityButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Enable Accessibility Helper"
        AppLanguage.HINDI -> "सुलभता सहायक चालू करें"
        AppLanguage.MARATHI -> "सुलभता मदतनीस सुरू करा"
    }

    fun connectionAndLanguageTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Connection & language"
        AppLanguage.HINDI -> "कनेक्शन और भाषा"
        AppLanguage.MARATHI -> "कनेक्शन आणि भाषा"
    }

    fun geminiConnectionLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Gemini connection"
        AppLanguage.HINDI -> "जेमिनी कनेक्शन"
        AppLanguage.MARATHI -> "जेमिनी कनेक्शन"
    }

    fun responseLanguageLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Response language"
        AppLanguage.HINDI -> "उत्तर की भाषा"
        AppLanguage.MARATHI -> "उत्तराची भाषा"
    }

    fun keyMissingLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Key missing"
        AppLanguage.HINDI -> "कुंजी नहीं है"
        AppLanguage.MARATHI -> "की नाही"
    }

    fun offlineLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Offline"
        AppLanguage.HINDI -> "ऑफ़लाइन"
        AppLanguage.MARATHI -> "ऑफलाइन"
    }

    // Contacts Screen additional strings
    fun quickActionsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Quick Actions"
        AppLanguage.HINDI -> "त्वरित क्रियाएँ"
        AppLanguage.MARATHI -> "जलद कृती"
    }

    fun renameLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Rename"
        AppLanguage.HINDI -> "नाम बदलें"
        AppLanguage.MARATHI -> "नाव बदला"
    }

    fun findContactTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Find a contact"
        AppLanguage.HINDI -> "संपर्क खोजें"
        AppLanguage.MARATHI -> "संपर्क शोधा"
    }

    fun findContactDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Say or type someone's name to check their details"
        AppLanguage.HINDI -> "विवरण देखने के लिए किसी का नाम बोलें या लिखें"
        AppLanguage.MARATHI -> "माहिती पाहण्यासाठी कोणाचेही नाव बोला किंवा टाइप करा"
    }

    fun addContactDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Save a new family member or helper with confirmation"
        AppLanguage.HINDI -> "पुष्टि के साथ नया संपर्क सहेजें"
        AppLanguage.MARATHI -> "पुष्टीकरणासह नवीन संपर्क जतन करा"
    }

    fun renameContactTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Rename a contact"
        AppLanguage.HINDI -> "संपर्क का नाम बदलें"
        AppLanguage.MARATHI -> "संपर्काचे नाव बदला"
    }

    fun renameContactDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Update a saved contact name after reviewing the preview"
        AppLanguage.HINDI -> "पूर्वावलोकन देखने के बाद नाम अपडेट करें"
        AppLanguage.MARATHI -> "प्रिव्ह्यू पाहिल्यानंतर जतन केलेले नाव बदला"
    }

    fun voiceTipTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice Assistant Tip"
        AppLanguage.HINDI -> "वॉइस सहायक सुझाव"
        AppLanguage.MARATHI -> "व्हॉइस सहाय्यक टीप"
    }

    fun voiceTipBody(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "If multiple people share a name like \"Rahul\", ElderAssist always asks you to choose before making any change."
        AppLanguage.HINDI -> "यदि एक ही नाम के कई संपर्क हों, तो एल्डरअसिस्ट बदलाव से पहले आपसे चुनने के लिए कहेगा।"
        AppLanguage.MARATHI -> "एकाच नावाचे अनेक संपर्क असल्यास, एल्डरअसिस्ट कोणताही बदल करण्यापूर्वी तुम्हाला निवडण्यास सांगेल."
    }

    fun nameFieldLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Name"
        AppLanguage.HINDI -> "नाम"
        AppLanguage.MARATHI -> "नाव"
    }

    fun phoneFieldLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Phone number"
        AppLanguage.HINDI -> "फ़ोन नंबर"
        AppLanguage.MARATHI -> "फोन नंबर"
    }

    fun currentNameFieldLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Current contact name"
        AppLanguage.HINDI -> "वर्तमान संपर्क नाम"
        AppLanguage.MARATHI -> "सध्याचे संपर्क नाव"
    }

    fun newNameFieldLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "New name"
        AppLanguage.HINDI -> "नया नाम"
        AppLanguage.MARATHI -> "नवीन नाव"
    }

    fun reviewLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Review"
        AppLanguage.HINDI -> "समीक्षा"
        AppLanguage.MARATHI -> "तपासा"
    }

    // Permissions & Privacy full localization
    fun appPermissionsHeader(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "App Permissions"
        AppLanguage.HINDI -> "ऐप अनुमतियाँ"
        AppLanguage.MARATHI -> "ॲप परवानग्या"
    }

    fun permissionsReadyCount(ready: Int, total: Int, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "$ready of $total ready"
        AppLanguage.HINDI -> "$total में से $ready तैयार"
        AppLanguage.MARATHI -> "$total पैकी $ready तयार"
    }

    fun whyWeAskLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Why we ask"
        AppLanguage.HINDI -> "हम क्यों पूछते हैं"
        AppLanguage.MARATHI -> "आम्ही का विचारतो"
    }

    fun learnMoreLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Learn more"
        AppLanguage.HINDI -> "और जानें"
        AppLanguage.MARATHI -> "अधिक जाणून घ्या"
    }

    fun hideDetailsLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Hide details"
        AppLanguage.HINDI -> "विवरण छिपाएँ"
        AppLanguage.MARATHI -> "तपशील लपवा"
    }

    fun howToTurnOffLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "How to turn it off"
        AppLanguage.HINDI -> "इसे बंद कैसे करें"
        AppLanguage.MARATHI -> "हे बंद कसे करावे"
    }

    fun allowMicrophoneButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allow Microphone"
        AppLanguage.HINDI -> "माइक्रोफ़ोन अनुमति दें"
        AppLanguage.MARATHI -> "मायक्रोफोन परवानगी द्या"
    }

    fun allowContactsButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allow Contacts & Calling"
        AppLanguage.HINDI -> "संपर्क और कॉल की अनुमति दें"
        AppLanguage.MARATHI -> "संपर्क आणि कॉल परवानगी द्या"
    }

    fun permissionMicLearnMore(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Audio is captured only after you tap Speak, and stops immediately when you tap Stop."
        AppLanguage.HINDI -> "ऑडियो केवल बोलने के लिए टैप करने के बाद लिया जाता है, और रोकने पर तुरंत बंद होता है।"
        AppLanguage.MARATHI -> "तुम्ही बोलण्यासाठी टॅप केल्यावरच आवाज घेतला जातो आणि थांबवल्यावर लगेच बंद होतो."
    }

    fun permissionMicTurnOff(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open Phone Settings -> Apps -> ElderAssist -> Permissions -> Microphone -> Don't allow."
        AppLanguage.HINDI -> "फ़ोन सेटिंग्स -> ऐप्स -> ElderAssist -> अनुमतियाँ -> माइक्रोफ़ोन -> अनुमति न दें।"
        AppLanguage.MARATHI -> "फोन सेटिंग्ज -> ॲप्स -> ElderAssist -> परवानग्या -> मायक्रोफोन -> परवानगी नाकारा."
    }

    fun permissionContactsLearnMore(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Contacts are matched locally on your phone. Phone numbers are masked in previews and never logged to history."
        AppLanguage.HINDI -> "संपर्क आपके फ़ोन पर ही जाँचे जाते हैं। फ़ोन नंबर इतिहास में दर्ज नहीं होते।"
        AppLanguage.MARATHI -> "संपर्क तुमच्या फोनवरच तपासले जातात. फोन नंबर इतिहासात जतन केले जात नाहीत."
    }

    fun permissionContactsTurnOff(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open Phone Settings -> Apps -> ElderAssist -> Permissions -> Contacts -> Don't allow."
        AppLanguage.HINDI -> "फ़ोन सेटिंग्स -> ऐप्स -> ElderAssist -> अनुमतियाँ -> संपर्क -> अनुमति न दें।"
        AppLanguage.MARATHI -> "फोन सेटिंग्ज -> ॲप्स -> ElderAssist -> परवानग्या -> संपर्क -> परवानगी नाकारा."
    }

    fun permissionAccessibilityGoodToKnow(needsRestricted: Boolean, lang: AppLanguage): String = when {
        needsRestricted -> when (lang) {
            AppLanguage.ENGLISH -> "Android 13+ Note: If Accessibility is greyed out with 'Restricted setting', tap 'Open App Info' below, tap ⋮ in the top-right corner, and choose 'Allow restricted settings'."
            AppLanguage.HINDI -> "Android 13+ सूचना: यदि सुलभता विकल्प बंद दिखे, तो नीचे 'ऐप जानकारी खोलें' पर टैप करें, ऊपर दाईं ओर ⋮ दबाएँ और 'Allow restricted settings' चुनें।"
            AppLanguage.MARATHI -> "Android 13+ टीप: सुलभता पर्याय बंद दिसत असल्यास, खाली 'ॲप माहिती उघडा' वर टॅप करा, वर उजवीकडे ⋮ दाबून 'Allow restricted settings' निवडा."
        }
        else -> when (lang) {
            AppLanguage.ENGLISH -> "Good to know: Turning on Master AI does not turn on Accessibility automatically. You enable it yourself in Android settings."
            AppLanguage.HINDI -> "जानकारी: मास्टर एआई चालू करने से सुलभता अपने-आप चालू नहीं होती। इसे आपको एंड्रॉइड सेटिंग्स में चालू करना होता है।"
            AppLanguage.MARATHI -> "माहिती: मास्टर एआय सुरू केल्यास सुलभता आपोआप सुरू होत नाही. ती तुम्ही अँड्रॉइड सेटिंग्जमध्ये सुरू करू शकता."
        }
    }

    fun permissionAccessibilityLearnMore(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "ElderAssist ignores password, OTP, banking, and payment screens, and never inspects apps when idle."
        AppLanguage.HINDI -> "एल्डरअसिस्ट पासवर्ड, ओटीपी, बैंकिंग और भुगतान स्क्रीन को अनदेखा करता है।"
        AppLanguage.MARATHI -> "एल्डरअसिस्ट पासवर्ड, ओटीपी, बँकिंग आणि पेमेंट स्क्रीनकडे दुर्लक्ष करतो."
    }

    fun permissionAccessibilityTurnOff(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open Phone Settings -> Accessibility -> ElderAssist Navigation Helper -> Turn Off."
        AppLanguage.HINDI -> "फ़ोन सेटिंग्स -> सुलभता -> ElderAssist Navigation Helper -> बंद करें।"
        AppLanguage.MARATHI -> "फोन सेटिंग्ज -> सुलभता -> ElderAssist Navigation Helper -> बंद करा."
    }

    fun openAppInfoStep1(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open App Info (Step 1)"
        AppLanguage.HINDI -> "ऐप जानकारी खोलें (चरण 1)"
        AppLanguage.MARATHI -> "ॲप माहिती उघडा (टप्पा १)"
    }

    fun openAccessibilityStep2(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Go to Accessibility Settings (Step 2)"
        AppLanguage.HINDI -> "सुलभता सेटिंग्स खोलें (चरण 2)"
        AppLanguage.MARATHI -> "सुलभता सेटिंग्ज उघडा (टप्पा २)"
    }

    fun setUpAccessibilityButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Set up Accessibility"
        AppLanguage.HINDI -> "सुलभता सेटअप करें"
        AppLanguage.MARATHI -> "सुलभता सेटअप करा"
    }

    fun permissionInternetTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Internet & AI"
        AppLanguage.HINDI -> "इंटरनेट और एआई"
        AppLanguage.MARATHI -> "इंटरनेट आणि एआय"
    }

    fun permissionInternetDesc(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Used only when a phrase isn't recognized locally, so Gemini can interpret your intent safely."
        AppLanguage.HINDI -> "केवल तब उपयोग होता है जब स्थानीय स्तर पर आदेश समझ न आए, ताकि जेमिनी सुरक्षित मदद कर सके।"
        AppLanguage.MARATHI -> "स्थानिक पातळीवर आदेश न समजल्यास जेमिनी सुरक्षित मदत करण्यासाठी वापरते."
    }

    fun permissionInternetLearnMore(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Standard commands like Bluetooth, Wi-Fi, and Display settings work offline without calling Gemini."
        AppLanguage.HINDI -> "ब्लूटूथ, वाई-फ़ाई और डिस्प्ले जैसे सामान्य आदेश बिना इंटरनेट के भी काम करते हैं।"
        AppLanguage.MARATHI -> "ब्लूटूथ, वाय-फाय आणि डिस्प्ले यांसारखे सामान्य आदेश इंटरनेटशिवायही काम करतात."
    }

    fun permissionInternetTurnOff(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Pause Master AI anytime on the Master AI screen, or open App Info to restrict background data."
        AppLanguage.HINDI -> "मास्टर एआई स्क्रीन पर जाकर कभी भी एआई को रोकें।"
        AppLanguage.MARATHI -> "मास्टर एआय स्क्रीनवर जाऊन कधीही एआय थांबवा."
    }

    fun openAppInfoButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Open App Info"
        AppLanguage.HINDI -> "ऐप जानकारी खोलें"
        AppLanguage.MARATHI -> "ॲप माहिती उघडा"
    }

    // First-Launch All-in-One Permissions Onboarding Dialog
    fun onboardingTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Quick One-Time Setup"
        AppLanguage.HINDI -> "एक बार का आसान सेटअप"
        AppLanguage.MARATHI -> "एकदाच सोपा सेटअप"
    }

    fun onboardingSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allow permissions once now so ElderAssist works smoothly without asking again."
        AppLanguage.HINDI -> "एक साथ सभी ज़रूरी अनुमतियाँ दें ताकि ऐप बिना किसी रुकावट के काम करे।"
        AppLanguage.MARATHI -> "आताच सर्व आवश्यक परवानग्या द्या जेणेकरून ॲप अडथळ्याशिवाय काम करेल."
    }

    fun allowAllPermissionsButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Allow Permissions Now"
        AppLanguage.HINDI -> "सभी अनुमतियाँ दें"
        AppLanguage.MARATHI -> "सर्व परवानग्या द्या"
    }

    fun continueToAppButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Continue"
        AppLanguage.HINDI -> "आगे बढ़ें"
        AppLanguage.MARATHI -> "पुढे जा"
    }

    // History, Help & App Settings remaining strings
    fun todayLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Today"
        AppLanguage.HINDI -> "आज"
        AppLanguage.MARATHI -> "आज"
    }

    fun earlierLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Earlier"
        AppLanguage.HINDI -> "पहले"
        AppLanguage.MARATHI -> "पूर्वी"
    }

    fun detailsLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Details"
        AppLanguage.HINDI -> "विवरण"
        AppLanguage.MARATHI -> "तपशील"
    }

    fun closeLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Close"
        AppLanguage.HINDI -> "बंद करें"
        AppLanguage.MARATHI -> "बंद करा"
    }

    fun clearHistoryConfirmTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Clear activity history?"
        AppLanguage.HINDI -> "क्या गतिविधि इतिहास साफ़ करें?"
        AppLanguage.MARATHI -> "हालचालींचा इतिहास पुसायचा का?"
    }

    fun clearHistoryConfirmBody(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "This removes only ElderAssist's local activity list. It does not change your contacts, phone settings, or permissions."
        AppLanguage.HINDI -> "यह केवल एल्डरअसिस्ट की स्थानीय सूची हटाता है। इससे आपके संपर्क या सेटिंग्स नहीं बदलेंगी।"
        AppLanguage.MARATHI -> "हे फक्त एल्डरअसिस्टची स्थानिक यादी काढते. याने तुमचे संपर्क किंवा सेटिंग्ज बदलणार नाहीत."
    }

    fun trySayingTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Try saying..."
        AppLanguage.HINDI -> "यह बोलकर देखें..."
        AppLanguage.MARATHI -> "हे बोलून पहा..."
    }

    fun voiceExamplesBadge(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice Examples"
        AppLanguage.HINDI -> "उदाहरण"
        AppLanguage.MARATHI -> "उदाहरणे"
    }

    fun listenButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Listen"
        AppLanguage.HINDI -> "सुनें"
        AppLanguage.MARATHI -> "ऐका"
    }

    fun guidesTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Guides"
        AppLanguage.HINDI -> "मार्गदर्शिका"
        AppLanguage.MARATHI -> "मार्गदर्शक"
    }

    fun gotItButton(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Got it"
        AppLanguage.HINDI -> "समझ गया"
        AppLanguage.MARATHI -> "समजले"
    }

    fun aboutElderAssistLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "About ElderAssist"
        AppLanguage.HINDI -> "एल्डरअसिस्ट के बारे में"
        AppLanguage.MARATHI -> "एल्डरअसिस्ट बद्दल"
    }

    fun soundAndTouchTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Sound & Touch"
        AppLanguage.HINDI -> "ध्वनि और स्पर्श"
        AppLanguage.MARATHI -> "आवाज आणि स्पर्श"
    }

    fun hapticsTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Haptics"
        AppLanguage.HINDI -> "स्पर्श कंपन"
        AppLanguage.MARATHI -> "स्पर्श कंपन"
    }

    fun hapticsSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Gentle vibration on tap"
        AppLanguage.HINDI -> "टैप करने पर हल्का कंपन"
        AppLanguage.MARATHI -> "टॅप केल्यावर सौम्य कंपन"
    }

    fun resetFooterNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Does not change phone settings or delete contacts."
        AppLanguage.HINDI -> "फ़ोन की सेटिंग्स नहीं बदलतीं और संपर्क नहीं हटते।"
        AppLanguage.MARATHI -> "फोनच्या सेटिंग्ज बदलत नाहीत आणि संपर्क हटवले जात नाहीत."
    }

    fun resetConfirmTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Reset app preferences?"
        AppLanguage.HINDI -> "ऐप प्राथमिकताएँ रीसेट करें?"
        AppLanguage.MARATHI -> "ॲप प्राधान्ये रीसेट करायची का?"
    }

    fun resetConfirmBody(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "This restores theme, text size, language, and speech preferences to defaults."
        AppLanguage.HINDI -> "यह थीम, अक्षर आकार, भाषा और आवाज़ सेटिंग्स को पहले जैसा कर देता है।"
        AppLanguage.MARATHI -> "यामुळे थीम, अक्षर आकार, भाषा आणि आवाज सेटिंग्ज मूळ स्थितीत येतात."
    }

    fun resetActionLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Reset"
        AppLanguage.HINDI -> "रीसेट करें"
        AppLanguage.MARATHI -> "रीसेट करा"
    }
}
