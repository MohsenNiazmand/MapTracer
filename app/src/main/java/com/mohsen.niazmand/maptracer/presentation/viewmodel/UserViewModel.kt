package com.mohsen.niazmand.maptracer.presentation.viewmodel

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.UploadProfileResponse
import com.mohsen.niazmand.maptracer.data.model.User
import com.mohsen.niazmand.maptracer.domain.repository.SettingsRepository
import com.mohsen.niazmand.maptracer.domain.usecase.DeleteUserProfileUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.DeleteUserUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.FetchUserUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.GetUserUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.InsertUserUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.UpdateUserUseCase
import com.mohsen.niazmand.maptracer.domain.usecase.UploadUserProfileUseCase
import com.mohsen.niazmand.maptracer.util.ResultBody
import com.mohsen.niazmand.maptracer.util.SecureStorage
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    private  val secureStorage: SecureStorage,
    private val settingsRepository: SettingsRepository,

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

    private val _uploadResult = MutableStateFlow<ResultBody<UploadProfileResponse>?>(null)
    val uploadResult: StateFlow<ResultBody<UploadProfileResponse>?> get() = _uploadResult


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
        val options = UCrop.Options().apply {
            setCompressionQuality(90)
        }
        
        val destinationUri = Uri.fromFile(createTempFile(context))
        val intent = UCrop.of(uri, destinationUri)
            .withOptions(options)
            .getIntent(context)
        uCropResultLauncher.launch(intent)
    }

    fun createImageUri(context: Context): Uri {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun createTempFile(context: Context): File {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = context.cacheDir
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    fun uploadImage(uri: Uri) {
        viewModelScope.launch {
            try {
                _uploadResult.value = ResultBody.Loading
                val file = File(uri.path!!)
                val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val part =
                    MultipartBody.Part.createFormData("profilePicture", file.name, requestBody)
                userId?.let {
                    val response = uploadUserProfileUseCase(it, part)
                    _uploadResult.value = response
                } ?: run {
                    _uploadResult.value =
                        ResultBody.Error(Throwable(), "User ID is not available", -1)
                }
            } catch (e: Exception) {
                _uploadResult.value =
                    ResultBody.Error(Throwable(), e.message.toString(), -1)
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
