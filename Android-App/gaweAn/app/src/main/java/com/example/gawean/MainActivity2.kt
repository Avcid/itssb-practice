package com.example.gawean

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.gawean.databinding.ActivityMain2Binding
import kotlinx.coroutines.newSingleThreadContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity2 : AppCompatActivity() {
    private lateinit var binding: ActivityMain2Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMain2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToReg.setOnClickListener {
            finish()
        }

        binding.btnRegister.setOnClickListener {
            val fullName = binding.etFullName.text.toString()
            val email =binding.etEmail.text.toString()
            val phoneNumber = binding.etPhoneNumber.text.toString()
            val pass = binding.etPassword.text.toString()
            val conPass = binding.etConPassword.text.toString()

            if ( fullName.isEmpty() || email.isEmpty() || phoneNumber.isEmpty()
                || pass.isEmpty() || conPass.isEmpty()){
                Toast.makeText(this, "all field must be fielded", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!phoneNumber.all { it.isDigit() }) {
                Toast.makeText(this, "phone number must contain only numbers", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass != conPass){
                Toast.makeText(this, "password do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }



            thread {
                val conn = URL("http://10.0.2.2:5000/api/register").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")

                val dataUser = JSONObject().apply {
                    put("fullname", fullName)
                    put("email", email)
                    put("phoneNumber", phoneNumber)
                    put("password", pass)
                    put("confirmPassword", conPass)
                }

                val os = conn.getOutputStream()
                os.write(dataUser.toString().toByteArray())

                if (conn.responseCode == HttpURLConnection.HTTP_OK){
                    runOnUiThread {
                        Toast.makeText(this, "register success", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, MainActivity3::class.java)
                        startActivity(intent)
                    }
                }else{
                    runOnUiThread {
                        Toast.makeText(this, "register failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}