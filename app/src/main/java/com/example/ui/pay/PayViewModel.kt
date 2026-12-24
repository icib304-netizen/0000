package com.example.ui.pay

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ConfirmPriceOutcome
import com.example.data.MutationErrorCode
import com.example.data.OrderStatus
import com.example.data.PayMethodType
import com.example.data.PaymentSettings
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.data.WasaliRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PayStage {
    LOADING,
    MISSING,
    NO_PRICE,
    AGREE,
    PAY,
    REJECTED,
    WAITING,
    CANCELLED,
    CASH,
    CASH_DONE,
    DONE,
}

data class PickedReceipt(
    val fileName: String,
    val contentType: String,
    val bytes: ByteArray,
) {
    val sizeMbLabel: String
        get() {
            val mb = bytes.size / 1048576.0
            val rounded = kotlin.math.round(mb * 10.0) / 10.0
            return "$rounded MB · PNG/JPG"
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickedReceipt) return false
        return fileName == other.fileName &&
            contentType == other.contentType &&
            bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + contentType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

sealed interface PayNotice {
    data class Resource(val resId: Int, val arg: String? = null) : PayNotice
    data class Text(val message: String) : PayNotice
}

data class PayUiState(
    val requestedOrderNo: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isMissing: Boolean = false,
    val isMutating: Boolean = false,
    val order: WasaliOrder? = null,
    val settings: PaymentSettings? = null,
    val selectedMethod: PayMethodType = PayMethodType.ETISALAT,
    val selectedRoute: String = "online",
    val senderPhone: String = "",
    val pickedReceipt: PickedReceipt? = null,
    val notice: PayNotice? = null,
) {
    val methodSet: Boolean
        get() = order?.paymentMethod?.trim()?.isNotBlank() == true

    val routeNow: String
        get() {
            val raw = order?.paymentMethod?.trim()?.lowercase().orEmpty()
            return when {
                raw == "cash" -> "cash"
                raw == "etisalat" || raw == "vodafone" || raw == "instapay" -> "online"
                selectedRoute == "cash" || selectedRoute == "online" -> selectedRoute
                else -> "online"
            }
        }

    val validPrice: Double?
        get() = order?.price?.takeIf { it.isFinite() && it > 0.0 }

    val stage: PayStage
        get() {
            if (isLoading && order == null) return PayStage.LOADING
            val current = order
            if (isMissing || current == null) return PayStage.MISSING

            val hasPrice = validPrice != null
            val cashAllowed = settings?.cashEnabled != false
            val st = current.status

            if (routeNow == "cash" && cashAllowed &&
                (st == OrderStatus.PENDING_PRICE || st == OrderStatus.AWAITING_PAYMENT)
            ) {
                return PayStage.CASH
            }
            if (st == OrderStatus.PENDING_PRICE) return PayStage.NO_PRICE
            if (st == OrderStatus.AWAITING_PAYMENT) {
                if (!hasPrice) return PayStage.NO_PRICE
                return if (current.priceAgreedAt != null) PayStage.PAY else PayStage.AGREE
            }
            if (st == OrderStatus.REJECTED) return PayStage.REJECTED
            if (st == OrderStatus.PENDING_TRANSFER) return PayStage.WAITING
            if (st == OrderStatus.CANCELLED) return PayStage.CANCELLED
            if (routeNow == "cash") return PayStage.CASH_DONE
            return PayStage.DONE
        }

    val showOnlineForm: Boolean
        get() = stage == PayStage.PAY || stage == PayStage.REJECTED

    val showRouteChooser: Boolean
        get() = !methodSet && (stage == PayStage.PAY || stage == PayStage.CASH || stage == PayStage.REJECTED)

    val showBanner: Boolean
        get() = stage == PayStage.PAY || stage == PayStage.AGREE || stage == PayStage.REJECTED

    val formattedPriceNum: String
        get() = WasaliFormatters.moneyNum(validPrice)
}

class PayViewModel(
    private val repository: WasaliRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PayUiState())
    val uiState: StateFlow<PayUiState> = _uiState.asStateFlow()

    fun load(
        orderNo: String,
        onRedirectOrders: () -> Unit,
    ) {
        val cleanNo = orderNo.trim()
        val sameOrder = _uiState.value.requestedOrderNo.equals(cleanNo, ignoreCase = true) &&
            _uiState.value.order != null
        if (!sameOrder) {
            _uiState.update {
                PayUiState(
                    requestedOrderNo = cleanNo,
                    isLoading = true,
                    senderPhone = repository.currentSession()?.phone
                        ?.filter { ch -> ch.isDigit() }
                        ?.take(11)
                        .orEmpty(),
                )
            }
        }
        viewModelScope.launch {
            fetchPayData(
                orderNo = cleanNo,
                userInitiated = false,
                onRedirectOrders = onRedirectOrders,
            )
        }
    }

    fun refreshNow(
        userInitiated: Boolean = false,
        onRedirectOrders: () -> Unit = {},
    ) {
        val cleanNo = _uiState.value.requestedOrderNo
        viewModelScope.launch {
            if (userInitiated) {
                _uiState.update { it.copy(isRefreshing = true) }
            }
            fetchPayData(
                orderNo = cleanNo,
                userInitiated = userInitiated,
                onRedirectOrders = onRedirectOrders,
            )
        }
    }

    private suspend fun fetchPayData(
        orderNo: String,
        userInitiated: Boolean,
        onRedirectOrders: () -> Unit,
    ) {
        coroutineScope {
            val ordersDeferred = async { repository.fetchAllOrders(limit = 60) }
            val settingsDeferred = async { repository.fetchPaymentSettings() }

            val ordersResult = ordersDeferred.await()
            val settings = settingsDeferred.await() ?: _uiState.value.settings

            ordersResult.fold(
                onSuccess = { list ->
                    val hit: WasaliOrder? = if (orderNo.isBlank()) {
                        val open = list.filter {
                            it.status != OrderStatus.DELIVERED && it.status != OrderStatus.CANCELLED
                        }
                        when {
                            open.size == 1 -> open.first()
                            open.size > 1 -> {
                                _uiState.update { it.copy(isLoading = false, isRefreshing = false) }
                                onRedirectOrders()
                                return@fold
                            }
                            else -> null
                        }
                    } else {
                        val want = orderNo.removePrefix("#").lowercase()
                        list.firstOrNull { row ->
                            row.orderNo.lowercase().contains(want) ||
                                row.uuid.equals(orderNo, ignoreCase = true)
                        }
                    }

                    if (hit == null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isMissing = true,
                                order = null,
                                settings = settings,
                            )
                        }
                        return@fold
                    }

                    val existingOrderId = _uiState.value.order?.uuid
                    val initialMethod = if (existingOrderId == hit.uuid) {
                        _uiState.value.selectedMethod
                    } else {
                        resolveInitialMethod(hit.paymentMethod, settings)
                    }

                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isMissing = false,
                            order = hit,
                            settings = settings,
                            selectedMethod = initialMethod,
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isMissing = it.order == null && !userInitiated,
                            settings = settings,
                        )
                    }
                },
            )
        }
    }

    private fun resolveInitialMethod(rawPaymentMethod: String, settings: PaymentSettings?): PayMethodType {
        val raw = rawPaymentMethod.trim().lowercase()
        if (raw == "instapay" || raw == "vodafone" || raw == "etisalat") {
            return PayMethodType.from(raw)
        }
        if (settings != null) {
            val firstValid = PayMethodType.entries.firstOrNull { settings.isValidFor(it) }
            if (firstValid != null) return firstValid
        }
        return PayMethodType.ETISALAT
    }

    fun selectMethod(method: PayMethodType) {
        _uiState.update { it.copy(selectedMethod = method) }
    }

    fun selectRoute(route: String) {
        if (route == "online" || route == "cash") {
            _uiState.update { it.copy(selectedRoute = route) }
        }
    }

    fun onSenderPhoneChange(raw: String) {
        val cleaned = raw.filter { it.isDigit() }.take(11)
        _uiState.update { it.copy(senderPhone = cleaned) }
    }

    fun showCopiedNotice(isAmount: Boolean) {
        val resId = if (isAmount) R.string.pay_toast_copied_amt else R.string.pay_toast_copied_num
        _uiState.update { it.copy(notice = PayNotice.Resource(resId)) }
    }

    fun onReceiptPicked(context: Context, uri: Uri) {
        viewModelScope.launch {
            val outcome = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = context.contentResolver
                    val mime = resolver.getType(uri)?.lowercase().orEmpty()
                    var displayName = "receipt.jpg"
                    var reportedSize = -1L

                    resolver.query(uri, null, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (nameIdx >= 0) {
                                displayName = cursor.getString(nameIdx)?.takeIf { it.isNotBlank() } ?: displayName
                            }
                            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                                reportedSize = cursor.getLong(sizeIdx)
                            }
                        }
                    }

                    val isAllowedType = mime == "image/png" || mime == "image/jpeg" || mime == "image/jpg" ||
                        displayName.endsWith(".png", ignoreCase = true) ||
                        displayName.endsWith(".jpg", ignoreCase = true) ||
                        displayName.endsWith(".jpeg", ignoreCase = true)
                    if (!isAllowedType) {
                        return@runCatching Result.failure<PickedReceipt>(IllegalArgumentException("bad_type"))
                    }

                    if (reportedSize > MAX_RECEIPT_BYTES) {
                        return@runCatching Result.failure<PickedReceipt>(IllegalArgumentException("too_big"))
                    }

                    val bytes = resolver.openInputStream(uri)?.use { input ->
                        input.readBytes()
                    } ?: return@runCatching Result.failure<PickedReceipt>(IllegalStateException("read_failed"))

                    if (bytes.size > MAX_RECEIPT_BYTES) {
                        return@runCatching Result.failure<PickedReceipt>(IllegalArgumentException("too_big"))
                    }

                    val resolvedMime = when {
                        mime == "image/png" || displayName.endsWith(".png", ignoreCase = true) -> "image/png"
                        else -> "image/jpeg"
                    }
                    Result.success(
                        PickedReceipt(
                            fileName = displayName,
                            contentType = resolvedMime,
                            bytes = bytes,
                        ),
                    )
                }.getOrElse { Result.failure(it) }
            }

            outcome.fold(
                onSuccess = { picked ->
                    _uiState.update { it.copy(pickedReceipt = picked) }
                },
                onFailure = { ex ->
                    val resId = when (ex.message) {
                        "bad_type" -> R.string.pay_toast_bad_type
                        "too_big" -> R.string.pay_toast_too_big
                        else -> R.string.pay_toast_bad_type
                    }
                    _uiState.update { it.copy(notice = PayNotice.Resource(resId)) }
                },
            )
        }
    }

    fun clearReceipt() {
        _uiState.update { it.copy(pickedReceipt = null) }
    }

    fun agreePrice(
        onOrderMutated: () -> Unit,
        onNavigateTrack: (String) -> Unit,
    ) {
        val currentOrder = _uiState.value.order ?: return
        if (_uiState.value.isMutating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            when (val res = repository.confirmOrderPrice(currentOrder.uuid)) {
                is ConfirmPriceOutcome.Confirmed -> {
                    val newStatus = res.newStatus
                    if (newStatus != null &&
                        newStatus != OrderStatus.AWAITING_PAYMENT &&
                        newStatus != OrderStatus.PENDING_PRICE &&
                        newStatus != OrderStatus.REJECTED
                    ) {
                        _uiState.update {
                            it.copy(
                                isMutating = false,
                                notice = PayNotice.Resource(R.string.pay_toast_price_agreed_done),
                            )
                        }
                        onOrderMutated()
                        delay(800L)
                        onNavigateTrack(currentOrder.orderNo)
                    } else {
                        _uiState.update { state ->
                            state.copy(
                                isMutating = false,
                                order = state.order?.copy(priceAgreedAt = "agreed"),
                                notice = PayNotice.Resource(R.string.pay_toast_price_agreed),
                            )
                        }
                        onOrderMutated()
                        refreshNow(userInitiated = false)
                    }
                }

                is ConfirmPriceOutcome.Failure -> {
                    if (currentOrder.priceAgreedAt != null) {
                        _uiState.update { it.copy(isMutating = false) }
                        refreshNow(userInitiated = false)
                    } else {
                        val notice = mapConfirmFailureNotice(res.errorCode, res.rawMessage)
                        _uiState.update { it.copy(isMutating = false, notice = notice) }
                    }
                }
            }
        }
    }

    fun confirmCashOrder(
        onOrderMutated: () -> Unit,
        onNavigateTrack: (String) -> Unit,
    ) {
        val currentOrder = _uiState.value.order ?: return
        if (_uiState.value.isMutating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            when (val res = repository.confirmOrderPrice(currentOrder.uuid)) {
                is ConfirmPriceOutcome.Confirmed -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notice = PayNotice.Resource(R.string.pay_toast_cash_ok),
                        )
                    }
                    onOrderMutated()
                    delay(800L)
                    onNavigateTrack(currentOrder.orderNo)
                }

                is ConfirmPriceOutcome.Failure -> {
                    val notice = mapConfirmFailureNotice(res.errorCode, res.rawMessage)
                    _uiState.update { it.copy(isMutating = false, notice = notice) }
                }
            }
        }
    }

    fun switchToCashFromOnline(
        onOrderMutated: () -> Unit,
        onNavigateTrack: (String) -> Unit,
    ) {
        val currentOrder = _uiState.value.order ?: return
        if (_uiState.value.isMutating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            val result = repository.payCash(currentOrder.uuid)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notice = PayNotice.Resource(R.string.pay_toast_cash_ok),
                        )
                    }
                    onOrderMutated()
                    delay(800L)
                    onNavigateTrack(currentOrder.orderNo)
                },
                onFailure = { ex ->
                    val errText = repository.dbErrorText(ex)
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notice = PayNotice.Resource(R.string.pay_toast_cash_failed, errText),
                        )
                    }
                },
            )
        }
    }

    fun submitTransfer(
        onOrderMutated: () -> Unit,
        onNavigateTrack: (String) -> Unit,
    ) {
        val state = _uiState.value
        val currentOrder = state.order ?: return
        if (state.isMutating) return

        val receipt = state.pickedReceipt
        if (receipt == null) {
            _uiState.update { it.copy(notice = PayNotice.Resource(R.string.pay_toast_pick_first)) }
            return
        }

        val cleanSender = state.senderPhone.replace(Regex("""\s+"""), "")
        if (!SENDER_PHONE_REGEX.matches(cleanSender)) {
            _uiState.update { it.copy(notice = PayNotice.Resource(R.string.pay_toast_sender_invalid)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            val uploadRes = repository.uploadReceipt(
                orderUuid = currentOrder.uuid,
                fileName = receipt.fileName,
                contentType = receipt.contentType,
                bytes = receipt.bytes,
            )
            val receiptPath = uploadRes.getOrElse { ex ->
                val errText = repository.dbErrorText(ex)
                _uiState.update {
                    it.copy(
                        isMutating = false,
                        notice = PayNotice.Resource(R.string.pay_toast_transfer_failed, errText),
                    )
                }
                return@launch
            }

            val proofRes = repository.submitPaymentProof(
                orderUuid = currentOrder.uuid,
                method = state.selectedMethod.key,
                amount = currentOrder.price,
                receiptPath = receiptPath,
                senderPhone = cleanSender,
            )
            proofRes.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notice = PayNotice.Resource(R.string.pay_toast_transfer_sent),
                        )
                    }
                    onOrderMutated()
                    delay(850L)
                    onNavigateTrack(currentOrder.orderNo)
                },
                onFailure = { ex ->
                    val errText = repository.dbErrorText(ex)
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            notice = PayNotice.Resource(R.string.pay_toast_transfer_failed, errText),
                        )
                    }
                },
            )
        }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    private fun mapConfirmFailureNotice(code: MutationErrorCode, raw: String): PayNotice = when (code) {
        MutationErrorCode.NOT_YOUR_ORDER -> PayNotice.Resource(R.string.err_not_your_order)
        MutationErrorCode.PRICE_NOT_SET -> PayNotice.Resource(R.string.err_price_not_set)
        MutationErrorCode.NOT_WAITING_CONFIRM -> PayNotice.Resource(R.string.err_not_waiting_confirm)
        MutationErrorCode.NOT_WAITING_PAYMENT -> PayNotice.Resource(R.string.err_not_waiting_payment)
        MutationErrorCode.SESSION_OLD -> PayNotice.Resource(R.string.order_err_session_old)
        MutationErrorCode.STATUS_CHANGED -> PayNotice.Resource(R.string.order_err_status_changed)
        MutationErrorCode.SERVER_ARABIC -> if (raw.isNotBlank()) PayNotice.Text(raw) else PayNotice.Resource(R.string.pay_toast_price_agree_failed)
        else -> PayNotice.Resource(R.string.pay_toast_price_agree_failed)
    }

    class Factory(
        private val repository: WasaliRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PayViewModel(repository) as T
        }
    }

    companion object {
        private const val MAX_RECEIPT_BYTES = 5 * 1024 * 1024
        private val SENDER_PHONE_REGEX = Regex("""^01[0125]\d{8}$""")
    }
}
