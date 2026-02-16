package com.example.newsapp.ui.common

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.newsapp.R
import com.example.newsapp.ui.model.ArticleUi

class ArticleAdapter(
    private val onClick: (ArticleUi) -> Unit
) : RecyclerView.Adapter<ArticleAdapter.ArticleViewHolder>() {

    private val items = mutableListOf<ArticleUi>()

    fun submitList(newItems: List<ArticleUi>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArticleViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_article, parent, false)
        return ArticleViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ArticleViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ArticleViewHolder(
        itemView: View,
        private val onClick: (ArticleUi) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val ivThumb: ImageView = itemView.findViewById(R.id.ivThumb)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvSubtitle: TextView = itemView.findViewById(R.id.tvSubtitle)

        private var current: ArticleUi? = null

        init {
            itemView.setOnClickListener {
                current?.let(onClick)
            }
        }

        fun bind(item: ArticleUi) {
            current = item
            tvTitle.text = item.title
            tvSubtitle.text = item.subtitle

            // Пока без загрузки картинок (позже подключим Glide/Coil)
            ivThumb.setImageResource(R.drawable.ic_placeholder)
        }
    }
}
