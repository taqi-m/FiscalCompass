package com.fiscal.compass.data.repositories

import android.util.Log
import androidx.room.withTransaction
import com.fiscal.compass.data.database.AppDatabase
import com.fiscal.compass.data.database.dao.CategoryDao
import com.fiscal.compass.data.mappers.toCategoryDto
import com.fiscal.compass.data.mappers.toCategoryEntity
import com.fiscal.compass.data.mappers.toDomain
import com.fiscal.compass.data.mappers.toDto
import com.fiscal.compass.data.mappers.toFirestoreMap
import com.fiscal.compass.domain.model.base.Category
import com.fiscal.compass.domain.model.sync.SyncType
import com.fiscal.compass.domain.repository.CategoryRepository
import com.fiscal.compass.domain.sync.SyncTimestampManager
import com.fiscal.compass.domain.sync.SyncTriggerProvider
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val localDb: AppDatabase,
    private val categoryDao: CategoryDao,
    private val syncTriggerProvider: SyncTriggerProvider,
    private val firestore: FirebaseFirestore,
    private val timestampManager: SyncTimestampManager
) : CategoryRepository {

    companion object {
        private const val TAG = "CategoryRepository"
        private const val COLLECTION_NAME = "globalCategories"
    }

    override suspend fun createCategory(category: Category): Long {
        val currentTime = System.currentTimeMillis()
        val categoryEntity = category.toCategoryEntity().copy(
            needsSync = true,
            isSynced = false,
            updatedAt = currentTime,
            createdAt = currentTime,
            lastSyncedAt = null
        )
        val dbResult = categoryDao.insert(categoryEntity)
        syncTriggerProvider.triggerDataChangeSync()
        return dbResult
    }

    override suspend fun updateCategory(category: Category): Int {
        val currentTime = System.currentTimeMillis()
        val existingCategory = categoryDao.getCategoryById(category.categoryId)

        val categoryEntity = category.toCategoryEntity().copy(
            needsSync = true,
            isSynced = false,
            updatedAt = currentTime,
            createdAt = existingCategory?.createdAt ?: currentTime,
        )

        val dbResult = categoryDao.update(categoryEntity)
        syncTriggerProvider.triggerDataChangeSync()
        return dbResult
    }

    override suspend fun deleteCategory(category: Category): Int {
        val categoryId = category.categoryId
        localDb.withTransaction {
            localDb.categoryDao().markAsDeleted(categoryId)
            localDb.expenseDao().markExpensesAsDeletedByCategory(categoryId)
            localDb.incomeDao().markIncomesAsDeletedByCategory(categoryId)
        }
        syncTriggerProvider.triggerDataChangeSync()
        return 1
    }

    override suspend fun getAllCategories(): List<Category> {
        return categoryDao.getAllCategories().map { it.toDomain() }
    }

    override suspend fun getIncomeCategoriesWithFlow(): Flow<List<Category>> {
        return categoryDao.getIncomeCategoriesFlow().map { categoryEntities ->
            categoryEntities.map { it.toDomain() }
        }
    }

    override suspend fun getExpenseCategoriesWithFlow(): Flow<List<Category>> {
        return categoryDao.getExpenseCategoriesFlow().map { categoryEntities ->
            categoryEntities.map { it.toDomain() }
        }
    }

    override suspend fun getIncomeCategories(): List<Category> {
        return categoryDao.getIncomeCategories().map { it.toDomain() }
    }

    override suspend fun getExpenseCategories(): List<Category> {
        return categoryDao.getExpenseCategories().map { it.toDomain() }
    }

    override suspend fun getCategoryNameById(categoryId: String): String? {
        return categoryDao.getCategoryById(categoryId)?.name
    }

    override suspend fun getCategoryById(categoryId: String): Category? {
        return categoryDao.getCategoryById(categoryId)?.toDomain()
    }

    override suspend fun getCategoryByName(categoryName: String): Category? {
        return categoryDao.getCategoryByName(categoryName)?.toDomain()
    }

    override suspend fun getNextCategoryId(): String {
        return "cat_${System.currentTimeMillis()}"
    }

    override suspend fun sync(): Result<Unit> {
        return try {

            pushLocalChanges()
            pullRemoteChanges()

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Sync structural error", e)
            Result.failure(e)
        }
    }

    private suspend fun pushLocalChanges() {
        val unsynced = categoryDao.getUnsyncedCategories()
        if (unsynced.isEmpty()) return

        val syncTime = System.currentTimeMillis()

        unsynced.forEach { entity ->
            val dto = entity.toDto()
            firestore.collection(COLLECTION_NAME)
                .document(entity.categoryId)
                .set(dto.toFirestoreMap(syncTime))
                .await()

            categoryDao.update(entity.copy(
                isSynced = true,
                needsSync = false,
                lastSyncedAt = syncTime
            ))
        }
    }

    private suspend fun pullRemoteChanges() {
        val lastSync = timestampManager.getLastSyncTimestamp(SyncType.CATEGORIES)

        val remoteChanges = firestore.collection(COLLECTION_NAME)
            .whereGreaterThan("updatedAt", Timestamp(Date(lastSync)))
            .get()
            .await()

        if (!remoteChanges.isEmpty) {
            remoteChanges.documents.forEach { doc ->
                val dto = doc.toCategoryDto() ?: return@forEach
                val remoteEntity = dto.toCategoryEntity()

                val localEntity = categoryDao.getCategoryByIdIncludeDeleted(remoteEntity.categoryId)
                if (localEntity == null || remoteEntity.updatedAt > localEntity.updatedAt) {
                    if (localEntity != null) {
                        categoryDao.update(remoteEntity)
                    } else {
                        categoryDao.insert(remoteEntity)
                    }
                }
            }
        }

        timestampManager.updateLastSyncTimestamp(SyncType.CATEGORIES)
    }
}
