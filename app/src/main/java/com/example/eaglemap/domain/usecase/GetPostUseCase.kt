package com.example.eaglemap.domain.usecase

import com.example.eaglemap.data.model.Post
import com.example.eaglemap.domain.repository.PostRepository
import com.example.eaglemap.util.ResultBody
import javax.inject.Inject

class GetPostsUseCase @Inject constructor(private val postRepository: PostRepository) {
    suspend operator fun invoke(): ResultBody<List<Post>> {
        return postRepository.getPosts()
    }
}