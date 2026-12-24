package com.example.ui.track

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
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.data.WasaliRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

sealed interface TrackContentState {
    data object Loading : TrackContentState
    data class PickOrder(val liveOrders: List<WasaliOrder>) : TrackContentState
    data object NoLiveOrders : TrackContentState
    data object NotFound : TrackContentState
    data class Loaded(
        val order: WasaliOrder,
        val courier: CourierInfo = CourierInfo(),
        val courierLocation: CourierLocationPing? = null,
        val drivingLeg: DrivingLeg? = null,
        val userLocation: GeoPoint? = null,
        val nowMillis: Long = System.currentTimeMillis(),
        val isMutating: Boolean = false,
        val showCancelConfirm: Boolean = false,
        val priceAgreedConfirmed: Boolean = false,
        val cancelledConfirmed: Boolean = false,
    ) : TrackContentState {
        val pickupPoint: GeoPoint?
            get() = if (order.pickupLat != null && order.pickupLng != null) {
                GeoPoint(order.pickupLat, order.pickupLng)
            } else {
                null
            }

        val dropoffPoint: GeoPoint?
            get() = if (order.dropoffLat != null && order.dropoffLng != null) {
                GeoPoint(order.dropoffLat, order.dropoffLng)
            } else {
                null
            }

        val isDropStage: Boolean
            get() = order.status == OrderStatus.PICKED_UP ||
                order.status == OrderStatus.ON_THE_WAY ||
                order.status == OrderStatus.ARRIVED ||
                order.status == OrderStatus.DELIVERED

        val isStaleCourierLocation: Boolean
            get() {
                val ping = courierLocation ?: return true
                return (nowMillis - ping.updatedAtMillis) > 120_000L
            }
    }
}

enum class TrackNotice {
    AGREE_ONLINE,
    AGREE_CASH,
    CANCELLED,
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

data class TrackUiState(
    val requestedOrderNo: String? = null,
    val content: TrackContentState = TrackContentState.Loading,
    val isRefreshing: Boolean = false,
    val noticeCode: TrackNotice? = null,
    val noticeRaw: String = "",
)

class TrackViewModel(
    private val repository: WasaliRepository,
    val geocodingService: GeocodingService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrackUiState())
    val uiState: StateFlow<TrackUiState> = _uiState.asStateFlow()

    private var watchJob: Job? = null
    private var tickerJob: Job? = null

    fun load(orderNo: String?) {
        watchJob?.cancel()
        tickerJob?.cancel()
        val trimmed = orderNo?.trim()?.takeIf { it.isNotBlank() }
        _uiState.update {
            it.copy(
                requestedOrderNo = trimmed,
                content = TrackContentState.Loading,
                isRefreshing = false,
                noticeCode = null,
                noticeRaw = "",
            )
        }

        viewModelScope.launch {
            fetchTrackSnapshot(trimmed, showSpinner = false)
            startLiveWatch(trimmed)
        }
    }

