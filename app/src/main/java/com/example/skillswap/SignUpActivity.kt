package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        auth = FirebaseAuth.getInstance()

        val etName     = findViewById<EditText>(R.id.etName)
        val etEmail    = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnSignUp  = findViewById<Button>(R.id.btnSignUp)
        val tvLogin    = findViewById<TextView>(R.id.tvLogin)

        btnSignUp.setOnClickListener {
            val name     = etName.text.toString().trim()
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Enter your name"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                etEmail.error = "Enter your email"
                return@setOnClickListener
            }
            if (password.length < 6) {
                etPassword.error = "Min 6 characters"
                return@setOnClickListener
            }

            btnSignUp.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    Toast.makeText(this,
                        "Welcome $name!",
                        Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this,
                        ProfileSetupActivity::class.java))
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG).show()
                    btnSignUp.isEnabled = true
                }
        }

        tvLogin.setOnClickListener { finish() }
    }
}