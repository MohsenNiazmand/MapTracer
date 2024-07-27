package com.example.eaglemap.data.repository
import com.example.eaglemap.data.dao.UserDao
import com.example.eaglemap.data.model.User
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val userDao: UserDao

) : UserRepository {
    override suspend fun insertUser(user: User) {
        userDao.insert(user)
    }

    override suspend fun updateUser(user: User) {
        userDao.update(user)
    }

    override suspend fun deleteUser(user: User) {
        userDao.delete(user)
    }

    override suspend fun getUser(): Flow<User?> {
        return userDao.getUser()
    }
}