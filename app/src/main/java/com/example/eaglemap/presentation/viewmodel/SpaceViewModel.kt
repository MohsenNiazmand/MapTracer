package com.example.eaglemap.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.eaglemap.domain.usecase.CreateSpaceUseCase
import com.example.eaglemap.domain.usecase.DeleteSpaceUseCase
import com.example.eaglemap.domain.usecase.JoinSpaceUseCase
import com.example.eaglemap.domain.usecase.LeaveSpaceUseCase
import com.example.eaglemap.domain.usecase.ManageSpaceUseCase
import com.example.eaglemap.domain.usecase.SearchSpaceUseCase
import com.example.eaglemap.domain.usecase.ViewSpaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SpaceViewModel @Inject constructor(
    private val createSpaceUseCase: CreateSpaceUseCase,
    private val  joinSpaceUseCase: JoinSpaceUseCase,
    private val leaveSpaceUseCase: LeaveSpaceUseCase,
    private val deleteSpaceUseCase: DeleteSpaceUseCase,
    private val searchSpaceUseCase: SearchSpaceUseCase,
    private val manageSpaceUseCase: ManageSpaceUseCase,
    private val viewSpaceUseCase: ViewSpaceUseCase
) : ViewModel() {
}