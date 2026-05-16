package com.example.jeevabindu

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import java.util.UUID

/**
 * A simple in-memory repository to store donor data.
 * In a real app, this would use a database (like Room or Firebase).
 */
object DonorRepository {
    // Initial sample data
    private val _donors = MutableStateFlow<List<Donor>>(
        listOf(
            Donor(UUID.randomUUID().toString(), "Ramesh", "O+", 28, "Madikeri", LocalDate.now().minusDays(100)),
            Donor(UUID.randomUUID().toString(), "Suresh", "O+", 35, "Madikeri", LocalDate.now().minusDays(30)),
            Donor(UUID.randomUUID().toString(), "Mahesh", "A+", 24, "Somwarpet", null),
            Donor(UUID.randomUUID().toString(), "Ganesh", "O+", 30, "Madikeri", LocalDate.now().minusDays(120))
        )
    )
    val donors: StateFlow<List<Donor>> = _donors

    /**
     * Adds a new donor to the list.
     */
    fun addDonor(name: String, bloodGroup: String, age: Int, location: String) {
        val newDonor = Donor(
            id = UUID.randomUUID().toString(),
            name = name,
            bloodGroup = bloodGroup,
            age = age,
            location = location
        )
        _donors.value = _donors.value + newDonor
    }

    /**
     * Filtering logic for emergency alerts.
     */
    fun findDonors(bloodGroup: String, location: String): List<Donor> {
        return _donors.value.filter { 
            it.bloodGroup.equals(bloodGroup, ignoreCase = true) && 
            it.location.equals(location, ignoreCase = true) 
        }
    }
}
