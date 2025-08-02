package com.mohsen.niazmand.maptracer.data.repository

import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.CreateSpaceRequest
import com.mohsen.niazmand.maptracer.data.model.JoinRequest
import com.mohsen.niazmand.maptracer.data.model.JoinSpaceRequest
import com.mohsen.niazmand.maptracer.data.model.ManageMembersBody
import com.mohsen.niazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsen.niazmand.maptracer.data.model.PaginatedResponse
import com.mohsen.niazmand.maptracer.data.model.Space
import com.mohsen.niazmand.maptracer.data.model.User
import com.mohsen.niazmand.maptracer.data.remote.ApiService
import com.mohsen.niazmand.maptracer.domain.repository.SpaceRepository
import com.mohsen.niazmand.maptracer.util.ErrorHandler
import com.mohsen.niazmand.maptracer.util.ResultBody
import com.mohsen.niazmand.maptracer.util.SecureStorage
import javax.inject.Inject

class SpaceRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val secureStorage: SecureStorage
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
                if(response.code()==404){
                    secureStorage.saveSpaceId(-1)
                }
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

    override suspend fun getPendingJoinRequests(spaceId: Int): ResultBody<List<JoinRequest>> {
        return try {
            val response = apiService.getPendingJoinRequests(spaceId)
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