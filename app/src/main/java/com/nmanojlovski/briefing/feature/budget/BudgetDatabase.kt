package com.nmanojlovski.briefing.feature.budget

import androidx.compose.ui.graphics.Color
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// ===================== Budget: data =====================
// Every deposit or withdrawal is one row in a small database on the phone (Room).
// Amounts are whole denars (MKD), stored as Long, so sums are always exact.

enum class Category(val label: String, val color: Color, val isIncome: Boolean = false) {
    // Money in
    SALARY("Salary", Color(0xFF2E9E5B), isIncome = true),
    GIFT("Gift", Color(0xFF6BBF59), isIncome = true),
    OTHER_INCOME("Other", Color(0xFF8E9AAF), isIncome = true),

    // Money out
    FOOD("Food", Color(0xFFFB8500)),
    RENT("Rent", Color(0xFF3E7CB1)),
    TRANSPORT("Transport", Color(0xFF219EBC)),
    BILLS("Bills", Color(0xFFE63946)),
    SHOPPING("Shopping", Color(0xFF9B5DE5)),
    FUN("Fun", Color(0xFFFFB703)),
    HEALTH("Health", Color(0xFF2A9D8F)),
    OTHER("Other", Color(0xFF8E9AAF)),
}

// One row of the "entries" table. Room creates the table from this class.
@Entity(tableName = "entries")
data class BudgetEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, // 0 = new; Room picks the real number
    val amount: Long,         // in denars, always positive
    val isDeposit: Boolean,   // true = money in, false = money spent
    val category: Category,   // Room saves the enum by its name, e.g. "FOOD"
    val note: String,
    val date: String          // "2026-11-27": as text it still sorts in date order
)

// The questions we ask the database. Room writes the code behind them.
@Dao
interface BudgetDao {
    // A Flow sends a new list every time the table changes, so the screen updates by itself.
    @Query("SELECT * FROM entries ORDER BY date DESC, id DESC")
    fun all(): Flow<List<BudgetEntry>>

    @Query("SELECT * FROM entries WHERE id = :id")
    suspend fun get(id: Long): BudgetEntry?

    // Upsert = insert a new row, or update the row with the same id.
    @Upsert
    suspend fun save(entry: BudgetEntry)

    @Delete
    suspend fun delete(entry: BudgetEntry)
}

// The database file ("budget.db" in the app's private storage). Hilt opens it once for the
// whole app (see di/AppModule.kt).
// version = 1: if the table ever changes, this number goes up together with a migration.
@Database(entities = [BudgetEntry::class], version = 1, exportSchema = false)
abstract class BudgetDatabase : RoomDatabase() {
    abstract fun dao(): BudgetDao
}
