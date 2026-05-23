package com.fiscal.compass.presentation.screens.users.createuser

sealed class CreateUserEvent {
    data class NameChanged(val name: String) : CreateUserEvent()
    data class EmailChanged(val email: String) : CreateUserEvent()
    data class PasswordChanged(val password: String) : CreateUserEvent()
    data class ConfirmPasswordChanged(val confirmPassword: String) : CreateUserEvent()
    object CreateUserClicked : CreateUserEvent()
    object ClearError : CreateUserEvent()
    object NavigateBack : CreateUserEvent()
}

