package com.example.skillswap

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        auth = FirebaseAuth.getInstance()
        db   = FirebaseFirestore.getInstance()

        val tvBack      = findViewById<TextView>(R.id.tvBack)
        val tvSave      = findViewById<TextView>(R.id.tvSave)
        val tvAvatar    = findViewById<TextView>(R.id.tvAvatar)
        val tvEmail     = findViewById<TextView>(R.id.tvEmail)
        val etName      = findViewById<EditText>(R.id.etName)
        val etTeach1    = findViewById<EditText>(R.id.etTeach1)
        val etTeach2    = findViewById<EditText>(R.id.etTeach2)
        val etLearn1    = findViewById<EditText>(R.id.etLearn1)
        val etLearn2    = findViewById<EditText>(R.id.etLearn2)
        val tvTeachCount = findViewById<TextView>(R.id.tvTeachCount)
        val tvLearnCount = findViewById<TextView>(R.id.tvLearnCount)

        val email = auth.currentUser?.email ?: ""
        tvEmail.text  = email
        tvAvatar.text = email.first().uppercaseChar().toString()

        tvBack.setOnClickListener { finish() }

        // Load existing profile from Firestore
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    etName.setText(doc.getString("name") ?: "")

                    val teaches = doc.get("teaches") as? List<*>
                    val wants   = doc.get("wants")   as? List<*>

                    etTeach1.setText(teaches?.getOrNull(0)?.toString() ?: "")
                    etTeach2.setText(teaches?.getOrNull(1)?.toString() ?: "")
                    etLearn1.setText(wants?.getOrNull(0)?.toString()   ?: "")
                    etLearn2.setText(wants?.getOrNull(1)?.toString()   ?: "")

                    // Update counts
                    tvTeachCount.text = (teaches?.filter {
                        it.toString().isNotEmpty() }?.size ?: 0).toString()
                    tvLearnCount.text = (wants?.filter {
                        it.toString().isNotEmpty() }?.size ?: 0).toString()
                }
            }

        // Save profile
        tvSave.setOnClickListener {
            val name   = etName.text.toString().trim()
            val teach1 = etTeach1.text.toString().trim()
            val teach2 = etTeach2.text.toString().trim()
            val learn1 = etLearn1.text.toString().trim()
            val learn2 = etLearn2.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Enter your name"
                return@setOnClickListener
            }

            val profile = hashMapOf(
                "name"    to name,
                "email"   to email,
                "teaches" to listOf(teach1, teach2)
                    .filter { it.isNotEmpty() },
                "wants"   to listOf(learn1, learn2)
                    .filter { it.isNotEmpty() }
            )

            db.collection("users").document(userId)
                .set(profile)
                .addOnSuccessListener {
                    Toast.makeText(this,
                        "Profile updated! ✅",
                        Toast.LENGTH_SHORT).show()

                    // Update counts
                    tvTeachCount.text = listOf(teach1, teach2)
                        .filter { it.isNotEmpty() }.size.toString()
                    tvLearnCount.text = listOf(learn1, learn2)
                        .filter { it.isNotEmpty() }.size.toString()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG).show()
                }
        }
    }
}