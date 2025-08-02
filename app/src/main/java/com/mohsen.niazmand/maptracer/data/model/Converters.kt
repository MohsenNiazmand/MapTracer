package com.mohsen.niazmand.maptracer.data.model
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    @TypeConverter
    fun fromLastLocation(lastLocation: LastLocation?): String? {
        return if (lastLocation == null) null else Gson().toJson(lastLocation)
    }

    @TypeConverter
    fun toLastLocation(lastLocationString: String?): LastLocation? {
        return if (lastLocationString == null) null else Gson().fromJson(lastLocationString, object : TypeToken<LastLocation>() {}.type)
    }
}