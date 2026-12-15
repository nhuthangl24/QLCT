package com.uth.cashie.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Category(
    val id: String,
    val name: String,
    val icon: Int,
    val color: Int = android.R.color.transparent,
    val emoji: String = "",
    val isDefault: Boolean = false,
    val type: String = "expense",
    val nameEn: String? = null,
    val colorHex: String = "#888888"
) : Parcelable
