package com.mohsenniazmand.maptracer.presentation.viewmodel

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohsenniazmand.maptracer.R
import com.mohsenniazmand.maptracer.data.model.CommonResponse
import com.mohsenniazmand.maptracer.data.model.UploadProfileImageResponse
import com.mohsenniazmand.maptracer.data.model.User
import com.mohsenniazmand.maptracer.domain.repository.SettingsRepository
import com.mohsenniazmand.maptracer.domain.usecase.DeleteUserProfileUseCase
import com.mohsenniazmand.maptracer.domain.usecase.DeleteUserUseCase
import com.mohsenniazmand.maptracer.domain.usecase.FetchUserUseCase
import com.mohsenniazmand.maptracer.domain.usecase.GetUserUseCase
import com.mohsenniazmand.maptracer.domain.usecase.InsertUserUseCase
import com.mohsenniazmand.maptracer.domain.usecase.UpdateUserUseCase
import com.mohsenniazmand.maptracer.domain.usecase.UploadUserProfileUseCase
import com.mohsenniazmand.maptracer.util.ImageHelper
import com.mohsenniazmand.maptracer.util.ResultBody
import com.mohsenniazmand.maptracer.util.SecureStorage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import javax.inject.Inject


@HiltViewModel
class UserViewModel @Inject constructor(
    private val getUserUseCase: GetUserUseCase,
    private val insertUserUseCase: InsertUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase,
    private val fetchUserUseCase: FetchUserUseCase,
    private val uploadUserProfileUseCase: UploadUserProfileUseCase,
    private val deleteUserProfileUseCase: DeleteUserProfileUseCase,
    private val secureStorage: SecureStorage,
    private val settingsRepository: SettingsRepository,
    private val imageHelper: ImageHelper
) : ViewModel() {

    val currentLanguage: StateFlow<String> = settingsRepository.currentLanguage

    fun changeLanguage(language: String) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
        }
    }

    private val _user = MutableStateFlow<ResultBody<User?>?>(null)
    val user: StateFlow<ResultBody<User?>?> get() = _user


    var _pickedImageUri = MutableStateFlow<Uri?>(null)
    val pickedImageUri: StateFlow<Uri?> get() = _pickedImageUri

    private val _croppedImageUri = MutableStateFlow<Uri?>(null)
    val croppedImageUri: StateFlow<Uri?> get() = _croppedImageUri

    private val _uploadResult = MutableStateFlow<ResultBody<UploadProfileImageResponse>?>(null)
    val uploadResult: StateFlow<ResultBody<UploadProfileImageResponse>?> get() = _uploadResult

    private val _deleteResult = MutableStateFlow<ResultBody<CommonResponse>?>(null) // Add this line
    val deleteResult: StateFlow<ResultBody<CommonResponse>?> get() = _deleteResult

    var userId: Int? = null

    val isLogin : Boolean get() =secureStorage.getToken()!=null

    private val _errorState = MutableStateFlow<Throwable?>(null)
    val errorState: StateFlow<Throwable?> get() = _errorState

    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    private lateinit var takePictureLauncher: ActivityResultLauncher<Uri>
    private lateinit var uCropResultLauncher: ActivityResultLauncher<Intent>

    fun getUser() {
        viewModelScope.launch {
            fetchUserFromDB()
            fetchUserFromServer()
        }
    }

    fun clearUserState(){
        _user.value=null
    }

    fun clearErrorState(){
        _errorState.value=null
    }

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

    fun uploadImage(uri: Uri, context: Context) {
        viewModelScope.launch {
            try {
                _uploadResult.value = ResultBody.Loading
                
                val compressedFile = imageHelper.compressImage(uri)
                if (compressedFile == null) {
                    _uploadResult.value = ResultBody.Error(
                        Throwable(context.getString(R.string.image_compression_error)),
                        context.getString(R.string.image_compression_error),
                        -1
                    )
                    return@launch
                }
                
                if (!imageHelper.validateFileSize(compressedFile)) {
                    _uploadResult.value = ResultBody.Error(
                        Throwable(context.getString(R.string.file_too_large_error)),
                        context.getString(R.string.file_too_large_error),
                        -1
                    )
                    compressedFile.delete()
                    return@launch
                }
                
                val requestBody = compressedFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("profilePicture", compressedFile.name, requestBody)
                
                userId?.let {
                    val response = uploadUserProfileUseCase(it, part)
                    _uploadResult.value = response
                    compressedFile.delete()
                } ?: run {
                    _uploadResult.value = ResultBody.Error(
                        Throwable(context.getString(R.string.user_id_not_available)),
                        context.getString(R.string.user_id_not_available),
                        -1
                    )
                    compressedFile.delete()
                }
            } catch (e: Exception) {
                _uploadResult.value = ResultBody.Error(
                    e,
                    context.getString(R.string.upload_image_error) + ": ${e.message}",
                    -1
                )
            }
        }
    }

    fun deleteProfilePicture() {
        viewModelScope.launch {
            _deleteResult.value = ResultBody.Loading
            _deleteResult.value = deleteUserProfileUseCase()

        }
    }

    fun fetchUserFromServer() {
        viewModelScope.launch {
            _user.value = ResultBody.Loading
            val result = fetchUserUseCase.invoke()
            if (result is ResultBody.Success) {
                userId = result.data.id
                secureStorage.saveUserId(userId?:0)
                secureStorage.saveSpaceId(result.data.spaceId ?: -1)
                _user.value = ResultBody.Success(result.data)
            } else {
                _errorState.value = (result as ResultBody.Error).exception
            }
        }
    }

    private fun fetchUserFromDB() {
        viewModelScope.launch {
                getUserUseCase()?.collect { user ->
                    userId = user?.id
                    _user.value = ResultBody.Success(user)
                    //                    else {
//                        _errorState.value = Throwable(message = "User not found in the database")
//                    }
                }

        }
    }

    fun deleteUserFromDb(userId: Int){
        viewModelScope.launch {
            deleteUserUseCase.invoke(userId);
        }
    }
}
