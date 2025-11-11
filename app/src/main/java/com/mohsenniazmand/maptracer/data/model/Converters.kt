package com.mohsenniazmand.maptracer.data.model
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

    @TypeConverter
    fun fromMovementSessionList(sessions: List<MovementSession>?): String? {
        return if (sessions == null) null else Gson().toJson(sessions)
    }

    @TypeConverter
    fun toMovementSessionList(sessionsString: String?): List<MovementSession>? {
        return if (sessionsString == null) null else Gson().fromJson(sessionsString, object : TypeToken<List<MovementSession>>() {}.type)
    }

    @TypeConverter
    fun fromMovementSession(session: MovementSession?): String? {
        return if (session == null) null else Gson().toJson(session)
    }

    @TypeConverter
    fun toMovementSession(sessionString: String?): MovementSession? {
        return if (sessionString == null) null else Gson().fromJson(sessionString, MovementSession::class.java)
    }
}