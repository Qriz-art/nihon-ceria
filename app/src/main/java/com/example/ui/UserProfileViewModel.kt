package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.UserProfile
import com.example.data.firebase.UserProfileRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileUiState {
  data object Loading : ProfileUiState

  data object NeedsNickname : ProfileUiState

  data class Ready(val profile: UserProfile) : ProfileUiState

  data class Error(val message: String) : ProfileUiState
}

class UserProfileViewModel(
  private val repository: UserProfileRepository,
  private val currentUserId: String,
) : ViewModel() {

  val profileState: StateFlow<ProfileUiState> =
    repository
      .observeUserProfile(currentUserId)
      .map { profile ->
        if (profile == null || profile.nickname.trim().isEmpty()) {
          ProfileUiState.NeedsNickname
        } else {
          ProfileUiState.Ready(profile)
        }
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing user profile", rootError)
        emit(ProfileUiState.Error(rootError.localizedMessage ?: "Gagal memuat profil pengguna."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ProfileUiState.Loading,
      )

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val _saveError = MutableStateFlow<String?>(null)
  val saveError: StateFlow<String?> = _saveError.asStateFlow()

  fun clearSaveError() {
    _saveError.value = null
  }

  fun saveNickname(
    nickname: String,
    email: String?,
    onSuccess: () -> Unit = {},
  ) {
    val clean = nickname.trim()
    if (clean.isEmpty()) {
      _saveError.value = "Nama panggilan tidak boleh kosong."
      return
    }
    if (clean.length > 30) {
      _saveError.value = "Nama panggilan maksimal 30 karakter."
      return
    }
    viewModelScope.launch {
      _isSaving.value = true
      _saveError.value = null
      val result = repository.saveNickname(currentUserId, clean, email)
      _isSaving.value = false
      result.fold(
        onSuccess = { onSuccess() },
        onFailure = { error ->
          _saveError.value =
            error.localizedMessage ?: "Gagal menyimpan nama panggilan. Coba lagi."
        },
      )
    }
  }

  private companion object {
    const val TAG = "UserProfileVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
