package com.example.mozgalica2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mozgalica2.db.Result

class ResultsAdapter(private var results: List<Result>) : RecyclerView.Adapter<ResultsAdapter.ResultViewHolder>() {

    inner class ResultViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val usernameTextView: TextView = itemView.findViewById(R.id.usernameTextView)
        val gameNameTextView: TextView = itemView.findViewById(R.id.gameNameTextView)
        val scoreTextView: TextView = itemView.findViewById(R.id.scoreTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResultViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_result, parent, false)
        return ResultViewHolder(view)
    }

    override fun onBindViewHolder(holder: ResultViewHolder, position: Int) {
        val result = results[position]
        holder.usernameTextView.text = "Korisnik: ${result.username}"
        holder.gameNameTextView.text = "Igra: ${result.gameName}"
        holder.scoreTextView.text = "Poeni: ${result.score}"
    }

    override fun getItemCount(): Int = results.size

    fun updateData(newResults: List<Result>) {
        results = newResults
        notifyDataSetChanged()
    }
}
