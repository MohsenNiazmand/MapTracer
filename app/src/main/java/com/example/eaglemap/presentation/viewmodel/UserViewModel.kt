package com.example.eaglemap.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eaglemap.data.model.User
import com.example.eaglemap.domain.usecase.DeleteUserUseCase
import com.example.eaglemap.domain.usecase.GetUserUseCase
import com.example.eaglemap.domain.usecase.InsertUserUseCase
import com.example.eaglemap.domain.usecase.UpdateUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class UserViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val insertUserUseCase: InsertUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> get() = _user


    init {
        viewModelScope.launch {
            getUserUseCase().collect { user ->
                _user.value = user
            }
        }
    }


    fun addUser(user: User) {
        viewModelScope.launch {
            insertUserUseCase(user)
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            deleteUserUseCase(user)
        }
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            updateUserUseCase(user)
        }
    }
}