package com.example.eaglemap.domain.repository

import com.example.eaglemap.data.model.Post
import com.example.eaglemap.util.Result


interface PostRepository {
    suspend fun getPosts(): Result<List<Post>>
}