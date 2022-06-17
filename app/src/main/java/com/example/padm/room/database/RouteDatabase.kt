package com.example.padm.room.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.padm.room.dao.RouteDao
import com.example.padm.room.entities.Route

@Database(entities = arrayOf(Route::class), version = 1)
abstract class RouteDatabase: RoomDatabase(){
    abstract fun routeDao(): RouteDao
    companion object {
        @Volatile private var instance: RouteDatabase? = null
        private val LOCK = Any()
        operator fun invoke(context: Context)= instance ?: synchronized(LOCK){
            instance ?: buildDatabase(context).also { instance = it}
        }
        private fun buildDatabase(context: Context) = Room.databaseBuilder(context,
            RouteDatabase::class.java, "route.db")
            .build()
    }
}