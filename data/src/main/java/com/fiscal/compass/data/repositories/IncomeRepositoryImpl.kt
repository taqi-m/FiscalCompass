package com.fiscal.compass.data.repositories

import android.util.Log
import com.fiscal.compass.data.database.dao.IncomeDao
import com.fiscal.compass.data.mappers.toDomain
import com.fiscal.compass.data.mappers.toEntity
import com.fiscal.compass.data.mappers.toIncomeDto
import com.fiscal.compass.data.mappers.toIncomeEntity
import com.fiscal.compass.data.mappers.toIncomeWithCategory
import com.fiscal.compass.data.mappers.toFirestoreMap
import com.fiscal.compass.data.network.RemoteUtil.ensureValidIncomeId
import com.fiscal.compass.data.network.RemoteUtil.generateIncomeId
import com.fiscal.compass.domain.interfaces.AuthService
import com.fiscal.compass.domain.model.IncomeFull
import com.fiscal.compass.domain.model.IncomeWithCategory
import com.fiscal.compass.domain.model.base.Income
import com.fiscal.compass.domain.model.sync.SyncType
import com.fiscal.compass.domain.repository.IncomeRepository
import com.fiscal.compass.domain.sync.SyncTimestampManager
import com.fiscal.compass.domain.sync.SyncTriggerProvider
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

