package com.fiscal.compass.data.network.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class CategoryDto(
    @get:PropertyName("categoryId") @set:PropertyName("categoryId")
    var categoryId: String = "",

    @get:PropertyName("name") @set:PropertyName("name")
    var name: String = "",

    @get:PropertyName("color") @set:PropertyName("color")
    var color: Int = 0,

    @get:PropertyName("createdAt") @set:PropertyName("createdAt")
    var createdAt: Timestamp = Timestamp.now(),

    @get:PropertyName("description") @set:PropertyName("description")
    var description: String = "",

    @get:PropertyName("expectedPersonType") @set:PropertyName("expectedPersonType")
    var expectedPersonType: String = "",

    @get:PropertyName("icon") @set:PropertyName("icon")
    var icon: String = "",

    @get:PropertyName("isExpenseCategory") @set:PropertyName("isExpenseCategory")
    var isExpenseCategory: Boolean = false,

    @get:PropertyName("lastSyncedAt") @set:PropertyName("lastSyncedAt")
    var lastSyncedAt: Timestamp? = null,

    @get:PropertyName("isDeleted") @set:PropertyName("isDeleted")
    var isDeleted: Boolean = false,

    @get:PropertyName("updatedAt") @set:PropertyName("updatedAt")
    var updatedAt: Timestamp = Timestamp.now()
)
