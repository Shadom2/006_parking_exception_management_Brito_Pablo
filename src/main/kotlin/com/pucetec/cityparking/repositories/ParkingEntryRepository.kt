package com.pucetec.cityparking.repositories

import com.pucetec.cityparking.models.entities.ParkingEntry
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface ParkingEntryRepository: JpaRepository<ParkingEntry, Long> {

    fun findByPlate(plate: String): Optional<ParkingEntry>
}