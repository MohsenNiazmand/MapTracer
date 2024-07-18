package com.example.eaglemap.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eaglemap.data.model.Post
import com.example.eaglemap.domain.usecase.GetPostsUseCase
import com.example.eaglemap.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostViewModel @Inject constructor(private val getPostsUseCase: GetPostsUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow<Result<List<Post>>>(Result.Loading)
    val uiState: StateFlow<Result<List<Post>>> = _uiState

    init {
        fetchPosts()
    }

    private fun fetchPosts() {
        viewModelScope.launch {
            _uiState.value = Result.Loading
            _uiState.value = getPostsUseCase()
        }
    }
}