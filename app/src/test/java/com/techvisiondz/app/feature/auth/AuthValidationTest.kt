package com.techvisiondz.app.feature.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidationTest {

    // ------------------------------------------------------------------
    // Email
    // ------------------------------------------------------------------

    @Test
    fun `valid email passes`() {
        assertNull(validateEmail("reader@example.com"))
        assertNull(validateEmail("  reader@example.com  "))
        assertNull(validateEmail("a.b+c@techvision.dz"))
    }

    @Test
    fun `blank email is required`() {
        assertEquals(FieldError.Required, validateEmail(""))
        assertEquals(FieldError.Required, validateEmail("   "))
    }

    @Test
    fun `malformed email is invalid`() {
        assertEquals(FieldError.InvalidEmail, validateEmail("reader@"))
        assertEquals(FieldError.InvalidEmail, validateEmail("reader.example.com"))
        assertEquals(FieldError.InvalidEmail, validateEmail("reader@@example.com"))
        assertEquals(FieldError.InvalidEmail, validateEmail("@example.com"))
    }

    // ------------------------------------------------------------------
    // Required (sign-in password)
    // ------------------------------------------------------------------

    @Test
    fun `required accepts non blank values`() {
        assertNull(validateRequired("anything"))
    }

    @Test
    fun `required rejects blank values`() {
        assertEquals(FieldError.Required, validateRequired(""))
        assertEquals(FieldError.Required, validateRequired("   "))
    }

    // ------------------------------------------------------------------
    // Password
    // ------------------------------------------------------------------

    @Test
    fun `password must not be blank`() {
        assertEquals(FieldError.Required, validatePassword(""))
    }

    @Test
    fun `password below minimum length is too short`() {
        assertEquals(FieldError.PasswordTooShort, validatePassword("1234567"))
        assertEquals(FieldError.PasswordTooShort, validatePassword("short"))
    }

    @Test
    fun `password at minimum length passes`() {
        assertNull(validatePassword("12345678"))
        assertNull(validatePassword("long-enough-password"))
    }

    // ------------------------------------------------------------------
    // Confirmation
    // ------------------------------------------------------------------

    @Test
    fun `blank confirmation is required`() {
        assertEquals(FieldError.Required, validateConfirmPassword("password123", ""))
    }

    @Test
    fun `mismatching confirmation is reported`() {
        assertEquals(FieldError.PasswordsDoNotMatch, validateConfirmPassword("password123", "password124"))
    }

    @Test
    fun `matching confirmation passes`() {
        assertNull(validateConfirmPassword("password123", "password123"))
    }

    // ------------------------------------------------------------------
    // Date of Birth & Age Validation
    // ------------------------------------------------------------------

    @Test
    fun `blank date of birth is required`() {
        assertEquals(FieldError.Required, validateDateOfBirth(""))
        assertEquals(FieldError.Required, validateDateOfBirth("   "))
    }

    @Test
    fun `malformed date format is invalid`() {
        assertEquals(FieldError.InvalidDate, validateDateOfBirth("12-31-2000"))
        assertEquals(FieldError.InvalidDate, validateDateOfBirth("2000/01/01"))
        assertEquals(FieldError.InvalidDate, validateDateOfBirth("not-a-date"))
    }

    @Test
    fun `future date of birth is rejected`() {
        val futureCalendar = java.util.Calendar.getInstance().apply { add(java.util.Calendar.YEAR, 1) }
        val futureStr = String.format(java.util.Locale.US, "%04d-%02d-%02d", futureCalendar.get(java.util.Calendar.YEAR), futureCalendar.get(java.util.Calendar.MONTH) + 1, futureCalendar.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(FieldError.FutureDate, validateDateOfBirth(futureStr))
    }

    @Test
    fun `under 13 years old is rejected`() {
        val youngCalendar = java.util.Calendar.getInstance().apply { add(java.util.Calendar.YEAR, -10) }
        val youngStr = String.format(java.util.Locale.US, "%04d-%02d-%02d", youngCalendar.get(java.util.Calendar.YEAR), youngCalendar.get(java.util.Calendar.MONTH) + 1, youngCalendar.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(FieldError.UnderAge, validateDateOfBirth(youngStr))
    }

    @Test
    fun `adult date of birth passes`() {
        val adultCalendar = java.util.Calendar.getInstance().apply { add(java.util.Calendar.YEAR, -25) }
        val adultStr = String.format(java.util.Locale.US, "%04d-%02d-%02d", adultCalendar.get(java.util.Calendar.YEAR), adultCalendar.get(java.util.Calendar.MONTH) + 1, adultCalendar.get(java.util.Calendar.DAY_OF_MONTH))
        assertNull(validateDateOfBirth(adultStr))
    }
}