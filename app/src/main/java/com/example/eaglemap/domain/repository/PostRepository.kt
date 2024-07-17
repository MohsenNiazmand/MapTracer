package com.example.eaglemap.domain.repository

import com.example.eaglemap.data.model.Post


interface PostRepository {
    suspend fun getPosts(): List<Post>?
}