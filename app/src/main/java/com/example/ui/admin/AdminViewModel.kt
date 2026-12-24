package com.example.ui.admin

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminCourierItem
import com.example.data.AdminCustomerItem
import com.example.data.AdminStatsSnapshot
import com.example.data.CreateCourierOutcome
import com.example.data.OrderMutationOutcome
import com.example.data.OrderStatus
import com.example.data.PaymentSettings
import com.example.data.PendingPaymentProof
import com.example.data.WasaliFormatters
import com.example.data.WasaliOrder
import com.example.data.WasaliRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AdminTab {
    HOME,
    ORDERS,
    PAYMENTS,
    MANAGE,
}

enum class AdminOrderFilter {
    NEW,
    ACTIVE,
    ALL,
}

enum class AdminManageSection {
    COURIERS,
    CUSTOMERS,
    SETTINGS,
}

data class AdminReceiptPreviewState(
    val isLoading: Boolean = false,
    val signedUrl: String? = null,
    val bitmap: Bitmap? = null,
    val error: String? = null,
)

data class AdminCreateCourierForm(
    val fullName: String = "",
    val phone: String = "",
    val code: String = "",
    val vehicle: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val message: String? = null,
    val isSuccess: Boolean = false,
)

data class AdminSettingsForm(
    val holderName: String = "",
    val etisalatNumber: String = "",
    val vodafoneNumber: String = "",
    val instapayHandle: String = "",
    val serviceArea: String = "",
    val deliveryScope: String = "",
    val workingHours: String = "",
    val whatsappNumber: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val savedOnce: Boolean = false,
)

data class AdminUiState(
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val currentTab: AdminTab = AdminTab.HOME,
    val orderFilter: AdminOrderFilter = AdminOrderFilter.NEW,
    val manageSection: AdminManageSection = AdminManageSection.COURIERS,
    val adminFullName: String = "صاحب الشغل",
    val searchQuery: String = "",
    val orders: List<WasaliOrder> = emptyList(),
    val pendingProofsByOrderId: Map<String, PendingPaymentProof> = emptyMap(),
    val receiptsByOrderId: Map<String, AdminReceiptPreviewState> = emptyMap(),
    val couriers: List<AdminCourierItem> = emptyList(),
    val customers: List<AdminCustomerItem> = emptyList(),
    val stats: AdminStatsSnapshot = AdminStatsSnapshot(),
    val pricingOrderUuids: Set<String> = emptySet(),
    val busyProofIds: Set<String> = emptySet(),
    val showCreateCourierSheet: Boolean = false,
    val createCourierForm: AdminCreateCourierForm = AdminCreateCourierForm(),
    val settingsForm: AdminSettingsForm = AdminSettingsForm(),
    val previewReceiptOrderId: String? = null,
    val noticeMessage: String? = null,
    val noticeTrigger: Int = 0,
    val loadError: String? = null,
) {
    val adminFirstName: String
        get() = adminFullName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "صاحب الشغل" }

    val newOrders: List<WasaliOrder>
        get() = orders.filter { it.status == OrderStatus.PENDING_PRICE }

    val pendingTransferOrders: List<WasaliOrder>
        get() = orders.filter { it.status == OrderStatus.PENDING_TRANSFER }

    val filteredOrders: List<WasaliOrder>
        get() {
            val base = when (orderFilter) {
                AdminOrderFilter.NEW -> orders.filter { it.status == OrderStatus.PENDING_PRICE }
                AdminOrderFilter.ACTIVE -> orders.filter { !it.status.isFinished }
                AdminOrderFilter.ALL -> orders
            }
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return base
            return base.filter { o ->
                val haystack = listOf(
                    o.shortId,
                    o.orderNo,
                    o.customerName,
                    o.customerPhone,
                    o.title,
                    o.pickupAddress,
                    o.dropoffAddress,
                ).joinToString(" ").lowercase()
                haystack.contains(q)
            }
        }

    val filteredPendingTransfers: List<WasaliOrder>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return pendingTransferOrders
            return pendingTransferOrders.filter { o ->
                listOf(
                    o.shortId,
                    o.customerName,
                    o.customerPhone,
                    o.title,
                ).joinToString(" ").lowercase().contains(q)
            }
        }
}

