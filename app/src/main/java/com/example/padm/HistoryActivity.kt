package com.example.padm

import android.media.Image
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.adapters.history.LevelOneAdapter
import com.example.padm.adapters.history.LevelOneRV
import com.example.padm.adapters.history.LevelTwoRV
import com.example.padm.models.retrofit.Route
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.logging.Level

class HistoryActivity : AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)

        getHistory()
    }

    fun getHistory(){
        apiClient.getApiService(baseContext).getAllRoutes(1, 20)
            .enqueue(object : Callback<List<Route>> {
                override fun onFailure(call: Call<List<Route>>, t: Throwable) {
                    Log.d("Route-ERROR", call.toString() + "|||" + t.toString())
                }

                override fun onResponse(call: Call<List<Route>>, response: Response<List<Route>>) {
                    val responseHistory = response.body()
                    if(responseHistory != null){
                        var firstLevelAdapter = ArrayList<LevelOneRV>()
                        responseHistory.forEach{ h ->
                            var secondLevel = LevelTwoRV(h.id, "", "20km", "20seg", h.initialDateRote.toString(), "14€")
                            var find = firstLevelAdapter.firstOrNull { it.day === ("" + h.day + "-" + h.month + "-" + h.year)}
                            if(find != null){
                                find.history.add(secondLevel)
                            }else{
                                var new = LevelOneRV("" + h.day + "-" + h.month + "-" + h.year, arrayListOf(secondLevel))
                                firstLevelAdapter.add(new)
                            }
                        }
                        val recyclerView = findViewById<RecyclerView>(R.id.history_list_rv)
                        recyclerView.adapter = LevelOneAdapter(firstLevelAdapter)
                    }else{
                        Log.d("HISTORY", "ERROR")
                    }
                }
            })
    }

    fun goBack(view: View) {
        finish()
    }
}