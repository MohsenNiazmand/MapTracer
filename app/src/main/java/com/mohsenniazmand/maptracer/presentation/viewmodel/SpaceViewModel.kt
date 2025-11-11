package com.mohsenniazmand.maptracer.presentation.viewmodel

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.CommonResponse
import com.mohsenniazmand.maptracer.data.model.ConnectionStatus
import com.mohsenniazmand.maptracer.data.model.DeleteSpaceResponse
import com.mohsenniazmand.maptracer.data.model.ForceLogoutEvent
import com.mohsenniazmand.maptracer.data.model.GetSessionsResponse
import com.mohsenniazmand.maptracer.data.model.JoinRequest
import com.mohsenniazmand.maptracer.data.model.LeaveSpaceResponse
import com.mohsenniazmand.maptracer.data.model.ManageSpaceResponse
import com.mohsenniazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsenniazmand.maptracer.data.model.MovementSession
import com.mohsenniazmand.maptracer.data.model.NewJoinRequest
import com.mohsenniazmand.maptracer.data.model.PaginatedResponse
import com.mohsenniazmand.maptracer.data.model.ReceivedLocationResponse
import com.mohsenniazmand.maptracer.data.model.Space
import com.mohsenniazmand.maptracer.data.model.SyncSessionsResponse
import com.mohsenniazmand.maptracer.data.model.UploadSpaceImageResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.data.remote.SocketManager
import com.mohsenniazmand.maptracer.domain.usecase.CreateSpaceUseCase
import com.mohsenniazmand.maptracer.domain.usecase.DeleteAllSessionsUseCase
import com.mohsenniazmand.maptracer.domain.usecase.DeleteSpaceImageUseCase
import com.mohsenniazmand.maptracer.domain.usecase.DeleteSpaceUseCase
import com.mohsenniazmand.maptracer.domain.usecase.GetLastLocationsUseCase
import com.mohsenniazmand.maptracer.domain.usecase.GetMySessionsUseCase
import com.mohsenniazmand.maptracer.domain.usecase.GetPendingJoinRequestsUseCase
import com.mohsenniazmand.maptracer.domain.usecase.GetTokenUseCase
import com.mohsenniazmand.maptracer.domain.usecase.GetUserSessionsUseCase
import com.mohsenniazmand.maptracer.domain.usecase.JoinSpaceUseCase
import com.mohsenniazmand.maptracer.domain.usecase.LeaveSpaceUseCase
import com.mohsenniazmand.maptracer.domain.usecase.ListSpacesUseCase
import com.mohsenniazmand.maptracer.domain.usecase.ManageSpaceUseCase
import com.mohsenniazmand.maptracer.domain.usecase.SearchSpaceUseCase
import com.mohsenniazmand.maptracer.domain.usecase.SyncSessionsUseCase
import com.mohsenniazmand.maptracer.domain.usecase.UploadSpaceImageUseCase
import com.mohsenniazmand.maptracer.domain.usecase.ViewSpaceUseCase
import com.mohsenniazmand.maptracer.service.ForegroundService
import com.mohsenniazmand.maptracer.util.ImageHelper
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.SecureStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import javax.inject.Inject

