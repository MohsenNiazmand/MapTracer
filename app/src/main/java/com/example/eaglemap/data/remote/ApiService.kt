package com.example.eaglemap.data.remote


import com.example.eaglemap.data.model.CommonResponse
import com.example.eaglemap.data.model.ConfirmationCodeRequest
import com.example.eaglemap.data.model.ConfirmationCodeResponse
import com.example.eaglemap.data.model.CreateSpaceRequest
import com.example.eaglemap.data.model.ForgotPasswordRequest
import com.example.eaglemap.data.model.ForgotPasswordResponse
import com.example.eaglemap.data.model.JoinSpaceRequest
import com.example.eaglemap.data.model.LoginResponse
import com.example.eaglemap.data.model.ManageMembersBody
import com.example.eaglemap.data.model.ManageUserSpaceResponse
import com.example.eaglemap.data.model.PaginatedResponse
import com.example.eaglemap.data.model.RefreshTokenResponse
import com.example.eaglemap.data.model.ResetPasswordRequest
import com.example.eaglemap.data.model.ResetPasswordResponse
import com.example.eaglemap.data.model.SignInRequest
import com.example.eaglemap.data.model.SignUpRequest
import com.example.eaglemap.data.model.SignUpResponse
import com.example.eaglemap.data.model.Space
import com.example.eaglemap.data.model.UploadProfileResponse
import com.example.eaglemap.data.model.User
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
    suspend fun signUp(@Body signUpRequest: SignUpRequest): Response<SignUpResponse>

    @POST("auth/reset/{token}")
    suspend fun resetPassword(
        @Path("token") token: String,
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
}
