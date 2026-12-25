package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        DebtEntity::class,
        RecurringBillEntity::class,
        SavingsGoalEntity::class,
        JournalEntryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HisabDatabase : RoomDatabase() {
    abstract fun hisabDao(): HisabDao

    companion object {
        @Volatile
        private var INSTANCE: HisabDatabase? = null

        fun getInstance(context: Context): HisabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HisabDatabase::class.java,
                    "hisab_offline_ledger.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object DefaultSeedData {
    fun defaultCategories(): List<CategoryEntity> = listOf(
        // Expense categories
        CategoryEntity("cat_food", "Food & Dining", "খাবার", "EXPENSE", "restaurant", 0xFFB34737, isFavorite = true),
        CategoryEntity("cat_groceries", "Bazaar & Groceries", "বাজার", "EXPENSE", "shopping_basket", 0xFF52796F, isFavorite = true),
        CategoryEntity("cat_transport", "Transport", "যাতায়াত", "EXPENSE", "directions_bus", 0xFF2E5B70, isFavorite = true),
        CategoryEntity("cat_rent", "Home & Rent", "বাড়ি ভাড়া", "EXPENSE", "home", 0xFF6B5344, isFavorite = true),
        CategoryEntity("cat_bills", "Utilities & Bills", "ইউটিলিটি বিল", "EXPENSE", "bolt", 0xFFC6923A, isFavorite = true),
        CategoryEntity("cat_mobile", "Mobile & Internet", "মোবাইল ও ইন্টারনেট", "EXPENSE", "wifi", 0xFF3E6B7B),
        CategoryEntity("cat_health", "Health & Medicine", "স্বাস্থ্য ও ওষুধ", "EXPENSE", "local_hospital", 0xFFA23E48),
        CategoryEntity("cat_education", "Education", "শিক্ষা", "EXPENSE", "school", 0xFF3B5998),
        CategoryEntity("cat_shopping", "Shopping", "কেনাকাটা", "EXPENSE", "shopping_bag", 0xFF8C536A),
        CategoryEntity("cat_family", "Family", "পরিবার", "EXPENSE", "family_restroom", 0xFF5D6E5E),
        CategoryEntity("cat_entertainment", "Leisure", "বিনোদন", "EXPENSE", "movie", 0xFF7B5EA7),
        CategoryEntity("cat_other_expense", "Other Expense", "অন্যান্য খরচ", "EXPENSE", "more_horiz", 0xFF6A706B),
        // Income categories
        CategoryEntity("cat_salary", "Salary", "বেতন", "INCOME", "payments", 0xFF1B6B46, isFavorite = true),
        CategoryEntity("cat_business", "Business", "ব্যবসা", "INCOME", "storefront", 0xFF2D6A4F, isFavorite = true),
        CategoryEntity("cat_freelance", "Freelance", "ফ্রিল্যান্স", "INCOME", "laptop", 0xFF2E6F65),
        CategoryEntity("cat_gift", "Gift & Bonus", "উপহার ও বোনাস", "INCOME", "card_giftcard", 0xFFC6923A),
        CategoryEntity("cat_other_income", "Other Income", "অন্যান্য আয়", "INCOME", "savings", 0xFF4F7D63),
    )

    fun defaultAccounts(currency: String = "BDT", primaryType: String = "CASH"): List<AccountEntity> {
        val now = System.currentTimeMillis()
        val accounts = mutableListOf(
            AccountEntity("acc_cash", "Cash", "CASH", currency, openingBalanceMinor = 0L, createdAtMillis = now),
            AccountEntity("acc_bkash", "bKash", "BKASH", currency, openingBalanceMinor = 0L, createdAtMillis = now + 1),
            AccountEntity("acc_nagad", "Nagad", "NAGAD", currency, openingBalanceMinor = 0L, createdAtMillis = now + 2),
            AccountEntity("acc_bank", "Bank", "BANK", currency, openingBalanceMinor = 0L, createdAtMillis = now + 3),
        )
        if (primaryType == "ROCKET") {
            accounts.add(AccountEntity("acc_rocket", "Rocket", "ROCKET", currency, openingBalanceMinor = 0L, createdAtMillis = now + 4))
        }
        return accounts
    }
}
