package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileSetupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_setup)

        auth = FirebaseAuth.getInstance()
        db   = FirebaseFirestore.getInstance()

        val etName     = findViewById<EditText>(R.id.etName)
        val etTeach1   = findViewById<EditText>(R.id.etTeach1)
        val etTeach2   = findViewById<EditText>(R.id.etTeach2)
        val etLearn1   = findViewById<EditText>(R.id.etLearn1)
        val etLearn2   = findViewById<EditText>(R.id.etLearn2)
        val btnSave    = findViewById<Button>(R.id.btnSaveProfile)

        btnSave.setOnClickListener {
            val name   = etName.text.toString().trim()
            val teach1 = etTeach1.text.toString().trim()
            val teach2 = etTeach2.text.toString().trim()
            val learn1 = etLearn1.text.toString().trim()
            val learn2 = etLearn2.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Enter your name"
                return@setOnClickListener
            }
            if (teach1.isEmpty()) {
                etTeach1.error = "Enter at least one skill you can teach"
                return@setOnClickListener
            }
            if (learn1.isEmpty()) {
                etLearn1.error = "Enter at least one skill you want to learn"
                return@setOnClickListener
            }

            btnSave.isEnabled = false
            btnSave.text = "Saving..."

            val userId = auth.currentUser?.uid ?: return@setOnClickListener

            val profile = hashMapOf(
                "name"   to name,
                "email"  to (auth.currentUser?.email ?: ""),
                "teaches" to listOf(teach1, teach2).filter { it.isNotEmpty() },
                "wants"   to listOf(learn1, learn2).filter { it.isNotEmpty() }
            )

            db.collection("users")
                .document(userId)
                .set(profile)
                .addOnSuccessListener {
                    Toast.makeText(this,
                        "Profile saved! Let's find matches!",
                        Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG).show()
                    btnSave.isEnabled = true
                    btnSave.text = "Save Profile"
                }
        }
    }
}