@SuppressLint("SuspiciousIndentation")
@HiltViewModel
class SpaceViewModel @Inject constructor(
    private val createSpaceUseCase: CreateSpaceUseCase,
    private val joinSpaceUseCase: JoinSpaceUseCase,
    private val leaveSpaceUseCase: LeaveSpaceUseCase,
    private val deleteSpaceUseCase: DeleteSpaceUseCase,
    private val searchSpaceUseCase: SearchSpaceUseCase,
    private val manageSpaceUseCase: ManageSpaceUseCase,
    private val viewSpaceUseCase: ViewSpaceUseCase,
    private val listSpacesUseCase: ListSpacesUseCase, // write codes for implement this, suitable codes for paginate and show spaces in ui
    private val getLastLocationsUseCase: GetLastLocationsUseCase,
    private val getPendingJoinRequestsUseCase: GetPendingJoinRequestsUseCase,
    private val getMySessionsUseCase: GetMySessionsUseCase,
    private val getUserSessionsUseCase: GetUserSessionsUseCase,
    private val syncSessionsUseCase: SyncSessionsUseCase,
    private val deleteAllSessionsUseCase: DeleteAllSessionsUseCase,
    private val uploadSpaceImageUseCase: UploadSpaceImageUseCase,
    private val deleteSpaceImageUseCase: DeleteSpaceImageUseCase,
    private val getToken: GetTokenUseCase,
    private val socketManager: SocketManager,
    val secureStorage: SecureStorage,
    private val application: Application,
    private val imageHelper: ImageHelper
) : ViewModel() {


    private val _createState = MutableStateFlow<ResultBody<Space>?>(null)
    val createState: StateFlow<ResultBody<Space>?> get() = _createState

    private val _joinState = MutableStateFlow<ResultBody<CommonResponse>?>(null)
    val joinState: StateFlow<ResultBody<CommonResponse>?> get() = _joinState

    private val _leaveState = MutableStateFlow<ResultBody<CommonResponse>?>(null)
    val leaveState: StateFlow<ResultBody<CommonResponse>?> get() = _leaveState

    private val _deleteState = MutableStateFlow<ResultBody<CommonResponse>?>(null)
    val deleteState: StateFlow<ResultBody<CommonResponse>?> get() = _deleteState

    private val _searchState = MutableStateFlow<ResultBody<List<Space>?>?>(null)
    val searchState: StateFlow<ResultBody<List<Space>?>?> get() = _searchState

    private val _manageState = MutableStateFlow<ResultBody<ManageUserSpaceResponse>?>(null)
    val manageState: StateFlow<ResultBody<ManageUserSpaceResponse>?> get() = _manageState

    private val _spaceInfoState = MutableStateFlow<ResultBody<Space>?>(null)
    val spaceInfoState: StateFlow<ResultBody<Space>?> get() = _spaceInfoState

    private val _spaceId = MutableStateFlow<Int>(-1)
    val spaceId: StateFlow<Int> get() = _spaceId


    private val _spacesListState = MutableStateFlow<ResultBody<PaginatedResponse<Space>>?>(null)
    val spacesListState: StateFlow<ResultBody<PaginatedResponse<Space>>?> get() = _spacesListState
    var currentPage: Int = 1

    private val _mySessionsState = MutableStateFlow<ResultBody<GetSessionsResponse>?>(null)
    val mySessionsState: StateFlow<ResultBody<GetSessionsResponse>?> get() = _mySessionsState

    private val _userSessionsState = MutableStateFlow<ResultBody<GetSessionsResponse>?>(null)
    val userSessionsState: StateFlow<ResultBody<GetSessionsResponse>?> get() = _userSessionsState

    private val _syncSessionsState = MutableStateFlow<ResultBody<SyncSessionsResponse>?>(null)
    val syncSessionsState: StateFlow<ResultBody<SyncSessionsResponse>?> get() = _syncSessionsState


    val ownerId: Int? get() = (spaceInfoState.value as? ResultBody.Success<Space>)?.data?.ownerId

    val connectionStatus: StateFlow<ConnectionStatus> = socketManager.connectionStatus
    val newJoinRequest: StateFlow<NewJoinRequest?> = socketManager.newJoinRequest
    val leaveSpaceResponse: StateFlow<LeaveSpaceResponse?> = socketManager.leaveSpaceResponse
    var deleteSpaceResponse: StateFlow<DeleteSpaceResponse?> = socketManager.deleteSpaceResponse
    var acceptMemberResponse: StateFlow<ManageSpaceResponse?> = socketManager.acceptMemberResponse
    var declineMemberResponse: StateFlow<ManageSpaceResponse?> = socketManager.declineMemberResponse
    var removeMemberResponse: StateFlow<ManageSpaceResponse?> = socketManager.removeMemberResponse
    var activeUsers: StateFlow<List<Int>?> = socketManager.activeUsers
    var forceLogoutEvent: StateFlow<ForceLogoutEvent?> = socketManager.forceLogoutEvent

    private val _locationUpdates = MutableStateFlow<List<ReceivedLocationResponse>>(emptyList())
    val locationUpdates: StateFlow<List<ReceivedLocationResponse>> get() = _locationUpdates


    private val _lastLocationsState = MutableStateFlow<ResultBody<List<User>?>?>(null)
    val lastLocationsState: StateFlow<ResultBody<List<User>?>?> get() = _lastLocationsState


    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> get() = _token


    private val _performForceLogout = MutableStateFlow<ForceLogoutEvent?>(null)
    val performForceLogout: StateFlow<ForceLogoutEvent?> get() = _performForceLogout

    private val _pendingJoinRequestsState = MutableStateFlow<ResultBody<List<JoinRequest>>?>(null)
    val pendingJoinRequestsState: StateFlow<ResultBody<List<JoinRequest>>?> get() = _pendingJoinRequestsState

    // Space image upload/delete states
    var _pickedImageUri = MutableStateFlow<Uri?>(null)
    val pickedImageUri: StateFlow<Uri?> get() = _pickedImageUri

    private val _croppedImageUri = MutableStateFlow<Uri?>(null)
    val croppedImageUri: StateFlow<Uri?> get() = _croppedImageUri

    private val _uploadSpaceImageResult = MutableStateFlow<ResultBody<UploadSpaceImageResponse>?>(null)
    val uploadSpaceImageResult: StateFlow<ResultBody<UploadSpaceImageResponse>?> get() = _uploadSpaceImageResult

    private val _deleteSpaceImageResult = MutableStateFlow<ResultBody<CommonResponse>?>(null)
    val deleteSpaceImageResult: StateFlow<ResultBody<CommonResponse>?> get() = _deleteSpaceImageResult

    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    private lateinit var takePictureLauncher: ActivityResultLauncher<Uri>
    private lateinit var uCropResultLauncher: ActivityResultLauncher<Intent>


    init {
        viewModelScope.launch {
            _token.value = getToken.invoke()
        }
        if (token.value?.isNotBlank() == true) {
            connectSocket()

            if (spaceId.value != -1) {
                secureStorage.saveSpaceId(spaceId.value)
                getLocationsFromSocket()

            }
        }

        viewModelScope.launch {
            socketManager.forceLogoutEvent.collect { forceLogoutEvent ->
                forceLogoutEvent?.let {
                    _performForceLogout.value = it
                    performForcedLogout()
                }
            }
        }

    }

    fun getLocationsFromSocket() {
        viewModelScope.launch {
            socketManager.locationUpdates.collect { newUpdate ->
                newUpdate?.let {
                    updateLocationList(it)
                }
            }
        }
    }

    private fun updateLocationList(newUpdate: ReceivedLocationResponse) {
        val currentList = _locationUpdates.value.toMutableList()

        // Find index of the existing data with the same userId
        val existingIndex = currentList.indexOfFirst { it.userId == newUpdate.userId }

        // If the user already exists in the list, replace the old data with the new one
        if (existingIndex != -1) {
            currentList[existingIndex] = newUpdate
        } else {
            // If the user is not in the list, add the new data
            currentList.add(newUpdate)
        }

        // Emit the updated list
        _locationUpdates.value = currentList
    }

    fun getLastLocations() {
        if (spaceId.value != -1)
            viewModelScope.launch {
                _lastLocationsState.value = ResultBody.Loading
                val result = getLastLocationsUseCase.invoke(spaceId.value)
                _lastLocationsState.value = result
                if (result is ResultBody.Success) {
                    result.data?.forEach { user ->
                        // Map User object to ReceivedLocationResponse
                        val receivedLocation = ReceivedLocationResponse(
                            userId = user.id,
                            userName = user.username,
                            profilePicture = user.profilePicture,
                            timestamp = user.lastLocation?.timestamp,
                            lastLocation = user.lastLocation,
                            activeUsers = emptyList()
                        )

                        // Update the location list with the new location data
                        updateLocationList(receivedLocation)
                    }
                }
            }
    }

    fun removeLocationUpdateByUserId(userId: Int) {
        // Get the current list
        val currentList = _locationUpdates.value

        // Filter out the item with the specified userId
        val updatedList = currentList.filterNot { it.userId == userId }

        // Update the StateFlow with the new list
        _locationUpdates.value = updatedList
    }

    fun connectSocket() {
        socketManager.connectSocket()
    }

    fun disconnectSocket() {
        socketManager.disconnectSocket()
    }

    fun getMySessions() {
        viewModelScope.launch {
            _mySessionsState.value = ResultBody.Loading
            val result = getMySessionsUseCase()
            _mySessionsState.value = result
        }
    }

    fun getUserSessions(userId: Int) {
        viewModelScope.launch {
            _userSessionsState.value = ResultBody.Loading
            val result = getUserSessionsUseCase(userId)
            _userSessionsState.value = result
        }
    }

    fun syncSessions(session: MovementSession) {
        viewModelScope.launch {
            _syncSessionsState.value = ResultBody.Loading
            val result = syncSessionsUseCase(session)
            _syncSessionsState.value = result
        }
    }

    private suspend fun performForcedLogout() {
        deleteAllSessionsUseCase()
        setSpaceId(-1)
        // Stop location service if running
        if (isServiceRunning()) {
            stopLocationService(application.applicationContext)
        }
        // Clear all session data (tokens, spaceId, etc.)
        secureStorage.removeTokens()
        // Clear all socket related data in SocketManager
        socketManager.clearSocketData()
        // Clear all ViewModel states
        clearConnectionStates()
        // You might also want to trigger navigation to the login screen from the UI layer
        // by observing _showForceLogoutDialog.
    }

    fun acknowledgeForceLogout() {
        _performForceLogout.value = null
    }


    fun startLocationService(context: Context) {
        ForegroundService.startService(context)
    }

    fun stopLocationService(context: Context) {
        ForegroundService.stopService(context)
    }

    fun isServiceRunning(): Boolean {
        val activityManager =
            application.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in activityManager.getRunningServices(Integer.MAX_VALUE)) {
            if (ForegroundService::class.java.name == service.service.className) {
                return true
            }
        }
        return false
    }

    suspend fun stopListenSpaceEvents(context: Context) {
        deleteAllSessionsUseCase()
        clearConnectionStates()
        clearSocketData()
        setSpaceId(-1)
        socketManager.stopSpaceEvents()
        stopLocationService(context)

        _locationUpdates.value = emptyList()

    }

    fun listenSpaceEvents() {
        socketManager.listenSpaceEvents()
    }

    fun listenAdmissionEvents(){
        socketManager.listenAcceptMemberEvent()
        socketManager.listenDeclineMemberEvent()
    }

    fun stopListenAdmissionEvents(){
        socketManager.stopListenAcceptMemberEvent()
        socketManager.stopListenDeclineMemberEvent()
    }

    fun setSpaceId(id: Int) {
        _spaceId.value = id
        secureStorage.saveSpaceId(id)

    }

    fun clearConnectionStates() {
        _createState.value = null
        _joinState.value = null
        _leaveState.value = null
        _deleteState.value = null
        _spaceInfoState.value = null
        _createState.value = null
        _spacesListState.value = null
        _manageState.value=null
    }

    fun clearSocketData() {
        socketManager.clearSocketData()
    }

    fun createSpace(name: String, password: String) {
        viewModelScope.launch {
            _createState.value = ResultBody.Loading

            // Observe the connection status
            socketManager.connectionStatus.collectLatest { status ->
                when (status) {
                    ConnectionStatus.CONNECTED -> {
                        // If connected, invoke the createSpace use case
                        val result = createSpaceUseCase.invoke(name, password)
                        if (result is ResultBody.Success) {
                            result.data.id?.let { spaceId ->
                                secureStorage.saveSpaceId(spaceId)
                            }
                        }
                        _createState.value = result
                    }

                    ConnectionStatus.DISCONNECTED -> {
                        // If disconnected, try to reconnect
                        socketManager.connectSocket()

                        // After attempting to reconnect, wait for the connection to succeed
                        socketManager.connectionStatus.collectLatest { reconnectStatus ->
                            if (reconnectStatus == ConnectionStatus.CONNECTED) {
                                // Once connected, invoke the createSpace use case
                                val result = createSpaceUseCase.invoke(name, password)
                                if (result is ResultBody.Success) {
                                    result.data.id?.let { spaceId ->
                                        secureStorage.saveSpaceId(spaceId)
                                    }
                                }
                                _createState.value = result
                            }
                        }
                    }

                    ConnectionStatus.CONNECTING -> {
                        // Optionally, handle the connecting state
                        // You can wait for it to change to CONNECTED or DISCONNECTED
                    }
                }
            }
        }
    }

    fun joinSpace(spaceName: String, password: String) {
        viewModelScope.launch {
            _joinState.value = ResultBody.Loading
            val result = joinSpaceUseCase.invoke(spaceName, password)
            if (result is ResultBody.Success) {
                // After successful join, get space info to get the space ID
//                val spaceInfo = viewSpaceUseCase.invoke(0) // This will get the current space info
//                if (spaceInfo is ResultBody.Success) {
//                    spaceInfo.data.id?.let { spaceId ->
//                        secureStorage.saveSpaceId(spaceId)
//                    }
//                }
            }
            _joinState.value = result
        }
    }

    fun leaveSpace() {
        viewModelScope.launch {
            _leaveState.value = ResultBody.Loading
            _leaveState.value = spaceId.value?.let { leaveSpaceUseCase.invoke(it) }
            secureStorage.saveSpaceId(-1)
            _spaceId.value = -1
        }
    }

    fun deleteSpace() {
        viewModelScope.launch {
            _deleteState.value = ResultBody.Loading
            _deleteState.value = spaceId.value?.let { deleteSpaceUseCase.invoke(it) }
            secureStorage.saveSpaceId(-1)
            _spaceId.value = -1
        }
    }

    fun searchSpace(spaceName: String) {
        viewModelScope.launch {
            _searchState.value = ResultBody.Loading
            _searchState.value = searchSpaceUseCase.invoke(spaceName)
        }
    }

    fun manageSpace(action: String, userId: Int) {
        viewModelScope.launch {
            _manageState.value = ResultBody.Loading
            _manageState.value = manageSpaceUseCase.invoke(action, userId, spaceId.value ?: 0)
        }
    }

    fun getSpaceInfo() {
        setSpaceId(secureStorage.getSpaceId())
        if (_token.value == null) {
            viewModelScope.launch {
                _token.value = getToken.invoke()
            }
        }
        if (token.value?.isNotBlank() == true && spaceId.value != -1) {
            viewModelScope.launch {
                _spaceInfoState.value = ResultBody.Loading
                _spaceInfoState.value = spaceId.value.let { viewSpaceUseCase.invoke(it) }
                socketManager.connectSocket()
            }
        }

    }

    fun fetchSpaces(sortBy: String = "createdAt", order: String = "ASC") {
        setSpaceId(secureStorage.getSpaceId())
        if (_token.value == null) {
            viewModelScope.launch {

                _token.value = getToken.invoke()
            }
        }
        if (token.value?.isNotBlank() == true && spaceId.value == -1) {
            viewModelScope.launch {
                _spacesListState.value = ResultBody.Loading
                _spacesListState.value =
                    listSpacesUseCase.invoke(1, 10, sortBy = sortBy, order = order)
                currentPage = 1

            }
        }
    }

    fun fetchMoreSpaces(perPage: Int = 10, sortBy: String = "createdAt", order: String = "ASC") {
        viewModelScope.launch {
            if (currentPage < ((_spacesListState.value as? ResultBody.Success)?.data?.totalPages
                    ?: 0)
            ) {
                _spacesListState.value = ResultBody.Loading
                _spacesListState.value =
                    listSpacesUseCase.invoke(currentPage + 1, perPage, sortBy, order)
            }


        }
    }

    fun getPendingJoinRequests() {
        if (spaceId.value != -1) {
            viewModelScope.launch {
                _pendingJoinRequestsState.value = ResultBody.Loading
                _pendingJoinRequestsState.value = getPendingJoinRequestsUseCase.invoke(spaceId.value)
            }
        }
    }

    // Space image functions
    fun initLaunchers(
        pickImageLauncher: ActivityResultLauncher<String>,
        takePictureLauncher: ActivityResultLauncher<Uri>,
        uCropResultLauncher: ActivityResultLauncher<Intent>
    ) {
        this.pickImageLauncher = pickImageLauncher
        this.takePictureLauncher = takePictureLauncher
        this.uCropResultLauncher = uCropResultLauncher
    }

    fun onPickImage() {
        pickImageLauncher.launch("image/*")
    }

    fun onTakePicture(photoUri: Uri) {
        takePictureLauncher.launch(photoUri)
    }

    fun onCropImage(uri: Uri, context: Activity) {
        val intent = imageHelper.createCropIntent(uri, context)
        uCropResultLauncher.launch(intent)
    }

    fun createImageUri(): Uri {
        return imageHelper.createImageUri()
    }

    fun uploadSpaceImage(uri: Uri, context: Context) {
        viewModelScope.launch {
            try {
                _uploadSpaceImageResult.value = ResultBody.Loading
                
                val compressedFile = imageHelper.compressImage(uri)
                if (compressedFile == null) {
                    _uploadSpaceImageResult.value = ResultBody.Error(
                        Throwable(context.getString(R.string.image_compression_error)),
                        context.getString(R.string.image_compression_error),
                        -1
                    )
                    return@launch
                }
                
                if (!imageHelper.validateFileSize(compressedFile)) {
                    _uploadSpaceImageResult.value = ResultBody.Error(
                        Throwable(context.getString(R.string.file_too_large_error)),
                        context.getString(R.string.file_too_large_error),
                        -1
                    )
                    compressedFile.delete()
                    return@launch
                }
                
                val requestBody = compressedFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("image", compressedFile.name, requestBody)
                
                val currentSpaceId = spaceId.value
                if (currentSpaceId != -1) {
                    val response = uploadSpaceImageUseCase(currentSpaceId, part)
                    _uploadSpaceImageResult.value = response
                    compressedFile.delete()
                } else {
                    _uploadSpaceImageResult.value = ResultBody.Error(
                        Throwable(context.getString(R.string.space_id_not_available)),
                        context.getString(R.string.space_id_not_available),
                        -1
                    )
                    compressedFile.delete()
                }
            } catch (e: Exception) {
                _uploadSpaceImageResult.value = ResultBody.Error(
                    e,
                    context.getString(R.string.upload_image_error) + ": ${e.message}",
                    -1
                )
            }
        }
    }

    fun deleteSpaceImage(context: Context) {
        viewModelScope.launch {
            try {
                _deleteSpaceImageResult.value = ResultBody.Loading
                
                val currentSpaceId = spaceId.value
                if (currentSpaceId != -1) {
                    val response = deleteSpaceImageUseCase(currentSpaceId)
                    _deleteSpaceImageResult.value = response
                } else {
                    _deleteSpaceImageResult.value = ResultBody.Error(
                        Throwable(context.getString(R.string.space_id_not_available)),
                        context.getString(R.string.space_id_not_available),
                        -1
                    )
                }
            } catch (e: Exception) {
                _deleteSpaceImageResult.value = ResultBody.Error(
                    e,
                    context.getString(R.string.upload_image_error) + ": ${e.message}",
                    -1
                )
            }
        }
    }
}