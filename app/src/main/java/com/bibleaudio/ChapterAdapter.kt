package com.bibleaudio

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChapterAdapter(
    private val chapterCount: Int,
    private val onChapterClick: (Int) -> Unit
) : RecyclerView.Adapter<ChapterAdapter.ChapterViewHolder>() {

    class ChapterViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val chapterNumber: TextView = view.findViewById(R.id.chapterNumber)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChapterViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_chapter, parent, false)
        return ChapterViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChapterViewHolder, position: Int) {
        val chapterNum = position + 1
        holder.chapterNumber.text = holder.itemView.context.getString(R.string.chapter, chapterNum)

        holder.itemView.setOnClickListener {
            onChapterClick(position)
        }
    }

    override fun getItemCount() = chapterCount
}
