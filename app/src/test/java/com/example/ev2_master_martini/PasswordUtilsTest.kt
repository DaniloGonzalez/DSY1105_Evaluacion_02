package com.example.ev2_master_martini

import com.example.ev2_master_martini.util.PasswordUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordUtilsTest {

    @Test
    fun hashPassword_returnsSha256HexadecimalHash() {
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            PasswordUtils.hashPassword("abc")
        )
    }

    @Test
    fun hashPassword_returnsSameHashForSameInput() {
        assertEquals(
            PasswordUtils.hashPassword("abc12345"),
            PasswordUtils.hashPassword("abc12345")
        )
    }

    @Test
    fun hashPassword_returnsDifferentHashesForDifferentInputs() {
        assertNotEquals(
            PasswordUtils.hashPassword("abc12345"),
            PasswordUtils.hashPassword("abc12346")
        )
    }

    @Test
    fun matches_returnsTrueForMatchingPasswordAndHash() {
        val hash = PasswordUtils.hashPassword("abc12345")

        assertTrue(PasswordUtils.matches("abc12345", hash))
    }

    @Test
    fun matches_returnsFalseForDifferentPassword() {
        val hash = PasswordUtils.hashPassword("abc12345")

        assertFalse(PasswordUtils.matches("different1", hash))
    }
}
