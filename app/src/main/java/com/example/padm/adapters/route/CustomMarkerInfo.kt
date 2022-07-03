package com.example.padm.adapters.route

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.example.padm.R
import com.example.padm.models.retrofit.Vehicle
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.Marker

class CustomMarkerInfo(private val context: Context, private val vehicles: List<Vehicle>) : GoogleMap.InfoWindowAdapter  {

    override fun getInfoContents(p0: Marker): View? {
        var vehicle = vehicles[p0.snippet!!.toInt()]
        var viewInfo : View = LayoutInflater.from(context).inflate(R.layout.custom_gms_carton, null)
        // Bike Identifier
        var bikeIdent : TextView = viewInfo.findViewById<TextView>(R.id.bikeIdentifier)
        bikeIdent.text = vehicle.nQuadro
        // Bike Capacity
        var bikeCapacity : TextView = viewInfo.findViewById<TextView>(R.id.bikeCapacity)
        bikeCapacity.text = vehicle.type.description
        // Bike State
        var bikeState : TextView = viewInfo.findViewById<TextView>(R.id.bikeState)
        bikeState.text = vehicle.state
        // Bike Cost
        var bikeCost : TextView = viewInfo.findViewById<TextView>(R.id.bikeCost)
        bikeCost.text = vehicle.type.price.toString() + '€'

        //Image
        //var imgBike : ImageView = viewInfo.findViewById<ImageView>(R.id.bikeImg)

        return viewInfo
    }

    override fun getInfoWindow(p0: Marker): View? {
        return null
    }

}