package com.tarun.istay.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Type-safe routes: each screen is a Kotlin object instead of a string like
 * "dashboard". A typo becomes a compile error instead of a crash at runtime.
 * Screens that need data get a data class; the arguments travel with the route.
 */

// First launch
@Serializable data object Onboarding

// Bottom-bar tabs (they work on the active rental)
@Serializable data object Dashboard
@Serializable data object PaymentHistory
@Serializable data object Bills
@Serializable data object RentalDetails

// Other screens
@Serializable data object Receipts
@Serializable data class AddPayment(val rentalId: Long)
@Serializable data class AddBill(val rentalId: Long)
@Serializable data class EditRental(val rentalId: Long)
