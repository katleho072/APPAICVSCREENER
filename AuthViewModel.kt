package com.example.airesumescreener.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.airesumescreener.network.AuthApiService
import com.example.airesumescreener.network.LoginRequest
import com.example.airesumescreener.network.RegisterRequest
import com.example.airesumescreener.network.RetrofitClient
import com.example.airesumescreener.network.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

sealed class AuthState {
    object Idle     : AuthState()
    object Loading  : AuthState()
    object Success  : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val authApi = Retrofit.Builder()
        .baseUrl(RetrofitClient.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AuthApiService::class.java)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    fun checkLoginStatus(context: Context) {
        _isLoggedIn.value = TokenManager(context).isLoggedIn()
    }

    fun login(context: Context, email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email and password are required.")
            return
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = authApi.login(LoginRequest(email.trim(), password))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val tm   = TokenManager(context)
                    tm.saveToken(body.access_token)
                    tm.saveUser(body.user.name, body.user.email, body.user.company)
                    _isLoggedIn.value  = true
                    _authState.value   = AuthState.Success
                } else {
                    val msg = when (response.code()) {
                        401  -> "Invalid email or password."
                        else -> "Login failed. Please try again."
                    }
                    _authState.value = AuthState.Error(msg)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(
                    "Cannot reach server. Make sure the API is running."
                )
            }
        }
    }

    fun register(context: Context, name: String, email: String,
                 company: String, password: String, confirmPassword: String) {
        when {
            name.isBlank()    -> { _authState.value = AuthState.Error("Name is required."); return }
            email.isBlank()   -> { _authState.value = AuthState.Error("Email is required."); return }
            company.isBlank() -> { _authState.value = AuthState.Error("Company is required."); return }
            password.length < 6 -> { _authState.value = AuthState.Error("Password must be at least 6 characters."); return }
            password != confirmPassword -> { _authState.value = AuthState.Error("Passwords do not match."); return }
        }
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val response = authApi.register(
                    RegisterRequest(name.trim(), email.trim(), company.trim(), password)
                )
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val tm   = TokenManager(context)
                    tm.saveToken(body.access_token)
                    tm.saveUser(body.user.name, body.user.email, body.user.company)
                    _isLoggedIn.value = true
                    _authState.value  = AuthState.Success
                } else {
                    val msg = when (response.code()) {
                        409  -> "Email already registered. Please login."
                        400  -> "Invalid details. Check your input."
                        else -> "Registration failed. Please try again."
                    }
                    _authState.value = AuthState.Error(msg)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Cannot reach server.")
            }
        }
    }

    fun logout(context: Context) {
        TokenManager(context).logout()
        _isLoggedIn.value = false
        _authState.value  = AuthState.Idle
    }

    fun resetState() { _authState.value = AuthState.Idle }
}