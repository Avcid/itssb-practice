package com.example.gawean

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
import java.util.HashMap
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        binding.btnLogin.setOnClickListener { 
            val email = binding.etEmail.text.toString()
            val pass = binding.etPassword.text.toString()
            
            if (email.isEmpty() || pass.isEmpty()){
                Toast.makeText(this, "email and password can't empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            thread { 
                val conn = URL("http://10.0.2.2:5000/api/auth").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-type", "application/json")
                
                val user = JSONObject().apply { 
                    put ("email", email)
                    put("password", pass)
                }
                
                val os = conn.outputStream
                os.write(user.toString().toByteArray())
                
                if (conn.responseCode == HttpURLConnection.HTTP_OK){
                    runOnUiThread {
                        Toast.makeText(this, "login success", Toast.LENGTH_SHORT).show()
                    }
                }else{
                    runOnUiThread {
                        Toast.makeText(this, "login failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}