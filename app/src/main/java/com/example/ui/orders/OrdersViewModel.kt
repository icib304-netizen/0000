package com.example.ui.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ConfirmPriceOutcome
import com.example.data.CourierInfo
import com.example.data.CourierLocationPing
import com.example.data.DrivingLeg
import com.example.data.GeoPoint
import com.example.data.GeocodingService
import com.example.data.MutationErrorCode
import com.example.data.OrderMutationOutcome
import com.example.data.OrderStatus
import com.example.data.WasaliOrder
import com.example.data.WasaliRepository
import com.example.ui.track.TrackContentState
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrdersUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val hasLoadedOnce: Boolean = false,
    val isMutating: Boolean = false,
    val orders: List<WasaliOrder> = emptyList(),
    val courier: CourierInfo = CourierInfo(),
    val courierLocation: CourierLocationPing? = null,
    val drivingLeg: DrivingLeg? = null,
    val userLocation: GeoPoint? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val loadError: Boolean = false,
    val noticeCode: OrdersNotice? = null,
    val noticeRaw: String = "",
) {
    val currentOrder: WasaliOrder?
        get() {
            val open = orders.filter { !it.status.isFinished }
            return open.firstOrNull() ?: orders.firstOrNull()
        }

    val finishedOrders: List<WasaliOrder>
        get() = orders.filter { it.status.isFinished }

    val liveTrackLoaded: TrackContentState.Loaded?
        get() = currentOrder?.let { cur ->
            TrackContentState.Loaded(
                order = cur,
                courier = courier,
                courierLocation = courierLocation,
                drivingLeg = drivingLeg,
                userLocation = userLocation,
                nowMillis = nowMillis,
                isMutating = isMutating,
            )
        }
}

enum class OrdersNotice {
    CASH_AGREED,
    CANCELLED,
    SEE_ALL,
    LOCATING,
    LOC_FOUND,
    LOC_DENIED,
    ERR_NOT_YOUR_ORDER,
    ERR_PRICE_NOT_SET,
    ERR_NOT_WAITING_CONFIRM,
    ERR_NOT_WAITING_PAYMENT,
    ERR_CANNOT_CANCEL,
    ERR_NOT_APPROVED_YET,
    ERR_SESSION_OLD,
    ERR_STATUS_CHANGED,
    ERR_SERVER_ARABIC,
    ERR_GENERIC,
}

