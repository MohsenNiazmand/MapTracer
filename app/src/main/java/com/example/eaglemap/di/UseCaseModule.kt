//package com.example.eaglemap.di
//
//import com.example.eaglemap.domain.repository.PostRepository
//import com.example.eaglemap.domain.usecase.GetPostsUseCase
//import dagger.Module
//import dagger.Provides
//import dagger.hilt.InstallIn
//import dagger.hilt.components.SingletonComponent
//import javax.inject.Singleton
//
//@Module
//@InstallIn(SingletonComponent::class)
//object UseCaseModule {
//
//    @Provides
//    @Singleton
//    fun provideAuthUseCase(repository: PostRepository): AuthU {
//        return GetPostsUseCase(repository)
//    }
//}