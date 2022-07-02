package com.example.padm

import android.annotation.SuppressLint
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.example.padm.adapters.history.*
import com.example.padm.models.retrofit.Route
import com.example.padm.room.database.RouteDatabase
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.example.padm.utils.DateFormat.Companion.fromDate
import com.example.padm.utils.DateFormat.Companion.getComplete
import com.example.padm.utils.DateFormat.Companion.getDay
import com.example.padm.utils.DateFormat.Companion.toDate
import com.example.padm.utils.TripDataFormat.Companion.getCost
import com.example.padm.utils.TripDataFormat.Companion.getDistance
import com.example.padm.utils.TripDataFormat.Companion.getDuration
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.*


class HistoryActivity : AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient
    private lateinit var db: RouteDatabase

    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        db = Room.databaseBuilder(
            applicationContext,
            RouteDatabase::class.java, "route.db"
        ).build()

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)

        val connectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        if (connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE)!!.state == NetworkInfo.State.CONNECTED ||
            connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI)!!.state == NetworkInfo.State.CONNECTED
        ){
            if(Firebase.auth.currentUser == null){
                sessionManager.clearAuthToken()
                Toast.makeText(this,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }else{
                getHistory()
            }
        }
        else
            responseHistory(listOf())
    }

    fun getHistory() {
        apiClient.getApiService(baseContext).getAllRoutes(1, 20)
            .enqueue(object : Callback<List<Route>> {
                override fun onFailure(call: Call<List<Route>>, t: Throwable) {
                    Log.d("Route-ERROR", call.toString() + "|||" + t.toString())
                }

                override fun onResponse(call: Call<List<Route>>, response: Response<List<Route>>) {
                    val responseHistory = response.body()
                    if (responseHistory != null) {
                        responseHistory(responseHistory)
                    } else {
                        Log.d("HISTORY", "ERROR")
                    }
                }
            })
    }

    private fun responseHistory(historyArray: List<Route>) {
        if (historyArray.size !== 0) {
            historyArray.forEach { h ->
                GlobalScope.launch {
                    db.routeDao().insert(getRouteRoom(h))
                }
            }
        }

        CoroutineScope(Dispatchers.IO).launch {
            var historyArryLocal =
                db.routeDao().getAll()
                    .filter { it.finish === 1 }
                    .sortedWith(compareByDescending { it.initialDateRote })
            var historyAdapter = ArrayList<HistoryRV>()
            var currentDate: String? = null;
            historyArryLocal.forEach { h ->
                var itDate = getDay(toDate(h.initialDateRote))
                if (currentDate === null || currentDate !== itDate) {
                    historyAdapter.add(
                        HistoryRV(
                            itDate,
                            h.id,
                            "",
                            getDistance(h.distance ?: 0, this@HistoryActivity),
                            getDuration(h.duration ?: 0, this@HistoryActivity),
                            getComplete(toDate(h.initialDateRote)),
                            getCost(h.cost ?: 0.0, this@HistoryActivity)
                        )
                    )
                    currentDate = itDate
                } else
                    historyAdapter.add(
                        HistoryRV(
                            null,
                            h.id,
                            "",
                            getDistance(h.distance ?: 0, this@HistoryActivity),
                            getDuration(h.duration ?: 0, this@HistoryActivity),
                            getComplete(toDate(h.initialDateRote)),
                            getCost(h.cost ?: 0.0, this@HistoryActivity)
                        )
                    )
            }
            this@HistoryActivity.runOnUiThread(java.lang.Runnable {
                val recyclerView = findViewById<RecyclerView>(R.id.history_list_rv)
                recyclerView.adapter = HistoryAdapter(historyAdapter)
            })
        }
    }

    private fun getRouteRoom(route: Route): com.example.padm.room.entities.Route {
        var finish = if (route.finish) 1 else 0
        return com.example.padm.room.entities.Route(
            route.id,
            route.year,
            route.month,
            route.day,
            finish,
            //route.user,
            //route.vehicle,
            route.distance,
            route.duration,
            route.cost,
            fromDate(route.initialDateRote)!!,
            fromDate(route.finalDateRote)
        )
    }

    fun goBack(view: View) {
        finish()
    }
}
