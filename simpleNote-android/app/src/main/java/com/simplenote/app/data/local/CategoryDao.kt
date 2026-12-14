package com.simplenote.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.simplenote.app.data.model.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories WHERE deletedAt IS NULL ORDER BY isDefault DESC, name ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE deletedAt IS NULL ORDER BY isDefault DESC, name ASC")
    suspend fun getAllActiveCategoriesOnce(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE deletedAt IS NULL AND type = :type ORDER BY isDefault DESC, name ASC")
    fun getCategoriesByType(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getCategoryById(id: String): CategoryEntity?

    @Query("SELECT * FROM categories WHERE isDirty = 1")
    suspend fun getDirtyCategories(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories WHERE deletedAt IS NULL")
    suspend fun getCategoryCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query("UPDATE categories SET deletedAt = :deletedAt, updatedAt = :updatedAt, isDirty = 1 WHERE id = :id")
    suspend fun softDeleteCategory(id: String, deletedAt: String, updatedAt: String)

    @Query("UPDATE categories SET updatedAt = :updatedAt, isDirty = 1 WHERE deletedAt IS NULL")
    suspend fun markAllActiveDirty(updatedAt: String)

    @Query("UPDATE categories SET isDirty = 0 WHERE id IN (:ids)")
    suspend fun markCategoriesSynced(ids: List<String>)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteCategoryById(id: String)

    @Query("DELETE FROM categories")
    suspend fun hardWipeAllCategories()
}
