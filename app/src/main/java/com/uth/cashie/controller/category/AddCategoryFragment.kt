package com.uth.cashie.controller.category

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.uth.cashie.databinding.FragmentAddCategoryBinding
import com.uth.cashie.model.EmojiCategory
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.adapter.ColorSelectAdapter
import com.uth.cashie.view.adapter.EmojiSelectAdapter
import kotlinx.coroutines.launch

class AddCategoryFragment : Fragment() {

    private var _binding: FragmentAddCategoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var controller: CategoryController

    private var selectedType = "expense"
    private var selectedEmoji = "🍜"
    private var selectedColor = "#FF8C00"

    private lateinit var emojiAdapter: EmojiSelectAdapter
    private lateinit var colorAdapter: ColorSelectAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            parentFragment?.childFragmentManager?.popBackStack()
        }

        try {
            SessionManager.init(requireContext())
            controller = CategoryController(SessionManager.getCurrentUserId())

            applyTheme()
            setupTypeButtons()
            setupEmojiRecyclerView()
            setupColorRecyclerView()
            setupActionButtons()
            setupPreviewNameWatcher()
            updatePreview()
        } catch (e: Exception) {
            android.util.Log.e("AddCategoryFragment", "Error: ${e.message}", e)
            Toast.makeText(requireContext(), "Lỗi khởi tạo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyTheme() {
        val colorInt = ThemeManager.getThemeColorInt()
        val colorList = ColorStateList.valueOf(colorInt)
        binding.tvToolbarTitle.setTextColor(colorInt)
        binding.btnSave.backgroundTintList = colorList
        binding.btnCancel.strokeColor = colorList
        binding.btnCancel.setTextColor(colorList)
        ThemeManager.applyToTextInput(binding.tilCategoryName)
    }

    private fun setupTypeButtons() {
        binding.btnExpense.setOnClickListener {
            selectedType = "expense"
            updateTypeButtonsStyle()
            updateEmojiListForType()
            updateColorListForType()
        }

        binding.btnIncome.setOnClickListener {
            selectedType = "income"
            updateTypeButtonsStyle()
            updateEmojiListForType()
            updateColorListForType()
        }

        selectedType = "expense"
        updateTypeButtonsStyle()
    }

    private fun updateTypeButtonsStyle() {
        val themeColor = ThemeManager.getThemeColorInt()
        val themeList = ColorStateList.valueOf(themeColor)
        val transparentList = ColorStateList.valueOf(Color.TRANSPARENT)

        if (selectedType == "expense") {
            binding.btnExpense.backgroundTintList = themeList
            binding.btnExpense.setTextColor(ColorStateList.valueOf(Color.WHITE))
            binding.btnExpense.strokeColor = transparentList
            binding.btnIncome.backgroundTintList = transparentList
            binding.btnIncome.setTextColor(themeList)
            binding.btnIncome.strokeColor = themeList
        } else {
            binding.btnIncome.backgroundTintList = themeList
            binding.btnIncome.setTextColor(ColorStateList.valueOf(Color.WHITE))
            binding.btnIncome.strokeColor = transparentList
            binding.btnExpense.backgroundTintList = transparentList
            binding.btnExpense.setTextColor(themeList)
            binding.btnExpense.strokeColor = themeList
        }
    }

    private fun setupEmojiRecyclerView() {
        val emojis = if (selectedType == "expense") EmojiCategory.EXPENSE else EmojiCategory.INCOME
        emojiAdapter = EmojiSelectAdapter(emojis) { emoji ->
            selectedEmoji = emoji
            updatePreview()
        }
        binding.rvEmojis.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvEmojis.adapter = emojiAdapter
    }

    private fun updateEmojiListForType() {
        val emojis = if (selectedType == "expense") EmojiCategory.EXPENSE else EmojiCategory.INCOME
        emojiAdapter.updateList(emojis)
    }

    private fun setupColorRecyclerView() {
        val colors = getAvailableColors()
        colorAdapter = ColorSelectAdapter(colors) { colorHex ->
            selectedColor = colorHex
            updatePreview()
        }
        binding.rvColors.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvColors.adapter = colorAdapter
    }

    private fun updateColorListForType() {
        colorAdapter.updateList(getAvailableColors())
    }

    private fun getAvailableColors(): List<String> = listOf(
        "#FF8C00", "#2196F3", "#E91E63", "#FFC107",
        "#9C27B0", "#F44336", "#3F51B5", "#FF5722",
        "#00BCD4", "#4CAF50", "#607D8B", "#22CC00"
    )

    private fun setupActionButtons() {
        binding.btnCancel.setOnClickListener {
            parentFragment?.childFragmentManager?.popBackStack()
        }

        binding.btnSave.setOnClickListener {
            saveCategory()
        }
    }

    private fun setupPreviewNameWatcher() {
        binding.etCategoryName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) { updatePreview() }
        })
    }

    private fun updatePreview() {
        binding.tvPreviewEmoji.text = selectedEmoji
        val name = binding.etCategoryName.text?.toString()?.trim()
        binding.tvPreviewName.text = if (name.isNullOrEmpty()) "Tên danh mục" else name
        try {
            val colorInt = Color.parseColor(selectedColor)
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colorInt)
            }
            binding.viewPreviewBg.background = bg
        } catch (e: Exception) {
            android.util.Log.w("AddCategoryFragment", "Invalid color: $selectedColor")
        }
    }

    private fun saveCategory() {
        val name = binding.etCategoryName.text.toString().trim()
        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Vui lòng nhập tên", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSave.isEnabled = false
        lifecycleScope.launch {
            try {
                controller.addCategory(
                    name      = name,
                    iconEmoji = selectedEmoji,
                    type      = selectedType,
                    color     = selectedColor
                )
                Toast.makeText(requireContext(), "Thêm danh mục thành công", Toast.LENGTH_SHORT).show()
                parentFragment?.childFragmentManager?.popBackStack()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Lỗi: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                if (_binding != null) binding.btnSave.isEnabled = true
            }
        }
    }
}
