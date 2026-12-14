package com.example.ev2_master_martini

import com.example.ev2_master_martini.domain.UserValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserValidatorTest {

    @Test
    fun nameError_returnsNullForValidTrimmedName() {
        assertNull(UserValidator.nameError("  Ana María  "))
    }

    @Test
    fun nameError_rejectsNamesShorterThanThreeCharacters() {
        assertEquals("Ingresa un nombre válido", UserValidator.nameError("AB"))
    }

    @Test
    fun emailError_rejectsBlankEmail() {
        assertEquals("Ingresa tu correo", UserValidator.emailError("  "))
    }

    @Test
    fun emailError_acceptsValidEmailWithSurroundingSpaces() {
        assertNull(UserValidator.emailError("  ana@example.com  "))
    }

    @Test
    fun emailError_rejectsMalformedEmail() {
        assertEquals("Ingresa un correo válido", UserValidator.emailError("ana.example.com"))
    }

    @Test
    fun phoneError_acceptsValidChileanMobileNumber() {
        assertNull(UserValidator.phoneError("+56", "912345678"))
    }

    @Test
    fun phoneError_rejectsInvalidChileanMobileNumber() {
        assertEquals(
            "Ingresa un número válido para el país seleccionado",
            UserValidator.phoneError("+56", "812345678")
        )
    }

    @Test
    fun phoneError_acceptsInternationalNumberWithSevenToFifteenDigits() {
        assertNull(UserValidator.phoneError("+1", "4155552671"))
    }

    @Test
    fun chileanPhoneError_acceptsNumberWithCountryPrefixAndFormatting() {
        assertNull(UserValidator.chileanPhoneError("+56 9 1234 5678"))
    }

    @Test
    fun chileanPhoneError_rejectsInvalidNumber() {
        assertEquals("Ingresa un número válido", UserValidator.chileanPhoneError("12345678"))
    }

    @Test
    fun addressError_rejectsAddressShorterThanFiveCharacters() {
        assertEquals("Ingresa una dirección válida", UserValidator.addressError("  Av "))
    }

    @Test
    fun addressError_acceptsAddressWithAtLeastFiveTrimmedCharacters() {
        assertNull(UserValidator.addressError("Av. Central 123"))
    }

    @Test
    fun rutError_acceptsRutWithValidCheckDigit() {
        assertNull(UserValidator.rutError("12.345.678-5"))
    }

    @Test
    fun rutError_rejectsRutWithInvalidCheckDigit() {
        assertEquals("Ingresa un RUT chileno válido", UserValidator.rutError("12.345.678-0"))
    }

    @Test
    fun rutError_rejectsBlankRut() {
        assertEquals("Ingresa el RUT de empresa", UserValidator.rutError(" "))
    }

    @Test
    fun passwordError_rejectsBlankPassword() {
        assertEquals("Ingresa una contraseña", UserValidator.passwordError(""))
    }

    @Test
    fun passwordError_acceptsPasswordWithAtLeastEightCharactersLettersAndDigits() {
        assertNull(UserValidator.passwordError("abc12345"))
    }

    @Test
    fun passwordError_rejectsPasswordWithoutDigits() {
        assertEquals("Usa 8 caracteres, letras y números", UserValidator.passwordError("abcdefgh"))
    }

    @Test
    fun confirmPasswordError_rejectsBlankConfirmation() {
        assertEquals(
            "Confirma tu contraseña",
            UserValidator.confirmPasswordError("abc12345", " ")
        )
    }

    @Test
    fun confirmPasswordError_rejectsDifferentPasswords() {
        assertEquals(
            "Las contraseñas no coinciden",
            UserValidator.confirmPasswordError("abc12345", "abc12346")
        )
    }

    @Test
    fun confirmPasswordError_acceptsMatchingPasswords() {
        assertNull(UserValidator.confirmPasswordError("abc12345", "abc12345"))
    }
}
