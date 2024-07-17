package com.example.eaglemap.data.remote



import com.example.eaglemap.data.model.Post
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("posts")
    fun getPosts(): Call<List<Post>>
}
