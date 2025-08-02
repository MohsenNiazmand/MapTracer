package com.mohsen.niazmand.maptracer.data.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable
import java.util.Date

data class AppVersion(
    @SerializedName("version")
    val version: String,
    
    @SerializedName("versionCode")
    val versionCode: Int,
    
    @SerializedName("title")
    val title: String,
    
    @SerializedName("description")
    val description: String?,
    
    @SerializedName("force")
    val force: Boolean,
    
    @SerializedName("packageName")
    val packageName: String,
    
    @SerializedName("downloadLink")
    val downloadLink: String,
    
    @SerializedName("fileSize")
    val fileSize: String?,
    
    @SerializedName("releaseDate")
    val releaseDate: Date?
) : Serializable 