package com.pucetec.cityparking.exception.handlers

import com.pucetec.cityparking.exception.*
import com.pucetec.cityparking.models.responses.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    // --- 400 Bad Request ---
    @ExceptionHandler(
        ParkingFullException::class,
        CarAlreadyParkedException::class,
        InvalidPlateFormatException::class,
        ParkingTimeExceededException::class
    )
    fun handleBadRequestExceptions(ex: RuntimeException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(ex.message),
            HttpStatus.BAD_REQUEST
        )
    }

    // --- 403 Forbidden ---
    @ExceptionHandler(BlacklistedPlateException::class)
    fun handleForbiddenException(ex: BlacklistedPlateException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(ex.message),
            HttpStatus.FORBIDDEN // 403
        )
    }

    // --- 404 Not Found ---
    @ExceptionHandler(CarNotFoundException::class)
    fun handleNotFoundException(ex: CarNotFoundException): ResponseEntity<ErrorResponse> {
        return ResponseEntity(
            ErrorResponse(ex.message),
            HttpStatus.NOT_FOUND // 404
        )
    }
}