package com.example.padm.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.padm.R

class DataUtils {
    companion object {
        fun getSharedPreferences(context: Context): SharedPreferences
        {
            return context.getSharedPreferences(
                context.resources.getString(R.string.preference_file_key),
                Context.MODE_PRIVATE
            )
        }

    }
}