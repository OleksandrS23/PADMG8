package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.models.retrofit.CardRequest
import com.example.padm.models.retrofit.User
import com.example.padm.models.retrofit.Wallet
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.Year

class CardActivity : AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card)

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)
        if(Firebase.auth.currentUser == null){
            sessionManager.clearAuthToken()
            Toast.makeText(this,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    fun doAddCard(view: View) {
        var cardName = findViewById<EditText>(R.id.card_name_et).text.toString()
        var cardNumber = findViewById<EditText>(R.id.card_number_et).text.toString()
        var month = findViewById<TextView>(R.id.valid_date_month).text.toString()
        var year = findViewById<EditText>(R.id.valid_date_year).text.toString()
        var cvc = findViewById<EditText>(R.id.card_cvc_et).text.toString()

        if (cardNumber.length == 16 && month.toInt() > 0 && month.toInt() < 13 && year.toInt() > 0) {
            apiClient.getApiService(baseContext).registerCard(
                CardRequest(
                    cardName, cardNumber, month + "/" + year, cvc,
                    0.0.toString()
                )
            )
                .enqueue(object : Callback<Wallet> {
                    override fun onFailure(call: Call<Wallet>, t: Throwable) {
                        Log.d("MEI", "${t.message}")
                        Toast.makeText(
                            baseContext, getString(R.string.register_fail),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    override fun onResponse(call: Call<Wallet>, response: Response<Wallet>) {
                        val registerResponse = response.body()
                        if (registerResponse != null) {
                            Toast.makeText(baseContext, getString(R.string.registredSucc), Toast.LENGTH_SHORT)
                                .show()
                            finish()
                        } else {
                            Toast.makeText(
                                baseContext, getString(R.string.register_fail),
                                Toast.LENGTH_SHORT
                            ).show()
                            Log.d("MEI", "${response.code()}")
                        }
                    }
                })
        } else {
            Toast.makeText(this@CardActivity, getString(R.string.wrongCard), Toast.LENGTH_SHORT)
                .show()
        }
    }

    fun goBackToWallet(view: View) {
        finish()
    }
}