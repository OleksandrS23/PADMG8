package com.example.padm.room.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.padm.models.retrofit.User
import com.example.padm.models.retrofit.Vehicle
import java.util.*

@Entity(tableName = "Route")
data class Route(
    @PrimaryKey()
    val id: String,

    @ColumnInfo(name = "year")
    val year: Int,

    @ColumnInfo(name = "month")
    val month: Int,

    @ColumnInfo(name = "day")
    val day: Int,

    @ColumnInfo(name = "finish_flag")
    val finish: Int,

    /*@ColumnInfo(name = "user")
    val user: User,*/

    /*@ColumnInfo(name = "vehicle")
    val vehicle: Vehicle,*/

    @ColumnInfo(name = "distance")
    val distance: Int?,

    @ColumnInfo(name = "duration")
    val duration: Int?,

    @ColumnInfo(name = "cost")
    val cost: Double?,

    @ColumnInfo(name = "initialDateRote")
    val initialDateRote: Long,

    @ColumnInfo(name = "finalDateRote")
    val finalDateRote: Long?
)
