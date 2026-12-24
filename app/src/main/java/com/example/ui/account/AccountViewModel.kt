package com.example.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AccountProfile
import com.example.data.SavedAddress
import com.example.data.WasaliConfig
import com.example.data.WasaliRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AccountModalMode {
    EDIT_PROFILE,
    ADD_ADDRESS,
    LOGOUT_CONFIRM,
}

enum class AccountModalError {
    NAME_TOO_SHORT,
    PHONE_INVALID,
    ADDRESS_LABEL_TOO_SHORT,
    ADDRESS_DETAILS_TOO_SHORT,
}

enum class AccountNotice {
    PROFILE_SAVED,
    ADDRESS_ADDED,
    LOGGED_OUT,
}

data class AccountUiState(
    val isSignedIn: Boolean = false,
    val fullName: String = "",
    val phone: String = "",
    val place: String = WasaliConfig.DEFAULT_AREA,
    val hours: String = WasaliConfig.DEFAULT_HOURS,
    val whatsapp: String = WasaliConfig.DEFAULT_WHATSAPP,
    val addresses: List<SavedAddress> = emptyList(),
    val modalMode: AccountModalMode? = null,
    val draftName: String = "",
    val draftPhone: String = "",
    val draftPlace: String = WasaliConfig.DEFAULT_AREA,
    val draftAddressLabel: String = "",
    val draftAddressDetails: String = "",
    val modalError: AccountModalError? = null,
    val isSigningOut: Boolean = false,
    val isRefreshing: Boolean = false,
    val notice: AccountNotice? = null,
) {
    val firstName: String
        get() = fullName.trim().split(Regex("\\s+")).firstOrNull()?.takeIf { it.isNotBlank() }.orEmpty()

    val avatarLetter: String
        get() = fullName.trim().firstOrNull()?.toString() ?: "أ"
}

class AccountViewModel(
    private val repository: WasaliRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AccountUiState())
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    init {
        refresh(userInitiated = false)
    }

    fun refresh(userInitiated: Boolean = false) {
        val session = repository.currentSession()
        val profile = repository.getAccountProfile()
        val addresses = repository.getSavedAddresses()
        _uiState.update {
            it.copy(
                isSignedIn = session != null,
                fullName = profile.fullName,
                phone = profile.phone,
                place = profile.place,
                addresses = addresses,
                isRefreshing = userInitiated,
            )
        }
        viewModelScope.launch {
            val shop = repository.fetchShopSettings()
            _uiState.update {
                it.copy(
                    hours = shop.hours,
                    whatsapp = shop.whatsapp,
                    isRefreshing = false,
                )
            }
        }
    }

    fun openEditModal() {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                modalMode = AccountModalMode.EDIT_PROFILE,
                draftName = current.fullName,
                draftPhone = current.phone,
                draftPlace = current.place.ifBlank { WasaliConfig.DEFAULT_AREA },
                modalError = null,
            )
        }
    }

    fun openAddAddressModal() {
        _uiState.update {
            it.copy(
                modalMode = AccountModalMode.ADD_ADDRESS,
                draftAddressLabel = "",
                draftAddressDetails = "",
                modalError = null,
            )
        }
    }

    fun openLogoutModal() {
        _uiState.update {
            it.copy(
                modalMode = AccountModalMode.LOGOUT_CONFIRM,
                modalError = null,
            )
        }
    }

    fun closeModal() {
        _uiState.update {
            it.copy(
                modalMode = null,
                modalError = null,
            )
        }
    }

    fun onDraftNameChange(value: String) {
        _uiState.update { it.copy(draftName = value, modalError = null) }
    }

    fun onDraftPhoneChange(value: String) {
        val clean = value.filter { ch -> ch.isDigit() }.take(11)
        _uiState.update { it.copy(draftPhone = clean, modalError = null) }
    }

    fun onDraftPlaceChange(value: String) {
        _uiState.update { it.copy(draftPlace = value, modalError = null) }
    }

    fun onDraftAddressLabelChange(value: String) {
        _uiState.update { it.copy(draftAddressLabel = value, modalError = null) }
    }

    fun onDraftAddressDetailsChange(value: String) {
        _uiState.update { it.copy(draftAddressDetails = value, modalError = null) }
    }

    fun saveProfile(onSaved: () -> Unit = {}) {
        val state = _uiState.value
        val cleanName = state.draftName.trim()
        val cleanPhone = state.draftPhone.filter { it.isDigit() }.take(11)
        val cleanPlace = state.draftPlace.trim().ifBlank { WasaliConfig.DEFAULT_AREA }

        if (cleanName.length < 3) {
            _uiState.update { it.copy(modalError = AccountModalError.NAME_TOO_SHORT) }
            return
        }
        if (cleanPhone.isNotEmpty() && !EGYPT_PHONE_REGEX.matches(cleanPhone)) {
            _uiState.update { it.copy(modalError = AccountModalError.PHONE_INVALID) }
            return
        }

        repository.saveAccountProfile(
            AccountProfile(
                fullName = cleanName,
                phone = cleanPhone,
                place = cleanPlace,
            ),
        )

        _uiState.update {
            it.copy(
                fullName = cleanName,
                phone = cleanPhone,
                place = cleanPlace,
                modalMode = null,
                modalError = null,
                notice = AccountNotice.PROFILE_SAVED,
            )
        }
        onSaved()
    }

    fun saveNewAddress() {
        val state = _uiState.value
        val cleanLabel = state.draftAddressLabel.trim()
        val cleanDetails = state.draftAddressDetails.trim()

        if (cleanLabel.length < 2) {
            _uiState.update { it.copy(modalError = AccountModalError.ADDRESS_LABEL_TOO_SHORT) }
            return
        }
        if (cleanDetails.length < 6) {
            _uiState.update { it.copy(modalError = AccountModalError.ADDRESS_DETAILS_TOO_SHORT) }
            return
        }

        val updated = repository.addSavedAddress(
            SavedAddress(label = cleanLabel, details = cleanDetails),
        )
        _uiState.update {
            it.copy(
                addresses = updated,
                modalMode = null,
                modalError = null,
                notice = AccountNotice.ADDRESS_ADDED,
            )
        }
    }

    fun confirmSignOut(onSignedOut: () -> Unit) {
        if (_uiState.value.isSigningOut) return
        _uiState.update { it.copy(isSigningOut = true, modalMode = null) }
        viewModelScope.launch {
            repository.signOut()
            _uiState.update {
                it.copy(
                    isSigningOut = false,
                    notice = AccountNotice.LOGGED_OUT,
                )
            }
            onSignedOut()
        }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    companion object {
        private val EGYPT_PHONE_REGEX = Regex("^01[0-9]{9}$")
    }

    class Factory(private val repository: WasaliRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AccountViewModel(repository) as T
        }
    }
}
