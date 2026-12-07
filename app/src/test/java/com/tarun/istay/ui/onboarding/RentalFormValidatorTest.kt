package com.tarun.istay.ui.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * Plain JUnit tests: they run on your computer in about a second, with no phone needed.
 * Run them by right-clicking this file → Run 'RentalFormValidatorTest'.
 */
class RentalFormValidatorTest {

    private val validForm = RentalForm(
        tenantName = "Tarun Kumar",
        address = "Flat 302, Green Residency, Pune",
        landlordName = "Suresh Patil",
        landlordPhone = "9876543210",
        landlordPan = "ABCDE1234F",
        monthlyRent = "15000",
        dueDay = "5",
        securityDeposit = "45000",
        agreementStart = LocalDate.of(2026, 1, 1),
        agreementEnd = LocalDate.of(2026, 12, 31)
    )

    @Test
    fun `valid form has no errors`() {
        assertTrue(RentalFormValidator.validate(validForm).isEmpty())
    }

    @Test
    fun `blank tenant name, address and landlord name are errors`() {
        val errors = RentalFormValidator.validate(validForm.copy(tenantName = "", address = " ", landlordName = ""))
        assertTrue(FormField.TENANT_NAME in errors)
        assertTrue(FormField.ADDRESS in errors)
        assertTrue(FormField.LANDLORD_NAME in errors)
    }

    @Test
    fun `optional fields can be empty`() {
        val form = validForm.copy(landlordPhone = "", landlordPan = "", securityDeposit = "", agreementEnd = null)
        assertTrue(RentalFormValidator.validate(form).isEmpty())
    }

    @Test
    fun `rent must be a positive number`() {
        assertTrue(FormField.RENT in RentalFormValidator.validate(validForm.copy(monthlyRent = "")))
        assertTrue(FormField.RENT in RentalFormValidator.validate(validForm.copy(monthlyRent = "0")))
    }

    @Test
    fun `due day must be between 1 and 28`() {
        assertTrue(FormField.DUE_DAY in RentalFormValidator.validate(validForm.copy(dueDay = "0")))
        assertTrue(FormField.DUE_DAY in RentalFormValidator.validate(validForm.copy(dueDay = "31")))
        assertTrue(RentalFormValidator.validate(validForm.copy(dueDay = "28")).isEmpty())
    }

    @Test
    fun `invalid PAN and phone are rejected`() {
        val errors = RentalFormValidator.validate(validForm.copy(landlordPan = "ABC123", landlordPhone = "12345"))
        assertTrue(FormField.PAN in errors)
        assertTrue(FormField.PHONE in errors)
    }

    @Test
    fun `agreement end must be after start`() {
        val form = validForm.copy(agreementEnd = LocalDate.of(2025, 12, 31))
        assertTrue(FormField.AGREEMENT_END in RentalFormValidator.validate(form))
    }

    @Test
    fun `toRental converts strings to numbers and blanks to null`() {
        val rental = validForm.copy(landlordPan = "", securityDeposit = "").toRental()
        assertEquals(15000L, rental.monthlyRent)
        assertEquals(5, rental.dueDay)
        assertEquals(null, rental.landlordPan)
        assertEquals(0L, rental.securityDeposit)
        assertEquals("Tarun Kumar", rental.tenantName)
    }

    @Test
    fun `toForm and toRental round-trip without losing data`() {
        val rental = validForm.toRental()
        assertEquals(validForm, rental.toForm())
    }
}
