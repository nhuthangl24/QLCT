package com.uth.cashie.model.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Source
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Khởi tạo và đảm bảo dữ liệu đầy đủ trên Cloud Firestore cho từng tài khoản:
 * - users/{uid}: hồ sơ & cài đặt người dùng
 * - users/{uid}/categories: 16 danh mục mặc định (11 Chi tiêu + 5 Thu nhập)
 * - users/{uid}/wallets: 2 ví mặc định (Tiền mặt & Tài khoản ngân hàng)
 * - users/{uid}/monthly_balances: số dư đầu tháng (tháng hiện tại & 3 tháng trước)
 * - users/{uid}/transactions: 17 giao dịch mẫu trải đều 4 tháng gần nhất
 *
 * Kiểm tra trực tiếp trên server Firestore (Source.SERVER, fallback cache nếu ngoại tuyến)
 * để đảm bảo dù DB trên Firebase bị xóa trống, khi vào app vẫn tự động nạp lại đầy đủ.
 */
object FirebaseInitializer {

    private data class DefaultCat(
        val name: String,
        val nameEn: String,
        val emoji: String,
        val type: String,
        val color: String
    )

    private data class SampleTx(
        val monthsAgo: Int,
        val dayOfMonth: Int,
        val hour: Int,
        val minute: Int,
        val type: String,
        val categoryName: String,
        val amount: Double,
        val note: String,
        val walletId: String
    )

    private val defaultCategories = listOf(
        // Chi tiêu (11)
        DefaultCat("Ăn uống",     "Food & Dining",  "🍜", "expense", "#FF8C00"),
        DefaultCat("Di chuyển",   "Transport",      "🚗", "expense", "#2196F3"),
        DefaultCat("Mua sắm",     "Shopping",       "🛒", "expense", "#E91E63"),
        DefaultCat("Hóa đơn",     "Bills",          "⚡", "expense", "#FFC107"),
        DefaultCat("Giải trí",    "Entertainment",  "🎮", "expense", "#9C27B0"),
        DefaultCat("Sức khỏe",    "Health",         "🏥", "expense", "#F44336"),
        DefaultCat("Giáo dục",    "Education",      "📚", "expense", "#3F51B5"),
        DefaultCat("Tập thể dục", "Exercise",       "🏋", "expense", "#FF5722"),
        DefaultCat("Du lịch",     "Travel",         "✈",  "expense", "#00BCD4"),
        DefaultCat("Quà tặng",    "Gifts",          "🎁", "expense", "#E91E63"),
        DefaultCat("Khác",        "Other",          "💡", "expense", "#607D8B"),
        // Thu nhập (5)
        DefaultCat("Lương",       "Salary",         "💰", "income",  "#22CC00"),
        DefaultCat("Thưởng",      "Bonus",          "🎁", "income",  "#4CAF50"),
        DefaultCat("Đầu tư",      "Investment",     "📈", "income",  "#00BCD4"),
        DefaultCat("Thu nhập",    "Income",         "💼", "income",  "#8BC34A"),
        DefaultCat("Khác",        "Other",          "💡", "income",  "#607D8B")
    )

