package com.pucetec.cityparking.services

import com.pucetec.cityparking.exception.*
import com.pucetec.cityparking.models.entities.ParkingEntry
import com.pucetec.cityparking.repositories.ParkingEntryRepository
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.LocalDateTime

@Service
class ParkingService(
    private val parkingRepository: ParkingEntryRepository
) {
    // --- Listas y Constantes de Reglas de Negocio ---
    private val maxCapacity = 20
    private val plateRegex = Regex("^[A-Z]{3}-\\d{4}$") // AAA-1234
    private val blacklist = setOf("AAA-0001", "BBB-0002")
    private val maxHours = 8

    /**
     * a) Registrar entrada
     * POST /parking/entries
     */
    fun registerEntry(entry: ParkingEntry): ParkingEntry {
        val plate = entry.plate.uppercase() // Normalizar la placa a mayúsculas

        // Regla 1: Si ya hay 20 autos registrados
        if (parkingRepository.count() >= maxCapacity) {
            throw ParkingFullException("Parking is full. Max capacity: $maxCapacity")
        }

        // Regla 3: Si la placa no cumple el formato
        if (!plateRegex.matches(plate)) {
            throw InvalidPlateFormatException("Invalid plate format. Expected: AAA-1234")
        }

        // Regla 4: Si la placa está en la lista negra
        if (blacklist.contains(plate)) {
            throw BlacklistedPlateException("Plate $plate is blacklisted.")
        }

        // Regla 2: Si ya existe un registro activo con la misma placa
        if (parkingRepository.findByPlate(plate).isPresent) {
            throw CarAlreadyParkedException("Car with plate $plate is already parked.")
        }

        // Si todo está bien, asignamos la placa normalizada y la hora de entrada
        val newEntry = entry.copy(
            plate = plate,
            entryTime = LocalDateTime.now()
        )

        return parkingRepository.save(newEntry)
    }

    /**
     * b) Consultar auto por placa
     * GET /parking/entries/{plate}
     */
    fun findByPlate(plate: String): ParkingEntry {
        val normalizedPlate = plate.uppercase()
        // Regla: Si no existe, lanza CarNotFoundException
        return parkingRepository.findByPlate(normalizedPlate)
            .orElseThrow { CarNotFoundException("Car with plate $normalizedPlate not found.") }
    }

    /**
     * c) Registrar salida
     * DELETE /parking/entries/{plate}
     */
    fun registerExit(plate: String) {
        val normalizedPlate = plate.uppercase()

        // Regla: Si no existe un auto con esa placa
        val entry = parkingRepository.findByPlate(normalizedPlate)
            .orElseThrow { CarNotFoundException("Car with plate $normalizedPlate not found.") }

        // Regla: Si el tiempo es mayor a 8 horas
        val duration = Duration.between(entry.entryTime, LocalDateTime.now())
        if (duration.toHours() > maxHours) {
            throw ParkingTimeExceededException("Parking time exceeded. Max $maxHours hours allowed.")
        }

        // Si pasa las validaciones, "saca" el auto (lo elimina)
        parkingRepository.delete(entry)
    }
}