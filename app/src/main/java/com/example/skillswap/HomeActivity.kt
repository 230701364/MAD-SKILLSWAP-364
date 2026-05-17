package com.example.skillswap

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        auth = FirebaseAuth.getInstance()
        db   = FirebaseFirestore.getInstance()

        val userId = auth.currentUser?.uid

        // If not logged in go to login
        if (userId == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Check if profile exists in Firestore
        db.collection("users").document(userId).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    // No profile → go to setup
                    startActivity(Intent(this,
                        ProfileSetupActivity::class.java))
                    finish()
                } else {
                    // Has profile → load home
                    loadHomeScreen()
                }
            }
            .addOnFailureListener {
                // If check fails, just load home
                loadHomeScreen()
            }
    }

    private fun loadHomeScreen() {
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val tvLogout  = findViewById<TextView>(R.id.tvLogout)

        val email = auth.currentUser?.email ?: "User"
        tvWelcome.text = "Hi, ${email.substringBefore("@")} 👋"

        tvLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        val tvProfile = findViewById<TextView>(R.id.tvProfile)
        tvProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        val recyclerView = findViewById<RecyclerView>(
            R.id.recyclerMatches)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val matches = listOf(
            MatchItem("Arjun R.",  "Teaches: Photoshop",
                "Wants: Guitar",       98),
            MatchItem("Priya K.",  "Teaches: Python",
                "Wants: Sketching",    85),
            MatchItem("Sneha M.",  "Teaches: Figma",
                "Wants: Chess",        78),
            MatchItem("Rahul S.",  "Teaches: Guitar",
                "Wants: Python",       92),
            MatchItem("Divya P.",  "Teaches: Cooking",
                "Wants: Photography",  71)
        )

        recyclerView.adapter = MatchAdapter(matches)
    }
}