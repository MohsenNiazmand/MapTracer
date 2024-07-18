package com.example.eaglemap.domain.usecase

import com.example.eaglemap.data.model.Post
import com.example.eaglemap.domain.repository.PostRepository
import com.example.eaglemap.util.Result
import javax.inject.Inject

class GetPostsUseCase @Inject constructor(private val postRepository: PostRepository) {
    suspend operator fun invoke(): Result<List<Post>> {
        return postRepository.getPosts()
    }
}