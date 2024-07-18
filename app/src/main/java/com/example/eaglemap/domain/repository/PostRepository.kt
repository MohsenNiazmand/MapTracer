package com.example.eaglemap.domain.repository

import com.example.eaglemap.data.model.Post
import com.example.eaglemap.util.ResultBody


interface PostRepository {
    suspend fun getPosts(): ResultBody<List<Post>>
}