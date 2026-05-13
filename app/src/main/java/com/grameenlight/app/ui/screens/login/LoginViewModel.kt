package com.grameenlight.app.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.app.data.local.datastore.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val authorizedPanchayatPhones = listOf(
        "9380635627" // Primary Authorized Officer
    )

    fun login(name: String, phone: String, role: String) {
        if (phone.length != 10 || phone.any { !it.isDigit() }) {
            _loginState.value = LoginState.Error("Phone number must be exactly 10 digits")
            return
        }
        if (name.isBlank() || role.isBlank()) {
            _loginState.value = LoginState.Error("Please fill all fields and select a role")
            return
        }

        // Restrict Panchayat login to specific numbers
        if (role == "Panchayat Officer" && !authorizedPanchayatPhones.contains(phone)) {
            _loginState.value = LoginState.Error("You are not authorized as a Panchayat Officer. Please login as a Citizen.")
            return
        }

        _loginState.value = LoginState.Loading
        viewModelScope.launch {
            kotlinx.coroutines.delay(500) // Simulated auth
            userPreferencesRepository.saveUserSession(name, phone, role)
            _loginState.value = LoginState.Success
        }
    }
}