    fun refreshNow(userInitiated: Boolean = false) {
        val trimmed = _uiState.value.requestedOrderNo
        viewModelScope.launch {
            if (userInitiated) {
                _uiState.update { it.copy(isRefreshing = true) }
            }
            fetchTrackSnapshot(trimmed, showSpinner = userInitiated)
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    private suspend fun fetchTrackSnapshot(trimmedOrderNo: String?, showSpinner: Boolean) {
        if (trimmedOrderNo == null) {
            val list = repository.fetchAllOrders(limit = 60).getOrDefault(emptyList())
            val live = list.filter { it.status.isLiveTrackable }
            _uiState.update {
                it.copy(
                    content = if (live.isNotEmpty()) {
                        TrackContentState.PickOrder(live)
                    } else {
                        TrackContentState.NoLiveOrders
                    },
                    isRefreshing = if (showSpinner) false else it.isRefreshing,
                )
            }
            return
        }

        val order = repository.fetchOrderByNoOrId(trimmedOrderNo).getOrNull()
        if (order == null) {
            _uiState.update {
                it.copy(
                    content = TrackContentState.NotFound,
                    isRefreshing = if (showSpinner) false else it.isRefreshing,
                )
            }
            return
        }

        val existing = _uiState.value.content as? TrackContentState.Loaded
        val courier = if (order.courierId != null) {
            if (existing != null && existing.order.courierId == order.courierId && existing.courier.isAssigned) {
                existing.courier
            } else {
                repository.fetchCourierInfo(order.courierId)
            }
        } else {
            CourierInfo()
        }
        val ping = repository.fetchLatestCourierLocation(order.uuid) ?: existing?.courierLocation
        val loaded = TrackContentState.Loaded(
            order = order,
            courier = courier,
            courierLocation = ping,
            drivingLeg = existing?.drivingLeg,
            userLocation = existing?.userLocation,
            nowMillis = System.currentTimeMillis(),
            isMutating = existing?.isMutating ?: false,
            showCancelConfirm = existing?.showCancelConfirm ?: false,
            priceAgreedConfirmed = existing?.priceAgreedConfirmed ?: false,
            cancelledConfirmed = existing?.cancelledConfirmed ?: false,
        )
        _uiState.update {
            it.copy(
                content = loaded,
                isRefreshing = if (showSpinner) false else it.isRefreshing,
            )
        }
        refreshDrivingEta(loaded)
    }

    fun stopWatching() {
        watchJob?.cancel()
        tickerJob?.cancel()
    }

    private fun startLiveWatch(trimmedOrderNo: String?) {
        watchJob?.cancel()
        tickerJob?.cancel()

        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                _uiState.update { state ->
                    val current = state.content as? TrackContentState.Loaded ?: return@update state
                    state.copy(content = current.copy(nowMillis = System.currentTimeMillis()))
                }
            }
        }

        watchJob = viewModelScope.launch {
            while (isActive) {
                delay(9_000L)
                fetchTrackSnapshot(trimmedOrderNo, showSpinner = false)
            }
        }
    }

    private fun refreshDrivingEta(loaded: TrackContentState.Loaded) {
        val courier = loaded.courierLocation ?: return
        val target = if (loaded.isDropStage) loaded.dropoffPoint else loaded.pickupPoint
        if (target == null) return

        viewModelScope.launch {
            val leg = geocodingService.fetchDrivingLeg(
                fromLat = courier.lat,
                fromLng = courier.lng,
                toLat = target.lat,
                toLng = target.lng,
            )
            _uiState.update { state ->
                val cur = state.content as? TrackContentState.Loaded ?: return@update state
                if (cur.order.uuid != loaded.order.uuid) return@update state
                state.copy(content = cur.copy(drivingLeg = leg))
            }
        }
    }

    fun requestCancel() {
        _uiState.update { state ->
            val cur = state.content as? TrackContentState.Loaded ?: return@update state
            state.copy(content = cur.copy(showCancelConfirm = true))
        }
    }

    fun dismissCancelConfirm() {
        _uiState.update { state ->
            val cur = state.content as? TrackContentState.Loaded ?: return@update state
            state.copy(content = cur.copy(showCancelConfirm = false))
        }
    }

    fun confirmCancel(onOrderMutated: () -> Unit) {
        val current = _uiState.value.content as? TrackContentState.Loaded ?: return
        if (current.isMutating) return

        viewModelScope.launch {
            _uiState.update { state ->
                val cur = state.content as? TrackContentState.Loaded ?: return@update state
                state.copy(content = cur.copy(isMutating = true, showCancelConfirm = false))
            }
            when (val outcome = repository.cancelOrder(current.order.uuid)) {
                is OrderMutationOutcome.Updated -> {
                    _uiState.update { state ->
                        val cur = state.content as? TrackContentState.Loaded ?: return@update state
                        state.copy(
                            content = cur.copy(
                                order = outcome.order,
                                isMutating = false,
                                showCancelConfirm = false,
                                cancelledConfirmed = true,
                            ),
                            noticeCode = TrackNotice.CANCELLED,
                        )
                    }
                    onOrderMutated()
                }

                is OrderMutationOutcome.Failure -> {
                    _uiState.update { state ->
                        val cur = state.content as? TrackContentState.Loaded ?: return@update state
                        state.copy(
                            content = cur.copy(isMutating = false),
                            noticeCode = mapMutationError(outcome.errorCode),
                            noticeRaw = outcome.rawMessage,
                        )
                    }
                }
            }
        }
    }

