package com.example.skillswap

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class MatchAdapter(private val matches: List<MatchItem>) :
    RecyclerView.Adapter<MatchAdapter.MatchViewHolder>() {

    class MatchViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAvatar: TextView     = view.findViewById(R.id.tvAvatar)
        val tvName: TextView       = view.findViewById(R.id.tvName)
        val tvTeaches: TextView    = view.findViewById(R.id.tvTeaches)
        val tvWants: TextView      = view.findViewById(R.id.tvWants)
        val tvMatchScore: TextView = view.findViewById(R.id.tvMatchScore)
        val btnConnect: Button     = view.findViewById(R.id.btnConnect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_match, parent, false)
        return MatchViewHolder(view)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        val match = matches[position]

        // Set avatar first letter
        holder.tvAvatar.text       = match.name.first().toString()
        holder.tvName.text         = match.name
        holder.tvTeaches.text      = match.teaches
        holder.tvWants.text        = match.wants
        holder.tvMatchScore.text   = "${match.matchScore}% match"

        // Connect button click
        holder.btnConnect.setOnClickListener {
            val context = holder.itemView.context
            val intent = android.content.Intent(
                context, ChatActivity::class.java)
            intent.putExtra("otherName", match.name)
            intent.putExtra("otherEmail",
                "${match.name.replace(" ", "")
                    .lowercase()}@skillswap.com")
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = matches.size
}