package com.uth.cashie.model.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.uth.cashie.model.Transaction
import com.uth.cashie.model.TransactionGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

/**
 * Repository trung tâm cho Giao dịch trên Cloud Firestore:
 *   users/{uid}/transactions/{transactionId}
 *
 * Dùng truy vấn 1 trường (single-field) và sắp xếp phía client nên KHÔNG cần tạo
 * composite index thủ công trên Firebase Console.
 */
object TransactionRepository {

    private val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    private fun uid(): String = SessionManager.getCurrentUserId()

    private fun txCol(userId: String) =
        db.collection("users").document(userId).collection("transactions")

    // ─────────────────────────────────────────────────────────────────────────
    // CRUD operations
    // ─────────────────────────────────────────────────────────────────────────

    suspend fun getAll(): List<Transaction> = withContext(Dispatchers.IO) {
        val userId = uid()
        if (userId.isBlank()) return@withContext emptyList()
        txCol(userId).get().await()
            .documents
            .mapNotNull { it.toTransaction() }
            .sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.time })
    }

    suspend fun getById(id: String): Transaction? = withContext(Dispatchers.IO) {
        val userId = uid()
        if (userId.isBlank() || id.isBlank()) return@withContext null
        val snap = txCol(userId).document(id).get().await()
        if (!snap.exists()) null else snap.toTransaction()
    }

    suspend fun getByDateRange(startMs: Long, endMs: Long): List<Transaction> =
        withContext(Dispatchers.IO) {
            val userId = uid()
            if (userId.isBlank()) return@withContext emptyList()
            txCol(userId)
                .whereGreaterThanOrEqualTo("transactionDate", startMs)
                .whereLessThanOrEqualTo("transactionDate", endMs)
                .get()
                .await()
                .documents
                .mapNotNull { it.toTransaction() }
                .sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.time })
        }

    suspend fun getByMonth(month: Int, year: Int): List<Transaction> {
        val (startMs, endMs) = monthRangeMillis(month, year)
        return getByDateRange(startMs, endMs)
    }

    suspend fun getByYear(year: Int): List<Transaction> {
        val cal = Calendar.getInstance()
        cal.set(year, 0, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startMs = cal.timeInMillis

        cal.set(year, 11, 31, 23, 59, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val endMs = cal.timeInMillis

        return getByDateRange(startMs, endMs)
    }

    suspend fun getNetByWalletInMonth(walletId: String, month: Int, year: Int): Long {
        val txs = getByMonth(month, year)
        return txs.filter { it.walletId == walletId }.sumOf { it.amount }
    }

    suspend fun add(transaction: Transaction): Transaction = withContext(Dispatchers.IO) {
        val userId = uid()
        if (userId.isBlank()) throw IllegalStateException("Chưa đăng nhập")

        val typeStr = if (transaction.isIncome) "income" else "expense"
        val resolvedCatId = transaction.categoryId ?: CategoryRepository
            .getCategoriesByType(userId, typeStr)
            .find { it.name == transaction.category }?.id

        val data = transaction.toFirestoreMap(resolvedCatId, isUpdate = false)
        val docRef = txCol(userId).add(data).await()
        transaction.copy(id = docRef.id, categoryId = resolvedCatId)
    }

    suspend fun update(transaction: Transaction) = withContext(Dispatchers.IO) {
        val userId = uid()
        if (userId.isBlank() || transaction.id.isBlank()) return@withContext

        val typeStr = if (transaction.isIncome) "income" else "expense"
        val resolvedCatId = transaction.categoryId ?: CategoryRepository
            .getCategoriesByType(userId, typeStr)
            .find { it.name == transaction.category }?.id

        val data = transaction.toFirestoreMap(resolvedCatId, isUpdate = true)
        txCol(userId).document(transaction.id).set(data, SetOptions.merge()).await()
    }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) {
        val userId = uid()
        if (userId.isBlank() || id.isBlank()) return@withContext
        txCol(userId).document(id).delete().await()
    }

    suspend fun getByCategory(categoryId: String, categoryName: String = ""): List<Transaction> =
        withContext(Dispatchers.IO) {
            val userId = uid()
            if (userId.isBlank()) return@withContext emptyList()
            val byId = if (categoryId.isNotBlank()) {
                txCol(userId)
                    .whereEqualTo("categoryId", categoryId)
                    .get()
                    .await()
                    .documents
                    .mapNotNull { it.toTransaction() }
            } else emptyList()

            val result = if (byId.isNotEmpty() || categoryName.isBlank()) {
                byId
            } else {
                txCol(userId)
                    .whereEqualTo("categoryName", categoryName)
                    .get()
                    .await()
                    .documents
                    .mapNotNull { it.toTransaction() }
            }
            result.sortedWith(compareByDescending<Transaction> { it.date }.thenByDescending { it.time })
        }

    // ─────────────────────────────────────────────────────────────────────────
    // Grouping & Date helpers
    // ─────────────────────────────────────────────────────────────────────────

    fun monthRangeMillis(month: Int, year: Int): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(year, month - 1, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val startMs = cal.timeInMillis

        cal.set(year, month - 1, cal.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val endMs = cal.timeInMillis
        return startMs to endMs
    }

    fun getGroupedByDate(transactions: List<Transaction>): List<TransactionGroup> =
        transactions
            .groupBy { it.date }
            .entries
            .sortedByDescending { it.key }
            .map { (_, txList) ->
                val net = txList.sumOf { it.amount }
                val parts = txList.first().date.split("-")
                val label = if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}"
                            else txList.first().date
                TransactionGroup(
                    dateLabel    = label,
                    dayNet       = net,
                    transactions = txList.sortedByDescending { it.time }
                )
            }

    // ─────────────────────────────────────────────────────────────────────────
    // Mapper: Firestore Document <-> Model
    // ─────────────────────────────────────────────────────────────────────────

    private fun DocumentSnapshot.toTransaction(): Transaction? {
        val type = getString("type") ?: return null
        val rawAmount = getDouble("amount")?.toLong() ?: getLong("amount") ?: 0L
        val dateMs = getLong("transactionDate") ?: System.currentTimeMillis()
        val cal = Calendar.getInstance().apply { timeInMillis = dateMs }
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(cal.time)
        val isIncome = type == "income"

        return Transaction(
            id           = id,
            title        = getString("note") ?: "",
            category     = getString("categoryName") ?: "Khác",
            emoji        = getString("emoji") ?: "📝",
            iconColorHex = getString("iconColorHex") ?: "#888888",
            amount       = if (isIncome) abs(rawAmount) else -abs(rawAmount),
            isIncome     = isIncome,
            time         = timeStr,
            date         = dateStr,
            walletId     = getString("walletId"),
            walletName   = getString("walletName"),
            categoryId   = getString("categoryId")
        )
    }

    private fun Transaction.toFirestoreMap(
        resolvedCategoryId: String?,
        isUpdate: Boolean
    ): Map<String, Any?> {
        val now = System.currentTimeMillis()
        val map = mutableMapOf<String, Any?>(
            "type"            to if (isIncome) "income" else "expense",
            "amount"          to abs(amount).toDouble(),
            "note"            to title,
            "categoryId"      to resolvedCategoryId,
            "categoryName"    to category,
            "emoji"           to emoji,
            "iconColorHex"    to iconColorHex,
            "walletId"        to walletId,
            "walletName"      to walletName,
            "transactionDate" to parseDateToMillis(date, time),
            "updatedAt"       to now
        )
        if (!isUpdate) {
            map["createdAt"] = now
        }
        return map
    }

    private fun parseDateToMillis(dateStr: String, timeStr: String): Long {
        val fullStr = "$dateStr $timeStr"
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return runCatching { fmt.parse(fullStr)?.time }.getOrNull() ?: System.currentTimeMillis()
    }
}
