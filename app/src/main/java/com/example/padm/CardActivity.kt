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
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.Year

class CardActivity: AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card)

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)

    }

    fun doAddCard(view : View){
        var cardName = findViewById<EditText>(R.id.card_name_et).text.toString()
        var cardNumber = findViewById<EditText>(R.id.card_number_et).text.toString()
        var month = findViewById<TextView>(R.id.valid_date_month).text.toString()
        var year = findViewById<EditText>(R.id.valid_date_year).text.toString()
        var cvc = findViewById<EditText>(R.id.card_cvc_et).text.toString()

        if(cardNumber.length == 16 && month.toInt() > 0 && month.toInt() < 13 && year.toInt() > 0){
            apiClient.getApiService(baseContext).login(token = "Bearer ${sessionManager.fetchAuthToken()}")
                .enqueue(object : Callback<User> {
                    override fun onFailure(call: Call<User>, t: Throwable) {
                        //sessionManager.clearAuthToken()
                        //Toast.makeText(this@CardActivity,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
                        //val intent = Intent(this@CardActivity, LoginActivity::class.java)
                        //startActivity(intent)
                        //finish()
                        Log.d("MEI","${t.message}")
                    }

                    override fun onResponse(call: Call<User>, response: Response<User>) {
                        val responseLogin = response.body()
                        Log.d("MEI","${responseLogin}")
                        if(responseLogin != null){
                            RegisterCard(responseLogin.id, cardName, cardNumber, "${month}/${year}", cvc)
                        }else{
                            //sessionManager.clearAuthToken()
                            //Toast.makeText(this@CardActivity,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
                            //val intent = Intent(this@CardActivity, LoginActivity::class.java)
                            //startActivity(intent)
                            //finish()
                            Log.d("MEI","${response.errorBody()}")
                        }
                    }
                })
        }
        Log.d("MEI","${cardName} ${cardNumber} ${month} ${year} ${cvc} ")
    }

    fun RegisterCard(user: String, name: String, cardNumber:String, validDate:String, cvc: String ){
        apiClient.getApiService(baseContext).registerCard(CardRequest(name, cardNumber, validDate,cvc,"0.0",user))
            .enqueue(object : Callback<Wallet> {
                override fun onFailure(call: Call<Wallet>, t: Throwable) {
                    Log.d("MEI","${t.message}")
                    Toast.makeText(baseContext, "Register failed on.",
                        Toast.LENGTH_SHORT).show()
                }

                override fun onResponse(call: Call<Wallet>, response: Response<Wallet>) {
                    val registerResponse = response.body()
                    if (registerResponse != null) {
                        Toast.makeText(baseContext, "Register succeed.", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(baseContext, "Register failed.",
                            Toast.LENGTH_SHORT).show()
                        Log.d("MEI","${response.code()}")
                    }
                }
            })
    }
    fun goBackToWallet(view: View){
        finish()
    }
}