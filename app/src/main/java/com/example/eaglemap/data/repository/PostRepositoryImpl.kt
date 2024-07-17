package com.example.eaglemap.data.repository



import com.example.eaglemap.data.model.Post
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.domain.repository.PostRepository
import retrofit2.awaitResponse
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : PostRepository {
    override suspend fun getPosts(): List<Post>? {
        return try {
            val response = apiService.getPosts().awaitResponse()
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}