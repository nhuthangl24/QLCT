package com.uth.cashie.controller.category

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.tabs.TabLayout
import com.uth.cashie.R
import com.uth.cashie.databinding.FragmentCategoryBinding
import com.uth.cashie.model.Category
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.adapter.CategoryAdapter

class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var controller: CategoryController
    private lateinit var adapter: CategoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            SessionManager.init(requireContext())
            controller = CategoryController(SessionManager.getCurrentUserId())

            applyTheme()
            setupRecyclerView()
            setupTabLayout()
            binding.btnAddCategory.setOnClickListener { showAddCategoryFragment() }
            reloadCategories()

            childFragmentManager.addOnBackStackChangedListener {
                if (childFragmentManager.backStackEntryCount == 0) {
                    showMainContent()
                    reloadCategories()
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("CategoryFragment", "Error: ${e.message}", e)
        }
    }

    private fun reloadCategories() {
        if (!::controller.isInitialized || _binding == null) return
        controller.loadCategories(viewLifecycleOwner.lifecycleScope) { categories ->
            if (_binding != null) {
                adapter.submitList(categories)
            }
        }
    }

    private fun applyTheme() {
        val colorInt = ThemeManager.getThemeColorInt()
        binding.tvTitle.setTextColor(colorInt)
        binding.tabLayout.setSelectedTabIndicatorColor(Color.TRANSPARENT)
        binding.tabLayout.setTabTextColors(Color.parseColor("#6B7280"), Color.WHITE)
        binding.cardTabLayout.setCardBackgroundColor(ThemeManager.getSolidContainerColor())

        binding.btnAddCategory.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(colorInt)
        }

        binding.tabLayout.post {
            val strip = binding.tabLayout.getChildAt(0) as? ViewGroup ?: return@post
            val selectedPos = binding.tabLayout.selectedTabPosition
            for (i in 0 until strip.childCount) {
                strip.getChildAt(i)?.background =
                    if (i == selectedPos) tabActiveBg() else tabInactiveBg()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
        reloadCategories()
    }

    private fun tabActiveBg(): GradientDrawable {
        val cornerRadius = 11f * resources.displayMetrics.density
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(ThemeManager.getThemeColorInt())
            this.cornerRadius = cornerRadius
        }
    }

    private fun tabInactiveBg(): GradientDrawable {
        val cornerRadius = 11f * resources.displayMetrics.density
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(Color.TRANSPARENT)
            this.cornerRadius = cornerRadius
        }
    }

    private fun setupRecyclerView() {
        adapter = CategoryAdapter(
            onItemClick = { category -> showCategoryDetail(category) },
            onItemLongClick = { category -> showDeleteDialog(category) }
        )
        binding.rvCategory.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvCategory.adapter = adapter
    }

    private fun hideBottomNav() {
        requireActivity().findViewById<View>(R.id.bubbleNav)?.visibility = View.GONE
    }

    private fun showBottomNav() {
        requireActivity().findViewById<View>(R.id.bubbleNav)?.visibility = View.VISIBLE
    }

    private fun showCategoryDetail(category: Category) {
        hideBottomNav()
        binding.layoutHeader.visibility = View.GONE
        binding.cardTabLayout.visibility = View.GONE
        binding.rvCategory.visibility = View.GONE
        binding.containerAddCategory.visibility = View.VISIBLE

        val detailFragment = CategoryDetailFragment.newInstance(
            id = category.id,
            name = category.name,
            icon = category.icon,
            color = category.color,
            emoji = category.emoji,
            isDefault = category.isDefault,
            type = category.type
        )

        childFragmentManager.beginTransaction()
            .add(R.id.containerAddCategory, detailFragment)
            .addToBackStack(null)
            .commit()
    }

    private fun showAddCategoryFragment() {
        hideBottomNav()
        binding.layoutHeader.visibility = View.GONE
        binding.cardTabLayout.visibility = View.GONE
        binding.rvCategory.visibility = View.GONE
        binding.containerAddCategory.visibility = View.VISIBLE

        childFragmentManager.beginTransaction()
            .add(R.id.containerAddCategory, AddCategoryFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun showMainContent() {
        showBottomNav()
        binding.layoutHeader.visibility = View.VISIBLE
        binding.cardTabLayout.visibility = View.VISIBLE
        binding.rvCategory.visibility = View.VISIBLE
        binding.containerAddCategory.visibility = View.GONE

        val fragment = childFragmentManager.findFragmentById(R.id.containerAddCategory)
        if (fragment != null) {
            childFragmentManager.beginTransaction()
                .remove(fragment)
                .commit()
        }
    }

    private fun showDeleteDialog(category: Category) {
        if (category.isDefault) {
            Toast.makeText(requireContext(), R.string.toast_cannot_delete_default_category, Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(R.string.confirm_delete_category_title)
            .setMessage(getString(R.string.confirm_delete_category_msg, category.name))
            .setPositiveButton(R.string.btn_confirm) { _, _ ->
                controller.deleteCategory(category.id, viewLifecycleOwner.lifecycleScope) { updated ->
                    if (_binding != null) adapter.submitList(updated)
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
        val themeColor = ThemeManager.getThemeColorInt()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(themeColor)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(themeColor)
    }

    private fun setupTabLayout() {
        binding.tabLayout.post {
            val strip = binding.tabLayout.getChildAt(0) as? ViewGroup ?: return@post
            for (i in 0 until strip.childCount) {
                strip.getChildAt(i)?.background = if (i == 0) tabActiveBg() else tabInactiveBg()
            }
        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val strip = binding.tabLayout.getChildAt(0) as? ViewGroup ?: return
                strip.getChildAt(tab?.position ?: 0)?.background = tabActiveBg()
                val type = if (tab?.position == 0) "expense" else "income"
                controller.switchTab(type, viewLifecycleOwner.lifecycleScope) { categories ->
                    if (_binding != null) adapter.submitList(categories)
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {
                val strip = binding.tabLayout.getChildAt(0) as? ViewGroup ?: return
                strip.getChildAt(tab?.position ?: 0)?.background = tabInactiveBg()
            }
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }
}
