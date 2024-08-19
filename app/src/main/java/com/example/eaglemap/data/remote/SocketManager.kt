package com.example.eaglemap.data.remote

import android.util.Log
import com.example.eaglemap.data.BASE_URL_EMU
import com.example.eaglemap.data.TAG
import com.example.eaglemap.util.SecureStorage
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import okhttp3.OkHttpClient
import org.json.JSONObject
import java.net.URISyntaxException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketManager @Inject constructor(
    okHttpClient: OkHttpClient,
    secureStorage: SecureStorage,
    ) {

    private lateinit var socket: Socket

    // StateFlow to observe the connection status
    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    // StateFlow to observe join request results

    // StateFlow to observe join request results
    private val _newJoinRequest = MutableStateFlow<NewJoinRequest?>(null)
    val newJoinRequest: StateFlow<NewJoinRequest?> = _newJoinRequest.asStateFlow()

    private val _leaveSpaceResponse = MutableStateFlow<LeaveSpaceResponse?>(null)
    val leaveSpaceResponse: StateFlow<LeaveSpaceResponse?> = _leaveSpaceResponse.asStateFlow()

    private val _deleteSpaceResponse = MutableStateFlow<DeleteSpaceResponse?>(null)
    val deleteSpaceResponse: StateFlow<DeleteSpaceResponse?> = _deleteSpaceResponse.asStateFlow()

    private val _acceptMemberResponse = MutableStateFlow<ManageSpaceResponse?>(null)
    val acceptMemberResponse: StateFlow<ManageSpaceResponse?> = _acceptMemberResponse.asStateFlow()

    private val _declineMemberResponse = MutableStateFlow<ManageSpaceResponse?>(null)
    val declineMemberResponse: StateFlow<ManageSpaceResponse?> = _declineMemberResponse.asStateFlow()

    private val _removeMemberResponse = MutableStateFlow<ManageSpaceResponse?>(null)
    val removeMemberResponse: StateFlow<ManageSpaceResponse?> = _removeMemberResponse.asStateFlow()

    private val _locationUpdates = MutableStateFlow<ReceivedLocationResponse?>(null)
    val locationUpdates: StateFlow<ReceivedLocationResponse?> = _locationUpdates.asStateFlow()


    // Call this function to start listening for updates
    fun startListening() {
        listenForLocationUpdates()
    }

    // Call this function to stop listening (if needed)
    fun stopListening() {
        socket.off("locationUpdate")
    }

    fun clearSocketData(){
        _newJoinRequest.value=null
        _leaveSpaceResponse.value=null
        _deleteSpaceResponse.value=null
        _acceptMemberResponse.value=null
        _declineMemberResponse.value=null
        _removeMemberResponse.value=null
    }


    init {
        try {

            val opts = IO.Options()
            opts.secure = true // Set to false if not using HTTPS
            opts.reconnection = true
            opts.callFactory=okHttpClient
            opts.webSocketFactory=okHttpClient
            val bearerToken = secureStorage.getToken()
            opts.extraHeaders = mapOf(
                "authorization" to listOf("Bearer $bearerToken")
            )
            // Initialize the socket connection
            socket = IO.socket(BASE_URL_EMU,opts) // Replace with your actual server URL

            // Log the connection events
            socket.on(Socket.EVENT_CONNECT) {
                Log.d(TAG, "Socket connected")
            }

            socket.on(Socket.EVENT_DISCONNECT) {
                Log.d(TAG, "Socket disconnected")
            }

            socket.on(Socket.EVENT_CONNECT_ERROR) { args ->
                Log.e(TAG, "Socket connection error: ${args[0]}")
            }


            // Example of handling a custom event from the server
            socket.on("customEvent") { args ->
                val data = args[0] as JSONObject
                Log.d(TAG, "Received custom event with data: $data")
            }


            socket.on("newJoinRequest") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val userId = response.getString("userId").toInt()
                val username = response.getString("username")
                Log.d("SocketManager", "Join request : $response")

                _newJoinRequest.update {
                    NewJoinRequest(spaceId = spaceId, userId=userId, username = username)
                }
            }

            socket.on("leaveSpaceEvent") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val userId = response.getString("userId").toInt()
                val userName = response.getString("username")
                val message=response.getString("message")
                Log.d("SocketManager", "Leave space response: $response")

                _leaveSpaceResponse.update {
                    LeaveSpaceResponse(userId = userId, spaceId = spaceId, username = userName,message=message)
                }
            }

            socket.on("deleteSpaceEvent") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val message=response.getString("message")
                Log.d("SocketManager", "Delete space response: $response")

                _deleteSpaceResponse.update {
                    DeleteSpaceResponse(spaceId = spaceId, message = message)
                }
            }

            socket.on("acceptMemberEvent") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val spaceName = response.getString("spaceName")
                val userId = response.getString("userId").toInt()
                val userName = response.getString("username")
                val message=response.getString("message")
                Log.d("SocketManager", "Accept member response: $response")

                _acceptMemberResponse.update {
                    ManageSpaceResponse(spaceId = spaceId, userId=userId,spaceName=spaceName,userName=userName , message = message)
                }
            }

            socket.on("declineMemberEvent") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val spaceName = response.getString("spaceName")
                val userId = response.getString("userId").toInt()
                val userName = response.getString("username")
                val message=response.getString("message")
                Log.d("SocketManager", "Decline member response: $response")

                _declineMemberResponse.update {
                    ManageSpaceResponse(spaceId = spaceId, userId=userId,spaceName=spaceName,userName=userName , message = message)
                }
            }

            socket.on("removeMemberEvent") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val spaceName = response.getString("spaceName")
                val userId = response.getString("userId").toInt()
                val userName = response.getString("username")
                val message=response.getString("message")
                Log.d("SocketManager", "Remove member response: $response")

                _removeMemberResponse.update {
                    ManageSpaceResponse(spaceId = spaceId, userId=userId,spaceName=spaceName,userName=userName , message = message)
                }
            }

