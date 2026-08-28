package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.User
import com.example.data.repository.DataRepository
import com.example.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UserState {
    object Loading : UserState
    data class Success(val user: User?) : UserState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val userRepository = UserRepository(db.userDao())
    val dataRepository = DataRepository(db.opportunityDao(), db.institutionDao())

    val userState: StateFlow<UserState> = userRepository.user
        .map { UserState.Success(it) as UserState }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserState.Loading
        )
    
    init {
        viewModelScope.launch {
            dataRepository.populateDemoDataIfNeeded()
        }
    }

    fun completeOnboarding(user: User) {
        viewModelScope.launch {
            userRepository.saveUser(user.copy(isOnboarded = true))
        }
    }
}
