package com.smartlibrary.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.smartlibrary.R
import com.smartlibrary.data.entity.Book

class InventoryAdapter(
    private var books: List<Book>,
) : RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder>() {

    class InventoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivCover: ImageView = view.findViewById(R.id.ivInventoryCover)
        val tvTitle: TextView = view.findViewById(R.id.tvBookTitle)
        val tvTotal: TextView = view.findViewById(R.id.tvTotalStock)
        val tvBorrowed: TextView = view.findViewById(R.id.tvBorrowed)
        val tvLeft: TextView = view.findViewById(R.id.tvLeft)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inventory, parent, false)
        return InventoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {
        val book = books[position]
        holder.tvTitle.text = book.title
        holder.tvTotal.text = book.totalStock.toString()
        val borrowedCount = book.totalStock - book.availableQty
        holder.tvBorrowed.text = borrowedCount.toString()
        holder.tvLeft.text = book.availableQty.toString()
        
        holder.ivCover.load(book.coverUrl ?: R.drawable.ic_book) {
            crossfade(enable = true)
            placeholder(R.drawable.bg_surface_container_low)
            error(R.drawable.ic_book)
        }
    }

    override fun getItemCount() = books.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateBooks(newBooks: List<Book>) {
        books = newBooks
        notifyDataSetChanged()
    }
}
