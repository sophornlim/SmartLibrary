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
import com.smartlibrary.data.api.BorrowsBooksResponse

class BorrowAdapter(
    private var borrows: List<BorrowsBooksResponse>,
) : RecyclerView.Adapter<BorrowAdapter.BorrowViewHolder>() {

    class BorrowViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivCover: ImageView = view.findViewById(R.id.ivBookCover)
        val tvTitle: TextView = view.findViewById(R.id.tvBookTitle)
        val tvAuthor: TextView = view.findViewById(R.id.tvAuthor)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvDueDate: TextView = view.findViewById(R.id.tvDueDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BorrowViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_borrow, parent, false)
        return BorrowViewHolder(view)
    }

    override fun onBindViewHolder(holder: BorrowViewHolder, position: Int) {
        val borrow = borrows[position]
        holder.tvTitle.text = borrow.book.title
        holder.tvAuthor.text = borrow.book.author
        holder.tvStatus.text = borrow.status
        holder.tvDueDate.text = holder.itemView.context.getString(R.string.due_date_label, borrow.returnDate)
        
        holder.ivCover.load(borrow.book.imageUrl ?: R.drawable.ic_book) {
            crossfade(enable = true)
            placeholder(R.drawable.bg_surface_container_low)
            error(R.drawable.ic_book)
        }
    }

    override fun getItemCount() = borrows.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateBorrows(newBorrows: List<BorrowsBooksResponse>) {
        borrows = newBorrows
        notifyDataSetChanged()
    }
}
