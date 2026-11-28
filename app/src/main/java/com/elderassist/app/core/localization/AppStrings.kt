package com.elderassist.app.core.localization

object AppStrings {

    // Top Bar & App Title
    fun appTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Voice Guide"
        AppLanguage.HINDI -> "वॉइस गाइड"
        AppLanguage.MARATHI -> "व्हॉइस गाइड"
    }

    fun voiceGuide(lang: AppLanguage): String = appTitle(lang)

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
        AppLanguage.ENGLISH -> "Privacy & Permissions"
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
}
