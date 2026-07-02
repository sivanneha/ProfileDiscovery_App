package com.k2l.profilediscovery.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun `valid email passes`() {
        assertTrue(Validators.isValidEmail("test@example.com"))
    }

    @Test
    fun `invalid email fails`() {
        assertFalse(Validators.isValidEmail("not-an-email"))
    }

    @Test
    fun `password under 6 chars fails`() {
        assertFalse(Validators.isValidPassword("123"))
    }

    @Test
    fun `password 6 or more chars passes`() {
        assertTrue(Validators.isValidPassword("123456"))
    }

    @Test
    fun `matching passwords pass`() {
        assertTrue(Validators.passwordsMatch("secret123", "secret123"))
    }

    @Test
    fun `mismatched passwords fail`() {
        assertFalse(Validators.passwordsMatch("secret123", "different"))
    }

    @Test
    fun `age out of range fails`() {
        assertFalse(Validators.isValidAge("150"))
    }

    @Test
    fun `valid age passes`() {
        assertTrue(Validators.isValidAge("28"))
    }
}
