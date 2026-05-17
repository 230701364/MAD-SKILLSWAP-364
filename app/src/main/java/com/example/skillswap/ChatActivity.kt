package com.example.skillswap

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var chatAdapter: ChatAdapter
    private val messages = mutableListOf<ChatMessage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        auth = FirebaseAuth.getInstance()
        db   = FirebaseFirestore.getInstance()

        // Get the person we are chatting with
        val otherName  = intent.getStringExtra("otherName") ?: "User"
        val otherEmail = intent.getStringExtra("otherEmail") ?: ""

        // Set title
        val tvTitle = findViewById<TextView>(R.id.tvChatTitle)
        val tvBack  = findViewById<TextView>(R.id.tvBack)
        tvTitle.text = otherName
        tvBack.setOnClickListener { finish() }

        // Setup RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerChat)
        val myEmail = auth.currentUser?.email ?: ""
        chatAdapter = ChatAdapter(messages, myEmail)
        recyclerView.layoutManager = LinearLayoutManager(this).also {
            it.stackFromEnd = true
        }
        recyclerView.adapter = chatAdapter

        // Create chat room ID (sorted so both users get same room)
        val chatId = listOf(myEmail, otherEmail)
            .sorted().joinToString("_")
            .replace(".", "_")

        // Send button
        val etMessage = findViewById<EditText>(R.id.etMessage)
        val btnSend   = findViewById<ImageButton>(R.id.btnSend)

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            val message = hashMapOf(
                "text"      to text,
                "sender"    to myEmail,
                "timestamp" to System.currentTimeMillis()
            )

            db.collection("chats")
                .document(chatId)
                .collection("messages")
                .add(message)

            etMessage.setText("")
        }

        // Listen for new messages in real time
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot == null) return@addSnapshotListener
                messages.clear()
                for (doc in snapshot.documents) {
                    val msg = ChatMessage(
                        text      = doc.getString("text") ?: "",
                        sender    = doc.getString("sender") ?: "",
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                    messages.add(msg)
                }
                chatAdapter.notifyDataSetChanged()
                recyclerView.scrollToPosition(messages.size - 1)
            }
    }
}