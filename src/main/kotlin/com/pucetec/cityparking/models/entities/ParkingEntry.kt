package com.pucetec.cityparking.models.entities

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "parking_entries")
data class ParkingEntry(
    @Column(unique = true, nullable = false) // La placa debe ser única y no nula
    val plate: String,

    @Column(name = "owner_name", nullable = false)
    val ownerName: String,

    @Column(name = "entry_time", nullable = false)
    var entryTime: LocalDateTime = LocalDateTime.now() // Se asigna al crear
): BaseEntity()