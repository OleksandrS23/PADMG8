package com.example.padm

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.padm.adapters.route.CustomMarkerInfo
import com.example.padm.databinding.ActivityRouteBinding
import com.example.padm.models.retrofit.*
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.example.padm.utils.ImageUtils.ImageUtils
import com.google.android.gms.location.*
import com.google.android.gms.maps.*
import com.google.android.gms.maps.LocationSource.OnLocationChangedListener
import com.google.android.gms.maps.model.*
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class RouteActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener {

    //Location and GoogleMaps
    private lateinit var mMap: GoogleMap
    private lateinit var binding: ActivityRouteBinding
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var lastLocation: Location

    //Timer
    private lateinit var chronometer: Chronometer
    private var running: Boolean = false
    private var pauseOffset: Long = 0

    //Areas Cost
    private lateinit var textCostTrip: TextView
    private var costTrip: Double = 0.0

    //Dialog Config
    private var isOverTrip: Boolean = false

    private lateinit var stopStartButton: ImageButton

    //Variable for the Scan QRCode Button
    private lateinit var btnScanQRCode: ImageButton

    //Structure UI
    private lateinit var footer: LinearLayout
    private lateinit var timerStructure: LinearLayout
    private lateinit var dialogConfirmation: LinearLayout

    //API
    private lateinit var apiClient: ApiClient
    private lateinit var sessionManager: ApiSessionManager

    //Route value
    private var routeId: String = ""
    private var vehicleId: String = ""

    //Handler to save the route locations
    private var count: Int = 0
    private var routeLocations: ArrayList<com.example.padm.models.retrofit.Location> =
        ArrayList<com.example.padm.models.retrofit.Location>()

    //Push Notification Token
    private var token: String? = null

    //Location Updates
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = ApiSessionManager(baseContext)
        sessionManager.loggedInProtect(this)

        getPushToken()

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

        var btnHistoric = findViewById<ImageButton>(R.id.btnHistory);
        btnHistoric.setOnClickListener {
            val intent = Intent(this@RouteActivity, HistoryActivity::class.java)
            startActivity(intent)
        }

        var btnWallet = findViewById<ImageButton>(R.id.btnWallet);
        btnWallet.setOnClickListener {
            val intent = Intent(this@RouteActivity, WalletActivity::class.java)
            startActivity(intent)
        }

        var btnUser = findViewById<ImageButton>(R.id.btnUser);
        btnUser.setOnClickListener {
            val intent = Intent(this@RouteActivity, UserActivity::class.java)
            startActivity(intent)
        }
    }

    //When the QR Scan return the response
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val intentResult: IntentResult = IntentIntegrator.parseActivityResult(
            requestCode, resultCode, data
        )

        //If exists any value, verify if the code is valid and if it's valid then run the following logic
        if (intentResult.contents != null) {

            vehicleId = intentResult.contents
            //clear all markers
            mMap.clear()

            //hide the footer
            footer = findViewById(R.id.footerLayout)
            footer.visibility = View.GONE

            //show the timer panel
            timerStructure = findViewById(R.id.timerStructure)
            timerStructure.visibility = View.VISIBLE

            //show the dialog
            dialogConfirmation = findViewById(R.id.dialogConfimation)

            if (!isOverTrip) {
                setBeginTripDialog()
                dialogConfirmation.visibility = View.VISIBLE
                isOverTrip = true
            }


        } else {
            Toast.makeText(applicationContext, R.string.dont_scan, Toast.LENGTH_LONG).show()
        }
    }

    //Set the Dialog to confirm the beginning of the trip
    private fun setBeginTripDialog() {
        //Set dialog title
        val titleDialogTitle: TextView = findViewById(R.id.dialogTitleConfirm)
        titleDialogTitle.text = getString(R.string.start_trip_question)

        //Set logic to the confirm button
        val btnConfirmButton: Button = findViewById(R.id.dialogBtnConfirm)
        btnConfirmButton.text = getString(R.string.start)

        btnConfirmButton.setOnClickListener {

            stopStartButton = findViewById(R.id.startStopBtn)
            stopStartButton.visibility = View.VISIBLE
            dialogConfirmation.visibility = View.GONE

            val currentLatLng = LatLng(lastLocation.latitude, lastLocation.longitude)
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 18f))

            //Initiate Route
            apiClient = ApiClient();

            apiClient.getApiService(baseContext).createRoute(RouteRequest(vehicleId))
                .enqueue(object : Callback<Route> {
                    override fun onFailure(call: Call<Route>, t: Throwable) {
                        Log.d("Route-ERROR", call.toString() + "|||" + t.toString())
                        Log.d("Route-ERROR", call.toString() + "|||" + t.message)
                        Log.d("Route-ERROR", call.toString() + "|||" + t.stackTrace)
                        Log.d("Route-ERROR", call.toString() + "|||" + t.cause)
                    }

                    override fun onResponse(call: Call<Route>, response: Response<Route>) {
                        val responseRoute = response.body()
                        Log.d("RESPONSE", response.code().toString() + ' ' + response.message())
                        Log.d("RESPONSE", response.body().toString())
                        if (responseRoute != null) {
                            routeId = responseRoute.id

                            //Set the cost trip
                            Log.d("CREATION-OF-ROUTE", "COST " + response.body()?.cost.toString())
                            textCostTrip = findViewById(R.id.costTrip)
                            textCostTrip.text = response.body()?.cost.toString()

                            //Start the timer
                            chronometer = findViewById(R.id.timerRoute)
                            textCostTrip = findViewById(R.id.costTrip)
                            startChronometer()
                        } else {
                            if (response.code() === 401) {
                                Log.d("RESPONSE-ERROR", "ENTREI NO 401")

                                val intent = Intent(this@RouteActivity, LoginActivity::class.java)
                                startActivity(intent)
                            }
                            Log.d(
                                "RESPONSE-ERROR",
                                response.code().toString() + ' ' + response.message()
                            )
                            Log.d("RESPONSE-ERROR", response.body().toString())
                        }
                    }
                })
        }

        //Set logic to the go back button
        val btnGoBackTrip: Button = findViewById(R.id.dialogBtnBack)
        btnGoBackTrip.text = getString(R.string.goback)

        btnGoBackTrip.setOnClickListener {
            footer.visibility = View.VISIBLE
            timerStructure.visibility = View.GONE
            dialogConfirmation.visibility = View.GONE

            isOverTrip = false
            //Reset the map
            setUpMap()
        }
    }

    fun getPushToken() {
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener(OnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.w("Main", "getInstanceId failed", task.exception)
                    return@OnCompleteListener
                }
                token = task.result?.toString()!!
            })
    }

    //Set the Dialog to Finish the trip
    fun setFinalizeTripDialogs(view: View) {
        //Hide the Start and Stop Button
        stopStartButton.visibility = View.GONE

        //Pause the chronometer
        pauseChronometer()

        //Set dialog title
        val titleDialogTitle: TextView = findViewById(R.id.dialogTitleConfirm)
        titleDialogTitle.text = getString(R.string.end_trip_ask)

        //Set logic to the confirm button
        val btnConfirmButton: Button = findViewById(R.id.dialogBtnConfirm)
        btnConfirmButton.text = getString(R.string.end)

        btnConfirmButton.setOnClickListener {

            isOverTrip = false
            pauseChronometer()

            apiClient.getApiService(baseContext)
                .closeRoute(routeId, PositionRequest(routeLocations, routeId, token))
                .enqueue(object : Callback<Any> {
                    override fun onFailure(call: Call<Any>, t: Throwable) {
                        routeLocations = ArrayList()
                        Log.d("Position-ERROR", call.toString() + "|||" + t.toString())
                    }

                    override fun onResponse(call: Call<Any>, response: Response<Any>) {
                        if (response.code() != 200) {
                            Log.d("CREATION-OF-ROUTE", "ERROR")
                        } else {
                            //Set the cost trip
                            costTrip = 0.0

                            val intent = Intent(this@RouteActivity, HistoryActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    }
                })
        }

        //Set logic to the go back button
        val btnGoBackTrip: Button = findViewById(R.id.dialogBtnBack)
        btnGoBackTrip.text = getString(R.string.goback)

        btnGoBackTrip.setOnClickListener {

            startChronometer()
            dialogConfirmation.visibility = View.GONE
            //Hide the Start and Stop Button
            stopStartButton.visibility = View.VISIBLE
        }

        dialogConfirmation.visibility = View.VISIBLE
    }

    //Toogle to start and stop the Chronometer
    fun onBtnStartStopChronometer(v: View) {
        if (running) {
            pauseChronometer()
        } else {
            startChronometer()
        }
    }

    //Start Chronometer
    fun startChronometer() {
        Log.d("CRON", "Start Chronometer")
        chronometer.base = SystemClock.elapsedRealtime() - pauseOffset
        chronometer.start()
        chronometer.setOnChronometerTickListener {
            if (Math.floorDiv(count, 10) === 1) {
                count = 0
                saveLocationsOfTheRoute()
            }
            count++

            val coord = arrayOf<Double>(lastLocation.longitude, lastLocation.latitude)
            val routeLocation = com.example.padm.models.retrofit.Location("Point", coord)

            routeLocations.add(routeLocation)
        }
        running = true
    }

    //Stop Chronometer
    fun pauseChronometer() {
        pauseOffset = SystemClock.elapsedRealtime() - chronometer.base
        chronometer.stop()
        running = false
        chronometer.onChronometerTickListener = null
    }

    //Call the service to save the locations of the route
    fun saveLocationsOfTheRoute() {
        apiClient.getApiService(baseContext)
            .saveLocations(PositionRequest(routeLocations, routeId, null))
            .enqueue(object : Callback<Route> {
                override fun onFailure(call: Call<Route>, t: Throwable) {
                    routeLocations = ArrayList()
                    Log.d("Position-ERROR", call.toString() + "|||" + t.toString())
                }

                override fun onResponse(call: Call<Route>, response: Response<Route>) {
                    if (response.code() != 201) {
                        Log.d("CREATION-OF-ROUTE", "ERROR")
                    } else {
                        //Set the cost trip
                        Log.d("CREATION-OF-ROUTE", "COST " + response.body()?.cost.toString())
                        textCostTrip = findViewById(R.id.costTrip)
                        textCostTrip.text = response.body()?.cost.toString()
                        Log.d("CREATION-OF-ROUTE", response.body().toString())
                        routeLocations = ArrayList()
                    }
                }
            })
    }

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

    @SuppressLint("MissingPermission")
    private fun setUpMap() {
        //Ask for the permissions

        if (ActivityCompat.checkSelfPermission(
                this@RouteActivity,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this@RouteActivity, arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        mMap.isMyLocationEnabled = true

        locationRequest = LocationRequest.create()?.apply {
            interval = 10000
            fastestInterval = 5000
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
        }!!

        var first_flag = true
        lateinit var lastLocationInvocation: Location

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult?) {
                locationResult ?: return
                for (location in locationResult.locations) {
                    lastLocation = location
                    val currentLatLng = LatLng(location.latitude, location.longitude)

                    //Call the webservice when the distance is different of 1000 meters
                    if (first_flag) {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 17f))
                        lastLocationInvocation = lastLocation
                        drawVehicleMarkers(mMap, lastLocation)
                        first_flag = false
                    } else
                        if (location.distanceTo(lastLocationInvocation) >= 1000) {
                            drawVehicleMarkers(mMap, lastLocation)
                        }
                    mMap.uiSettings.isScrollGesturesEnabled = true
                    mMap.isMyLocationEnabled = true

                    if (location.distanceTo(lastLocationInvocation) > 1) {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 17f))
                    }
                }
            }
        }
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    //Draw the Markers
    fun drawVehicleMarkers(mMap: GoogleMap, location: Location) {
        //Initiate Route
        apiClient = ApiClient();
        sessionManager = ApiSessionManager(baseContext)

        apiClient.getApiService(baseContext).getVehiclesPerArea(
            location.latitude.toString(),
            location.longitude.toString(),
            "1000"
        )
            .enqueue(object : Callback<List<Vehicle>> {
                override fun onFailure(call: Call<List<Vehicle>>, t: Throwable) {
                    Log.d("Vehicles-ERROR", call.toString() + "|||" + t.toString())
                }

                override fun onResponse(
                    call: Call<List<Vehicle>>,
                    response: Response<List<Vehicle>>
                ) {
                    val responseVehicles = response.body()
                    if (response.isSuccessful) {
                        if (responseVehicles != null) {
                            var vehiclesList = mutableListOf<Vehicle>()
                            responseVehicles.forEachIndexed { pos, h ->
                                vehiclesList.add(h)
                                //Add an marker
                                val markLatLng = LatLng(
                                    h.lastLocation!!.coordinates[0],
                                    h.lastLocation.coordinates[1]
                                )

                                var marker = MarkerOptions()
                                        .position(markLatLng)
                                        .title("Bike Point")
                                        .snippet(pos.toString())
                                        .icon(
                                            ImageUtils().bitmapDescriptorFromVector(
                                                applicationContext,
                                                R.drawable.ic_bike_marker
                                            )
                                        )
                                mMap.addMarker(marker)
                            }
                            mMap.setInfoWindowAdapter(CustomMarkerInfo(this@RouteActivity, responseVehicles))
                        }
                    } else {
                        Log.d(
                            "VEHICLE SERVICE ERROR",
                            response.code().toString() + ' ' + response.message().toString()
                        )
                        Log.d("VEHICLE SERVICE ERROR", response.errorBody().toString())
                    }
                }
            })
    }
}

