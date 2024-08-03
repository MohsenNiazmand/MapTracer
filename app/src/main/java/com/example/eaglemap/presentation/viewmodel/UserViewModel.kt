package com.example.eaglemap.presentation.viewmodel

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eaglemap.data.model.UploadProfileResponse
import com.example.eaglemap.data.model.User
import com.example.eaglemap.domain.usecase.DeleteUserUseCase
import com.example.eaglemap.domain.usecase.FetchUserUseCase
import com.example.eaglemap.domain.usecase.GetUserUseCase
import com.example.eaglemap.domain.usecase.InsertUserUseCase
import com.example.eaglemap.domain.usecase.UpdateUserUseCase
import com.example.eaglemap.domain.usecase.UploadUserProfileUseCase
import com.example.eaglemap.util.ResultBody
import com.yalantis.ucrop.UCrop
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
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
    private val uploadUserProfileUseCase: UploadUserProfileUseCase

) : ViewModel() {

    private val _user = MutableStateFlow<ResultBody<User>?>(null)
    val user: StateFlow<ResultBody<User>?> get() = _user


    private val _pickedImageUri = MutableStateFlow<Uri?>(null)
    val pickedImageUri: StateFlow<Uri?> get() = _pickedImageUri

    private val _croppedImageUri = MutableStateFlow<Uri?>(null)
    val croppedImageUri: StateFlow<Uri?> get() = _croppedImageUri

    private val _uploadResult = MutableStateFlow<ResultBody<UploadProfileResponse>?>(null)
    val uploadResult: StateFlow<ResultBody<UploadProfileResponse>?> get() = _uploadResult

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> get() = _error

    private lateinit var pickImageLauncher: ActivityResultLauncher<String>
    private lateinit var takePictureLauncher: ActivityResultLauncher<Uri>
    private lateinit var uCropResultLauncher: ActivityResultLauncher<Intent>


    fun getUser() {
        viewModelScope.launch {
            fetchUserFromDB()
            fetchUserFromServer()
        }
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

    fun onCropImage(uri: Uri,context: Activity) {
        val options = UCrop.Options()
        val destinationUri = Uri.fromFile(createTempFilE(context))
        UCrop.of(uri, destinationUri)
            .withOptions(options)
            .start(context)
    }

    fun createImageUri(context: Context): Uri {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val file = File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        return FileProvider.getUriForFile(context, "com.example.eaglemap.fileprovider", file)
    }

    fun createTempFilE(context: Context): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File? = context.cacheDir
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    fun uploadImage(file: File) {
        viewModelScope.launch {
            try {
                val response = uploadUserProfileUseCase(0, file)
                _uploadResult.value = response
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

//    fun addUser(user: User) {
//        viewModelScope.launch {
//            insertUserUseCase(user)
//        }
//    }

//    fun deleteUser(user: User) {
//        viewModelScope.launch {
//            deleteUserUseCase(user)
//        }
//    }

//    fun updateUser(user: User) {
//        viewModelScope.launch {
//            updateUserUseCase(user)
//        }
//    }

    fun fetchUserFromServer() {
        viewModelScope.launch {
            _user.value = ResultBody.Loading
            _user.value = fetchUserUseCase.invoke()
        }
    }

    fun fetchUserFromDB() {
        viewModelScope.launch {
            getUserUseCase()?.collect { user ->
                _user.value = if (user != null) {
                    ResultBody.Success(user)
                } else {
                    ResultBody.Error(Throwable(), "User not found in the database",-1)
                }
            }
        }
    }
}