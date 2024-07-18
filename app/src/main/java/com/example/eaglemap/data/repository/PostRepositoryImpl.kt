package com.example.eaglemap.data.repository



import com.example.eaglemap.data.model.Post
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.domain.repository.PostRepository
import com.example.eaglemap.util.ResultBody
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(private val apiService: ApiService) : PostRepository {
    override suspend fun getPosts(): ResultBody<List<Post>> {
        return try {
            val response = apiService.getPosts()
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ResultBody.Error(Exception("Failed to fetch posts"))
            }
        } catch (e: Exception) {
            ResultBody.Error(e)
        }
    }
}
