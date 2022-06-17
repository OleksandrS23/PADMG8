package com.example.padm.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.padm.room.entities.Route

@Dao
interface RouteDao {
    @Query("SELECT * FROM Route")
    fun getAll(): List<Route>
    @Query("SELECT * FROM Route WHERE id = :id")
    fun findById(id: String): Route
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(vararg route: Route)
}