package com.example.eaglemap.data.model

data class Space(
    val id: Int?,
    val membersCount: Int?,
    val name: String?,
    val ownerId: Int?,
    val userSpace: UserSpace?,
    val owner: Owner?,
    val updatedAt: String?,
    val createdAt: String?,
    val members : List<SpaceMember>?
)


data class SpaceMember(
    val id:Int?,
    val username:String?,
    val email:String?,
    val userSpace: UserSpace?
)