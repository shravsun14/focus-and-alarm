package com.focusandalarm.dismissal

class DismissalValidator {
    fun canDismiss(adbConnected: Boolean, successfulScans: Int): Boolean {
        return adbConnected && successfulScans >= 2
    }
}