    private val sampleTransactions = listOf(
        // Tháng hiện tại (10 giao dịch: 2 thu + 8 chi)
        SampleTx(0,  1,  9,  0, "income",  "Lương",     12_500_000.0, "Lương tháng hiện tại",      "bank"),
        SampleTx(0,  5, 14, 30, "income",  "Thưởng",     1_500_000.0, "Thưởng hoàn thành dự án",   "bank"),
        SampleTx(0,  6, 19,  0, "expense", "Giải trí",     240_000.0, "Xem phim cuối tuần",        "cash"),
        SampleTx(0,  8, 16, 10, "expense", "Mua sắm",      620_000.0, "Mua áo khoác & đồ dùng",    "bank"),
        SampleTx(0, 10, 10,  0, "expense", "Hóa đơn",      850_000.0, "Tiền điện nước & Internet", "bank"),
        SampleTx(0, 12, 14, 20, "expense", "Giáo dục",     480_000.0, "Mua sách lập trình Kotlin", "bank"),
        SampleTx(0, 13, 17, 45, "expense", "Di chuyển",    120_000.0, "Đổ xăng xe máy",            "cash"),
        SampleTx(0, 14,  8, 30, "expense", "Ăn uống",       45_000.0, "Cà phê học bài",            "cash"),
        SampleTx(0, 14, 12, 15, "expense", "Ăn uống",       65_000.0, "Cơm trưa cùng nhóm",        "cash"),
        SampleTx(0, 14, 15, 30, "expense", "Ăn uống",       35_000.0, "Trà sữa buổi chiều",        "cash"),
        // 1 tháng trước (4 giao dịch)
        SampleTx(1,  2,  9,  0, "income",  "Lương",     11_000_000.0, "Lương tháng trước",         "bank"),
        SampleTx(1,  7, 10,  0, "expense", "Hóa đơn",      920_000.0, "Hóa đơn sinh hoạt",         "bank"),
        SampleTx(1, 11, 18,  0, "expense", "Ăn uống",    1_450_000.0, "Chi phí ăn uống tháng",     "cash"),
        SampleTx(1, 16, 15,  0, "expense", "Mua sắm",      780_000.0, "Mua sắm cá nhân",           "bank"),
        // 2 tháng trước (2 giao dịch)
        SampleTx(2,  3,  9,  0, "income",  "Lương",     10_500_000.0, "Lương cơ bản",              "bank"),
        SampleTx(2, 13, 12,  0, "expense", "Ăn uống",    3_900_000.0, "Chi tiêu sinh hoạt",        "cash"),
        // 3 tháng trước (2 giao dịch)
        SampleTx(3,  4,  9,  0, "income",  "Thu nhập",   9_800_000.0, "Thu nhập dự án freelance",  "bank"),
        SampleTx(3, 10, 17,  0, "expense", "Di chuyển",  3_200_000.0, "Chi tiêu ăn uống & đi lại", "cash")
    )

    suspend fun setup(uid: String) {
        ensureDatabaseSeeded(uid)
    }

    /**
     * Kiểm tra cả 5 collection trên Cloud Firestore (ưu tiên đọc từ SERVER).
     * Bất kỳ collection nào đang trống sẽ được khởi tạo đầy đủ ngay lập tức.
     */
    suspend fun ensureDatabaseSeeded(uid: String): Boolean = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext false

        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(uid)
        val catCol = userRef.collection("categories")
        val walletCol = userRef.collection("wallets")
        val mbCol = userRef.collection("monthly_balances")
        val txCol = userRef.collection("transactions")

        val userSnap = getDocServerFirst(userRef)
        val catSnap = getColServerFirst(catCol)
        val walletSnap = getColServerFirst(walletCol)
        val mbSnap = getColServerFirst(mbCol)
        val txSnap = getColServerFirst(txCol)

        val needUser = !userSnap.exists()
        val needCats = catSnap.isEmpty
        val needWallets = walletSnap.isEmpty
        val needMonthlyBalances = mbSnap.isEmpty
        val needTransactions = txSnap.isEmpty

        if (!needUser && !needCats && !needWallets && !needMonthlyBalances && !needTransactions) {
            return@withContext false
        }

        val now = System.currentTimeMillis()
        val batch = db.batch()

        // 1. users/{uid}
        if (needUser) {
            val fbUser = FirebaseAuth.getInstance().currentUser
            val authEmail = fbUser?.email.orEmpty()
            val username = authEmail.substringBefore("@").ifBlank { "user_${uid.take(6)}" }
            val defaultFullName = if (username.equals("thang22ns066", ignoreCase = true)) {
                "Lưu Như Thắng"
            } else {
                username
            }
            val displayName = fbUser?.displayName?.takeIf { it.isNotBlank() } ?: defaultFullName
            val contactEmail = when {
                !authEmail.endsWith("@cashie.app") && authEmail.isNotBlank() -> authEmail
                username.equals("thang22ns066", ignoreCase = true) -> "luunhuthang@vku.udn.vn"
                else -> ""
            }

            batch.set(
                userRef,
                hashMapOf<String, Any?>(
                    "username"       to username,
                    "fullName"       to displayName,
                    "email"          to contactEmail,
                    "avatarBase64"   to null,
                    "currency"       to SessionManager.getCurrency().ifBlank { "VND" },
                    "initialBalance" to 5_000_000.0,
                    "themeColor"     to ThemeManager.getThemeColor().ifBlank { ThemeManager.DEFAULT_COLOR },
                    "language"       to ThemeManager.getLanguage().ifBlank { ThemeManager.DEFAULT_LANGUAGE },
                    "notificationOn" to true,
                    "createdAt"      to now
                )
            )
        }

