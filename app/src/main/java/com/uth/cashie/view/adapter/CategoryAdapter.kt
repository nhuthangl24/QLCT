package com.uth.cashie.view.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.uth.cashie.databinding.ItemCategoryBinding
import com.uth.cashie.model.Category
import com.uth.cashie.util.ThemeManager

class CategoryAdapter(
    private val onItemClick: (Category) -> Unit,
    private val onItemLongClick: (Category) -> Unit
) : ListAdapter<Category, CategoryAdapter.CategoryViewHolder>(CategoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding, onItemClick, onItemLongClick)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CategoryViewHolder(
        private val binding: ItemCategoryBinding,
        private val onItemClick: (Category) -> Unit,
        private val onItemLongClick: (Category) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(category: Category) {
            binding.txtName.text = category.name
            // Hiển thị emoji trực tiếp, fallback về 📂 nếu trống
            binding.tvEmoji.text = category.emoji.ifEmpty { "📂" }

            // category.color đã là parsed color Int từ repository (Color.parseColor)
            val colorInt = if (category.color != 0) category.color
                           else ThemeManager.getThemeColorInt()
            val softTint = android.graphics.Color.argb(
                38,
                android.graphics.Color.red(colorInt),
                android.graphics.Color.green(colorInt),
                android.graphics.Color.blue(colorInt)
            )

            binding.flIconBg.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(softTint)
            }

            binding.root.setOnClickListener { onItemClick(category) }
            binding.root.setOnLongClickListener { onItemLongClick(category); true }
        }
    }
}

class CategoryDiffCallback : DiffUtil.ItemCallback<Category>() {
    override fun areItemsTheSame(oldItem: Category, newItem: Category) = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Category, newItem: Category) = oldItem == newItem
}
