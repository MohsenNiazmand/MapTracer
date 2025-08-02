//package com.mohsen.niazmand.maptracer.presentation.viewmodel
//
//
//import androidx.arch.core.executor.testing.InstantTaskExecutorRule
//import com.mohsen.niazmand.maptracer.data.model.LoginResponse
//import com.mohsen.niazmand.maptracer.data.model.SignUpResponse
//import com.mohsen.niazmand.maptracer.data.remote.ApiService
//import com.mohsen.niazmand.maptracer.domain.repository.AuthRepository
//import com.mohsen.niazmand.maptracer.util.ResultBody
//import io.mockk.coEvery
//import io.mockk.mockk
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.ExperimentalCoroutinesApi
//import kotlinx.coroutines.cancel
//import kotlinx.coroutines.launch
//import kotlinx.coroutines.test.StandardTestDispatcher
//import kotlinx.coroutines.test.advanceUntilIdle
//import kotlinx.coroutines.test.resetMain
//import kotlinx.coroutines.test.runTest
//import kotlinx.coroutines.test.setMain
//import okhttp3.ResponseBody
//import org.junit.After
//import org.junit.Before
//import org.junit.Rule
//import org.junit.Test
//import org.junit.rules.TestRule
//import retrofit2.Response
//
//
//@ExperimentalCoroutinesApi
//class AuthViewModelTest {
//
//    @get:Rule
//    var rule: TestRule = InstantTaskExecutorRule()
//
//    private val testDispatcher = StandardTestDispatcher()
//
//    private lateinit var apiService: ApiService
//    private lateinit var authRepository: AuthRepository
//    private lateinit var authViewModel: AuthViewModel
//
//    @Before
//    fun setUp() {
//        Dispatchers.setMain(testDispatcher)
//        apiService = mockk()
////        authRepository = AuthRepositoryImpl(apiService)
////        authViewModel = AuthViewModel(authRepository)
//    }
//
//    @After
//    fun tearDown() {
//        Dispatchers.resetMain()
//        testDispatcher.cancel()
//    }
//
//    @Test
//    fun `test login success`() = runTest {
////        val loginResponse = LoginResponse(token = "sample_token")
////        coEvery { apiService.singIn(any()) } returns Response.success(loginResponse)
//
//        val results = mutableListOf<ResultBody<LoginResponse>>()
//        val job = launch { authViewModel.loginState.collect {
//            if (it != null) {
//                results.add(it)
//            }
//        } }
//
//        authViewModel.signIn("test@example.com", "password")
//
//        advanceUntilIdle()
//
//        assert(results.first() is ResultBody.Loading)
//        assert(results.last() is ResultBody.Success)
//
//        job.cancel()
//    }
//
//    @Test
//    fun `test login failure`() = runTest {
//        coEvery { apiService.singIn(any()) } returns Response.error(401, ResponseBody.create(null, "Unauthorized"))
//
//        val results = mutableListOf<ResultBody<LoginResponse>>()
//        val job = launch { authViewModel.loginState.collect {
//            if (it != null) {
//                results.add(it)
//            }
//        } }
//
//        authViewModel.signIn("test@example.com", "password")
//
//        advanceUntilIdle()
//
//        assert(results.first() is ResultBody.Loading)
//        assert(results.last() is ResultBody.Error)
//
//        job.cancel()
//    }
//
//    @Test
//    fun `test sign up success`() = runTest {
//        val signUpResponse = SignUpResponse(message = "User created")
//        coEvery { apiService.signUp(any()) } returns Response.success(signUpResponse)
//
//        val results = mutableListOf<ResultBody<SignUpResponse>>()
//        val job = launch { authViewModel.signUpState.collect {
//            if (it != null) {
//                results.add(it)
//            }
//        } }
//
//        authViewModel.signUp("test@example.com", "password", "name", "code")
//
//        advanceUntilIdle()
//
//        assert(results.first() is ResultBody.Loading)
//        assert(results.last() is ResultBody.Success)
//
//        job.cancel()
//    }
//
//    @Test
//    fun `test sign up failure`() = runTest {
//        coEvery { apiService.signUp(any()) } returns Response.error(400, ResponseBody.create(null, "Bad Request"))
//
//        val results = mutableListOf<ResultBody<SignUpResponse>>()
//        val job = launch { authViewModel.signUpState.collect {
//            if (it != null) {
//                results.add(it)
//            }
//        } }
//
//        authViewModel.signUp("test@example.com", "password", "name", "code")
//
//        advanceUntilIdle()
//
//        assert(results.first() is ResultBody.Loading)
//        assert(results.last() is ResultBody.Error)
//
//        job.cancel()
//    }
//
//    // Add more tests for other functions like sendConfirmationCode, resetPassword, forgotPassword
//}
//
//
