package com.example.padm.utils

import android.content.Context
import com.example.padm.R
import java.util.*

class TripDataFormat {
    companion object {
        fun getDistance(meter: Int?, context: Context): String {
            if(meter == null)
                return "-";
            else if(meter < 1000)
                return meter.toString() + context.getString(R.string.m)
            else
                return (meter / 1000).toString() + context.getString(R.string.km)
        }

        fun getDuration(second: Int?, context: Context): String {
            if(second == null)
                return "-";
            else if(second < 60)
                return second.toString() + context.getString(R.string.sec)
            else if(second < 3600)
                return (second / 3600).toInt().toString() + context.getString(R.string.min)
            else
                return (second / 3600 / 60).toInt().toString() + context.getString(R.string.h)
        }

        fun getCost(eur: Double?, context: Context): String{
            if(eur == null)
                return "-";
            else
                return eur.toString() + context.getString(R.string.currencySymbol)
        }
    }
}