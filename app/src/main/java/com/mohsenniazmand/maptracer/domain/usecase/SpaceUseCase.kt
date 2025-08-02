package com.mohsenniazmand.maptracer.domain.usecase

import com.mohsenniazmand.maptracer.data.model.CommonResponse
import com.mohsenniazmand.maptracer.data.model.JoinRequest
import com.mohsenniazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsenniazmand.maptracer.data.model.PaginatedResponse
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.domain.repository.SpaceRepository
import com.mohsenniazmand.maptracer.util.ResultBody
import javax.inject.Inject

class CreateSpaceUseCase @Inject constructor(private val repository: SpaceRepository) {
    suspend operator fun invoke(
        name: String,
        password: String
    ): ResultBody<Space> {
        return repository.createSpace(name, password)
    }
}


class JoinSpaceUseCase @Inject constructor(private val repository: SpaceRepository) {
    suspend operator fun invoke(
        spaceName: String,
        password: String
    ): ResultBody<CommonResponse> {
        return repository.joinSpace(spaceName, password)
    }
}

class LeaveSpaceUseCase @Inject constructor(private val repository: SpaceRepository) {
    suspend operator fun invoke(spaceId: Int): ResultBody<CommonResponse> {
        return repository.leaveSpace(spaceId)
    }
}


class DeleteSpaceUseCase @Inject constructor(private val repository: SpaceRepository) {
    suspend operator fun invoke(spaceId: Int): ResultBody<CommonResponse> {
        return repository.deleteSpace(spaceId)
    }
}

class SearchSpaceUseCase @Inject constructor(private val repository: SpaceRepository) {
    suspend operator fun invoke(spaceName: String): ResultBody<List<Space>?> {
        return repository.searchSpace(spaceName)
    }
}


class ManageSpaceUseCase @Inject constructor(private val repository: SpaceRepository) {
    suspend operator fun invoke(
        action: String,
        userId: Int,
        spaceId: Int
    ): ResultBody<ManageUserSpaceResponse> {
        return repository.manageSpace(action, userId, spaceId)
    }
}

class GetPendingJoinRequestsUseCase @Inject constructor(private val repository: SpaceRepository) {
    suspend operator fun invoke(spaceId: Int): ResultBody<List<JoinRequest>> {
        return repository.getPendingJoinRequests(spaceId)
    }
}


class ViewSpaceUseCase @Inject constructor(private val repository: SpaceRepository) {
    suspend operator fun invoke(spaceId: Int): ResultBody<Space> {
        return repository.viewSpace(spaceId)
    }
}

class  ListSpacesUseCase @Inject constructor(private val repository: SpaceRepository){
    suspend operator fun invoke(page:Int,perPage:Int,sortBy:String,order:String):ResultBody<PaginatedResponse<Space>>{
        return  repository.listSpaces(page,perPage,sortBy,order)
    }
}

class  GetLastLocationsUseCase @Inject constructor(private val repository: SpaceRepository){
    suspend operator fun invoke(spaceId: Int):ResultBody<List<User>?>{
        return  repository.getLastLocations(spaceId)
    }
}