//            socket.on("locationUpdate") { args ->
//                val data = args[0] as JSONObject
//                val userId = data.getInt("userId")
//                val username = data.getString("username")
//                val profilePicture = data.getString("profilePicture")
//
//// Extract the nested location object
//                val locationObject = data.getJSONObject("location")
//                val latitude = locationObject.getDouble("latitude")
//                val longitude = locationObject.getDouble("longitude")
//
//                Log.d(TAG, "Received location update: User $userId - Lat: $latitude, Lng: $longitude")
//
//                // Update the location map
//                _locationUpdates.update { locations ->
//                    ReceivedLocationResponse(userId = userId, userName = username, profilePicture = profilePicture, latitude = latitude, longitude = longitude)
//                }
//            }


        } catch (e: URISyntaxException) {
            Log.e("SocketManager", "Socket initialization error: ${e.message}")
        }
    }
    fun listenForLocationUpdates() {
        socket.on("locationUpdate") { args ->
            val data = args[0] as JSONObject

            // Extract the location update details from the received JSON object
            val userId = data.getInt("userId")
            val username = data.getString("username")
            val profilePicture = data.getString("profilePicture")
            val location = data.getJSONObject("location")
            val latitude = location.getDouble("latitude")
            val longitude = location.getDouble("longitude")

            // Emit the data to ViewModel
            _locationUpdates.value = ReceivedLocationResponse(
                userId = userId,
                userName = username,
                profilePicture = profilePicture,
                latitude = latitude,
                longitude = longitude
            )
        }
    }

    fun sendLocation(latitude: Double, longitude: Double) {
        val locationData = JSONObject().apply {
            put("latitude", latitude)
            put("longitude", longitude)
        }
        socket.emit("locationUpdate", locationData)
    }

    fun connectSocket() {
        if (!socket.connected()) {
            socket.connect()
            _connectionStatus.update { ConnectionStatus.CONNECTING }
            setSocketListeners()
        }
    }

    fun disconnectSocket() {
        if (socket.connected()) {
            socket.disconnect()
            _connectionStatus.update { ConnectionStatus.DISCONNECTED }
        }
    }


    private fun setSocketListeners() {
        socket.on(Socket.EVENT_CONNECT) {
            Log.d("SocketManager", "Connected to the socket server")
            _connectionStatus.update { ConnectionStatus.CONNECTED }
        }

        socket.on(Socket.EVENT_DISCONNECT) {
            Log.d("SocketManager", "Disconnected from the socket server")
            _connectionStatus.update { ConnectionStatus.DISCONNECTED }
        }



        // Additional event listeners can be added here as needed
    }
}

data class NewJoinRequest(
    val spaceId: Int?,
    val userId: Int?,
    val username: String?
)
data class LeaveSpaceResponse(
    val userId: Int?,
    val spaceId: Int?,
    val username: String?,
    val message: String?
)

data class DeleteSpaceResponse(
    val spaceId: Int?,
    val message: String?
)


data class ManageSpaceResponse(
    val spaceId: Int?,
    val userId: Int?,
    val spaceName: String?,
    val userName: String?,
    val message: String?,
)

data class ReceivedLocationResponse(
    val userId: Int?,
    val userName: String?,
    val profilePicture: String?,
    val latitude: Double?,
    val longitude: Double?,
)

enum class ConnectionStatus {
    CONNECTED,
    CONNECTING,
    DISCONNECTED
}