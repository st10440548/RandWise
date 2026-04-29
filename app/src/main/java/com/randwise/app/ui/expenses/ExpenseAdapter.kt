package com.randwise.app.ui.expenses

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.randwise.app.data.model.Expense
import com.randwise.app.databinding.ItemExpenseBinding
import com.randwise.app.util.CurrencyUtils
import com.randwise.app.util.DateUtils
import java.io.File

/**
 * RecyclerView adapter for the expense list.
 * Uses ListAdapter with DiffUtil for efficient updates.
 * Author: RandWise
 * Reference: https://developer.android.com/reference/androidx/recyclerview/widget/ListAdapter
 */
class ExpenseAdapter(
    private val onItemClick: (Expense) -> Unit,
    private val onPhotoClick: (String) -> Unit
) : ListAdapter<Expense, ExpenseAdapter.ViewHolder>(DIFF_CALLBACK) {

    inner class ViewHolder(private val binding: ItemExpenseBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(expense: Expense) {
            binding.tvDescription.text = expense.description
            binding.tvAmount.text      = CurrencyUtils.formatCents(expense.amountCents)
            binding.tvDate.text        = DateUtils.formatDate(expense.dateMillis)
            binding.tvTime.text        = "${expense.startTime} – ${expense.endTime}"

            // Show receipt photo thumbnail if available
            if (!expense.photoPath.isNullOrBlank() && File(expense.photoPath).exists()) {
                binding.ivReceiptThumb.visibility = View.VISIBLE
                Glide.with(binding.ivReceiptThumb)
                    .load(File(expense.photoPath))
                    .centerCrop()
                    .into(binding.ivReceiptThumb)

                binding.ivReceiptThumb.setOnClickListener {
                    onPhotoClick(expense.photoPath)
                }
            } else {
                binding.ivReceiptThumb.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(expense) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Expense>() {
            override fun areItemsTheSame(a: Expense, b: Expense) = a.id == b.id
            override fun areContentsTheSame(a: Expense, b: Expense) = a == b
        }
    }
}
