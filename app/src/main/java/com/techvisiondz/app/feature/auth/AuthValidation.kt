package com.techvisiondz.app.feature.auth

import androidx.annotation.StringRes
import com.techvisiondz.app.R

/**
 * Field-level validation failure shown against a form input. Screens map the
 * error to its own localized string resource; no user-facing text is hardcoded
 * in composables or ViewModels.
 */
enum class FieldError(@StringRes val messageRes: Int) {
    Required(R.string.auth_error_required),
    InvalidEmail(R.string.auth_error_invalid_email),
    PasswordTooShort(R.string.auth_error_password_too_short),
    PasswordsDoNotMatch(R.string.auth_error_passwords_mismatch),
    InvalidDate(R.string.auth_error_invalid_date),
    FutureDate(R.string.auth_error_future_date),
    UnderAge(R.string.auth_error_under_age),
    AvatarTooLarge(R.string.auth_error_avatar_too_large),
    InvalidAvatar(R.string.auth_error_invalid_avatar),
}

/**
 * Minimum password length enforced locally before a request is sent. Matches a
 * reasonable baseline; the backend may still reject weaker passwords, which is
 * reported through [com.techvisiondz.app.core.data.AuthException.WeakPassword].
 */
const val MIN_PASSWORD_LENGTH = 8

// Deliberately simple: a single @ with a non-empty local part and a dotted
// domain. Enough to catch obvious typos before they reach the server.
private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

/** Validates an email address and returns the [FieldError] to show, or null. */
fun validateEmail(email: String): FieldError? {
    val trimmed = email.trim()
    return when {
        trimmed.isEmpty() -> FieldError.Required
        !EMAIL_REGEX.matches(trimmed) -> FieldError.InvalidEmail
        else -> null
    }
}

/** Validates that a field is non-blank (e.g. the sign-in password). */
fun validateRequired(value: String): FieldError? =
    if (value.isBlank()) FieldError.Required else null

/** Validates a password (non-empty and long enough) and returns the error or null. */
fun validatePassword(password: String): FieldError? = when {
    password.isEmpty() -> FieldError.Required
    password.length < MIN_PASSWORD_LENGTH -> FieldError.PasswordTooShort
    else -> null
}

/** Validates the confirmation field against the chosen password. */
fun validateConfirmPassword(password: String, confirmPassword: String): FieldError? = when {
    confirmPassword.isEmpty() -> FieldError.Required
    confirmPassword != password -> FieldError.PasswordsDoNotMatch
    else -> null
}

private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

/** Validates date of birth: required, valid date format, not in future, and at least 13 years old. */
fun validateDateOfBirth(dateString: String): FieldError? {
    val trimmed = dateString.trim()
    if (trimmed.isEmpty()) return FieldError.Required
    if (!DATE_REGEX.matches(trimmed)) return FieldError.InvalidDate

    val parts = trimmed.split("-")
    val year = parts[0].toIntOrNull() ?: return FieldError.InvalidDate
    val month = parts[1].toIntOrNull() ?: return FieldError.InvalidDate
    val day = parts[2].toIntOrNull() ?: return FieldError.InvalidDate

    if (month !in 1..12 || day !in 1..31) return FieldError.InvalidDate

    val dob = java.util.Calendar.getInstance().apply {
        isLenient = false
        set(year, month - 1, day, 0, 0, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }

    try {
        dob.time
    } catch (e: Exception) {
        return FieldError.InvalidDate
    }

    val today = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }

    if (dob.after(today)) {
        return FieldError.FutureDate
    }

    val minAllowed = (today.clone() as java.util.Calendar).apply {
        add(java.util.Calendar.YEAR, -13)
    }
    if (dob.after(minAllowed)) {
        return FieldError.UnderAge
    }

    return null
}

fun validateDisplayName(name: String): FieldError? =
    if (name.isBlank()) FieldError.Required else null

fun validateGender(gender: String): FieldError? =
    if (gender.isBlank()) FieldError.Required else null

fun validateCountry(country: String): FieldError? =
    if (country.isBlank()) FieldError.Required else null

const val MAX_AVATAR_SIZE_BYTES = 2 * 1024 * 1024L // 2 MB

fun validateAvatarSize(size: Long): FieldError? =
    if (size > MAX_AVATAR_SIZE_BYTES) FieldError.AvatarTooLarge else null