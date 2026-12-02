package com.example.parkolohaz

data class Car(
    val id: Int,
    val plate: String,
    val arrivalTime: Long,
    val departureTime: Long?,
    val fee: Int?
)
