package com.example.padm.adapters.route

import android.content.Context
import android.media.Image
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.example.padm.R
import com.example.padm.RouteActivity
import com.example.padm.models.retrofit.Vehicle
import com.example.padm.utils.ImageUtils.ImageUtils
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.Marker

class CustomMarkerInfo(private val context: Context, vehicle: Vehicle) : GoogleMap.InfoWindowAdapter  {

    private val v : Vehicle = vehicle

    override fun getInfoContents(p0: Marker): View? {
        Log.d("VEHICLE_MARK", v.toString())

        var viewInfo : View = LayoutInflater.from(context).inflate(R.layout.custom_gms_carton, null)
        // Bike Identifier
        var bikeIdent : TextView = viewInfo.findViewById<TextView>(R.id.bikeIdentifier)
        bikeIdent.text = p0.title
        // Bike Capacity
        var bikeCapacity : TextView = viewInfo.findViewById<TextView>(R.id.bikeCapacity)
        bikeCapacity.text = v.type.description
        // Bike State
        var bikeState : TextView = viewInfo.findViewById<TextView>(R.id.bikeState)
        bikeState.text = v.state
        // Bike Cost
        var bikeCost : TextView = viewInfo.findViewById<TextView>(R.id.bikeCost)
        bikeCost.text = v.type.price.toString() + '€'

        //Image
        //var imgBike : ImageView = viewInfo.findViewById<ImageView>(R.id.bikeImg)

        return viewInfo
    }

    override fun getInfoWindow(p0: Marker): View? {
        return null
    }

}