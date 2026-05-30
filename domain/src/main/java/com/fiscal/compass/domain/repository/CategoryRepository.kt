package com.fiscal.compass.domain.repository

import com.fiscal.compass.domain.model.base.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    suspend fun createCategory(category: Category): Long
    suspend fun updateCategory(category: Category): Int
    suspend fun deleteCategory(category: Category): Int
    suspend fun getAllCategories(): List<Category>
    suspend fun getCategoryById(categoryId: String): Category?
    suspend fun getIncomeCategoriesWithFlow(): Flow<List<Category>>
    suspend fun getExpenseCategoriesWithFlow(): Flow<List<Category>>
    suspend fun getIncomeCategories(): List<Category>
    suspend fun getExpenseCategories(): List<Category>
    suspend fun getCategoryNameById(categoryId: String): String?
    suspend fun getCategoryByName(categoryName: String): Category?
    suspend fun getNextCategoryId(): String
    suspend fun sync(): Result<Unit>
}