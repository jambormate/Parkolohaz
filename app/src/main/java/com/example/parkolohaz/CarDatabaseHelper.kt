package com.example.parkolohaz

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CarDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "parking.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE parking(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plate TEXT NOT NULL,
                arrival_time INTEGER NOT NULL,
                departure_time INTEGER,
                fee INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS parking")
        onCreate(db)
    }

    fun addCar(plate: String, arrivalTime: Long) {
        val values = ContentValues().apply {
            put("plate", plate.trim().uppercase())
            put("arrival_time", arrivalTime)
            putNull("departure_time")
            putNull("fee")
        }
        writableDatabase.insert("parking", null, values)
    }

    fun isCarParked(plate: String): Boolean {
        val normalizedPlate = plate.trim().uppercase()
        val cursor = readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM parking WHERE plate = ? AND departure_time IS NULL",
            arrayOf(normalizedPlate)
        )
        cursor.use {
            if (it.moveToFirst()) {
                return it.getInt(0) > 0
            }
        }
        return false
    }

    fun getActiveCars(): List<Car> {
        val cars = mutableListOf<Car>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM parking WHERE departure_time IS NULL ORDER BY arrival_time DESC",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow("id"))
                val plate = it.getString(it.getColumnIndexOrThrow("plate"))
                val arrivalTime = it.getLong(it.getColumnIndexOrThrow("arrival_time"))
                val departureTime = if (it.isNull(it.getColumnIndexOrThrow("departure_time"))) null else it.getLong(it.getColumnIndexOrThrow("departure_time"))
                val fee = if (it.isNull(it.getColumnIndexOrThrow("fee"))) null else it.getInt(it.getColumnIndexOrThrow("fee"))
                cars.add(Car(id, plate, arrivalTime, departureTime, fee))
            }
        }
        return cars
    }

    fun getHistoryCars(): List<Car> {
        val cars = mutableListOf<Car>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM parking WHERE departure_time IS NOT NULL ORDER BY departure_time DESC",
            null
        )
        cursor.use {
            while (it.moveToNext()) {
                val id = it.getInt(it.getColumnIndexOrThrow("id"))
                val plate = it.getString(it.getColumnIndexOrThrow("plate"))
                val arrivalTime = it.getLong(it.getColumnIndexOrThrow("arrival_time"))
                val departureTime = it.getLong(it.getColumnIndexOrThrow("departure_time"))
                val fee = it.getInt(it.getColumnIndexOrThrow("fee"))
                cars.add(Car(id, plate, arrivalTime, departureTime, fee))
            }
        }
        return cars
    }

    fun departCar(id: Int, departureTime: Long, fee: Int) {
        val values = ContentValues().apply {
            put("departure_time", departureTime)
            put("fee", fee)
        }
        writableDatabase.update("parking", values, "id = ?", arrayOf(id.toString()))
    }
}
