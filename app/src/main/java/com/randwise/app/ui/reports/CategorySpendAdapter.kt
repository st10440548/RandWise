package com.randwise.app.ui.reports

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.randwise.app.data.model.CategorySpend
import com.randwise.app.databinding.ItemCategorySpendBinding
import com.randwise.app.util.CurrencyUtils

/**
 * RecyclerView adapter showing per-category totals on the Reports screen.
 * Author: RandWise
 */
class CategorySpendAdapter : ListAdapter<CategorySpend, CategorySpendAdapter.VH>(DIFF) {

    inner class VH(private val b: ItemCategorySpendBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: CategorySpend) {
            b.tvCategoryName.text  = item.categoryName
            b.tvCategoryTotal.text = CurrencyUtils.formatCents(item.totalCents)
            try {
                b.viewColour.setBackgroundColor(Color.parseColor(item.categoryColour))
            } catch (e: Exception) {
                b.viewColour.setBackgroundColor(Color.GRAY)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemCategorySpendBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CategorySpend>() {
            override fun areItemsTheSame(a: CategorySpend, b: CategorySpend) = a.categoryId == b.categoryId
            override fun areContentsTheSame(a: CategorySpend, b: CategorySpend) = a == b
        }
    }
}
