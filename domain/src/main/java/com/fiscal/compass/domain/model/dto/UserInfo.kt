package com.fiscal.compass.domain.model.dto

data class UserInfo(
    val userName: String,
    val email: String,
    val uid: String,
    val profilePicUrl: String? = null,
)
