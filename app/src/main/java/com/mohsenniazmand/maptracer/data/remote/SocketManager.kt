package com.mohsenniazmand.maptracer.data.remote

import com.google.gson.Gson
import com.mohsenniazmand.maptracer.data.BASE_URL
import com.mohsenniazmand.maptracer.data.SocketEvents
import com.mohsenniazmand.maptracer.data.model.ConnectionStatus
import com.mohsenniazmand.maptracer.data.model.DeleteSpaceResponse
import com.mohsenniazmand.maptracer.data.model.ForceLogoutEvent
import com.mohsenniazmand.maptracer.data.model.LastLocation
import com.mohsenniazmand.maptracer.data.model.LeaveSpaceResponse
import com.mohsenniazmand.maptracer.data.model.ManageSpaceResponse
import com.mohsenniazmand.maptracer.data.model.NewJoinRequest
import com.mohsenniazmand.maptracer.data.model.ReceivedLocationResponse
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

    private val _forceLogoutEvent = MutableStateFlow<ForceLogoutEvent?>(null)
    val forceLogoutEvent: StateFlow<ForceLogoutEvent?> = _forceLogoutEvent.asStateFlow()

    // پرچم listenersSet باید همیشه به همراه socket=null ریست شود.
    private var listenersSet = false
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 5
    private val baseDelay = 1000L // 1 second
    private var isIntentionalDisconnect = false


    // این تابع فقط برای پاکسازی داده‌های مربوط به Session است، نه پرچم forceLogout
    fun clearSocketData() {
        _newJoinRequest.value = null
        _leaveSpaceResponse.value = null
        _deleteSpaceResponse.value = null
        _acceptMemberResponse.value = null
        _declineMemberResponse.value = null
        _removeMemberResponse.value = null
        _locationUpdates.value = null
        _activeUsers.value = emptyList()
    }

    // NEW FUNCTION START
    // این تابع برای بازنشانی کامل SocketManager برای یک جلسه جدید استفاده می‌شود.
    // این تابع باید هر زمان که یک لاگین جدید اتفاق می‌افتد (پس از دریافت توکن جدید) فراخوانی شود.
    fun resetSocketForNewSession() {
        Logger.info(message = "SocketManager: Resetting for a new session.")

        // 1. قطع کردن سوکت فعلی اگر وصل است و تمام شنونده‌ها را حذف کند
        socket?.let {
            if (it.connected()) {
                it.disconnect()
            }
            it.off() // حذف تمام شنونده‌ها از سوکت قبلی
        }

        // 2. پاکسازی تمام StateFlow ها به جز وضعیت اتصال و forceLogout
        clearSocketData()

        // 3. بازنشانی وضعیت داخلی SocketManager
        socket = null // اطمینان از null شدن نمونه سوکت برای ایجاد نمونه جدید
        listenersSet = false // اجازه می‌دهد شنونده‌ها دوباره تنظیم شوند
        reconnectAttempts = 0 // تلاش‌های اتصال مجدد را ریست می‌کند
        isIntentionalDisconnect = false // پرچم قطع عمدی را ریست می‌کند

        // 4. بازنشانی پرچم‌های مربوط به وضعیت اتصال و forceLogout
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
        _forceLogoutEvent.value =
            null // ⭐️ مهمترین قسمت: این پرچم را ریست می‌کند تا رویداد forceLogout دوباره قابل دریافت باشد

        // 5. مقداردهی اولیه مجدد سوکت
        initializeSocket()
    }
    // NEW FUNCTION END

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

                // NEW CODE START
                // این اطمینان می‌دهد که شنونده‌ها برای هر نمونه سوکت جدید فقط یک بار تنظیم شوند.
                // اگر socket به null شود و دوباره initialize شود، listenersSet باید false باشد.
                if (!listenersSet) {
                    setSocketListeners()
                    listenersSet = true
                }
                // NEW CODE END
            }
        } catch (e: URISyntaxException) {
            Logger.error(
                message = "Socket initialization error", throwable = e
            )
        }
    }

    init {
        // در یک Singleton، فراخوانی initializeSocket() در init فقط یک بار رخ می‌دهد.
        // برای سناریوی لاگین مجدد پس از forceLogout، باید resetSocketForNewSession() را فراخوانی کنید.
        // بنابراین، اینجا نیازی به initializeSocket() نیست.
        // initializeSocket() // این خط حذف شد
    }


    fun connectSocket() {
        // NEW CODE START
        // قبل از تلاش برای اتصال، از تمیز بودن وضعیت SocketManager اطمینان حاصل کنید.
        // این تابع باید در ViewModel یا Repository مربوط به لاگین/داشبورد فراخوانی شود.
        if (socket == null || !socket!!.connected()) { // فقط در صورتی که سوکت null یا قطع شده باشد، سعی در اتصال مجدد/اولیه می‌کند
            ensureSocketInitialized() // اطمینان از ایجاد نمونه سوکت اگر null است
            socket?.connect()
            _connectionStatus.update { ConnectionStatus.CONNECTING }
        }
        // NEW CODE END
    }

    // NEW CODE START
    // تابع disconnectSocket برای قطع اتصال کامل و پاکسازی منابع است.
    fun disconnectSocket() {
        Logger.info(message = "SocketManager: Disconnecting socket.")
        isIntentionalDisconnect = true // پرچم قطع عمدی را تنظیم می‌کند
        socket?.let { socketInstance ->
            if (socketInstance.connected()) {
                socketInstance.disconnect() // قطع اتصال
                Logger.info(message = "SocketManager: Socket disconnected.")
            }
            socketInstance.off() // حذف تمام شنونده‌ها
        }
        socket = null // null کردن شیء سوکت
        socketJob.cancel() // لغو تمام کوروتین‌های مرتبط با سوکت
        listenersSet = false // پرچم تنظیم شنونده‌ها را برای اتصال مجدد ریست می‌کند
        _connectionStatus.update { ConnectionStatus.DISCONNECTED } // به‌روزرسانی وضعیت اتصال
        // _forceLogoutEvent.value = false; // این خط اینجا نباشد، توسط resetSocketForNewSession کنترل می‌شود.
    }
    // NEW CODE END


    fun sendLocation(lastLocation: LastLocation?) {
        socket?.let { socket ->
            val locationData = JSONObject().apply {
                lastLocation?.let { loc ->
                    loc.latitude?.let { put("latitude", it) }
                    loc.longitude?.let { put("longitude", it) }
                    loc.timestamp?.let { put("timestamp", it) }
                    loc.currentSpeed?.let { put("currentSpeed", it) }
                }
            }
            socket.emit(SocketEvents.LOCATION_UPDATE, locationData)
        }
    }


    private fun setSocketListeners() {
        // NEW CODE START
        // همیشه شنونده‌های قبلی را حذف کنید تا از تکرار جلوگیری شود.
        socket?.off()
        // NEW CODE END

        socket?.let { socket ->
            socket.on(Socket.EVENT_CONNECT) {
                Logger.info(message = "Connected to the socket server")
                _connectionStatus.update { ConnectionStatus.CONNECTED }
                reconnectAttempts = 0
                isIntentionalDisconnect = false
                _forceLogoutEvent.value = null // بازنشانی پرچم forceLogout در صورت اتصال موفق
            }

            socket.on(Socket.EVENT_DISCONNECT) { args ->
                val reason = args[0] as? String ?: "Unknown reason"
                Logger.info(message = "Disconnected from the socket server. Reason: $reason")
                _connectionStatus.update { ConnectionStatus.DISCONNECTED }

                if (!isIntentionalDisconnect) {
                    attemptReconnect()
                } else {
                    Logger.info(message = "Disconnect was intentional, not attempting reconnect.")
                    isIntentionalDisconnect = false // ریست کردن پرچم بعد از قطع عمدی
                }
            }

            socket.on(Socket.EVENT_CONNECT_ERROR) { args ->
                Logger.error(
                    message = "Socket connection error: ${args[0]}"
                )
                if (!isIntentionalDisconnect) {
                    attemptReconnect()
                } else {
                    Logger.info(message = "Connection error after intentional disconnect, not attempting reconnect.")
                }
            }


            listenForceLogout()

            if (secureStorage.getSpaceId() != -1) {
                listenSpaceEvents()
            }


        }
    }


    fun listenSpaceEvents() {
        listenNewJoinRequest()
        listenRemoveMemberEvent()
        listenDeleteSpaceEvent()
        listenLocationUpdates()
        listenLeaveSpaceEvent()
        listenAcceptMemberEvent()
        listenDeclineMemberEvent()
    }

    fun stopSpaceEvents() {
        stopListenNewJoinRequest()
        stopListenRemoveMemberEvent()
        stopListenDeleteSpaceEvent()
        stopListenLocations()
        stopListenLeaveSpaceEvent()
        stopListenAcceptMemberEvent()
        stopListenDeclineMemberEvent()
    }


    fun stopListenLocations() {
        socket?.off(SocketEvents.LOCATION_UPDATE)
    }

    fun stopListenNewJoinRequest() {
        socket?.off(SocketEvents.NEW_JOIN_REQUEST)
    }

    fun stopListenLeaveSpaceEvent() {
        socket?.off(SocketEvents.LEAVE_SPACE_EVENT)
    }

    fun stopListenDeleteSpaceEvent() {
        socket?.off(SocketEvents.DELETE_SPACE_EVENT)
    }

    fun stopListenAcceptMemberEvent() {
        socket?.off(SocketEvents.ACCEPT_MEMBER_EVENT)
    }

    fun stopListenDeclineMemberEvent() {
        socket?.off(SocketEvents.DECLINE_MEMBER_EVENT)
    }

    fun stopListenRemoveMemberEvent() {
        socket?.off(SocketEvents.REMOVE_MEMBER_EVENT)
    }

    fun stopListenForceLogout() {
        socket?.off(SocketEvents.FORCE_LOGOUT)
    }

    private fun listenNewJoinRequest() {
        socket?.on(SocketEvents.NEW_JOIN_REQUEST) { args ->
            val response = args[0] as JSONObject
            val spaceId = response.getString("spaceId").toInt()
            val userId = response.getString("userId").toInt()
            val username = response.getString("username")
            val timestamp = response.getLong("timestamp")

            Logger.info(message = "Join request: $response")

            _newJoinRequest.update {
                NewJoinRequest(
                    spaceId = spaceId, userId = userId, username = username, timestamp = timestamp
                )
            }
        }
    }

    fun listenLocationUpdates() {
        // مطمئن شوید که شنونده قبلی برداشته می‌شود تا از تکرار جلوگیری شود.
        stopListenLocations()
        socket?.on(SocketEvents.LOCATION_UPDATE) { args ->
            val data = args[0] as JSONObject

            val userId = data.getInt("userId")
            val username = data.getString("username")
            val profilePicture = data.getString("profilePicture")
            val timestamp = data.getLong("timestamp")
            val activeUsersJsonArray = data.getJSONArray("activeUsers")
            val activeUsersList = mutableListOf<Int>()
            for (i in 0 until activeUsersJsonArray.length()) {
                activeUsersList.add(activeUsersJsonArray.getInt(i))
            }
            
            // Parse lastLocation instead of movement
            val lastLocation = try {
                if (data.has("lastLocation")) {
                    val lastLocationJson = data.getJSONObject("lastLocation")
                    Gson().fromJson(lastLocationJson.toString(), LastLocation::class.java)
                } else {
                    // Fallback for backward compatibility
                    null
                }
            } catch (e: Exception) {
                Logger.error(message = "Error parsing lastLocation data", throwable = e)
                null
            }

            _activeUsers.value = activeUsersList

            // Parse currentSpeed if available (from top level or from lastLocation)
            val currentSpeed = try {
                if (data.has("currentSpeed")) {
                    data.getDouble("currentSpeed")
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }

            Logger.info(message = "$username location update received : id:$userId - profilePic:$profilePicture - timeStamp:$timestamp - lastLocation:$lastLocation")

            _locationUpdates.value = ReceivedLocationResponse(
                userId = userId,
                userName = username,
                profilePicture = profilePicture,
                timestamp = timestamp,
                lastLocation = lastLocation,
                activeUsers = activeUsersList,
                currentSpeed = currentSpeed
            )
        }
    }


    fun listenRemoveMemberEvent() {
        socket?.on(SocketEvents.REMOVE_MEMBER_EVENT) { args ->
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
        socket?.on(SocketEvents.DELETE_SPACE_EVENT) { args ->
            val response = args[0] as JSONObject
            val spaceId = response.getString("spaceId").toInt()
            val message = response.getString("message")
            val timestamp = response.getLong("timestamp")

            Logger.info(message = "Delete space response: $response")

            _deleteSpaceResponse.update {
                DeleteSpaceResponse(
                    spaceId = spaceId, message = message, timestamp = timestamp
                )
            }
        }
    }

    fun listenLeaveSpaceEvent() {
        socket?.on(SocketEvents.LEAVE_SPACE_EVENT) { args ->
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
    }

    fun listenAcceptMemberEvent() {
        socket?.on(SocketEvents.ACCEPT_MEMBER_EVENT) { args ->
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
    }

    fun listenDeclineMemberEvent() {
        socket?.on(SocketEvents.DECLINE_MEMBER_EVENT) { args ->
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

    fun listenForceLogout() {
        socket?.on(SocketEvents.FORCE_LOGOUT) { args ->
            val response = args[0] as JSONObject
            val reason = response.getString("reason")

            Logger.info(message = "Received forceLogout event from server with reason: $reason")
            isIntentionalDisconnect = true
            _forceLogoutEvent.value = ForceLogoutEvent(reason = reason)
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
                    message = "Reconnection attempt failed", throwable = e
                )
            }
        } else {
            Logger.error(message = "Max reconnection attempts reached")
            reconnectAttempts = 0
            _connectionStatus.update { ConnectionStatus.DISCONNECTED } // اگر به حداکثر تلاش رسید، قطع شده در نظر بگیرید.
        }
    }

    fun isSocketConnected(): Boolean {
        // این تابع باید فقط وضعیت را برگرداند و نباید logic اتصال مجدد را آغاز کند.
        // logic اتصال مجدد در disconnect/connect_error و connectSocket مدیریت شود.
        return _connectionStatus.value == ConnectionStatus.CONNECTED
    }
}
