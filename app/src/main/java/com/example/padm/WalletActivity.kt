package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.padm.adapters.history.LevelOneRV
import com.example.padm.adapters.wallet.WalletAdapter
import com.example.padm.adapters.wallet.WalletRV
import com.example.padm.models.retrofit.Route
import com.example.padm.models.retrofit.User
import com.example.padm.models.retrofit.Wallet
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.google.android.gms.tasks.OnFailureListener
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class WalletActivity: AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallet)

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)
    }

    override fun onStart() {
        super.onStart()
        getUserId()
    }

    fun getUserId(){
        apiClient.getApiService(baseContext).login(token = "Bearer ${sessionManager.fetchAuthToken()}")
            .enqueue(object : Callback<User> {
                override fun onFailure(call: Call<User>, t: Throwable) {
                    sessionManager.clearAuthToken()
                    Toast.makeText(this@WalletActivity,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
                    val intent = Intent(this@WalletActivity, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }

                override fun onResponse(call: Call<User>, response: Response<User>) {
                    val responseLogin = response.body()
                    if(responseLogin != null){
                        getWallets(responseLogin.id)
                    }else{
                        sessionManager.clearAuthToken()
                        Toast.makeText(this@WalletActivity,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@WalletActivity, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                }
            })
    }

    fun getWallets(id: String) {
        Log.d("MEI", "${id}")
        val balance = findViewById<TextView>(R.id.wallet_totalBalance_tv) as TextView

        apiClient.getApiService(baseContext).getAllWallets(id)
            .enqueue(object : Callback<List<Wallet>> {

                override fun onFailure(call: Call<List<Wallet>>, t: Throwable) {
                    Log.d("Route-ERROR", call.toString() + "|||" + t.toString())
                }

                override fun onResponse(
                    call: Call<List<Wallet>>,
                    response: Response<List<Wallet>>
                ) {
                    val responseWallet = response.body()
                    if (responseWallet != null) {
                        Log.d("MEI", "${responseWallet}")
                        var walletsAdapter = ArrayList<WalletRV>()
                        var totalBalance: Double = 0.0
                        responseWallet.forEach { w ->
                            totalBalance += w.value.toDouble();
                            var wallet = WalletRV(w.id!!, w.cardNumber!!, w.name!!)
                            walletsAdapter.add(wallet)
                        }
                        balance.text = "${totalBalance}€"
                        val recyclerView = findViewById<RecyclerView>(R.id.list_cards_rv)
                        recyclerView.adapter = WalletAdapter(walletsAdapter)
                    } else {
                        Log.d("MEI", "ERROR")
                    }
                }
            })
    }
    fun goBackFromWallet(view: View) {
        finish()
    }

    fun addCard(view: View) {
        val intent = Intent(this@WalletActivity, CardActivity::class.java)
        startActivity(intent)
    }
}