package com.example.eaglemap.data.repository



import com.example.eaglemap.data.model.Post
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.domain.repository.PostRepository
import com.example.eaglemap.util.Result
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(private val apiService: ApiService) : PostRepository {
    override suspend fun getPosts(): Result<List<Post>> {
        return try {
            val response = apiService.getPosts()
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error(Exception("Failed to fetch posts"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