class IncomeRepositoryImpl @Inject constructor(
    private val incomeDao: IncomeDao,
    private val syncTriggerProvider: SyncTriggerProvider,
    private val firestore: FirebaseFirestore,
    private val timestampManager: SyncTimestampManager,
    private val authService: AuthService
) : IncomeRepository {

    companion object {
        private const val TAG = "IncomeRepository"
        private const val COLLECTION_NAME = "incomes"
    }

    override suspend fun addIncome(income: Income): Long {
        val incomeEntity = income.toIncomeEntity()
        incomeDao.insert(incomeEntity)
        syncTriggerProvider.triggerDataChangeSync()
        return 0L
    }

    override suspend fun updateIncome(income: Income) {
        val existingIncome = incomeDao.getById(income.incomeId)
            ?: throw IllegalArgumentException("Income with id ${income.incomeId} not found")
        
        val updatedIncome = income.toIncomeEntity().copy(
            isDeleted = existingIncome.isDeleted,
            createdAt = existingIncome.createdAt,
            updatedAt = System.currentTimeMillis(),
            needsSync = true,
            isSynced = false
        )
        
        incomeDao.update(updatedIncome)
        syncTriggerProvider.triggerDataChangeSync()
    }

    override suspend fun deleteIncome(income: Income) {
        incomeDao.markIncomeAsDeleted(income.incomeId, System.currentTimeMillis())
        syncTriggerProvider.triggerDataChangeSync()
    }

    override suspend fun deleteIncomeById(id: String) {
        incomeDao.markIncomeAsDeleted(id, System.currentTimeMillis())
        syncTriggerProvider.triggerDataChangeSync()
    }

    override suspend fun getIncomeById(id: String): Income? {
        return incomeDao.getById(id)?.toDomain()
    }

    override suspend fun getAllIncomes(): Flow<List<Income>> {
        return incomeDao.getAll().map {
            it.map { incomeEntity ->
                incomeEntity.toDomain()
            }
        }
    }

    override suspend fun getIncomesByUser(userId: String): Flow<List<Income>> {
        return incomeDao.getAllByUser(userId).map {
            it.map { incomeEntity ->
                incomeEntity.toDomain()
            }
        }
    }


    override suspend fun getIncomesWithCategory(userId: String): Flow<List<IncomeWithCategory>> {
        return incomeDao.getIncomesWithCategory(userId).map { incomeWithCategoryDboList ->
            incomeWithCategoryDboList.map { incomeWithCategoryDbo ->
                incomeWithCategoryDbo.toIncomeWithCategory()
            }
        }
    }

    override suspend fun getSingleFullIncomeById(id: String): IncomeFull? {
        return incomeDao.getSingleFullIncome(id)?.toDomain()
    }

    override suspend fun getAllFiltered(userIds: List<String>?, personIds: List<String>?, categoryIds: List<String>?, startDate: Long?, endDate: Long?): Flow<List<Income>> {
        val finalUserIds = userIds?.takeIf { it.isNotEmpty() } ?: emptyList()
        val finalPersonIds = personIds?.takeIf { it.isNotEmpty() } ?: emptyList()
        val finalCategoryIds = categoryIds?.takeIf { it.isNotEmpty() } ?: emptyList()
        
        return incomeDao.getAllFiltered(
            userIds = finalUserIds,
            hasUserIds = finalUserIds.isNotEmpty(),
            personIds = finalPersonIds,
            hasPersonIds = finalPersonIds.isNotEmpty(),
            categoryIds = finalCategoryIds,
            hasCategoryIds = finalCategoryIds.isNotEmpty(),
            startDate = startDate,
            endDate = endDate
        ).map {
            it.map { incomeEntity ->
                incomeEntity.toDomain()
            }
        }
    }


    override suspend fun getIncomesByMonth(month: Int, year: Int): Flow<List<Income>> {
        val calendar = Calendar.getInstance()
        val startDate = calendar.apply {
            set(Calendar.MONTH, month)
            set(Calendar.YEAR, year)
            set(Calendar.DAY_OF_MONTH, 1)
        }.time.time
        val endDate = calendar.apply {
            set(Calendar.MONTH, month)
            set(Calendar.YEAR, year)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        }.time.time

        return incomeDao.getAllByDateRange(startDate, endDate).map {
            it.map { incomeEntity ->
                incomeEntity.toDomain()
            }
        }
    }

    override fun getNextIncomeId(): String {
        val newIncomeId = generateIncomeId()
        val validIncomeId = ensureValidIncomeId(newIncomeId)
        return validIncomeId
    }

    override suspend fun getSumByDateRange(userId:String?, startDate: Long, endDate: Long): Flow<Double> {
        val finalUserId = userId.takeIf { !it.isNullOrBlank() }
        return incomeDao.getSumByDateRange(finalUserId, startDate, endDate)
    }

    override suspend fun sync(): Result<Unit> {
        return try {
            val userId = authService.currentUserId ?: return Result.failure(IllegalStateException("User not logged in"))

            // 1. PUSH
            val unsynced = incomeDao.getUnsyncedIncomes(userId)
            if (unsynced.isNotEmpty()) {
                Log.d(TAG, "Pushing ${unsynced.size} unsynced incomes")
                val syncTime = System.currentTimeMillis()
                unsynced.forEach { entity ->
                    firestore.collection(COLLECTION_NAME)
                        .document(entity.incomeId)
                        .set(entity.toFirestoreMap(syncTime))
                        .await()
                    
                    incomeDao.update(entity.copy(isSynced = true, needsSync = false, lastSyncedAt = syncTime))
                }
            }

            // 2. PULL
            val lastSync = timestampManager.getLastSyncTimestamp(SyncType.INCOMES)
            val remoteChanges = firestore.collection(COLLECTION_NAME)
                .whereEqualTo("userId", userId)
                .whereGreaterThan("updatedAt", Timestamp(Date(lastSync)))
                .get()
                .await()

            if (!remoteChanges.isEmpty) {
                Log.d(TAG, "Found ${remoteChanges.size()} remote income changes")
                remoteChanges.documents.forEach { doc ->
                    val dto = doc.toIncomeDto() ?: return@forEach
                    val remoteEntity = dto.toEntity()
                    val localEntity = incomeDao.getById(remoteEntity.incomeId)
                    
                    if (localEntity == null) {
                        incomeDao.insert(remoteEntity)
                    } else if (remoteEntity.updatedAt > localEntity.updatedAt) {
                        incomeDao.update(remoteEntity)
                    }
                }
            }

            timestampManager.updateLastSyncTimestamp(SyncType.INCOMES)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing incomes", e)
            Result.failure(e)
        }
    }
}
