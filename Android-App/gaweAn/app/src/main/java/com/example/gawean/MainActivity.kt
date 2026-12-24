package com.example.gawean

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.gawean.databinding.ActivityMainBinding
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToReg.setOnClickListener {
            startActivity(Intent(this, MainActivity2::class.java))
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val pass = binding.etPassword.text.toString()

            if (email.isEmpty() || pass.isEmpty()){
                Toast.makeText(this, "email and password can't empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnLogin.setOnClickListener {
                val email = binding.etEmail.text.toString()
                val password = binding.etPassword.text.toString()

                if (email.isEmpty() || pass.isEmpty()){
                    Toast.makeText(this, "email and password can't be empty", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                thread {
                    val url = "http://10.0.2.2:5000/api/auth"
                    val request = URL(url).openConnection() as HttpURLConnection
                    request.requestMethod = "POST"
                    request.setRequestProperty("Content-Type", "application/json")

                    val dataUser = JSONObject().apply {
                        put("email", email)
                        put("password", password)
                    }

                    val os = request.getOutputStream()
                    os.write(dataUser.toString().toByteArray())

                    val responseCode = request.responseCode

                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        val intent = Intent(this@MainActivity, MainActivity3::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        runOnUiThread {
                            Toast.makeText(this@MainActivity, "Login failed!", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                }
            }
        }
    }
}