        // 2. users/{uid}/categories (16 danh mục mặc định)
        val catIdByKey = mutableMapOf<Pair<String, String>, String>()
        if (needCats) {
            defaultCategories.forEach { cat ->
                val docRef = catCol.document()
                catIdByKey[cat.name to cat.type] = docRef.id
                batch.set(
                    docRef,
                    mapOf(
                        "name"      to cat.name,
                        "nameEn"    to cat.nameEn,
                        "iconEmoji" to cat.emoji,
                        "type"      to cat.type,
                        "color"     to cat.color,
                        "isDefault" to true
                    )
                )
            }
        } else {
            catSnap.documents.forEach { doc ->
                val name = doc.getString("name") ?: return@forEach
                val type = doc.getString("type") ?: return@forEach
                catIdByKey[name to type] = doc.id
            }
        }

        // 3. users/{uid}/wallets (2 ví mặc định)
        if (needWallets) {
            batch.set(
                walletCol.document("cash"),
                mapOf(
                    "name"      to "Tiền mặt",
                    "type"      to "cash",
                    "balance"   to 2_000_000.0,
                    "iconEmoji" to "💵",
                    "isDefault" to true
                )
            )
            batch.set(
                walletCol.document("bank"),
                mapOf(
                    "name"      to "Tài khoản ngân hàng",
                    "type"      to "bank",
                    "balance"   to 3_000_000.0,
                    "iconEmoji" to "🏦",
                    "isDefault" to false
                )
            )
        }

        // 4. users/{uid}/monthly_balances (tháng hiện tại & 3 tháng trước)
        if (needMonthlyBalances) {
            val baseCal = Calendar.getInstance()
            for (monthsAgo in 0..3) {
                val cal = (baseCal.clone() as Calendar).apply {
                    add(Calendar.MONTH, -monthsAgo)
                }
                val m = cal.get(Calendar.MONTH) + 1
                val y = cal.get(Calendar.YEAR)
                val docId = "${y}_${m.toString().padStart(2, '0')}"
                batch.set(
                    mbCol.document(docId),
                    mapOf(
                        "month"          to m,
                        "year"           to y,
                        "cashBalance"    to 2_000_000L,
                        "accountBalance" to 3_000_000L
                    )
                )
            }
        }

        // 5. users/{uid}/transactions (18 giao dịch mẫu trải đều 4 tháng)
        if (needTransactions) {
            val catMetaByKey = defaultCategories.associateBy { it.name to it.type }
            val baseCal = Calendar.getInstance()
            val todayDay = baseCal.get(Calendar.DAY_OF_MONTH)

            sampleTransactions.forEach { item ->
                val cal = (baseCal.clone() as Calendar).apply {
                    add(Calendar.MONTH, -item.monthsAgo)
                    val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
                    val clampedDay = if (item.monthsAgo == 0) {
                        minOf(item.dayOfMonth, todayDay, maxDay)
                    } else {
                        minOf(item.dayOfMonth, maxDay)
                    }
                    set(Calendar.DAY_OF_MONTH, clampedDay.coerceAtLeast(1))
                    set(Calendar.HOUR_OF_DAY, item.hour)
                    set(Calendar.MINUTE, item.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val meta = catMetaByKey[item.categoryName to item.type]
                val catId = catIdByKey[item.categoryName to item.type]
                val walletName = if (item.walletId == "bank") "Tài khoản ngân hàng" else "Tiền mặt"

                batch.set(
                    txCol.document(),
                    hashMapOf<String, Any?>(
                        "type"            to item.type,
                        "amount"          to item.amount,
                        "note"            to item.note,
                        "categoryId"      to catId,
                        "categoryName"    to item.categoryName,
                        "emoji"           to (meta?.emoji ?: "📝"),
                        "iconColorHex"    to (meta?.color ?: "#888888"),
                        "walletId"        to item.walletId,
                        "walletName"      to walletName,
                        "transactionDate" to cal.timeInMillis,
                        "createdAt"       to now,
                        "updatedAt"       to now
                    )
                )
            }
        }

        batch.commit().await()
        true
    }

    private suspend fun getDocServerFirst(ref: DocumentReference): DocumentSnapshot =
        runCatching { ref.get(Source.SERVER).await() }
            .getOrElse { ref.get().await() }

    private suspend fun getColServerFirst(ref: CollectionReference): QuerySnapshot =
        runCatching { ref.get(Source.SERVER).await() }
            .getOrElse { ref.get().await() }
}
