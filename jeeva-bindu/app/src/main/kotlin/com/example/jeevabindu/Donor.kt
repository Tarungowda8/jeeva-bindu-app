package com.example.jeevabindu

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Data class representing a Blood Donor.
 * Includes details like blood group, location, and donation history.
 */
data class Donor(
    val id: String,
    val name: String,
    val bloodGroup: String,
    val age: Int,
    val location: String,
    val lastDonationDate: LocalDate? = null
) {
    /**
     * Checks eligibility based on the 90-day rule.
     * Returns true if the donor has never donated or if 90 days have passed.
     */
    val isEligible: Boolean
        get() {
            if (lastDonationDate == null) return true
            val daysSinceDonation = ChronoUnit.DAYS.between(lastDonationDate, LocalDate.now())
            return daysSinceDonation >= 90
        }
}
