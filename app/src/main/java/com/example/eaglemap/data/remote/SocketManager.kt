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

    private val _joinRequestResponse = MutableStateFlow<JoinRequestResponse?>(null)
    val joinRequestResponse: StateFlow<JoinRequestResponse?> = _joinRequestResponse.asStateFlow()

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
                Log.d("SocketManager", "Join request response: $response")

                _newJoinRequest.update {
                    NewJoinRequest(spaceId = spaceId, userId=userId, username = username)
                }
            }

            socket.on("joinRequestResponse") { args ->
                val response = args[0] as JSONObject
                val spaceId = response.getString("spaceId").toInt()
                val spaceName = response.getString("spaceName")
                val action = response.getString("action")
                Log.d("SocketManager", "Join request response: $response")

                _joinRequestResponse.update {
                    JoinRequestResponse(spaceId = spaceId, spaceName=spaceName, action = action)
                }
            }

        } catch (e: URISyntaxException) {
            Log.e("SocketManager", "Socket initialization error: ${e.message}")
        }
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

data class JoinRequestResponse(
    val spaceId: Int?,
    val spaceName: String?,
    val action: String?
)

enum class ConnectionStatus {
    CONNECTED,
    CONNECTING,
    DISCONNECTED
}