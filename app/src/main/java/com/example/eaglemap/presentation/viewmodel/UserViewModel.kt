package com.example.eaglemap.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eaglemap.data.model.User
import com.example.eaglemap.domain.usecase.DeleteUserUseCase
import com.example.eaglemap.domain.usecase.FetchUserUseCase
import com.example.eaglemap.domain.usecase.GetUserUseCase
import com.example.eaglemap.domain.usecase.InsertUserUseCase
import com.example.eaglemap.domain.usecase.UpdateUserUseCase
import com.example.eaglemap.util.ResultBody
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlin.math.log

@HiltViewModel
class UserViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val insertUserUseCase: InsertUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase,
    private val fetchUserUseCase: FetchUserUseCase
) : ViewModel() {

    private val _user = MutableStateFlow<ResultBody<User>?>(null)
    val user: StateFlow<ResultBody<User>?> get() = _user


    init {
        viewModelScope.launch {
//            getUserUseCase()?.collect { user ->
//                _user.value = ResultBody.Success(user)
//            }
            fetchUserFromServer()
        }
    }

    fun ggetUser(){
        viewModelScope.launch {
            getUserUseCase()?.collect { user ->
                if(user!=null){
                    _user.value = ResultBody.Success(user)
                    println("${user.email}")
                }

            }
            fetchUserFromServer()
        }
    }

    fun getUser() {
        viewModelScope.launch {
           getUserUseCase()?.collect{user-> println(user.email) }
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

    fun fetchUserFromServer(){
        viewModelScope.launch {
            _user.value=ResultBody.Loading
            _user.value=fetchUserUseCase.invoke()
        }
    }
}