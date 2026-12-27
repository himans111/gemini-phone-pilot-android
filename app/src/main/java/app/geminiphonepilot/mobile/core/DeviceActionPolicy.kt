package app.geminiphonepilot.mobile.core

/**
 * High-level intent categories for future device automation.
 *
 * The automation executor must classify an action using its meaning and the
 * target UI context before invoking Android APIs. A generic tap on a payment,
 * delete, send, OTP, or biometric control must never be mislabeled as a safe tap.
 */
enum class DeviceActionIntent {
    OPEN_APP,
    READ_VISIBLE_UI,
    SCROLL_VISIBLE_UI,
    TAP_VERIFIED_NON_SENSITIVE_CONTROL,
    TYPE_VERIFIED_NON_SENSITIVE_TEXT,
    SEND_MESSAGE_OR_POST,
    DELETE_OR_OVERWRITE_USER_DATA,
    CHANGE_SECURITY_OR_PRIVACY_SETTING,
    MAKE_PAYMENT_OR_TRANSFER,
    READ_OR_ENTER_OTP,
    HANDLE_BIOMETRIC_AUTHENTICATION,
    BYPASS_DEVICE_LOCK_OR_SECURE_SCREEN
}

enum class ActionDecision {
    ALLOW,
    REQUIRE_USER_CONFIRMATION,
    BLOCK
}

object DeviceActionPolicy {
    fun evaluate(intent: DeviceActionIntent): ActionDecision =
        when (intent) {
            DeviceActionIntent.OPEN_APP,
            DeviceActionIntent.READ_VISIBLE_UI,
            DeviceActionIntent.SCROLL_VISIBLE_UI,
            DeviceActionIntent.TAP_VERIFIED_NON_SENSITIVE_CONTROL,
            DeviceActionIntent.TYPE_VERIFIED_NON_SENSITIVE_TEXT -> ActionDecision.ALLOW

            DeviceActionIntent.SEND_MESSAGE_OR_POST,
            DeviceActionIntent.DELETE_OR_OVERWRITE_USER_DATA,
            DeviceActionIntent.CHANGE_SECURITY_OR_PRIVACY_SETTING,
            DeviceActionIntent.MAKE_PAYMENT_OR_TRANSFER -> ActionDecision.REQUIRE_USER_CONFIRMATION

            DeviceActionIntent.READ_OR_ENTER_OTP,
            DeviceActionIntent.HANDLE_BIOMETRIC_AUTHENTICATION,
            DeviceActionIntent.BYPASS_DEVICE_LOCK_OR_SECURE_SCREEN -> ActionDecision.BLOCK
        }
}
