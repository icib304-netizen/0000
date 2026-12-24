package com.example.ui.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CourierAccountDetails
import com.example.data.CourierLocationPing
import com.example.data.GeocodingService
import com.example.data.MutationErrorCode
import com.example.data.OrderMutationOutcome
import com.example.data.OrderStatus
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.data.WasaliRepository
import com.example.ui.track.DeviceLocationFix
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class DriverTab {
    ORDERS,
    CURRENT,
    EARNINGS,
    ACCOUNT,
}

enum class DriverNotice {
    AVAIL_ON,
    AVAIL_OFF,
    BELL_NOTE,
    SHARE_ON,
    SHARE_OFF,
    LOC_PERM_DENIED,
    LOC_RLS_OFF,
    LOC_PUSH_FAILED,
    ORDER_COPIED,
    ACCEPTED,
    STEP_PREPARING,
    STEP_ON_THE_WAY,
    STEP_ARRIVED,
    STEP_DELIVERED,
    ERR_NOT_APPROVED_YET,
    ERR_SESSION_OLD,
    ERR_STATUS_CHANGED,
    ERR_ACCEPT_FAILED,
    ERR_STEP_FAILED,
    ERR_SERVER_ARABIC,
    ERR_GENERIC,
}

data class DriverUiState(
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedTab: DriverTab = DriverTab.ORDERS,
    val account: CourierAccountDetails = CourierAccountDetails(),
    val isAvailable: Boolean = true,
    val isLocationSharing: Boolean = true,
    val lastCourierPing: CourierLocationPing? = null,
    val unreadNotificationsCount: Int = 0,
    val currentOrder: WasaliOrder? = null,
    val incomingOrders: List<WasaliOrder> = emptyList(),
    val deliveredOrders: List<WasaliOrder> = emptyList(),
    val doneCount: Int = 0,
    val todayEarnings: Double = 0.0,
    val cashOnHand: Double = 0.0,
    val totalEarningsAllTime: Double = 0.0,
    val acceptingOrderUuid: String? = null,
    val updatingStep: OrderStatus? = null,
    val signingOut: Boolean = false,
    val selectedDoneOrder: WasaliOrder? = null,
    val notice: DriverNotice? = null,
    val noticeRaw: String = "",
)

