package com.mohsen.niazmand.maptracer.data.model

import java.io.File


data class UploadProfileBody(val id:Int,val profilePicture: File,)
data class UploadProfileResponse (val message:String,val profilePicture:String?)