package com.example.eaglemap.data.repository

import com.example.eaglemap.data.model.CommonResponse
import com.example.eaglemap.data.model.CreateSpaceRequest
import com.example.eaglemap.data.model.JoinSpaceRequest
import com.example.eaglemap.data.model.ManageMembersBody
import com.example.eaglemap.data.model.ManageUserSpaceResponse
import com.example.eaglemap.data.model.PaginatedResponse
import com.example.eaglemap.data.model.Space
import com.example.eaglemap.data.model.User
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.domain.repository.SpaceRepository
import com.example.eaglemap.util.ErrorHandler
import com.example.eaglemap.util.ResultBody
import javax.inject.Inject

class SpaceRepositoryImpl @Inject constructor(
    private val apiService: ApiService
    ) : SpaceRepository{
    override suspend fun createSpace(name: String, password:String): ResultBody<Space> {
        return try {
            val response = apiService.createSpace(CreateSpaceRequest(name,password))
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun joinSpace(spaceName:String, password: String): ResultBody<CommonResponse> {
        return try {
            val response = apiService.joinSpace(JoinSpaceRequest(spaceName,password))
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun leaveSpace(spaceId: Int): ResultBody<CommonResponse> {
        return try {
            val response = apiService.leaveSpace(spaceId)
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun deleteSpace(spaceId: Int): ResultBody<CommonResponse> {
        return try{
            val response=apiService.deleteSpace(spaceId)
            ErrorHandler.handle(response)
        }catch (e:Throwable){
            ErrorHandler.handle(e)
        }
    }

    override suspend fun searchSpace(spaceName: String): ResultBody<List<Space>?> {
        return try {
            val response = apiService.searchSpace(spaceName)
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun manageSpace(
        action: String,
        userId: Int,
        spaceId: Int
    ): ResultBody<ManageUserSpaceResponse> {
        return try {
            val response = apiService.manageSpace(spaceId = spaceId, body = ManageMembersBody(userId=userId,action=action))
            ErrorHandler.handle(response)
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun viewSpace(spaceId: Int): ResultBody<Space> {
        return try {
            val response = apiService.viewSpace(spaceId)
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun listSpaces(
        page: Int,
        perPage: Int,
        sortBy: String,
        order: String
    ): ResultBody<PaginatedResponse<Space>> {
        return try {
            val response = apiService.getSpaces(page,perPage,sortBy,order)
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }

    override suspend fun getLastLocations(spaceId: Int): ResultBody<List<User>?> {
        return try {
            val response = apiService.getLastLocations(spaceId)
            if (response.isSuccessful && response.body() != null) {
                ResultBody.Success(response.body()!!)
            } else {
                ErrorHandler.handle(response)
            }
        } catch (e: Throwable) {
            ErrorHandler.handle(e)
        }
    }
}