package com.uth.cashie.model.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.uth.cashie.model.MonthlyBalance
import com.uth.cashie.model.Wallet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository quản lý Ví (wallets) và Số dư đầu tháng (monthly_balances) trên Cloud Firestore.
 */
object WalletRepository {

    private val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    private fun walletsCol(uid: String) =
        db.collection("users").document(uid).collection("wallets")

    private fun balancesCol(uid: String) =
        db.collection("users").document(uid).collection("monthly_balances")

    private fun monthDocId(month: Int, year: Int): String =
        "${year}_${month.toString().padStart(2, '0')}"

    // ── Wallets ───────────────────────────────────────────────────────────────

    suspend fun getAllWallets(uid: String = SessionManager.getCurrentUserId()): List<Wallet> =
        withContext(Dispatchers.IO) {
            if (uid.isBlank()) return@withContext emptyList()
            val snap = walletsCol(uid).get().await()
            snap.documents.map { doc ->
                Wallet(
                    id        = doc.id,
                    name      = doc.getString("name") ?: "",
                    type      = doc.getString("type") ?: "other",
                    balance   = doc.getDouble("balance") ?: 0.0,
                    iconEmoji = doc.getString("iconEmoji") ?: "💵",
                    isDefault = doc.getBoolean("isDefault") ?: false
                )
            }.sortedWith(compareByDescending<Wallet> { it.isDefault }.thenBy { it.name })
        }

    suspend fun updateDefaultCashBalance(
        uid: String = SessionManager.getCurrentUserId(),
        balance: Double
    ) = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext
        val wallets = getAllWallets(uid)
        val cashWallet = wallets.firstOrNull { it.type == "cash" }
        val docId = cashWallet?.id ?: "cash"
        walletsCol(uid).document(docId)
            .set(mapOf("balance" to balance), SetOptions.merge())
            .await()
    }

    // ── Monthly Balances ──────────────────────────────────────────────────────

    suspend fun getMonthlyBalance(
        month: Int,
        year: Int,
        uid: String = SessionManager.getCurrentUserId()
    ): MonthlyBalance? = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext null
        val snap = balancesCol(uid).document(monthDocId(month, year)).get().await()
        if (!snap.exists()) return@withContext null
        MonthlyBalance(
            month          = (snap.getLong("month") ?: month.toLong()).toInt(),
            year           = (snap.getLong("year") ?: year.toLong()).toInt(),
            cashBalance    = snap.getLong("cashBalance") ?: 0L,
            accountBalance = snap.getLong("accountBalance") ?: 0L
        )
    }

    suspend fun upsertMonthlyBalance(
        balance: MonthlyBalance,
        uid: String = SessionManager.getCurrentUserId()
    ) = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext
        val data = mapOf(
            "month"          to balance.month,
            "year"           to balance.year,
            "cashBalance"    to balance.cashBalance,
            "accountBalance" to balance.accountBalance
        )
        balancesCol(uid).document(monthDocId(balance.month, balance.year))
            .set(data, SetOptions.merge())
            .await()
    }
}
