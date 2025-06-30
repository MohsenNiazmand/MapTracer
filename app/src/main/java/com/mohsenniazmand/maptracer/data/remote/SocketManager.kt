package com.mohsenniazmand.maptracer.data.remote

import com.mohsenniazmand.maptracer.data.BASE_URL
import com.mohsenniazmand.maptracer.util.Logger
import com.mohsenniazmand.maptracer.util.SecureStorage
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.json.JSONObject
import java.net.URISyntaxException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketManager @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val secureStorage: SecureStorage,
) {

    private val socketJob = Job()
    private val socketScope = CoroutineScope(Dispatchers.IO + socketJob)

    private var socket: Socket? = null

    // StateFlow to observe the connection status
    private val _connectionStatus =
        MutableStateFlow<ConnectionStatus>(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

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
    val declineMemberResponse: StateFlow<ManageSpaceResponse?> =
        _declineMemberResponse.asStateFlow()

    private val _removeMemberResponse = MutableStateFlow<ManageSpaceResponse?>(null)
    val removeMemberResponse: StateFlow<ManageSpaceResponse?> = _removeMemberResponse.asStateFlow()

    private val _locationUpdates = MutableStateFlow<ReceivedLocationResponse?>(null)
    val locationUpdates: StateFlow<ReceivedLocationResponse?> = _locationUpdates.asStateFlow()

    private val _activeUsers = MutableStateFlow<List<Int>>(emptyList())
    val activeUsers: StateFlow<List<Int>> = _activeUsers.asStateFlow()

    private val _forceLogoutEvent = MutableStateFlow<Boolean>(false)
    val forceLogoutEvent: StateFlow<Boolean> = _forceLogoutEvent.asStateFlow()

    private var listenersSet = false
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 5
    private val baseDelay = 1000L // 1 second
    private var isIntentionalDisconnect = false

    // Call this function to stop listening (if needed)
    fun stopListenLocations() {
        socket?.off("locationUpdate")
    }

    fun clearSocketData() {
        _newJoinRequest.value = null
        _leaveSpaceResponse.value = null
        _deleteSpaceResponse.value = null
        _acceptMemberResponse.value = null
        _declineMemberResponse.value = null
        _removeMemberResponse.value = null
        _locationUpdates.value = null
        _activeUsers.value = emptyList()
        _forceLogoutEvent.value = false // Reset force logout flag
    }

    fun ensureSocketInitialized() {
        if (socket == null) {
            initializeSocket()
        }
    }

    fun initializeSocket() {
        try {
            val bearerToken = secureStorage.getToken()
            if (bearerToken != null) {
                val opts = IO.Options().apply {
                    secure = true
                    reconnection = true
                    callFactory = okHttpClient
                    webSocketFactory = okHttpClient
                    extraHeaders = mapOf(
                        "authorization" to listOf("Bearer $bearerToken")
                    )
                }
                socket = IO.socket(BASE_URL, opts)

                // Only set the listeners once
                if (!listenersSet) {
                    setSocketListeners()  // Call only once
                    listenersSet = true  // Update the flag
                }
            }
        } catch (e: URISyntaxException) {
            Logger.error(
                message = "Socket initialization error",
                throwable = e
            )
        }
    }

    init {
        initializeSocket()
    }

    fun listenForLocationUpdates() {
        socket?.on("locationUpdate") { args ->
            val data = args[0] as JSONObject

            // Extract the location update details from the received JSON object
            val userId = data.getInt("userId")
            val username = data.getString("username")
            val profilePicture = data.getString("profilePicture")
            val location = data.getJSONObject("location")
            val latitude = location.getDouble("latitude")
            val longitude = location.getDouble("longitude")
            val timestamp = data.getLong("timestamp")  // Get the timestamp from the response
            val activeUsersJsonArray = data.getJSONArray("activeUsers")
            val activeUsersList = mutableListOf<Int>()
            for (i in 0 until activeUsersJsonArray.length()) {
                activeUsersList.add(activeUsersJsonArray.getInt(i))
            }

            _activeUsers.value = activeUsersList

            Logger.info(message = "${username} : ${location}")

            // Emit the data to ViewModel
            _locationUpdates.value = ReceivedLocationResponse(
                userId = userId,
                userName = username,
                profilePicture = profilePicture,
                latitude = latitude,
                longitude = longitude, timestamp = timestamp
            )
        }
    }

    fun sendLocation(latitude: Double, longitude: Double) {
        socket?.let { socket ->
            val locationData = JSONObject().apply {
                put("latitude", latitude)
                put("longitude", longitude)
            }
            socket.emit("locationUpdate", locationData)
        }
    }

    fun connectSocket() {
        ensureSocketInitialized()
        socket?.let { socket ->
            if (!socket.connected()) {
                socket.connect()
                _connectionStatus.update { ConnectionStatus.CONNECTING }
            }
        }
    }

    fun disconnectSocket() {
        isIntentionalDisconnect = true
        socket?.let { socket ->
            if (socket.connected()) {
                socket.disconnect()
                _connectionStatus.update { ConnectionStatus.DISCONNECTED }
            }
        }
        socket = null // Clear the socket reference
        socketJob.cancel() // Cancel all coroutines when disconnecting
    }

    private fun setSocketListeners() {
        socket?.let { socket ->
            socket.on(Socket.EVENT_CONNECT) {
                Logger.info(message = "Connected to the socket server")
                _connectionStatus.update { ConnectionStatus.CONNECTED }
                reconnectAttempts = 0
                isIntentionalDisconnect = false
                _forceLogoutEvent.value = false // Reset force logout flag on successful connect
            }

            socket.on(Socket.EVENT_DISCONNECT) {
                Logger.info(message = "Disconnected from the socket server")
                _connectionStatus.update { ConnectionStatus.DISCONNECTED }

                if (!isIntentionalDisconnect) {
                    attemptReconnect()
                }
            }

            socket.on(Socket.EVENT_CONNECT_ERROR) { args ->
                Logger.error(
                    message = "Socket connection error: ${args[0]}"
                )
                if (!isIntentionalDisconnect) {
                    attemptReconnect()
                }
            }

            socket.on("forceLogout") { args ->
                Logger.info(message = "Received forceLogout event from server.")
                isIntentionalDisconnect = true // Treat this as an intentional disconnect to prevent auto-reconnect
                _forceLogoutEvent.value = true // Notify observers about forced logout
                socket.disconnect() // Explicitly disconnect the client from its end
            }

            listenNewJoinRequest()
            listenRemoveMemberEvent()
            listenDeleteSpaceEvent()

            socket.on("leaveSpaceEvent") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val userId = response.getString("userId").toInt()
                val userName = response.getString("username")
                val message = response.getString("message")
                val timestamp = response.getLong("timestamp")

                Logger.info(message = "Leave space response: $response")

                _leaveSpaceResponse.update {
                    LeaveSpaceResponse(
                        userId = userId,
                        spaceId = spaceId,
                        username = userName,
                        message = message,
                        timestamp = timestamp
                    )
                }
            }

            socket.on("acceptMemberEvent") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val spaceName = response.getString("spaceName")
                val userId = response.getString("userId").toInt()
                val userName = response.getString("username")
                val message = response.getString("message")
                val timestamp = response.getLong("timestamp")

                Logger.info(message = "Accept member response: $response")

                _acceptMemberResponse.update {
                    ManageSpaceResponse(
                        spaceId = spaceId,
                        userId = userId,
                        spaceName = spaceName,
                        userName = userName,
                        message = message,
                        timestamp = timestamp
                    )
                }
            }

            socket.on("declineMemberEvent") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val spaceName = response.getString("spaceName")
                val userId = response.getString("userId").toInt()
                val userName = response.getString("username")
                val message = response.getString("message")
                val timestamp = response.getLong("timestamp")

                Logger.info(message = "Decline member response: $response")

                _declineMemberResponse.update {
                    ManageSpaceResponse(
                        spaceId = spaceId,
                        userId = userId,
                        spaceName = spaceName,
                        userName = userName,
                        message = message,
                        timestamp = timestamp
                    )
                }
            }
        }
    }

    private fun listenNewJoinRequest() {
        socket?.on("newJoinRequest") { args ->
            val response = args[0] as JSONObject
            val spaceId = response.getString("spaceId").toInt()
            val userId = response.getString("userId").toInt()
            val username = response.getString("username")
            val timestamp = response.getLong("timestamp")

            Logger.info(message = "Join request: $response")

            _newJoinRequest.update {
                NewJoinRequest(
                    spaceId = spaceId,
                    userId = userId,
                    username = username,
                    timestamp = timestamp
                )
            }
        }
    }

    fun stopListenNewJoinRequest() {
        socket?.off("newJoinRequest")
    }

    fun listenRemoveMemberEvent() {
        socket?.on("removeMemberEvent") { args ->
            val response = args[0] as JSONObject
            val spaceId = response.getString("spaceId").toInt()
            val spaceName = response.getString("spaceName")
            val userId = response.getString("userId").toInt()
            val userName = response.getString("username")
            val message = response.getString("message")
            val timestamp = response.getLong("timestamp")

            Logger.info(message = "Remove member response: $response")

            _removeMemberResponse.update {
                ManageSpaceResponse(
                    spaceId = spaceId,
                    userId = userId,
                    spaceName = spaceName,
                    userName = userName,
                    message = message,
                    timestamp = timestamp
                )
            }
        }
    }

    fun listenDeleteSpaceEvent() {
        socket?.on("deleteSpaceEvent") { args ->
            val response = args[0] as JSONObject
            val spaceId = response.getString("spaceId").toInt()
            val message = response.getString("message")
            val timestamp = response.getLong("timestamp")

            Logger.info(message = "Delete space response: $response")

            _deleteSpaceResponse.update {
                DeleteSpaceResponse(
                    spaceId = spaceId,
                    message = message,
                    timestamp = timestamp
                )
            }
        }
    }

    private fun attemptReconnect() {
        if (reconnectAttempts < maxReconnectAttempts) {
            val delay = baseDelay * (1 shl reconnectAttempts) // Exponential backoff
            reconnectAttempts++

            try {
                socketScope.launch {
                    delay(delay)
                    socket?.connect()
                    _connectionStatus.update { ConnectionStatus.CONNECTING }
                    Logger.info(message = "Attempting to reconnect (attempt $reconnectAttempts)")
                }
            } catch (e: Exception) {
                Logger.error(
                    message = "Reconnection attempt failed",
                    throwable = e
                )
            }
        } else {
            Logger.error(message = "Max reconnection attempts reached")
            reconnectAttempts = 0
        }
    }

    fun isSocketConnected(): Boolean {
        ensureSocketInitialized()
        return when (_connectionStatus.value) {
            ConnectionStatus.CONNECTED -> true
            ConnectionStatus.CONNECTING -> false
            ConnectionStatus.DISCONNECTED -> {
                attemptReconnect()
                false
            }
        }
    }
}

data class NewJoinRequest(
    val spaceId: Int?,
    val userId: Int?,
    val username: String?,
    val timestamp: Long?
)

data class LeaveSpaceResponse(
    val userId: Int?,
    val spaceId: Int?,
    val username: String?,
    val message: String?,
    val timestamp: Long?
)

data class DeleteSpaceResponse(
    val spaceId: Int?,
    val message: String?,
    val timestamp: Long?
)

data class ManageSpaceResponse(
    val spaceId: Int?,
    val userId: Int?,
    val spaceName: String?,
    val userName: String?,
    val message: String?,
    val timestamp: Long?
)

data class ReceivedLocationResponse(
    val userId: Int?,
    val userName: String?,
    val profilePicture: String?,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long?
)

enum class ConnectionStatus {
    CONNECTED,
    CONNECTING,
    DISCONNECTED
}