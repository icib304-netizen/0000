package com.example.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CreateOrderOutcome
import com.example.data.CreateOrderRequest
import com.example.data.GeoPoint
import com.example.data.GeocodingService
import com.example.data.OrderErrorCode
import com.example.data.OrderKind
import com.example.data.WasaliRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PayChoice(val dbMethod: String) {
    ONLINE("etisalat"),
    CASH("cash"),
}

sealed interface LocAutoState {
    data object Detecting : LocAutoState
    data object Detected : LocAutoState
    data class WeakAccuracy(val accuracyMeters: Int) : LocAutoState
    data object NeedPermission : LocAutoState
    data object Failed : LocAutoState
}

sealed interface OrderNotice {
    data class MissingFields(val fieldLabels: List<String>) : OrderNotice
    data object PinRequired : OrderNotice
    data object InvalidPhone : OrderNotice
    data class SubmitError(val code: OrderErrorCode, val rawMessage: String = "") : OrderNotice
    data class Created(val orderNo: String) : OrderNotice
}

data class OrderFormFields(
    val pickupAddress: String = "",
    val pickupLandmark: String = "",
    val pickupPhone: String = "",
    val itemTitle: String = "",
    val notes: String = "",
    val dropoffAddress: String = "",
    val dropoffLandmark: String = "",
    val dropoffPhone: String = "",
)

data class OrderUiState(
    val kind: OrderKind = OrderKind.DELIVER,
    val deliverFields: OrderFormFields = OrderFormFields(),
    val buyFields: OrderFormFields = OrderFormFields(),
    val rideFields: OrderFormFields = OrderFormFields(),
    val payment: PayChoice = PayChoice.CASH,
    val pickupPoint: GeoPoint? = null,
    val dropoffPoint: GeoPoint? = null,
    val locAuto: LocAutoState = LocAutoState.Detecting,
    val mapDialogOpen: Boolean = false,
    val mapGpsAccuracy: Float? = null,
    val isSubmitting: Boolean = false,
    val phoneErrorField: String? = null, // "pickup_phone" or "dropoff_phone"
    val notice: OrderNotice? = null,
    val noticeTick: Int = 0,
) {
    val activeFields: OrderFormFields
        get() = when (kind) {
            OrderKind.DELIVER -> deliverFields
            OrderKind.BUY -> buyFields
            OrderKind.RIDE -> rideFields
        }

    fun withUpdatedActiveFields(transform: (OrderFormFields) -> OrderFormFields): OrderUiState =
        when (kind) {
            OrderKind.DELIVER -> copy(deliverFields = transform(deliverFields))
            OrderKind.BUY -> copy(buyFields = transform(buyFields))
            OrderKind.RIDE -> copy(rideFields = transform(rideFields))
        }
}

