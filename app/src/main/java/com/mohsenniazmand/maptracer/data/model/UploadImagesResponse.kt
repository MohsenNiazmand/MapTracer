package com.mohsenniazmand.maptracer.data.model

import java.io.File


data class UploadProfileBody(val id:Int,val profilePicture: File,)
data class UploadProfileImageResponse (val message:String, val profilePicture:String?)
data class UploadSpaceImageResponse (val message:String, val imageUrl:String?)