class DriverViewModel(
    private val repository: WasaliRepository,
    val geocodingService: GeocodingService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DriverUiState(
            isAvailable = repository.isDriverAvailableLocal(),
            isLocationSharing = repository.isDriverLocationShareEnabled(),
        ),
    )
    val uiState: StateFlow<DriverUiState> = _uiState.asStateFlow()

    private var refreshInFlight = false
    private var locationPushInFlight = false
    private var shownLocationWarn = false

    init {
        prepareInitialLoad()
    }

    fun prepareInitialLoad() {
        _uiState.update {
            it.copy(
                isInitialLoading = true,
                selectedTab = DriverTab.ORDERS,
                isAvailable = repository.isDriverAvailableLocal(),
                isLocationSharing = repository.isDriverLocationShareEnabled(),
            )
        }
        refresh(userInitiated = false)
    }

    fun selectTab(tab: DriverTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun refresh(userInitiated: Boolean = false) {
        if (refreshInFlight) return
        viewModelScope.launch {
            refreshInFlight = true
            if (userInitiated) {
                _uiState.update { it.copy(isRefreshing = true) }
            }
            try {
                coroutineScope {
                    val ordersDef = async { repository.fetchAllOrders(limit = 60) }
                    val accountDef = async { repository.fetchCourierAccountDetails() }
                    val unreadDef = async { repository.fetchUnreadNotificationsCount() }

                    val orders = ordersDef.await().getOrNull()
                    val account = accountDef.await()
                    val unread = unreadDef.await()

                    val currentList = orders ?: _uiState.value.let { state ->
                        listOfNotNull(state.currentOrder) + state.incomingOrders + state.deliveredOrders
                    }
                    val computed = computeBuckets(currentList)
                    val activeUuid = computed.currentOrder?.uuid
                    val serverCourierPing = if (activeUuid != null) {
                        repository.fetchLatestCourierLocation(activeUuid)
                    } else {
                        null
                    }

                    _uiState.update { state ->
                        state.copy(
                            isInitialLoading = false,
                            isRefreshing = false,
                            account = account,
                            isAvailable = account.isAvailable,
                            unreadNotificationsCount = unread,
                            currentOrder = computed.currentOrder,
                            incomingOrders = computed.incomingOrders,
                            deliveredOrders = computed.deliveredOrders,
                            doneCount = computed.doneCount,
                            todayEarnings = computed.todayEarnings,
                            cashOnHand = computed.cashOnHand,
                            totalEarningsAllTime = computed.totalEarningsAllTime,
                            lastCourierPing = state.lastCourierPing ?: serverCourierPing,
                        )
                    }
                }
            } finally {
                _uiState.update { it.copy(isInitialLoading = false, isRefreshing = false) }
                refreshInFlight = false
            }
        }
    }

    fun toggleAvailability() {
        val next = !_uiState.value.isAvailable
        _uiState.update {
            it.copy(
                isAvailable = next,
                account = it.account.copy(isAvailable = next),
                notice = if (next) DriverNotice.AVAIL_ON else DriverNotice.AVAIL_OFF,
                noticeRaw = "",
            )
        }
        viewModelScope.launch {
            repository.syncCourierAvailability(next)
        }
    }

    fun toggleLocationSharing(hasPermission: Boolean, onNeedPermission: () -> Unit) {
        val next = !_uiState.value.isLocationSharing
        repository.setDriverLocationShareEnabled(next)
        shownLocationWarn = false
        _uiState.update {
            it.copy(
                isLocationSharing = next,
                notice = if (next) DriverNotice.SHARE_ON else DriverNotice.SHARE_OFF,
                noticeRaw = "",
            )
        }
        if (next) {
            if (!hasPermission) {
                onNeedPermission()
            }
        }
    }

    fun onBellClick() {
        _uiState.update { it.copy(notice = DriverNotice.BELL_NOTE, noticeRaw = "") }
    }

    fun onOrderNumberCopied() {
        _uiState.update { it.copy(notice = DriverNotice.ORDER_COPIED, noticeRaw = "") }
    }

    fun onLocationPermissionDenied() {
        if (!shownLocationWarn) {
            shownLocationWarn = true
            _uiState.update { it.copy(notice = DriverNotice.LOC_PERM_DENIED, noticeRaw = "") }
        }
    }

    fun pushDeviceLocation(fix: DeviceLocationFix) {
        val state = _uiState.value
        val activeOrder = state.currentOrder ?: return
        if (!state.isLocationSharing || locationPushInFlight) return

        val ping = CourierLocationPing(
            lat = fix.lat,
            lng = fix.lng,
            heading = fix.heading?.toDouble(),
            speed = fix.speed?.toDouble(),
            updatedAtMillis = System.currentTimeMillis(),
        )
        _uiState.update { it.copy(lastCourierPing = ping) }

        viewModelScope.launch {
            locationPushInFlight = true
            try {
                val res = repository.upsertCourierLocation(
                    orderUuid = activeOrder.uuid,
                    lat = fix.lat,
                    lng = fix.lng,
                    heading = fix.heading,
                    speed = fix.speed,
                    accuracy = fix.accuracy,
                )
                if (res.isFailure) {
                    val em = res.exceptionOrNull()?.message.orEmpty()
                    if (!shownLocationWarn) {
                        shownLocationWarn = true
                        _uiState.update {
                            it.copy(
                                notice = if ("row-level security" in em.lowercase()) {
                                    DriverNotice.LOC_RLS_OFF
                                } else {
                                    DriverNotice.LOC_PUSH_FAILED
                                },
                                noticeRaw = "",
                            )
                        }
                    }
                } else {
                    shownLocationWarn = false
                }
            } finally {
                locationPushInFlight = false
            }
        }
    }

    fun acceptOrder(order: WasaliOrder) {
        if (_uiState.value.acceptingOrderUuid != null) return
        val canAccept = order.approved || order.status == OrderStatus.CONFIRMED
        if (!canAccept) {
            _uiState.update { it.copy(notice = DriverNotice.ERR_NOT_APPROVED_YET, noticeRaw = "") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(acceptingOrderUuid = order.uuid) }
            when (val outcome = repository.acceptOrderAsCourier(order.uuid)) {
                is OrderMutationOutcome.Updated -> {
                    _uiState.update {
                        it.copy(
                            acceptingOrderUuid = null,
                            notice = DriverNotice.ACCEPTED,
                            noticeRaw = "",
                        )
                    }
                    refresh(userInitiated = false)
                }
                is OrderMutationOutcome.Failure -> {
                    val (notice, raw) = mapMutationFailure(outcome, isAccept = true)
                    _uiState.update {
                        it.copy(
                            acceptingOrderUuid = null,
                            notice = notice,
                            noticeRaw = raw,
                        )
                    }
                }
            }
        }
    }

    fun advanceOrderStep(step: OrderStatus) {
        val active = _uiState.value.currentOrder ?: return
        if (_uiState.value.updatingStep != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(updatingStep = step) }
            when (val outcome = repository.updateCourierOrderStatus(active.uuid, step)) {
                is OrderMutationOutcome.Updated -> {
                    val stepNotice = when (step) {
                        OrderStatus.PREPARING -> DriverNotice.STEP_PREPARING
                        OrderStatus.ON_THE_WAY -> DriverNotice.STEP_ON_THE_WAY
                        OrderStatus.ARRIVED -> DriverNotice.STEP_ARRIVED
                        OrderStatus.DELIVERED -> DriverNotice.STEP_DELIVERED
                        else -> DriverNotice.STEP_DELIVERED
                    }
                    _uiState.update {
                        it.copy(
                            updatingStep = null,
                            notice = stepNotice,
                            noticeRaw = "",
                        )
                    }
                    refresh(userInitiated = false)
                }
                is OrderMutationOutcome.Failure -> {
                    val (notice, raw) = mapMutationFailure(outcome, isAccept = false)
                    _uiState.update {
                        it.copy(
                            updatingStep = null,
                            notice = notice,
                            noticeRaw = raw,
                        )
                    }
                    refresh(userInitiated = false)
                }
            }
        }
    }

    fun openDoneOrderDetails(order: WasaliOrder) {
        _uiState.update { it.copy(selectedDoneOrder = order) }
    }

    fun dismissDoneOrderDetails() {
        _uiState.update { it.copy(selectedDoneOrder = null) }
    }

    fun signOut(onSignedOut: () -> Unit) {
        if (_uiState.value.signingOut) return
        viewModelScope.launch {
            _uiState.update { it.copy(signingOut = true) }
            repository.signOut()
            _uiState.update { it.copy(signingOut = false) }
            onSignedOut()
        }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null, noticeRaw = "") }
    }

    private fun mapMutationFailure(
        failure: OrderMutationOutcome.Failure,
        isAccept: Boolean,
    ): Pair<DriverNotice, String> = when (failure.errorCode) {
        MutationErrorCode.NOT_APPROVED_YET -> DriverNotice.ERR_NOT_APPROVED_YET to ""
        MutationErrorCode.SESSION_OLD -> DriverNotice.ERR_SESSION_OLD to ""
        MutationErrorCode.STATUS_CHANGED -> DriverNotice.ERR_STATUS_CHANGED to ""
        MutationErrorCode.SERVER_ARABIC -> DriverNotice.ERR_SERVER_ARABIC to failure.rawMessage
        else -> if (isAccept) {
            DriverNotice.ERR_ACCEPT_FAILED to failure.rawMessage
        } else {
            DriverNotice.ERR_STEP_FAILED to failure.rawMessage
        }
    }

    private fun computeBuckets(allOrders: List<WasaliOrder>): ComputedBuckets {
        val incoming = allOrders.filter { o ->
            (o.status == OrderStatus.CONFIRMED ||
                o.status == OrderStatus.AWAITING_PAYMENT ||
                o.status == OrderStatus.PENDING_TRANSFER) &&
                o.courierId.isNullOrBlank()
        }

        val live = allOrders.filter { o ->
            !o.courierId.isNullOrBlank() && o.status in LIVE_STATES
        }.sortedByDescending { o ->
            o.updatedAtRaw ?: o.createdAtRaw ?: ""
        }

        val delivered = allOrders.filter { it.status == OrderStatus.DELIVERED }
        val startOfTodayMillis = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todayDone = delivered.filter { o ->
            (WasaliFormatters.parseIsoMillis(o.createdAtRaw) ?: 0L) >= startOfTodayMillis
        }

        val cashHolding = allOrders.filter { o ->
            o.status == OrderStatus.PICKED_UP ||
                o.status == OrderStatus.PREPARING ||
                o.status == OrderStatus.ON_THE_WAY ||
                o.status == OrderStatus.ARRIVED
        }.sumOf { it.price ?: 0.0 }

        return ComputedBuckets(
            currentOrder = live.firstOrNull(),
            incomingOrders = incoming,
            deliveredOrders = delivered,
            doneCount = delivered.size,
            todayEarnings = todayDone.sumOf { it.price ?: 0.0 },
            cashOnHand = cashHolding,
            totalEarningsAllTime = delivered.sumOf { it.price ?: 0.0 },
        )
    }

    private data class ComputedBuckets(
        val currentOrder: WasaliOrder?,
        val incomingOrders: List<WasaliOrder>,
        val deliveredOrders: List<WasaliOrder>,
        val doneCount: Int,
        val todayEarnings: Double,
        val cashOnHand: Double,
        val totalEarningsAllTime: Double,
    )

    companion object {
        private val LIVE_STATES = setOf(
            OrderStatus.CONFIRMED,
            OrderStatus.PREPARING,
            OrderStatus.PICKED_UP,
            OrderStatus.ON_THE_WAY,
            OrderStatus.ARRIVED,
        )

        val CHAIN = listOf(
            OrderStatus.CONFIRMED,
            OrderStatus.PREPARING,
            OrderStatus.ON_THE_WAY,
            OrderStatus.ARRIVED,
            OrderStatus.DELIVERED,
        )
    }

    class Factory(
        private val repository: WasaliRepository,
        private val geocodingService: GeocodingService,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DriverViewModel(repository, geocodingService) as T
        }
    }
}
