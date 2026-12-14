package com.simplenote.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.simplenote.app.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE deletedAt IS NULL ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE deletedAt IS NULL ORDER BY timestamp DESC")
    suspend fun getAllActiveExpensesOnce(): List<ExpenseEntity>

    @Query("SELECT COUNT(*) FROM expenses WHERE deletedAt IS NULL")
    suspend fun getActiveExpenseCount(): Int

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getExpenseById(id: String): ExpenseEntity?

    @Query("SELECT * FROM expenses WHERE isDirty = 1")
    suspend fun getDirtyExpenses(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("UPDATE expenses SET deletedAt = :deletedAt, updatedAt = :updatedAt, isDirty = 1 WHERE id = :id")
    suspend fun softDeleteExpense(id: String, deletedAt: String, updatedAt: String)

    @Query("UPDATE expenses SET deletedAt = :deletedAt, updatedAt = :updatedAt, isDirty = 1 WHERE deletedAt IS NULL")
    suspend fun softDeleteAllExpenses(deletedAt: String, updatedAt: String)

    @Query("UPDATE expenses SET updatedAt = :updatedAt, isDirty = 1 WHERE deletedAt IS NULL")
    suspend fun markAllActiveDirty(updatedAt: String)

    @Query("UPDATE expenses SET isDirty = 0 WHERE id IN (:ids)")
    suspend fun markExpensesSynced(ids: List<String>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpenseById(id: String)

    @Query("DELETE FROM expenses")
    suspend fun hardWipeAllExpenses()
}
