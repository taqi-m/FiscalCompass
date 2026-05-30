package com.fiscal.compass.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.fiscal.compass.data.database.dao.CategoryDao
import com.fiscal.compass.data.database.dao.ExpenseDao
import com.fiscal.compass.data.database.dao.IncomeDao
import com.fiscal.compass.data.database.dao.PersonDao
import com.fiscal.compass.data.database.dao.UserDao
import com.fiscal.compass.data.database.model.CategoryEntity
import com.fiscal.compass.data.database.model.ExpenseEntity
import com.fiscal.compass.data.database.model.IncomeEntity
import com.fiscal.compass.data.database.model.PersonEntity
import com.fiscal.compass.data.database.model.UserEntity

@Database(
    entities = [UserEntity::class, ExpenseEntity::class, IncomeEntity::class, CategoryEntity::class, PersonEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun incomeDao(): IncomeDao
    abstract fun categoryDao(): CategoryDao
    abstract fun personDao(): PersonDao
}