package com.example.padm.utils

import androidx.room.TypeConverter
import java.text.SimpleDateFormat
import java.util.*

class DateFormat {
    companion object {
        fun getComplete(date: Date?): String {
            if(date == null)
                return "-"
            else
                return SimpleDateFormat("dd MMM yyyy, HH'h'mm").format(date)
        }

        fun getDay(date: Date?): String {
            if(date == null)
                return "-"
            else
                return SimpleDateFormat("dd 'de' MMMM 'de' yyyy").format(date)
        }

        fun getDateAPI(date: Date?): String{
            if(date == null)
                return ""
            else
            return  SimpleDateFormat("yyyy-mm-dd").format(date)
        }

        fun toDate(dateLong: Long?): Date? {
            return dateLong?.let { Date(it) }
        }

        fun fromDate(date: Date?): Long? {
            return date?.time
        }
    }
}