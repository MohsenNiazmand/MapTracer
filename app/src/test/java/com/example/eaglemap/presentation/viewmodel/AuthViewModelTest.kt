package com.example.eaglemap.presentation.viewmodel


import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.eaglemap.data.model.LoginResponse
import com.example.eaglemap.data.model.SignUpResponse
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.data.repository.AuthRepositoryImpl
import com.example.eaglemap.domain.repository.AuthRepository
import com.example.eaglemap.domain.usecase.*
import com.example.eaglemap.util.ResultBody
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import retrofit2.HttpException
import retrofit2.Response
import kotlinx.coroutines.launch

import okhttp3.ResponseBody


@ExperimentalCoroutinesApi
class AuthViewModelTest {

    @get:Rule
    var rule: TestRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var apiService: ApiService
    private lateinit var authRepository: AuthRepository
    private lateinit var authViewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        apiService = mockk()
        authRepository = AuthRepositoryImpl(apiService)
        authViewModel = AuthViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        testDispatcher.cancel()
    }

    @Test
    fun `test login success`() = runTest {
        val loginResponse = LoginResponse(token = "sample_token")
        coEvery { apiService.login(any()) } returns Response.success(loginResponse)

        val results = mutableListOf<ResultBody<LoginResponse>>()
        val job = launch { authViewModel.loginState.collect {
            if (it != null) {
                results.add(it)
            }
        } }

        authViewModel.login("test@example.com", "password")

        advanceUntilIdle()

        assert(results.first() is ResultBody.Loading)
        assert(results.last() is ResultBody.Success)

        job.cancel()
    }

    @Test
    fun `test login failure`() = runTest {
        coEvery { apiService.login(any()) } returns Response.error(401, ResponseBody.create(null, "Unauthorized"))

        val results = mutableListOf<ResultBody<LoginResponse>>()
        val job = launch { authViewModel.loginState.collect {
            if (it != null) {
                results.add(it)
            }
        } }

        authViewModel.login("test@example.com", "password")

        advanceUntilIdle()

        assert(results.first() is ResultBody.Loading)
        assert(results.last() is ResultBody.Error)

        job.cancel()
    }

    @Test
    fun `test sign up success`() = runTest {
        val signUpResponse = SignUpResponse(message = "User created")
        coEvery { apiService.signUp(any()) } returns Response.success(signUpResponse)

        val results = mutableListOf<ResultBody<SignUpResponse>>()
        val job = launch { authViewModel.signUpState.collect {
            if (it != null) {
                results.add(it)
            }
        } }

        authViewModel.signUp("test@example.com", "password", "name", "code")

        advanceUntilIdle()

        assert(results.first() is ResultBody.Loading)
        assert(results.last() is ResultBody.Success)

        job.cancel()
    }

    @Test
    fun `test sign up failure`() = runTest {
        coEvery { apiService.signUp(any()) } returns Response.error(400, ResponseBody.create(null, "Bad Request"))

        val results = mutableListOf<ResultBody<SignUpResponse>>()
        val job = launch { authViewModel.signUpState.collect {
            if (it != null) {
                results.add(it)
            }
        } }

        authViewModel.signUp("test@example.com", "password", "name", "code")

        advanceUntilIdle()

        assert(results.first() is ResultBody.Loading)
        assert(results.last() is ResultBody.Error)

        job.cancel()
    }

    // Add more tests for other functions like sendConfirmationCode, resetPassword, forgotPassword
}


//@ExperimentalCoroutinesApi
//class AuthViewModelTest {
//
//    @get:Rule
//    var rule: TestRule = InstantTaskExecutorRule()
//
//    private val testDispatcher = TestCoroutineDispatcher()
//
//    private lateinit var apiService: ApiService
//    private lateinit var authRepository: AuthRepository
//    private lateinit var authViewModel: AuthViewModel
//
//    @Before
//    fun setUp() {
//        Dispatchers.setMain(testDispatcher)
//        apiService = mockk()
//        authRepository = AuthRepositoryImpl(apiService)
//        authViewModel = AuthViewModel(authRepository)
//    }
//
//    @After
//    fun tearDown() {
//        Dispatchers.resetMain()
//        testDispatcher.cleanupTestCoroutines()
//    }
//
//    @Test
//    fun `test login success`() = runBlockingTest {
//        val loginResponse = LoginResponse(token = "sample_token")
//        coEvery { apiService.login(any()) } returns Response.success(loginResponse)
//
//        val observer: Observer<ResultBody<LoginResponse>> = mockk(relaxed = true)
//        authViewModel.loginState.observeForever(observer)
//
//        authViewModel.login("test@example.com", "password")
//
//        coVerify { observer.onChanged(ResultBody.Loading) }
//        coVerify { observer.onChanged(ResultBody.Success(loginResponse)) }
//    }
//
//    @Test
//    fun `test login failure`() = runBlockingTest {
//        coEvery { apiService.login(any()) } returns Response.error(401, "Unauthorized".toResponseBody())
//
//        val observer: Observer<ResultBody<LoginResponse>> = mockk(relaxed = true)
//        authViewModel.loginState.observeForever(observer)
//
//        authViewModel.login("test@example.com", "password")
//
//        coVerify { observer.onChanged(ResultBody.Loading) }
//        coVerify { observer.onChanged(ResultBody.Error(any<HttpException>())) }
//    }
//
//    @Test
//    fun `test sign up success`() = runBlockingTest {
//        val signUpResponse = SignUpResponse(message = "User created")
//        coEvery { apiService.signUp(any()) } returns Response.success(signUpResponse)
//
//        val observer: Observer<ResultBody<SignUpResponse>> = mockk(relaxed = true)
//        authViewModel.signUpState.observeForever(observer)
//
//        authViewModel.signUp("test@example.com", "password", "name", "code")
//
//        coVerify { observer.onChanged(ResultBody.Loading) }
//        coVerify { observer.onChanged(ResultBody.Success(signUpResponse)) }
//    }
//
//    @Test
//    fun `test sign up failure`() = runBlockingTest {
//        coEvery { apiService.signUp(any()) } returns Response.error(400, "Bad Request".toResponseBody())
//
//        val observer: Observer<ResultBody<SignUpResponse>> = mockk(relaxed = true)
//        authViewModel.signUpState.observeForever(observer)
//
//        authViewModel.signUp("test@example.com", "password", "name", "code")
//
//        coVerify { observer.onChanged(ResultBody.Loading) }
//        coVerify { observer.onChanged(ResultBody.Error(any<HttpException>())) }
//    }
//
//    // Add more tests for other functions like sendConfirmationCode, resetPassword, forgotPassword
//}