class AdminViewModel(
    private val repository: WasaliRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private var hasInitialized = false
    private val loadedReceiptPaths = mutableMapOf<String, String>()

    init {
        val session = repository.currentSession()
        if (session != null && session.role.equals("admin", ignoreCase = true)) {
            prepareInitialLoad()
        }
    }

    fun prepareInitialLoad() {
        val session = repository.currentSession()
        val displayName = session?.fullName?.trim().orEmpty().ifBlank { "صاحب الشغل" }
        _uiState.update { it.copy(adminFullName = displayName) }
        if (!hasInitialized) {
            hasInitialized = true
            refresh(userInitiated = false, initial = true)
        } else {
            refresh(userInitiated = false, initial = false)
        }
    }

    fun selectTab(tab: AdminTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun openManageSection(section: AdminManageSection) {
        _uiState.update { it.copy(currentTab = AdminTab.MANAGE, manageSection = section) }
    }

    fun selectOrderFilter(filter: AdminOrderFilter) {
        _uiState.update { it.copy(orderFilter = filter) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openCreateCourierSheet() {
        _uiState.update {
            it.copy(
                showCreateCourierSheet = true,
                createCourierForm = AdminCreateCourierForm(),
            )
        }
    }

    fun dismissCreateCourierSheet() {
        _uiState.update { it.copy(showCreateCourierSheet = false) }
    }

    fun updateCreateCourierForm(transform: (AdminCreateCourierForm) -> AdminCreateCourierForm) {
        _uiState.update { it.copy(createCourierForm = transform(it.createCourierForm)) }
    }

    fun updateSettingsForm(transform: (AdminSettingsForm) -> AdminSettingsForm) {
        _uiState.update {
            it.copy(settingsForm = transform(it.settingsForm).copy(savedOnce = false, errorMessage = null))
        }
    }

    fun openReceiptPreview(orderId: String) {
        _uiState.update { it.copy(previewReceiptOrderId = orderId) }
    }

    fun closeReceiptPreview() {
        _uiState.update { it.copy(previewReceiptOrderId = null) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(noticeMessage = null) }
    }

    fun showNotice(message: String) {
        _uiState.update {
            it.copy(noticeMessage = message, noticeTrigger = it.noticeTrigger + 1)
        }
    }

    fun refresh(userInitiated: Boolean = false, initial: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isInitialLoading = initial && state.orders.isEmpty(),
                    isRefreshing = userInitiated,
                    loadError = if (userInitiated || initial) null else state.loadError,
                )
            }

            val ordersDeferred = async { repository.fetchAllOrders(limit = 60) }
            val proofsDeferred = async { repository.fetchPendingPaymentProofs() }
            val couriersDeferred = async { repository.fetchAdminCouriers() }
            val customersDeferred = async { repository.fetchAdminCustomers() }
            val settingsDeferred = async {
                if (initial || !_uiState.value.settingsForm.isSaving) {
                    repository.fetchPaymentSettings()
                } else {
                    null
                }
            }

            val ordersRes = ordersDeferred.await()
            val proofsRes = proofsDeferred.await()
            val couriersRes = couriersDeferred.await()
            val customersRes = customersDeferred.await()
            val paymentSettings = settingsDeferred.await()

            val loadedOrders = ordersRes.getOrNull() ?: _uiState.value.orders
            val loadedProofs = proofsRes.getOrNull()?.associateBy { it.orderId }
                ?: _uiState.value.pendingProofsByOrderId
            val loadedCouriers = couriersRes.getOrNull() ?: _uiState.value.couriers
            val loadedCustomers = customersRes.getOrNull() ?: _uiState.value.customers
            val stats = computeStats(loadedOrders)
            val errMsg = ordersRes.exceptionOrNull()?.let { repository.dbErrorText(it) }

            _uiState.update { state ->
                val updatedSettingsForm = if (paymentSettings != null && (initial || userInitiated || state.settingsForm.holderName.isBlank())) {
                    AdminSettingsForm(
                        holderName = paymentSettings.holderName,
                        etisalatNumber = paymentSettings.etisalatNumber,
                        vodafoneNumber = paymentSettings.vodafoneNumber,
                        instapayHandle = paymentSettings.instapayHandle,
                        serviceArea = paymentSettings.serviceArea,
                        deliveryScope = paymentSettings.deliveryScope,
                        workingHours = paymentSettings.workingHours,
                        whatsappNumber = paymentSettings.whatsappNumber,
                    )
                } else {
                    state.settingsForm
                }
                state.copy(
                    isInitialLoading = false,
                    isRefreshing = false,
                    orders = loadedOrders,
                    pendingProofsByOrderId = loadedProofs,
                    couriers = loadedCouriers,
                    customers = loadedCustomers,
                    stats = stats,
                    settingsForm = updatedSettingsForm,
                    loadError = errMsg,
                )
            }

            // Load signed receipt previews lazily for pending transfer proofs
            loadedProofs.values.forEach { proof ->
                val path = proof.receiptPath
                if (!path.isNullOrBlank() && loadedReceiptPaths[proof.orderId] != path) {
                    loadReceiptPreview(proof.orderId, path)
                }
            }
        }
    }

    private fun loadReceiptPreview(orderId: String, receiptPath: String) {
        loadedReceiptPaths[orderId] = receiptPath
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    receiptsByOrderId = state.receiptsByOrderId +
                        (orderId to AdminReceiptPreviewState(isLoading = true)),
                )
            }
            val signedRes = repository.fetchSignedReceiptUrl(receiptPath)
            val signedUrl = signedRes.getOrNull()
            if (signedUrl.isNullOrBlank()) {
                _uiState.update { state ->
                    state.copy(
                        receiptsByOrderId = state.receiptsByOrderId +
                            (orderId to AdminReceiptPreviewState(
                                isLoading = false,
                                error = signedRes.exceptionOrNull()?.message ?: "مش قادرين نفتح صورة التحويل",
                            )),
                    )
                }
                return@launch
            }
            val bytes = repository.fetchReceiptBytes(signedUrl).getOrNull()
            val bitmap = if (bytes != null && bytes.isNotEmpty()) {
                runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }.getOrNull()
            } else {
                null
            }
            _uiState.update { state ->
                state.copy(
                    receiptsByOrderId = state.receiptsByOrderId +
                        (orderId to AdminReceiptPreviewState(
                            isLoading = false,
                            signedUrl = signedUrl,
                            bitmap = bitmap,
                            error = if (bitmap == null) "مش قادرين نعرض الصورة" else null,
                        )),
                )
            }
        }
    }

    fun sendOrderPrice(orderUuid: String, rawInput: String, onDone: () -> Unit = {}) {
        val cleaned = rawInput.trim()
            .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3').replace('٤', '4')
            .replace('٥', '5').replace('٦', '6').replace('٧', '7').replace('٨', '8').replace('٩', '9')
        val price = cleaned.toDoubleOrNull()
        if (price == null || price <= 0.0) {
            showNotice("اكتب سعر التوصيل الأول")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(pricingOrderUuids = it.pricingOrderUuids + orderUuid) }
            val result = repository.adminSetOrderPrice(orderUuid, price)
            _uiState.update { it.copy(pricingOrderUuids = it.pricingOrderUuids - orderUuid) }
            when (result) {
                is OrderMutationOutcome.Updated -> {
                    showNotice("اتبعت السعر للعميل، مستني موافقته")
                    onDone()
                    refresh(userInitiated = false)
                }
                is OrderMutationOutcome.Failure -> {
                    showNotice(
                        result.rawMessage.takeIf { it.isNotBlank() }?.let { "مقدرناش نحفظ السعر — $it" }
                            ?: "مقدرناش نحفظ السعر، جرب تاني",
                    )
                }
            }
        }
    }

    fun approvePaymentProof(orderUuid: String) {
        val proof = _uiState.value.pendingProofsByOrderId[orderUuid]
        if (proof == null) {
            showNotice("مفيش صف تحويل للطلب ده")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(busyProofIds = it.busyProofIds + orderUuid) }
            val res = repository.adminApproveProof(proof.id)
            _uiState.update { it.copy(busyProofIds = it.busyProofIds - orderUuid) }
            res.fold(
                onSuccess = {
                    showNotice("اتأكد التحويل، المندوب هيتحرك")
                    loadedReceiptPaths.remove(orderUuid)
                    refresh(userInitiated = false)
                },
                onFailure = { ex ->
                    showNotice("مقدرناش نأكد التحويل — ${repository.dbErrorText(ex)}")
                },
            )
        }
    }

    fun rejectPaymentProof(orderUuid: String, reason: String) {
        val trimmed = reason.trim()
        if (trimmed.length < 3) {
            showNotice("اكتب سبب الرفض الأول عشان العميل يعرفه")
            return
        }
        val proof = _uiState.value.pendingProofsByOrderId[orderUuid]
        if (proof == null) {
            showNotice("مفيش صف تحويل للطلب ده")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(busyProofIds = it.busyProofIds + orderUuid) }
            val res = repository.adminRejectProof(proof.id, trimmed)
            _uiState.update { it.copy(busyProofIds = it.busyProofIds - orderUuid) }
            res.fold(
                onSuccess = {
                    showNotice("اترفض التحويل، والسبب وصل للعميل")
                    loadedReceiptPaths.remove(orderUuid)
                    refresh(userInitiated = false)
                },
                onFailure = { ex ->
                    showNotice("مقدرناش نرفض — ${repository.dbErrorText(ex)}")
                },
            )
        }
    }

    fun submitCreateCourier() {
        val form = _uiState.value.createCourierForm
        val name = form.fullName.trim()
        val phone = form.phone.filter { it.isDigit() }
        val normalizedPhone = when {
            phone.startsWith("20") && phone.length == 12 -> "0${phone.drop(2)}"
            phone.startsWith("1") && phone.length == 10 -> "0$phone"
            else -> phone
        }
        if (name.isBlank()) {
            updateCreateCourierForm { it.copy(message = "اكتب الاسم", isSuccess = false) }
            return
        }
        if (!EGYPT_COURIER_PHONE_REGEX.matches(normalizedPhone)) {
            updateCreateCourierForm { it.copy(message = "رقم الموبايل مش مظبوط", isSuccess = false) }
            return
        }
        if (form.password.length < 6) {
            updateCreateCourierForm { it.copy(message = "الباسورد لازم ٦ حروف على الأقل", isSuccess = false) }
            return
        }
        viewModelScope.launch {
            updateCreateCourierForm { it.copy(isSubmitting = true, message = "بنعمل الحساب…", isSuccess = true) }
            val outcome = repository.adminCreateCourierAccount(
                fullName = name,
                phone = normalizedPhone,
                password = form.password,
                code = form.code.trim(),
                vehicle = form.vehicle.trim(),
            )
            when (outcome) {
                is CreateCourierOutcome.Created -> {
                    val codePart = if (!outcome.code.isNullOrBlank()) " — الكود ${outcome.code}" else ""
                    val msg = "تم إنشاء الحساب: ${outcome.fullName}$codePart. يدخل برقم ${outcome.phone} والباسورد اللي كتبته."
                    _uiState.update {
                        it.copy(
                            createCourierForm = AdminCreateCourierForm(
                                message = msg,
                                isSuccess = true,
                            ),
                        )
                    }
                    showNotice("تم إنشاء حساب المندوب")
                    refresh(userInitiated = false)
                }
                is CreateCourierOutcome.Failure -> {
                    updateCreateCourierForm {
                        it.copy(isSubmitting = false, message = outcome.message, isSuccess = false)
                    }
                }
            }
        }
    }

    fun savePaymentSettings() {
        val form = _uiState.value.settingsForm
        val holder = form.holderName.trim()
        val etisalat = form.etisalatNumber.filter { it.isDigit() }
        val vodafone = form.vodafoneNumber.filter { it.isDigit() }
        val errs = mutableListOf<String>()
        if (holder.isBlank()) errs += "اسم صاحب المحفظة مطلوب"
        if (etisalat.isNotEmpty() && !WALLET_PHONE_REGEX.matches(etisalat)) {
            errs += "رقم اتصالات لازم ١١ رقم ويبدأ بـ 01"
        }
        if (vodafone.isNotEmpty() && !WALLET_PHONE_REGEX.matches(vodafone)) {
            errs += "رقم فودافون لازم ١١ رقم ويبدأ بـ 01"
        }
        if (errs.isNotEmpty()) {
            _uiState.update {
                it.copy(settingsForm = it.settingsForm.copy(errorMessage = errs.joinToString(" • "), savedOnce = false))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(settingsForm = it.settingsForm.copy(isSaving = true, errorMessage = null, savedOnce = false))
            }
            val payload = PaymentSettings(
                holderName = holder,
                etisalatNumber = etisalat,
                vodafoneNumber = vodafone,
                instapayHandle = form.instapayHandle.trim(),
                serviceArea = form.serviceArea.trim(),
                deliveryScope = form.deliveryScope.trim(),
                workingHours = form.workingHours.trim(),
                whatsappNumber = form.whatsappNumber.trim(),
            )
            repository.adminSavePaymentSettings(payload).fold(
                onSuccess = { saved ->
                    _uiState.update {
                        it.copy(
                            settingsForm = AdminSettingsForm(
                                holderName = saved.holderName,
                                etisalatNumber = saved.etisalatNumber,
                                vodafoneNumber = saved.vodafoneNumber,
                                instapayHandle = saved.instapayHandle,
                                serviceArea = saved.serviceArea,
                                deliveryScope = saved.deliveryScope,
                                workingHours = saved.workingHours,
                                whatsappNumber = saved.whatsappNumber,
                                isSaving = false,
                                savedOnce = true,
                            ),
                        )
                    }
                    showNotice("اتحفظت بيانات الدفع، والعميل هيشوفها فورًا")
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            settingsForm = it.settingsForm.copy(
                                isSaving = false,
                                errorMessage = "النشر على السيرفر فشل، جرب تاني",
                            ),
                        )
                    }
                    showNotice("النشر على السيرفر فشل، جرب تاني")
                },
            )
        }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            repository.signOut()
            hasInitialized = false
            loadedReceiptPaths.clear()
            _uiState.value = AdminUiState(isInitialLoading = false)
            onSignedOut()
        }
    }

    private fun computeStats(orders: List<WasaliOrder>): AdminStatsSnapshot {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfTodayMs = cal.timeInMillis
        val today = orders.filter { order ->
            val createdMs = WasaliFormatters.parseIsoMillis(order.createdAtRaw) ?: 0L
            createdMs >= startOfTodayMs
        }
        val todayNeedPrice = today.count { it.status == OrderStatus.PENDING_PRICE }
        val confirmedToday = today.filter { it.status == OrderStatus.CONFIRMED }
        val confirmedTodayAmount = confirmedToday.sumOf { it.price ?: 0.0 }
        val withCouriers = orders.filter {
            it.status == OrderStatus.PICKED_UP || it.status == OrderStatus.DELIVERED
        }
        val cashWithCouriersAmount = withCouriers.sumOf { it.price ?: 0.0 }
        return AdminStatsSnapshot(
            todayOrdersCount = today.size,
            todayNeedPriceCount = todayNeedPrice,
            confirmedTodayAmount = confirmedTodayAmount,
            confirmedTodayCount = confirmedToday.size,
            cashWithCouriersAmount = cashWithCouriersAmount,
            cashWithCouriersCount = withCouriers.size,
            pendingPriceCount = orders.count { it.status == OrderStatus.PENDING_PRICE },
            pendingTransferCount = orders.count { it.status == OrderStatus.PENDING_TRANSFER },
        )
    }

    companion object {
        private val WALLET_PHONE_REGEX = Regex("""^01[0125]\d{8}$""")
        private val EGYPT_COURIER_PHONE_REGEX = Regex("""^01\d{9}$""")

        fun Factory(repository: WasaliRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AdminViewModel(repository) as T
            }
    }
}
