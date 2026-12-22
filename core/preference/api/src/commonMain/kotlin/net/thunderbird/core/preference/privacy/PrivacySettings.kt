package net.thunderbird.core.preference.privacy

const val PRIVACY_SETTINGS_DEFAULT_HIDE_TIME_ZONE = true
const val PRIVACY_SETTINGS_DEFAULT_HIDE_USER_AGENT = true
const val PRIVACY_SETTINGS_DEFAULT_INCOGNITO_KEYBOARD = true

data class PrivacySettings(
    val isHideTimeZone: Boolean = PRIVACY_SETTINGS_DEFAULT_HIDE_TIME_ZONE,
    val isHideUserAgent: Boolean = PRIVACY_SETTINGS_DEFAULT_HIDE_USER_AGENT,
    val isIncognitoKeyboardEnabled: Boolean = PRIVACY_SETTINGS_DEFAULT_INCOGNITO_KEYBOARD,
)
