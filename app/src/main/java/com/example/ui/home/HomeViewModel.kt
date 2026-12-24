package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.OrderKind
import com.example.data.OrderStatus
import com.example.data.WasaliConfig
import com.example.data.WasaliOrder
import com.example.data.WasaliRepository
import com.example.data.WasaliShopSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TrackingCardUiState {
    /** Matches the exact visual HTML/screenshot state while no user session exists yet. */
    data object PreviewDefault : TrackingCardUiState

    /** Signed-in user with no active order. */
    data object Empty : TrackingCardUiState

    /** Signed-in user with a live order from Supabase. */
    data class ActiveOrder(
        val orderNo: String,
        val status: OrderStatus,
        val currentStepIndex: Int,
        val allDone: Boolean,
    ) : TrackingCardUiState
}

data class HomeUiState(
    val area: String = WasaliConfig.DEFAULT_AREA,
    val scope: String = WasaliConfig.DEFAULT_SCOPE,
    val hours: String = WasaliConfig.DEFAULT_HOURS,
    val whatsapp: String = WasaliConfig.DEFAULT_WHATSAPP,
    val userFirstName: String? = null,
    val unreadNotifications: Int = 0,
    val trackingState: TrackingCardUiState = TrackingCardUiState.PreviewDefault,
    val isRefreshing: Boolean = false,
    val hasLoadedOnce: Boolean = false,
)

sealed interface WasaliRoute {
    data object Home : WasaliRoute
    data object Orders : WasaliRoute
    data object Account : WasaliRoute
    data class Track(val orderNo: String? = null) : WasaliRoute
    data class Pay(val orderNo: String) : WasaliRoute
    data class CreateOrder(val kind: OrderKind) : WasaliRoute
}

class HomeViewModel(
    private val repository: WasaliRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refresh(userInitiated = false)
    }

    fun prepareInitialLoad() {
        _uiState.update { it.copy(hasLoadedOnce = false, isRefreshing = false) }
        refresh(userInitiated = false)
    }

    fun refresh(userInitiated: Boolean = false) {
        viewModelScope.launch {
            if (userInitiated) {
                _uiState.update { it.copy(isRefreshing = true) }
            }

            val session = repository.currentSession()
            val firstName = session?.fullName
                ?.trim()
                ?.split(" ")
                ?.firstOrNull()
                ?.takeIf { it.isNotBlank() }

            val shop: WasaliShopSettings = repository.fetchShopSettings()
            val savedArea = repository.getAccountProfile().place.ifBlank { shop.area }
            val unread = if (session != null) repository.fetchUnreadNotificationsCount() else 0

            val trackingState: TrackingCardUiState = if (session == null) {
                TrackingCardUiState.PreviewDefault
            } else {
                val activeResult = repository.fetchActiveOrder()
                val activeOrder: WasaliOrder? = activeResult.getOrNull()
                if (activeOrder == null) {
                    TrackingCardUiState.Empty
                } else {
                    TrackingCardUiState.ActiveOrder(
                        orderNo = activeOrder.orderNo,
                        status = activeOrder.status,
                        currentStepIndex = activeOrder.status.stepIndex.coerceIn(0, 3),
                        allDone = activeOrder.status == OrderStatus.DELIVERED,
                    )
                }
            }

            _uiState.update {
                it.copy(
                    area = savedArea,
                    scope = shop.scope,
                    hours = shop.hours,
                    whatsapp = shop.whatsapp,
                    userFirstName = firstName,
                    unreadNotifications = unread,
                    trackingState = trackingState,
                    isRefreshing = false,
                    hasLoadedOnce = true,
                )
            }
        }
    }

    class Factory(private val repository: WasaliRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
