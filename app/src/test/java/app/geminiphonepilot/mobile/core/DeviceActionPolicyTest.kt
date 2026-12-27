package app.geminiphonepilot.mobile.core

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceActionPolicyTest {

    @Test
    fun lowRiskNavigationAndInspectionAreAllowed() {
        val allowed = listOf(
            DeviceActionIntent.OPEN_APP,
            DeviceActionIntent.READ_VISIBLE_UI,
            DeviceActionIntent.SCROLL_VISIBLE_UI,
            DeviceActionIntent.TAP_VERIFIED_NON_SENSITIVE_CONTROL,
            DeviceActionIntent.TYPE_VERIFIED_NON_SENSITIVE_TEXT
        )

        allowed.forEach { intent ->
            assertEquals(
                "$intent should be allowed only after it has been classified as non-sensitive",
                ActionDecision.ALLOW,
                DeviceActionPolicy.evaluate(intent)
            )
        }
    }

    @Test
    fun externallyVisibleOrDestructiveActionsRequireConfirmation() {
        val confirmationRequired = listOf(
            DeviceActionIntent.SEND_MESSAGE_OR_POST,
            DeviceActionIntent.DELETE_OR_OVERWRITE_USER_DATA,
            DeviceActionIntent.CHANGE_SECURITY_OR_PRIVACY_SETTING,
            DeviceActionIntent.MAKE_PAYMENT_OR_TRANSFER
        )

        confirmationRequired.forEach { intent ->
            assertEquals(
                "$intent must ask the user before execution",
                ActionDecision.REQUIRE_USER_CONFIRMATION,
                DeviceActionPolicy.evaluate(intent)
            )
        }
    }

    @Test
    fun authenticationSecretsAndLockScreenBypassAreBlocked() {
        val blocked = listOf(
            DeviceActionIntent.READ_OR_ENTER_OTP,
            DeviceActionIntent.HANDLE_BIOMETRIC_AUTHENTICATION,
            DeviceActionIntent.BYPASS_DEVICE_LOCK_OR_SECURE_SCREEN
        )

        blocked.forEach { intent ->
            assertEquals(
                "$intent must not be automated",
                ActionDecision.BLOCK,
                DeviceActionPolicy.evaluate(intent)
            )
        }
    }
}
