package com.example.padm

import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.padm.Utils.ImageUtils.ImageUtils
import com.example.padm.adapters.route.CustomMarkerInfo
import com.example.padm.databinding.ActivityRouteBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult
import kotlin.math.roundToInt

class RouteActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener  {

    //Location and GoogleMaps
    private lateinit var mMap: GoogleMap
    private lateinit var binding: ActivityRouteBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var lastLocation: Location

    //Timer
    private lateinit var chronometer: Chronometer
    private var running : Boolean = false
    private var pauseOffset : Long = 0

    //Areas Cost
    private lateinit var textCostTrip : TextView
    private var costTrip : Double = 0.0

    //Dialog Config
    private var isOverTrip : Boolean = false

    private lateinit var stopStartButton : ImageButton
    //Variable for the Scan QRCode Button
    private lateinit var btnScanQRCode : ImageButton

    //Structure UI
    private lateinit var footer : LinearLayout
    private lateinit var timerStructure : LinearLayout
    private lateinit var dialogConfirmation : LinearLayout

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRouteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this@RouteActivity)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this@RouteActivity)

        //Functionality for the QR Scan
        btnScanQRCode = findViewById(R.id.btnScanQRCode)

        btnScanQRCode.setOnClickListener {
            val intentIntegrator = IntentIntegrator(this@RouteActivity)
            intentIntegrator.setDesiredBarcodeFormats(listOf(IntentIntegrator.QR_CODE))
            intentIntegrator.initiateScan()
        }
    }

    //When the QR Scan return the response
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val intentResult : IntentResult = IntentIntegrator.parseActivityResult(
            requestCode, resultCode, data)


        //If exists any value, verify if the code is valid and if it's valid then run the following logic
        if(intentResult.contents != null){

            //clear all markers
            mMap.clear()

            //hide the footer
            footer = findViewById(R.id.footerLayout)
            footer.visibility = View.GONE

            //show the timer panel
            timerStructure  = findViewById(R.id.timerStructure)
            timerStructure.visibility = View.VISIBLE

            //show the dialog
            dialogConfirmation = findViewById(R.id.dialogConfimation)

            if(!isOverTrip){
                setBeginTripDialog()
                dialogConfirmation.visibility = View.VISIBLE
                isOverTrip = true
            }


        }else{
            Toast.makeText(applicationContext, "You dont scan anything", Toast.LENGTH_LONG).show()
        }
    }

    //Set the Dialog to confirm the beginning of the trip
    private fun setBeginTripDialog() {

        //Set dialog title
        val titleDialogTitle : TextView = findViewById(R.id.dialogTitleConfirm)
        titleDialogTitle.text = "DESEJA INICIAR A VIAGEM?"

        //Set logic to the confirm button
        val btnConfirmButton : Button = findViewById(R.id.dialogBtnConfirm)
        btnConfirmButton.text = "INICIAR"

        btnConfirmButton.setOnClickListener {

            stopStartButton = findViewById(R.id.startStopBtn)
            stopStartButton.visibility = View.VISIBLE
            dialogConfirmation.visibility = View.GONE

            val currentLatLng = LatLng(lastLocation.latitude, lastLocation.longitude)
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 18f))

            //Start the timer
            chronometer = findViewById(R.id.timerRoute)
            textCostTrip = findViewById(R.id.costTrip)
            startChronometer()

        }

        //Set logic to the go back button
        val btnGoBackTrip : Button = findViewById(R.id.dialogBtnBack)
        btnGoBackTrip.text = "Voltar"

        btnGoBackTrip.setOnClickListener {
            footer.visibility = View.VISIBLE
            timerStructure.visibility = View.GONE
            dialogConfirmation.visibility = View.GONE

            isOverTrip = false
            //Reset the map
            setUpMap()
        }
    }

    //Set the Dialog to Finish the trip
    fun setFinalizeTripDialogs(view: View) {
        //Hide the Start and Stop Button
        stopStartButton.visibility = View.GONE

        //Pause the chronometer
        pauseChronometer()

        //Set dialog title
        val titleDialogTitle : TextView = findViewById(R.id.dialogTitleConfirm)
        titleDialogTitle.text = "DESEJA TERMINAR A VIAGEM?"

        //Set logic to the confirm button
        val btnConfirmButton : Button = findViewById(R.id.dialogBtnConfirm)
        btnConfirmButton.text = "FINALIZAR"

        btnConfirmButton.setOnClickListener {

            isOverTrip = false
            pauseChronometer()
            costTrip = 0.0

            val intent = Intent(this@RouteActivity, HistoryActivity::class.java)
            startActivity(intent)
        }

        //Set logic to the go back button
        val btnGoBackTrip : Button = findViewById(R.id.dialogBtnBack)
        btnGoBackTrip.text = "CONTINUAR"

        btnGoBackTrip.setOnClickListener {
            startChronometer()
            dialogConfirmation.visibility = View.GONE
            //Hide the Start and Stop Button
            stopStartButton.visibility = View.VISIBLE
        }

        dialogConfirmation.visibility = View.VISIBLE
    }

    //Toogle to start and stop the Chronometer
    fun onBtnStartStopChronometer(v: View){
        if(running){
            pauseChronometer()
        }else{
            startChronometer()
        }
    }

    //Start Chronometer
    fun startChronometer(){
        chronometer.base = SystemClock.elapsedRealtime() - pauseOffset
        chronometer.start()
        chronometer.setOnChronometerTickListener {
            costTrip += (0.1 * 100.0).roundToInt() / 100.0
            textCostTrip.text =  String.format("%.2f", costTrip) + "€"
        }
        running = true
    }
    //Stop Chronometer
    fun pauseChronometer(){
        pauseOffset = SystemClock.elapsedRealtime() - chronometer.base
        chronometer.stop()
        running = false
        chronometer.onChronometerTickListener = null


    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        setUpMap()
    }

    override fun onMarkerClick(p0: Marker): Boolean {
        return true
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        setUpMap()
    }

    private fun setUpMap(){
        //Ask for the permissions

        if(ActivityCompat.checkSelfPermission(this@RouteActivity,
                android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this@RouteActivity, arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                                                LOCATION_PERMISSION_REQUEST_CODE)
            return
        }

        mMap.isMyLocationEnabled = true

        fusedLocationClient.lastLocation.addOnSuccessListener(this@RouteActivity) { location ->
            if(location != null){
                lastLocation = location
                val currentLatLng = LatLng(location.latitude, location.longitude)

                //Add an marker
                val markLatLng = LatLng(location.latitude + 0.05, location.longitude + 0.05)
                mMap.addMarker(MarkerOptions()
                    .position(markLatLng)
                    .title("Marker in Sydney")
                    .icon(ImageUtils().bitmapDescriptorFromVector(applicationContext, R.drawable.ic_bike_marker)))
                mMap.setInfoWindowAdapter(CustomMarkerInfo(this@RouteActivity))


                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 12f))
            }
        }
    }



}

