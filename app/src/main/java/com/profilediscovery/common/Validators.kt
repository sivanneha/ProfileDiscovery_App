package com.profilediscovery.common

import android.util.Patterns

/**
 * Pure validation functions, kept framework-free so they're trivially
 * unit-testable and reusable from any ViewModel.
 */
object Validators {

    fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun isValidPassword(password: String): Boolean =
        password.length >= 6

    fun isValidPhone(phone: String): Boolean =
        phone.isBlank() || phone.length in 7..15

    fun isValidName(name: String): Boolean =
        name.isNotBlank() && name.length >= 2

    fun isValidAge(age: String): Boolean {
        val value = age.toIntOrNull() ?: return false
        return value in 1..120
    }

    fun passwordsMatch(password: String, confirm: String): Boolean =
        password == confirm
}