    fun agreePrice(
        onGoPay: (String) -> Unit,
        onOrderMutated: () -> Unit,
    ) {
        val current = _uiState.value.content as? TrackContentState.Loaded ?: return
        if (current.isMutating) return

        viewModelScope.launch {
            _uiState.update { state ->
                val cur = state.content as? TrackContentState.Loaded ?: return@update state
                state.copy(content = cur.copy(isMutating = true))
            }
            when (val outcome = repository.confirmOrderPrice(current.order.uuid)) {
                is ConfirmPriceOutcome.Confirmed -> {
                    val refreshed = repository.fetchOrderByNoOrId(
                        current.order.orderNo.ifBlank { current.order.uuid },
                    ).getOrNull() ?: current.order
                    val orderNo = refreshed.orderNo.ifBlank { refreshed.uuid }
                    val goPay = (outcome.newStatus != null && outcome.newStatus != OrderStatus.CONFIRMED) ||
                        refreshed.isOnlineMethod
                    _uiState.update { state ->
                        val cur = state.content as? TrackContentState.Loaded ?: return@update state
                        state.copy(
                            content = cur.copy(
                                order = refreshed,
                                isMutating = false,
                                priceAgreedConfirmed = !goPay,
                            ),
                            noticeCode = if (goPay) TrackNotice.AGREE_ONLINE else TrackNotice.AGREE_CASH,
                        )
                    }
                    onOrderMutated()
                    if (goPay) {
                        delay(700L)
                        onGoPay(orderNo)
                    }
                }

                is ConfirmPriceOutcome.Failure -> {
                    _uiState.update { state ->
                        val cur = state.content as? TrackContentState.Loaded ?: return@update state
                        state.copy(
                            content = cur.copy(isMutating = false),
                            noticeCode = mapMutationError(outcome.errorCode),
                            noticeRaw = outcome.rawMessage,
                        )
                    }
                }
            }
        }
    }

    fun onLocatingUser() {
        _uiState.update { it.copy(noticeCode = TrackNotice.LOCATING) }
    }

    fun onUserLocationFound(point: GeoPoint) {
        _uiState.update { state ->
            val cur = state.content as? TrackContentState.Loaded
            state.copy(
                content = cur?.copy(userLocation = point) ?: state.content,
                noticeCode = TrackNotice.LOC_FOUND,
            )
        }
    }

    fun onUserLocationDenied() {
        _uiState.update { it.copy(noticeCode = TrackNotice.LOC_DENIED) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(noticeCode = null, noticeRaw = "") }
    }

    private fun mapMutationError(code: MutationErrorCode): TrackNotice = when (code) {
        MutationErrorCode.SESSION_OLD -> TrackNotice.ERR_SESSION_OLD
        MutationErrorCode.NOT_YOUR_ORDER -> TrackNotice.ERR_NOT_YOUR_ORDER
        MutationErrorCode.PRICE_NOT_SET -> TrackNotice.ERR_PRICE_NOT_SET
        MutationErrorCode.NOT_WAITING_CONFIRM -> TrackNotice.ERR_NOT_WAITING_CONFIRM
        MutationErrorCode.NOT_WAITING_PAYMENT -> TrackNotice.ERR_NOT_WAITING_PAYMENT
        MutationErrorCode.CANNOT_CANCEL -> TrackNotice.ERR_CANNOT_CANCEL
        MutationErrorCode.NOT_APPROVED_YET -> TrackNotice.ERR_NOT_APPROVED_YET
        MutationErrorCode.STATUS_CHANGED -> TrackNotice.ERR_STATUS_CHANGED
        MutationErrorCode.SERVER_ARABIC -> TrackNotice.ERR_SERVER_ARABIC
        MutationErrorCode.GENERIC -> TrackNotice.ERR_GENERIC
    }

