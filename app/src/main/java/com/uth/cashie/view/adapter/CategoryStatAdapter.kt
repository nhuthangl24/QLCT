package com.uth.cashie.view.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.uth.cashie.R
import com.uth.cashie.model.CategoryStat
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.adapter.TransactionAdapter.Companion.formatVND

class CategoryStatAdapter(
    private val isIncomeMode: Boolean = false
) : ListAdapter<CategoryStat, CategoryStatAdapter.VH>(DIFF) {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvEmoji: TextView   = view.findViewById(R.id.tvCatEmoji)
        val tvName: TextView    = view.findViewById(R.id.tvCatName)
        val tvAmount: TextView  = view.findViewById(R.id.tvCatAmount)
        val tvPercent: TextView = view.findViewById(R.id.tvCatPercent)
        val barFill: View       = view.findViewById(R.id.barFill)
        val barBg: View         = view.findViewById(R.id.barBg)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_category_stat, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        val currency = SessionManager.getCurrency()
        val dp = holder.itemView.resources.displayMetrics.density

        val accentColor = if (isIncomeMode) ThemeManager.getThemeColorInt()
                          else Color.parseColor("#EF4444")
        val trackColor  = if (isIncomeMode) ThemeManager.getSolidContainerColor()
                          else Color.parseColor("#FEE2E2")

        holder.tvEmoji.text = item.emoji
        holder.tvEmoji.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(trackColor)
        }

        holder.tvName.text    = item.categoryName
        holder.tvAmount.text  = formatVND(item.totalAmount, currency)
        holder.tvAmount.setTextColor(accentColor)
        holder.tvPercent.text = "${"%.1f".format(item.percentage)}%"

        val pillRadius = 99f * dp
        holder.barBg.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = pillRadius
            setColor(trackColor)
        }
        holder.barFill.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = pillRadius
            setColor(accentColor)
        }

        holder.barBg.post {
            val totalWidth = holder.barBg.width
            val fillWidth  = (totalWidth * item.percentage / 100f).toInt().coerceAtLeast((6 * dp).toInt())
            val lp = holder.barFill.layoutParams
            lp.width = fillWidth.coerceAtMost(totalWidth)
            holder.barFill.layoutParams = lp
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CategoryStat>() {
            override fun areItemsTheSame(a: CategoryStat, b: CategoryStat) =
                a.categoryName == b.categoryName
            override fun areContentsTheSame(a: CategoryStat, b: CategoryStat) = a == b
        }
    }
}
