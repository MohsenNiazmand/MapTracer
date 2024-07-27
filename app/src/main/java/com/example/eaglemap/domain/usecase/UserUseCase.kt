package com.example.eaglemap.domain.usecase

import com.example.eaglemap.data.model.User
import com.example.eaglemap.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class InsertUserUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(user: User) {
        return repository.insertUser(user)
    }
}

class UpdateUserUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(user: User) {
        return repository.updateUser(user)
    }
}

class GetUserUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(): Flow<User?> {
        return repository.getUser()
    }
}

class DeleteUserUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(user: User) {
        return repository.deleteUser(user)
    }
}