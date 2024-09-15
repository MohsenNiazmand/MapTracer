package com.example.eaglemap.domain.repository

import com.example.eaglemap.data.model.CommonResponse
import com.example.eaglemap.data.model.ManageUserSpaceResponse
import com.example.eaglemap.data.model.PaginatedResponse
import com.example.eaglemap.data.model.Space
import com.example.eaglemap.data.model.User
import com.example.eaglemap.util.ResultBody

interface SpaceRepository {
    suspend fun createSpace(name:String, password:String): ResultBody<Space>
    suspend fun joinSpace(spaceName:String, password:String): ResultBody<CommonResponse>
    suspend fun leaveSpace(spaceId:Int): ResultBody<CommonResponse>
    suspend fun deleteSpace(spaceId:Int): ResultBody<CommonResponse>
    suspend fun searchSpace(spaceName:String): ResultBody<List<Space>?>
    suspend fun manageSpace(action:String,userId:Int,spaceId:Int): ResultBody<ManageUserSpaceResponse>
    suspend fun viewSpace(spaceId:Int): ResultBody<Space>
    suspend fun listSpaces(page:Int,perPage:Int,sortBy:String,order:String): ResultBody<PaginatedResponse<Space>>
    suspend fun getLastLocations(spaceId: Int): ResultBody<List<User>?>
}