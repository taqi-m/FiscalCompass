package com.fiscal.compass.data.repositories

import android.util.Log
import com.fiscal.compass.data.database.dao.PersonDao
import com.fiscal.compass.data.mappers.toDomain
import com.fiscal.compass.data.mappers.toFirestoreMap
import com.fiscal.compass.data.mappers.toPersonDto
import com.fiscal.compass.data.mappers.toPersonEntity
import com.fiscal.compass.data.network.RemoteUtil
import com.fiscal.compass.domain.model.base.Person
import com.fiscal.compass.domain.model.sync.SyncType
import com.fiscal.compass.domain.repository.PersonRepository
import com.fiscal.compass.domain.sync.SyncTimestampManager
import com.fiscal.compass.domain.sync.SyncTriggerProvider
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject

class PersonRepositoryImpl @Inject constructor(
    private val personDao: PersonDao,
    private val syncTriggerProvider: SyncTriggerProvider,
    private val firestore: FirebaseFirestore,
    private val timestampManager: SyncTimestampManager
) : PersonRepository {

    companion object {
        private const val TAG = "PersonRepository"
        private const val COLLECTION_NAME = "persons"
    }

    override suspend fun getPersonId(personId: String): String {
        return personId
    }

    override suspend fun getAllPersons(): Flow<List<Person>> {
        return personDao.getAllWithFlow().map { it.map { personEntity -> personEntity.toDomain() } }
    }

    override suspend fun getPersonById(personId: String): Person? {
        return personDao.getPersonById(personId)?.toDomain()
    }

    override fun getNextPersonId(): String {
        val newPersonId = RemoteUtil.generatePersonId()
        val validPersonId = RemoteUtil.ensureValidPersonId(newPersonId)
        return validPersonId
    }

    override suspend fun addPerson(person: Person): Long {
        val personEntity = person.toPersonEntity()
        val dbResult = personDao.insert(personEntity)
        syncTriggerProvider.triggerDataChangeSync()
        return dbResult
    }

    override suspend fun updatePerson(person: Person): Int {
        val currentTime = System.currentTimeMillis()
        val existingPerson = personDao.getPersonById(person.personId)
        val personEntity = person.toPersonEntity().copy(
            needsSync = true,
            isSynced = false,
            createdAt = existingPerson?.createdAt ?: currentTime,
            updatedAt = currentTime
        )

        val dbResult = personDao.update(personEntity)
        syncTriggerProvider.triggerDataChangeSync()
        return dbResult
    }

    override suspend fun deletePerson(person: Person): Long {
        val result = personDao.markAsDeleted(person.personId)
        syncTriggerProvider.triggerDataChangeSync()
        return result.toLong()
    }

    override suspend fun sync(): Result<Unit> {
        return try {

            // 1. PUSH
            val unsynced = personDao.getUnsyncedPersons()
            if (unsynced.isNotEmpty()) {
                Log.d(TAG, "Pushing ${unsynced.size} unsynced persons")
                val syncTime = System.currentTimeMillis()
                unsynced.forEach { entity ->
                    firestore.collection(COLLECTION_NAME)
                        .document(entity.personId)
                        .set(entity.toFirestoreMap(syncTime))
                        .await()
                    
                    personDao.update(entity.copy(isSynced = true, needsSync = false, lastSyncedAt = syncTime))
                }
            }

            // 2. PULL
            val lastSync = timestampManager.getLastSyncTimestamp(SyncType.PERSONS)
            val remoteChanges = firestore.collection(COLLECTION_NAME)
                .whereGreaterThan("updatedAt", Timestamp(Date(lastSync)))
                .get()
                .await()

            if (!remoteChanges.isEmpty) {
                Log.d(TAG, "Found ${remoteChanges.size()} remote person changes")
                remoteChanges.documents.forEach { doc ->
                    val dto = doc.toPersonDto()
                    val remoteEntity = dto?.toPersonEntity() ?: return@forEach

                    val localEntity = personDao.getByIdIncludeDeleted(remoteEntity.personId)

                    if (localEntity == null) {
                        personDao.insert(remoteEntity)
                    } else if (remoteEntity.updatedAt > localEntity.updatedAt) {
                        personDao.update(remoteEntity)
                    }
                }
            }

            timestampManager.updateLastSyncTimestamp(SyncType.PERSONS)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing persons", e)
            Result.failure(e)
        }
    }
}
