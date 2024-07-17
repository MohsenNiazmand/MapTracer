package com.example.eaglemap.domain.usecase

import com.example.eaglemap.data.model.Post
import com.example.eaglemap.domain.repository.PostRepository
import javax.inject.Inject

class GetPostsUseCase @Inject constructor(
    private val repository: PostRepository
) {
    suspend operator fun invoke(): List<Post>? {
        return repository.getPosts()
    }
}