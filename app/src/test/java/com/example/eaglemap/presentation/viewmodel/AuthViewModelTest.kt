package com.example.eaglemap.presentation.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule

import androidx.lifecycle.Observer
import com.example.eaglemap.data.model.LoginResponse
import com.example.eaglemap.data.model.SignUpResponse
import com.example.eaglemap.data.remote.ApiService
import com.example.eaglemap.data.repository.AuthRepositoryImpl
import com.example.eaglemap.domain.repository.AuthRepository
import com.example.eaglemap.domain.usecase.*
import com.example.eaglemap.util.ResultBody
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import retrofit2.HttpException
import retrofit2.Response

@ExperimentalCoroutinesApi
class AuthViewModelTest {

    @get:Rule
    var rule: TestRule = InstantTaskExecutorRule()

    private val testDispatcher = TestCoroutineDispatcher()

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
        testDispatcher.cleanupTestCoroutines()
    }

    @Test
    fun `test login success`() = runBlockingTest {
        val loginResponse = LoginResponse(token = "sample_token")
        coEvery { apiService.login(any()) } returns Response.success(loginResponse)

        val observer: Observer<ResultBody<LoginResponse>> = mockk(relaxed = true)
        authViewModel.loginState.observeForever(observer)

        authViewModel.login("test@example.com", "password")

        coVerify { observer.onChanged(ResultBody.Loading) }
        coVerify { observer.onChanged(ResultBody.Success(loginResponse)) }
    }

    @Test
    fun `test login failure`() = runBlockingTest {
        coEvery { apiService.login(any()) } returns Response.error(401, "Unauthorized".toResponseBody())

        val observer: Observer<ResultBody<LoginResponse>> = mockk(relaxed = true)
        authViewModel.loginState.observeForever(observer)

        authViewModel.login("test@example.com", "password")

        coVerify { observer.onChanged(ResultBody.Loading) }
        coVerify { observer.onChanged(ResultBody.Error(any<HttpException>())) }
    }

    @Test
    fun `test sign up success`() = runBlockingTest {
        val signUpResponse = SignUpResponse(message = "User created")
        coEvery { apiService.signUp(any()) } returns Response.success(signUpResponse)

        val observer: Observer<ResultBody<SignUpResponse>> = mockk(relaxed = true)
        authViewModel.signUpState.observeForever(observer)

        authViewModel.signUp("test@example.com", "password", "name", "code")

        coVerify { observer.onChanged(ResultBody.Loading) }
        coVerify { observer.onChanged(ResultBody.Success(signUpResponse)) }
    }

    @Test
    fun `test sign up failure`() = runBlockingTest {
        coEvery { apiService.signUp(any()) } returns Response.error(400, "Bad Request".toResponseBody())

        val observer: Observer<ResultBody<SignUpResponse>> = mockk(relaxed = true)
        authViewModel.signUpState.observeForever(observer)

        authViewModel.signUp("test@example.com", "password", "name", "code")

        coVerify { observer.onChanged(ResultBody.Loading) }
        coVerify { observer.onChanged(ResultBody.Error(any<HttpException>())) }
    }

    // Add more tests for other functions like sendConfirmationCode, resetPassword, forgotPassword
}