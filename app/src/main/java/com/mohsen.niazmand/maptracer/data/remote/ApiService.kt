package com.mohsen.niazmand.maptracer.data.remote


import com.mohsen.niazmand.maptracer.data.model.CommonResponse
import com.mohsen.niazmand.maptracer.data.model.ConfirmationCodeRequest
import com.mohsen.niazmand.maptracer.data.model.ConfirmationCodeResponse
import com.mohsen.niazmand.maptracer.data.model.CreateSpaceRequest
import com.mohsen.niazmand.maptracer.data.model.ForgotPasswordRequest
import com.mohsen.niazmand.maptracer.data.model.ForgotPasswordResponse
import com.mohsen.niazmand.maptracer.data.model.JoinSpaceRequest
import com.mohsen.niazmand.maptracer.data.model.LoginResponse
import com.mohsen.niazmand.maptracer.data.model.ManageMembersBody
import com.mohsen.niazmand.maptracer.data.model.ManageUserSpaceResponse
import com.mohsen.niazmand.maptracer.data.model.PaginatedResponse
import com.mohsen.niazmand.maptracer.data.model.RefreshTokenResponse
import com.mohsen.niazmand.maptracer.data.model.ResetPasswordRequest
import com.mohsen.niazmand.maptracer.data.model.ResetPasswordResponse
import com.mohsen.niazmand.maptracer.data.model.AppVersion
import com.mohsen.niazmand.maptracer.data.model.SignInRequest
import com.mohsen.niazmand.maptracer.data.model.SignUpRequest
import com.mohsen.niazmand.maptracer.data.model.Space
import com.mohsen.niazmand.maptracer.data.model.UploadProfileResponse
import com.mohsen.niazmand.maptracer.data.model.User
import com.mohsen.niazmand.maptracer.data.model.JoinRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body signInRequest: SignInRequest): Response<LoginResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<CommonResponse>

    @POST("auth/send-confirmation-code")
    suspend fun sendConfirmationCode(@Body confirmationCodeRequest: ConfirmationCodeRequest): Response<ConfirmationCodeResponse>

    @POST("auth/signup")
    suspend fun signUp(@Body signUpRequest: SignUpRequest): Response<LoginResponse>

    @POST("auth/reset")
    suspend fun resetPassword(
        @Body resetPasswordRequest: ResetPasswordRequest
    ): Response<ResetPasswordResponse>

    @POST("auth/forgot")
    suspend fun forgotPassword(@Body forgotPasswordRequest: ForgotPasswordRequest): Response<ForgotPasswordResponse>


    @POST("auth/refresh-token")
    suspend fun refreshToken(@Body refreshToken: String): Response<RefreshTokenResponse>

    @Multipart
    @POST("user/upload-profile-picture")
    suspend fun uploadPicture(
        @Part("id") userId: Int, @Part image: MultipartBody.Part
    ): Response<UploadProfileResponse>


    @DELETE("user/delete-profile-picture")
    suspend fun deleteProfilePicture(): Response<CommonResponse>

    @GET("user/get-profile")
    suspend fun getProfile(): Response<User>

    @DELETE("user/delete-user")
    suspend fun deleteAccount(): Response<CommonResponse>



    @POST("spaces/create")
    suspend fun createSpace(@Body request: CreateSpaceRequest): Response<Space>

    @POST("spaces/join")
    suspend fun joinSpace(@Body request: JoinSpaceRequest): Response<CommonResponse>

    @FormUrlEncoded
    @POST("spaces/leave")
    suspend fun leaveSpace(@Field("spaceId") spaceId:Int): Response<CommonResponse>

    @DELETE("spaces/{id}")
    suspend fun deleteSpace(
        @Path("id") spaceId: Int,
    ): Response<CommonResponse>

    @GET("spaces/search")
    suspend fun searchSpace(@Query("name") spaceName: String): Response<List<Space>?>

    @POST("spaces/{id}/manage")
    suspend fun manageSpace(@Path("id") spaceId: Int,@Body body: ManageMembersBody) : Response<ManageUserSpaceResponse>


    @GET("spaces/view-space/{id}")
    suspend fun viewSpace(@Path("id") spaceId: Int) : Response<Space>


    @GET("spaces")
    suspend fun getSpaces(
        @Query("page") page: Int,
        @Query("perPage") perPage: Int,
        @Query("sortBy") sortBy: String,
        @Query("order") order: String
    ): Response<PaginatedResponse<Space>>

    @GET("spaces/get-last-locations")
    suspend fun getLastLocations(@Query("spaceId") spaceId: Int) : Response<List<User>?>

    @GET("spaces/{spaceId}/pending-join-requests")
    suspend fun getPendingJoinRequests(@Path("spaceId") spaceId: Int): Response<List<JoinRequest>>

    @GET("app-version")
    suspend fun checkVersion(): Response<AppVersion>
}
