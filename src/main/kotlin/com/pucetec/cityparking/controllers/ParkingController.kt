package com.pucetec.cityparking.controllers

import com.pucetec.cityparking.models.entities.ParkingEntry
import com.pucetec.cityparking.services.ParkingService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping(value = ["/parking/entries"])
class ParkingController(
    private val parkingService: ParkingService
) {

    /**
     * a) Registrar entrada
     * POST /parking/entries
     * Devuelve el objeto creado y un estado 201 (Created)
     */
    @PostMapping
    fun registerEntry(@RequestBody entry: ParkingEntry): ResponseEntity<ParkingEntry> {
        val savedEntry = parkingService.registerEntry(entry)
        return ResponseEntity(savedEntry, HttpStatus.CREATED)
    }

    /**
     * b) Consultar auto por placa
     * GET /parking/entries/{plate}
     */
    @GetMapping("/{plate}")
    fun getEntryByPlate(@PathVariable plate: String): ResponseEntity<ParkingEntry> {
        val entry = parkingService.findByPlate(plate)
        return ResponseEntity(entry, HttpStatus.OK)
    }

    /**
     * c) Registrar salida
     * DELETE /parking/entries/{plate}
     * No devuelve cuerpo (No Content 204)
     */
    @DeleteMapping("/{plate}")
    fun registerExit(@PathVariable plate: String): ResponseEntity<Void> {
        parkingService.registerExit(plate)
        return ResponseEntity(HttpStatus.NO_CONTENT)
    }
}