class OrdersViewModel(
    private val repository: WasaliRepository,
    val geocodingService: GeocodingService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    init {
        refresh(userInitiated = false)
    }

    fun refresh(userInitiated: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !it.hasLoadedOnce && !userInitiated,
                    isRefreshing = userInitiated,
                    loadError = false,
                )
            }
            val result = repository.fetchAllOrders(limit = 60)
            result.fold(
                onSuccess = { list ->
                    val open = list.filter { !it.status.isFinished }
                    val cur = open.firstOrNull() ?: list.firstOrNull()
                    val existing = _uiState.value

                    val (courier, ping) = if (cur != null) {
                        coroutineScope {
                            val courierDef = async {
                                val cid = cur.courierId
                                if (!cid.isNullOrBlank()) {
                                    if (existing.currentOrder?.courierId == cid && existing.courier.isAssigned) {
                                        existing.courier
                                    } else {
                                        repository.fetchCourierInfo(cid)
                                    }
                                } else {
                                    CourierInfo()
                                }
                            }
                            val pingDef = async {
                                repository.fetchLatestCourierLocation(cur.uuid)
                                    ?: if (existing.currentOrder?.uuid == cur.uuid) existing.courierLocation else null
                            }
                            courierDef.await() to pingDef.await()
                        }
                    } else {
                        CourierInfo() to null
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            hasLoadedOnce = true,
                            orders = list,
                            courier = courier,
                            courierLocation = ping,
                            drivingLeg = if (cur?.uuid == it.currentOrder?.uuid) it.drivingLeg else null,
                            nowMillis = System.currentTimeMillis(),
                            loadError = false,
                        )
                    }

                    if (cur != null && ping != null) {
                        refreshDrivingEta(cur, ping)
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            hasLoadedOnce = true,
                            loadError = true,
                        )
                    }
                },
            )
        }
    }

    private fun refreshDrivingEta(order: WasaliOrder, ping: CourierLocationPing) {
        val isDropStage = order.status == OrderStatus.PICKED_UP ||
            order.status == OrderStatus.ON_THE_WAY ||
            order.status == OrderStatus.ARRIVED ||
            order.status == OrderStatus.DELIVERED
        val pickup = if (order.pickupLat != null && order.pickupLng != null) {
            GeoPoint(order.pickupLat, order.pickupLng)
        } else {
            null
        }
        val dropoff = if (order.dropoffLat != null && order.dropoffLng != null) {
            GeoPoint(order.dropoffLat, order.dropoffLng)
        } else {
            null
        }
        val target = if (isDropStage) dropoff else pickup
        if (target == null) return

        viewModelScope.launch {
            val leg = geocodingService.fetchDrivingLeg(
                fromLat = ping.lat,
                fromLng = ping.lng,
                toLat = target.lat,
                toLng = target.lng,
            )
            _uiState.update { state ->
                if (state.currentOrder?.uuid != order.uuid) return@update state
                state.copy(drivingLeg = leg, nowMillis = System.currentTimeMillis())
            }
        }
    }

    fun agreePrice(
        order: WasaliOrder,
        onGoTrack: (String) -> Unit,
        onGoPay: (String) -> Unit,
    ) {
        if (_uiState.value.isMutating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            when (val outcome = repository.confirmOrderPrice(order.uuid)) {
                is ConfirmPriceOutcome.Confirmed -> {
                    val refreshed = repository.fetchAllOrders(limit = 60).getOrNull()
                    _uiState.update { state ->
                        state.copy(
                            isMutating = false,
                            orders = refreshed ?: state.orders,
                        )
                    }
                    val targetNo = order.orderNo.ifBlank { order.uuid }
                    val isCashFlow = outcome.newStatus == OrderStatus.CONFIRMED || order.paymentMethod == "cash"
                    if (isCashFlow) {
                        _uiState.update { it.copy(noticeCode = OrdersNotice.CASH_AGREED) }
                        onGoTrack(targetNo)
                    } else {
                        onGoPay(targetNo)
                    }
                }

                is ConfirmPriceOutcome.Failure -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            noticeCode = mapError(outcome.errorCode),
                            noticeRaw = outcome.rawMessage,
                        )
                    }
                }
            }
        }
    }

    fun cancelOrder(order: WasaliOrder, onChanged: () -> Unit) {
        if (_uiState.value.isMutating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            when (val outcome = repository.cancelOrder(order.uuid)) {
                is OrderMutationOutcome.Updated -> {
                    val refreshed = repository.fetchAllOrders(limit = 60).getOrNull()
                    _uiState.update { state ->
                        state.copy(
                            isMutating = false,
                            orders = refreshed ?: state.orders.map { if (it.uuid == order.uuid) outcome.order else it },
                            noticeCode = OrdersNotice.CANCELLED,
                        )
                    }
                    onChanged()
                }

                is OrderMutationOutcome.Failure -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            noticeCode = mapError(outcome.errorCode),
                            noticeRaw = outcome.rawMessage,
                        )
                    }
                }
            }
        }
    }

    fun onLocatingUser() {
        _uiState.update { it.copy(noticeCode = OrdersNotice.LOCATING) }
    }

    fun onUserLocationFound(point: GeoPoint) {
        _uiState.update {
            it.copy(
                userLocation = point,
                noticeCode = OrdersNotice.LOC_FOUND,
            )
        }
    }

    fun onUserLocationDenied() {
        _uiState.update { it.copy(noticeCode = OrdersNotice.LOC_DENIED) }
    }

    fun showSeeAllNotice() {
        _uiState.update { it.copy(noticeCode = OrdersNotice.SEE_ALL) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(noticeCode = null, noticeRaw = "") }
    }

    private fun mapError(code: MutationErrorCode): OrdersNotice = when (code) {
        MutationErrorCode.SESSION_OLD -> OrdersNotice.ERR_SESSION_OLD
        MutationErrorCode.NOT_YOUR_ORDER -> OrdersNotice.ERR_NOT_YOUR_ORDER
        MutationErrorCode.PRICE_NOT_SET -> OrdersNotice.ERR_PRICE_NOT_SET
        MutationErrorCode.NOT_WAITING_CONFIRM -> OrdersNotice.ERR_NOT_WAITING_CONFIRM
        MutationErrorCode.NOT_WAITING_PAYMENT -> OrdersNotice.ERR_NOT_WAITING_PAYMENT
        MutationErrorCode.CANNOT_CANCEL -> OrdersNotice.ERR_CANNOT_CANCEL
        MutationErrorCode.NOT_APPROVED_YET -> OrdersNotice.ERR_NOT_APPROVED_YET
        MutationErrorCode.STATUS_CHANGED -> OrdersNotice.ERR_STATUS_CHANGED
        MutationErrorCode.SERVER_ARABIC -> OrdersNotice.ERR_SERVER_ARABIC
        MutationErrorCode.GENERIC -> OrdersNotice.ERR_GENERIC
    }

    class Factory(
        private val repository: WasaliRepository,
        private val geocodingService: GeocodingService,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OrdersViewModel(repository, geocodingService) as T
        }
    }
}