class OrderViewModel(
    private val repository: WasaliRepository,
    val geocodingService: GeocodingService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    private val phoneRegex = Regex("^01[0-9]{9}$")

    fun setInitialKind(kind: OrderKind) {
        val defaultPay = if (kind == OrderKind.BUY) PayChoice.ONLINE else PayChoice.CASH
        val lastPos = geocodingService.getLastPosition()
        _uiState.update {
            it.copy(
                kind = kind,
                payment = defaultPay,
                pickupPoint = it.pickupPoint ?: lastPos,
                phoneErrorField = null,
                notice = null,
            )
        }
    }

    fun selectKind(kind: OrderKind) {
        val defaultPay = if (kind == OrderKind.BUY) PayChoice.ONLINE else PayChoice.CASH
        _uiState.update {
            it.copy(
                kind = kind,
                payment = defaultPay,
                phoneErrorField = null,
            )
        }
    }

    fun selectPayment(choice: PayChoice) {
        _uiState.update { it.copy(payment = choice) }
    }

    fun onPickupAddressChange(value: String) {
        _uiState.update { it.withUpdatedActiveFields { f -> f.copy(pickupAddress = value) } }
    }

    fun onPickupLandmarkChange(value: String) {
        _uiState.update { it.withUpdatedActiveFields { f -> f.copy(pickupLandmark = value) } }
    }

    fun onPickupPhoneChange(raw: String) {
        val digits = raw.filter { it in '0'..'9' }.take(11)
        _uiState.update {
            val clearErr = if (it.phoneErrorField == "pickup_phone" && (digits.isEmpty() || phoneRegex.matches(digits))) null else it.phoneErrorField
            it.withUpdatedActiveFields { f -> f.copy(pickupPhone = digits) }
                .copy(phoneErrorField = clearErr)
        }
    }

    fun onPickupPhoneBlur() {
        val phone = _uiState.value.activeFields.pickupPhone
        if (phone.isNotEmpty() && !phoneRegex.matches(phone)) {
            _uiState.update {
                it.copy(
                    phoneErrorField = "pickup_phone",
                    notice = OrderNotice.InvalidPhone,
                    noticeTick = it.noticeTick + 1,
                )
            }
        }
    }

    fun onItemTitleChange(value: String) {
        _uiState.update { it.withUpdatedActiveFields { f -> f.copy(itemTitle = value) } }
    }

    fun onNotesChange(value: String) {
        _uiState.update { it.withUpdatedActiveFields { f -> f.copy(notes = value) } }
    }

    fun onDropoffAddressChange(value: String) {
        _uiState.update { it.withUpdatedActiveFields { f -> f.copy(dropoffAddress = value) } }
    }

    fun onDropoffLandmarkChange(value: String) {
        _uiState.update { it.withUpdatedActiveFields { f -> f.copy(dropoffLandmark = value) } }
    }

    fun onDropoffPhoneChange(raw: String) {
        val digits = raw.filter { it in '0'..'9' }.take(11)
        _uiState.update {
            val clearErr = if (it.phoneErrorField == "dropoff_phone" && (digits.isEmpty() || phoneRegex.matches(digits))) null else it.phoneErrorField
            it.withUpdatedActiveFields { f -> f.copy(dropoffPhone = digits) }
                .copy(phoneErrorField = clearErr)
        }
    }

    fun onDropoffPhoneBlur() {
        val phone = _uiState.value.activeFields.dropoffPhone
        if (phone.isNotEmpty() && !phoneRegex.matches(phone)) {
            _uiState.update {
                it.copy(
                    phoneErrorField = "dropoff_phone",
                    notice = OrderNotice.InvalidPhone,
                    noticeTick = it.noticeTick + 1,
                )
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.update { it.copy(locAuto = LocAutoState.NeedPermission) }
    }

    fun onLocationDetecting() {
        _uiState.update { it.copy(locAuto = LocAutoState.Detecting) }
    }

    fun onLocationFailed() {
        _uiState.update { it.copy(locAuto = LocAutoState.Failed) }
    }

    fun onAutoLocationFix(point: GeoPoint, fillAddressIfEmpty: Boolean = true) {
        geocodingService.saveLastPosition(point)
        val acc = point.accuracyMeters?.toInt()
        val locState = if (acc != null && acc > 100) {
            LocAutoState.WeakAccuracy(acc)
        } else {
            LocAutoState.Detected
        }
        _uiState.update {
            it.copy(
                pickupPoint = point,
                locAuto = locState,
                mapGpsAccuracy = point.accuracyMeters,
            )
        }
        if (fillAddressIfEmpty) {
            viewModelScope.launch {
                val resolved = geocodingService.reverseGeocode(point.lat, point.lng)
                if (!resolved.isNullOrBlank()) {
                    _uiState.update { state ->
                        if (state.activeFields.pickupAddress.isBlank()) {
                            state.withUpdatedActiveFields { f -> f.copy(pickupAddress = resolved) }
                        } else {
                            state
                        }
                    }
                }
            }
        }
    }

    fun openMapDialog() {
        _uiState.update { it.copy(mapDialogOpen = true) }
    }

    fun closeMapDialog() {
        _uiState.update { it.copy(mapDialogOpen = false) }
    }

    fun confirmMapLocation(point: GeoPoint, address: String) {
        geocodingService.saveLastPosition(point)
        val acc = point.accuracyMeters?.toInt()
        _uiState.update { state ->
            state.withUpdatedActiveFields { f ->
                f.copy(pickupAddress = if (address.isNotBlank() && address != "حدد مكانك على الخريطة") address else f.pickupAddress)
            }.copy(
                pickupPoint = point,
                mapDialogOpen = false,
                mapGpsAccuracy = point.accuracyMeters,
                locAuto = if (acc != null && acc > 100) LocAutoState.WeakAccuracy(acc) else LocAutoState.Detected,
            )
        }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    fun mapCenterOrFallback(): GeoPoint =
        _uiState.value.pickupPoint
            ?: geocodingService.getLastPosition()
            ?: GeocodingService.DEFAULT_CENTER

    /**
     * Strictly mirrors HTML validation and WZDB.createOrder contract.
     */
    fun submitOrder(
        pickupLabel: String,
        itemLabel: String,
        dropoffLabel: String,
        dropoffPhoneLabel: String,
        onCreated: (orderNo: String) -> Unit,
    ) {
        val state = _uiState.value
        if (state.isSubmitting) return

        val fields = state.activeFields
        val missing = buildList {
            if (fields.pickupAddress.isBlank()) add(pickupLabel)
            if (fields.itemTitle.isBlank()) add(itemLabel)
            if (fields.dropoffAddress.isBlank()) add(dropoffLabel)
            if (fields.dropoffPhone.isBlank()) add(dropoffPhoneLabel)
        }
        if (missing.isNotEmpty()) {
            _uiState.update {
                it.copy(
                    notice = OrderNotice.MissingFields(missing),
                    noticeTick = it.noticeTick + 1,
                )
            }
            return
        }

        if (!phoneRegex.matches(fields.dropoffPhone)) {
            _uiState.update {
                it.copy(
                    phoneErrorField = "dropoff_phone",
                    notice = OrderNotice.InvalidPhone,
                    noticeTick = it.noticeTick + 1,
                )
            }
            return
        }
        if (fields.pickupPhone.isNotEmpty() && !phoneRegex.matches(fields.pickupPhone)) {
            _uiState.update {
                it.copy(
                    phoneErrorField = "pickup_phone",
                    notice = OrderNotice.InvalidPhone,
                    noticeTick = it.noticeTick + 1,
                )
            }
            return
        }

        // Strict HTML contract: no confirmed pickup pin means no order insert
        val pickup = state.pickupPoint
        if (pickup == null) {
            _uiState.update {
                it.copy(
                    notice = OrderNotice.PinRequired,
                    noticeTick = it.noticeTick + 1,
                )
            }
            return
        }

        val landmark = when (state.kind) {
            OrderKind.RIDE -> fields.pickupLandmark.trim()
            else -> fields.dropoffLandmark.trim().ifBlank { fields.pickupLandmark.trim() }
        }
        val phone = fields.dropoffPhone.ifBlank { fields.pickupPhone }

        val request = CreateOrderRequest(
            kind = state.kind,
            title = fields.itemTitle.trim(),
            pickupAddress = fields.pickupAddress.trim(),
            dropoffAddress = fields.dropoffAddress.trim(),
            customerPhone = phone,
            paymentMethod = state.payment.dbMethod,
            notes = fields.notes.trim(),
            dropoffNotes = landmark,
            pickupLat = pickup.lat,
            pickupLng = pickup.lng,
            dropoffLat = state.dropoffPoint?.lat,
            dropoffLng = state.dropoffPoint?.lng,
        )

        _uiState.update { it.copy(isSubmitting = true, notice = null) }
        viewModelScope.launch {
            when (val outcome = repository.createOrder(request)) {
                is CreateOrderOutcome.Created -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            notice = OrderNotice.Created(outcome.orderNo),
                            noticeTick = it.noticeTick + 1,
                        )
                    }
                    onCreated(outcome.orderNo)
                }

                is CreateOrderOutcome.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            notice = OrderNotice.SubmitError(outcome.errorCode, outcome.rawMessage),
                            noticeTick = it.noticeTick + 1,
                        )
                    }
                }
            }
        }
    }

    class Factory(
        private val repository: WasaliRepository,
        private val geocodingService: GeocodingService,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OrderViewModel(repository, geocodingService) as T
        }
    }
}
