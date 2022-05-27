package com.example.padm.adapters.route

import android.content.Context
import android.media.Image
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.example.padm.R
import com.example.padm.RouteActivity
import com.example.padm.Utils.ImageUtils.ImageUtils
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.Marker

class CustomMarkerInfo(private val context: Context) : GoogleMap.InfoWindowAdapter  {

    override fun getInfoContents(p0: Marker): View? {
        var viewInfo : View = LayoutInflater.from(context).inflate(R.layout.custom_gms_carton, null)
        // Bike Identifier
        var bikeIdent : TextView = viewInfo.findViewById<TextView>(R.id.bikeIdentifier)
        // Bike Capacity
        var bikeCapacity : TextView = viewInfo.findViewById<TextView>(R.id.bikeCapacity)
        // Bike State
        var bikeState : TextView = viewInfo.findViewById<TextView>(R.id.bikeState)
        // Bike Cost
        var bikeCost : TextView = viewInfo.findViewById<TextView>(R.id.bikeCost)

        //Image

        var imgBike : ImageView = viewInfo.findViewById<ImageView>(R.id.bikeImg)

        return viewInfo
    }

    override fun getInfoWindow(p0: Marker): View? {
        return null
    }

}