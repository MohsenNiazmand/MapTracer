package com.mohsen.niazmand.maptracer.domain.usecase

import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.UploadProfileResponse
import com.mohsen.niazmand.maptracer.data.model.User
import com.mohsen.niazmand.maptracer.domain.repository.UserRepository
import com.mohsen.niazmand.maptracer.util.ResultBody
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import javax.inject.Inject

class FetchUserUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(): ResultBody<User>? {
        return repository.fetchUser()
    }
}


class UploadUserProfileUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(
        id: Int,
        picture: MultipartBody.Part
    ): ResultBody<UploadProfileResponse>? {
        return repository.uploadUserProfile(id, picture)
    }
}

class DeleteUserProfileUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(): ResultBody<CommonResponse>? {
        return repository.deleteUserProfile()
    }
}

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
    suspend operator fun invoke(): Flow<User?>? {
        return repository.getUser()
    }
}

class DeleteUserUseCase @Inject constructor(private val repository: UserRepository) {
    suspend operator fun invoke(userId: Int) {
        return repository.deleteUser(userId)
    }
}