package com.example.padm

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.padm.interace.WalletUpdateDefault
import com.example.padm.models.retrofit.CardRequest
import com.example.padm.models.retrofit.Wallet
import com.example.padm.utils.ApiClient
import com.example.padm.utils.ApiSessionManager
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class CardInfoActivity : AppCompatActivity() {
    private lateinit var sessionManager: ApiSessionManager
    private lateinit var apiClient: ApiClient

    private var idCard: String? = null
    private var numberCard: String? = null
    private var nameCard: String? = null
    private var isDefault: Boolean? = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card_info)

        apiClient = ApiClient()
        sessionManager = ApiSessionManager(baseContext)
        if(Firebase.auth.currentUser == null){
            sessionManager.clearAuthToken()
            Toast.makeText(this,getString(R.string.sessionExpired), Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        idCard = intent.getStringExtra("id")
        numberCard = intent.getStringExtra("cardNumber")
        nameCard = intent.getStringExtra("cardName")
        isDefault = intent.getBooleanExtra("cardDefault", false)

        val cardNumber = findViewById<TextView>(R.id.card_number_tv)
        val cardName = findViewById<TextView>(R.id.card_name_top_tv)
        val defaultBtn =
            findViewById<androidx.appcompat.widget.AppCompatButton>(R.id.card_info_make_default_btn)

        if (isDefault as Boolean)
            defaultBtn.visibility = View.INVISIBLE

        if (idCard != null) {
            cardNumber.text = numberCard!!
            cardName.text = nameCard!!
        } else {
            finish()
        }
    }

    fun update(wallet: Wallet) {
    }

    fun doAddBalance(view: View) {
        val value = findViewById<EditText>(R.id.card_info_value_et).text.toString()
        if (value.toDouble() > 0) {
            var wallet = Wallet(null,null,null,null,null,value,null,null)
            apiClient.getApiService(baseContext)
                .updateCard(idCard!!, wallet, true)
                .enqueue(object : Callback<Wallet> {
                    override fun onFailure(call: Call<Wallet>, t: Throwable) {
                        Log.d("MEI", "${t.message}")
                        Toast.makeText(
                            baseContext, getString(R.string.update_failed),
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    override fun onResponse(call: Call<Wallet>, response: Response<Wallet>) {
                        val registerResponse = response.body()
                        if (registerResponse != null) {
                            Toast.makeText(
                                baseContext,
                                getString(R.string.update_success),
                                Toast.LENGTH_SHORT
                            )
                                .show()
                            finish()
                        } else {
                            Toast.makeText(
                                baseContext, getString(R.string.update_failed),
                                Toast.LENGTH_SHORT
                            ).show()
                            Log.d("MEI", "${response.code()}")
                        }
                    }
                })
        }
    }

    fun setDefault(view: View) {
        var updateDefault: WalletUpdateDefault = WalletUpdateDefault(true)
        apiClient.getApiService(baseContext)
            .updateCard(idCard!!, updateDefault)
            .enqueue(object : Callback<Wallet> {
                override fun onFailure(call: Call<Wallet>, t: Throwable) {
                    Log.d("MEI", "${t.message}")
                    Toast.makeText(
                        baseContext, getString(R.string.update_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onResponse(call: Call<Wallet>, response: Response<Wallet>) {
                    val registerResponse = response.body()
                    if (registerResponse != null) {
                        Toast.makeText(
                            baseContext,
                            getString(R.string.update_success),
                            Toast.LENGTH_SHORT
                        )
                            .show()
                        finish()
                    } else {
                        Toast.makeText(
                            baseContext, getString(R.string.update_failed),
                            Toast.LENGTH_SHORT
                        ).show()
                        Log.d("MEI", "${response.code()}")
                    }
                }
            })
    }

    fun doDeleteCard(view: View) {
        apiClient.getApiService(baseContext)
            .deleteCard(idCard!!)
            .enqueue(object : Callback<Wallet> {
                override fun onFailure(call: Call<Wallet>, t: Throwable) {
                    Log.d("MEI", "${t.message}")
                    Toast.makeText(
                        baseContext, "Delete failed on.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onResponse(call: Call<Wallet>, response: Response<Wallet>) {
                    val registerResponse = response.body()
                    if (registerResponse != null) {
                        Toast.makeText(baseContext, "Delete succeed.", Toast.LENGTH_SHORT)
                            .show()
                        finish()
                    } else {
                        Toast.makeText(
                            baseContext, "Delete failed.",
                            Toast.LENGTH_SHORT
                        ).show()
                        Log.d("MEI", "${response.code()}")
                    }
                }
            })
    }

    fun doBackToWallet(view: View) {
        finish()
    }
}