    override fun onCleared() {
        super.onCleared()
        stopWatching()
    }

    class Factory(
        private val repository: WasaliRepository,
        private val geocodingService: GeocodingService,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TrackViewModel(repository, geocodingService) as T
        }
    }
}

object TrackFormatters {
    fun formatDistanceArabic(distanceMeters: Double): String {
        return if (distanceMeters < 100.0) {
            "أقل من ١٠٠ متر"
        } else {
            val tenths = ((distanceMeters / 100.0).roundToLong() / 10.0)
            val num = if (tenths % 1.0 == 0.0) tenths.toInt().toString() else tenths.toString()
            "${WasaliFormatters.toArabicDigits(num)} كم"
        }
    }

    fun buildEtaShort(leg: DrivingLeg, stale: Boolean): String {
        val approx = if (leg.isStraightLineFallback) " (خط مباشر)" else ""
        val kmTxt = formatDistanceArabic(leg.distanceMeters)

        val core = if (leg.durationSeconds < 60.0) {
            "فاضل أقل من دقيقة · $kmTxt$approx"
        } else {
            val min = (leg.durationSeconds / 60.0).roundToLong().coerceAtLeast(1L)
            val minTxt = formatMinutesArabic(min)
            "فاضل $minTxt · $kmTxt$approx"
        }
        return if (stale) "آخر تقدير: $core" else core
    }

    fun buildEtaSentence(leg: DrivingLeg, isDropStage: Boolean, stale: Boolean): String {
        val approx = if (leg.isStraightLineFallback) "تقريبًا " else ""
        val kmTxt = formatDistanceArabic(leg.distanceMeters)
        val minTxt = if (leg.durationSeconds < 60.0) {
            "أقل من دقيقة"
        } else {
            formatMinutesArabic((leg.durationSeconds / 60.0).roundToLong().coerceAtLeast(1L))
        }
        val suffix = if (isDropStage) " ويوصل لك" else " ويوصل للاستلام"
        val line = "${approx}المندوب فاضل له $kmTxt / $minTxt$suffix"
        return if (stale) "آخر تقدير: $line" else line
    }

    fun buildFreshness(ping: CourierLocationPing?, nowMillis: Long): Pair<String, Boolean> {
        if (ping == null) return "" to false
        val ageSec = ((nowMillis - ping.updatedAtMillis) / 1000L).coerceAtLeast(0L)
        val clock = WasaliFormatters.formatArabicClockTime(ping.updatedAtMillis)
        val ago = WasaliFormatters.formatCourierAgo(ageSec)
        return when {
            ageSec >= 120L ->
                "موقع المندوب مش بيتحدث — آخر تحديث من $ago" to true
            ping.speed != null && ping.speed < 0.4 && ageSec >= 25L ->
                "المندوب واقف دلوقتي · آخر تحديث ${clock.ifBlank { ago }}" to false
            else -> {
                val base = "آخر تحديث ${clock.ifBlank { ago }}"
                val extra = if (ageSec >= 40L) " (من $ago)" else ""
                "$base$extra" to false
            }
        }
    }

    private fun formatMinutesArabic(min: Long): String {
        return if (min < 60L) {
            "${WasaliFormatters.toArabicDigits(min.toString())} ${if (min <= 10L) "دقايق" else "دقيقة"}"
        } else {
            val hh = min / 60L
            val mm = min % 60L
            val hPart = "${WasaliFormatters.toArabicDigits(hh.toString())} ساعة"
            val mPart = if (mm > 0L) " و${WasaliFormatters.toArabicDigits(mm.toString())} دقيقة" else ""
            "$hPart$mPart"
        }
    }
}
