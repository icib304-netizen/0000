package com.example.data

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed interface AuthOutcome {
    data class SignedIn(val session: WasaliSession) : AuthOutcome
    data object NeedsLoginAfterSignup : AuthOutcome
    data class Failure(val errorCode: AuthErrorCode, val rawMessage: String = "") : AuthOutcome
}

enum class AuthErrorCode {
    INVALID_CREDENTIALS,
    ALREADY_REGISTERED,
    COURIER_CODE_NOT_FOUND,
    NETWORK,
    SERVER_ARABIC,
}

data class CreateOrderRequest(
    val kind: OrderKind,
    val title: String,
    val pickupAddress: String,
    val dropoffAddress: String,
    val customerPhone: String,
    val paymentMethod: String, // "cash" or "etisalat"
    val notes: String = "",
    val dropoffNotes: String = "",
    val pickupLat: Double,
    val pickupLng: Double,
    val dropoffLat: Double? = null,
    val dropoffLng: Double? = null,
)

enum class OrderErrorCode {
    SESSION_OLD,
    DUPLICATE,
    STATUS_CHANGED,
    SERVER_ARABIC,
    GENERIC,
}

sealed interface CreateOrderOutcome {
    data class Created(val orderNo: String) : CreateOrderOutcome
    data class Failure(val errorCode: OrderErrorCode, val rawMessage: String = "") : CreateOrderOutcome
}

enum class MutationErrorCode {
    SESSION_OLD,
    NOT_YOUR_ORDER,
    PRICE_NOT_SET,
    NOT_WAITING_CONFIRM,
    NOT_WAITING_PAYMENT,
    CANNOT_CANCEL,
    NOT_APPROVED_YET,
    STATUS_CHANGED,
    SERVER_ARABIC,
    GENERIC,
}

sealed interface ConfirmPriceOutcome {
    data class Confirmed(val newStatus: OrderStatus?) : ConfirmPriceOutcome
    data class Failure(val errorCode: MutationErrorCode, val rawMessage: String = "") : ConfirmPriceOutcome
}

sealed interface OrderMutationOutcome {
    data class Updated(val order: WasaliOrder) : OrderMutationOutcome
    data class Failure(val errorCode: MutationErrorCode, val rawMessage: String = "") : OrderMutationOutcome
}

sealed interface CreateCourierOutcome {
    data class Created(val fullName: String, val phone: String, val code: String?) : CreateCourierOutcome
    data class Failure(val message: String) : CreateCourierOutcome
}

class WasaliRepository(
    private val client: WasaliSupabaseClient,
) {
    fun currentSession(): WasaliSession? = client.getSession()

    fun getAccountProfile(): AccountProfile = client.getAccountProfile()

    fun saveAccountProfile(profile: AccountProfile) {
        client.saveAccountProfile(profile)
    }

    fun getSavedAddresses(): List<SavedAddress> = client.getSavedAddresses()

    fun addSavedAddress(address: SavedAddress): List<SavedAddress> {
        val updated = client.getSavedAddresses() + address
        client.saveAddresses(updated)
        return updated
    }

    suspend fun signOut() {
        client.signOutRemote()
    }

    fun isDriverAvailableLocal(): Boolean = client.isDriverAvailableLocal()

    fun setDriverAvailableLocal(available: Boolean) {
        client.setDriverAvailableLocal(available)
    }

    fun isDriverLocationShareEnabled(): Boolean = client.isDriverLocationShareEnabled()

    fun setDriverLocationShareEnabled(enabled: Boolean) {
        client.setDriverLocationShareEnabled(enabled)
    }

    /**
     * Signs in via live Supabase Auth.
     * Role is always read from public.profiles (never from user_metadata) per contract.
     */
    suspend fun signInWithPassword(email: String, password: String): AuthOutcome {
        val payload = JSONObject()
            .put("email", email.trim().lowercase())
            .put("password", password)

        val result = client.postAuthJson("token?grant_type=password", payload)
        val json = result.getOrElse { ex ->
            return mapAuthFailure(ex)
        }

        val accessToken = json.optClean("access_token")
        val refreshToken = json.optClean("refresh_token").ifBlank { null }
        val user = json.optJSONObject("user")
        val userId = user?.optClean("id").orEmpty()
        val userEmail = user?.optClean("email").orEmpty().ifBlank { email }

        if (accessToken.isBlank() || userId.isBlank()) {
            return AuthOutcome.Failure(AuthErrorCode.INVALID_CREDENTIALS)
        }

        val profile = fetchProfile(userId, accessToken)
        val meta = user?.optJSONObject("user_metadata")
        val session = WasaliSession(
            userId = userId,
            email = userEmail,
            accessToken = accessToken,
            refreshToken = refreshToken,
            role = profile?.optClean("role")?.lowercase()?.ifBlank { "customer" } ?: "customer",
            fullName = profile?.optClean("full_name")
                ?.ifBlank { meta?.optClean("full_name").orEmpty() }
                .orEmpty(),
            phone = profile?.optClean("phone")
                ?.ifBlank { meta?.optClean("phone").orEmpty() }
                .orEmpty(),
        )
        client.saveSession(session)
        return AuthOutcome.SignedIn(session)
    }

    /**
     * Registers a new customer account via live Supabase Auth.
     * Never writes role='admin' in metadata; the DB trigger creates profiles with role='customer'.
     */
    suspend fun signUpCustomer(
        fullName: String,
        email: String,
        rawPhone: String,
        password: String,
    ): AuthOutcome {
        val metadata = JSONObject()
            .put("full_name", fullName.trim())
        if (rawPhone.isNotBlank()) {
            metadata.put("phone", rawPhone.trim())
        }

        val payload = JSONObject()
            .put("email", email.trim().lowercase())
            .put("password", password)
            .put("data", metadata)

        val result = client.postAuthJson("signup", payload)
        val json = result.getOrElse { ex ->
            return mapAuthFailure(ex)
        }

        val accessToken = json.optClean("access_token")
        val refreshToken = json.optClean("refresh_token").ifBlank { null }
        val user = json.optJSONObject("user") ?: json
        val userId = user.optClean("id")
        val userEmail = user.optClean("email").ifBlank { email }

        if (accessToken.isBlank() || userId.isBlank()) {
            return AuthOutcome.NeedsLoginAfterSignup
        }

        val profile = fetchProfile(userId, accessToken)
        val session = WasaliSession(
            userId = userId,
            email = userEmail,
            accessToken = accessToken,
            refreshToken = refreshToken,
            role = profile?.optClean("role")?.lowercase()?.ifBlank { "customer" } ?: "customer",
            fullName = profile?.optClean("full_name")?.ifBlank { fullName.trim() } ?: fullName.trim(),
            phone = profile?.optClean("phone")?.ifBlank { rawPhone.trim() } ?: rawPhone.trim(),
        )
        client.saveSession(session)
        return AuthOutcome.SignedIn(session)
    }

    /**
     * Looks up a courier's email by sign-in code (RPC works signed out),
     * then authenticates with password.
     */
    suspend fun signInCourierByCode(code: String, password: String): AuthOutcome {
        val cleanCode = code.trim().uppercase()
        val rpcRes = client.postRpcRaw(
            rpcName = "courier_email_by_code",
            params = JSONObject().put("p_code", cleanCode),
            includeSessionAuth = false,
        )
        val rawEmail = rpcRes.getOrElse { ex ->
            return mapAuthFailure(ex)
        }.trim().trim('"')

        if (rawEmail.isBlank() || rawEmail.equals("null", ignoreCase = true) || !rawEmail.contains("@")) {
            return AuthOutcome.Failure(AuthErrorCode.COURIER_CODE_NOT_FOUND)
        }

        return signInWithPassword(rawEmail, password)
    }

    private suspend fun fetchProfile(userId: String, accessToken: String): JSONObject? {
        return client.getFirstObject(
            pathWithQuery = "profiles?select=role,full_name,phone&id=eq.$userId&limit=1",
            authToken = accessToken,
        ).getOrNull()
    }

    /**
     * Reads live brand config (whatsapp) from app_settings when signed in,
     * falling back cleanly to contract defaults.
     */
    suspend fun fetchShopSettings(): WasaliShopSettings {
        val session = client.getSession()
        val whatsapp = if (session != null) {
            val brandRow = client.getFirstObject(
                pathWithQuery = "app_settings?select=key,value&key=eq.brand&limit=1",
                authToken = session.accessToken,
            ).getOrNull()
            brandRow?.optJSONObject("value")
                ?.optClean("whatsapp")
                ?.ifBlank { WasaliConfig.DEFAULT_WHATSAPP }
                ?: WasaliConfig.DEFAULT_WHATSAPP
        } else {
            WasaliConfig.DEFAULT_WHATSAPP
        }
        return WasaliShopSettings(
            area = WasaliConfig.DEFAULT_AREA,
            scope = WasaliConfig.DEFAULT_SCOPE,
            hours = WasaliConfig.DEFAULT_HOURS,
            whatsapp = whatsapp,
        )
    }

    /**
     * Reads wallet/instapay/cash payment settings from `payment_settings` table.
     */
    suspend fun fetchPaymentSettings(): PaymentSettings? {
        val session = client.getSession()
        val row = client.getFirstObject(
            pathWithQuery = "payment_settings?select=*&limit=1",
            authToken = session?.accessToken,
        ).getOrNull() ?: return null
        return PaymentSettings(
            holderName = row.optClean("holder_name"),
            etisalatNumber = row.optClean("etisalat_number"),
            vodafoneNumber = row.optClean("vodafone_number"),
            instapayHandle = row.optClean("instapay_handle"),
            etisalatName = row.optClean("etisalat_name"),
            vodafoneName = row.optClean("vodafone_name"),
            instapayName = row.optClean("instapay_name"),
            instructions = row.optClean("instructions"),
            cashEnabled = row.isNull("cash_enabled") || row.optBoolean("cash_enabled", true),
            serviceArea = row.optClean("service_area"),
            deliveryScope = row.optClean("delivery_scope"),
            workingHours = row.optClean("working_hours"),
            whatsappNumber = row.optClean("whatsapp_number"),
        )
    }

    /**
     * Reads the signed-in customer's latest active order directly from Supabase.
     * Returns null when signed out or when there is no active order.
     */
    suspend fun fetchActiveOrder(): Result<WasaliOrder?> {
        val ordersRes = fetchAllOrders(limit = 20)
        return ordersRes.map { list ->
            list.firstOrNull { it.status.isActiveOnHome }
        }
    }

    /**
     * Reads up to [limit] orders for the signed-in user (role-aware, matching WZDB.orders()).
     */
    suspend fun fetchAllOrders(limit: Int = 60): Result<List<WasaliOrder>> {
        val session = client.getSession() ?: return Result.success(emptyList())
        val filter = when (session.role.lowercase()) {
            "courier", "driver" -> "or=(courier_id.eq.${session.userId},and(courier_id.is.null,status.eq.confirmed))"
            "admin" -> ""
            else -> "customer_id=eq.${session.userId}"
        }
        val query = buildString {
            append("orders?select=*")
            if (filter.isNotBlank()) {
                append('&').append(filter)
            }
            append("&order=created_at.desc&limit=").append(limit)
        }
        return client.getJsonArray(query, session.accessToken).map { array ->
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(mapOrder(obj))
                }
            }
        }
    }

    suspend fun fetchOrderByNoOrId(orderNoOrId: String): Result<WasaliOrder?> {
        val clean = orderNoOrId.trim().removePrefix("#").lowercase()
        if (clean.isBlank()) return Result.success(null)
        return fetchAllOrders(limit = 60).map { rows ->
            rows.firstOrNull { order ->
                order.orderNo.lowercase().contains(clean) || order.uuid.equals(orderNoOrId.trim(), ignoreCase = true)
            }
        }
    }

    suspend fun fetchCourierInfo(courierId: String): CourierInfo {
        val session = client.getSession() ?: return CourierInfo()
        val profile = client.getFirstObject(
            pathWithQuery = "profiles?select=full_name,phone&id=eq.$courierId&limit=1",
            authToken = session.accessToken,
        ).getOrNull() ?: return CourierInfo()

        val name = profile.optClean("full_name").ifBlank { "مندوب" }
        val phone = profile.optClean("phone")
        val letter = name.take(1).ifBlank { "م" }
        val courierRow = client.getFirstObject(
            pathWithQuery = "couriers?select=vehicle&profile_id=eq.$courierId&limit=1",
            authToken = session.accessToken,
        ).getOrNull()
        val vehicle = courierRow?.optClean("vehicle").orEmpty().ifBlank { "مندوب توصيل" }

        return CourierInfo(
            name = name,
            letter = letter,
            rating = null,
            reviews = null,
            vehicle = vehicle,
            phone = phone,
            isAssigned = true,
        )
    }

    suspend fun fetchLatestCourierLocation(orderUuid: String): CourierLocationPing? {
        val session = client.getSession() ?: return null
        val row = client.getFirstObject(
            pathWithQuery = "courier_locations?select=*&order_id=eq.$orderUuid&order=updated_at.desc&limit=1",
            authToken = session.accessToken,
        ).getOrNull() ?: return null

        val lat = row.optDouble("lat")
        val lng = row.optDouble("lng")
        if (!lat.isFinite() || !lng.isFinite() || (lat == 0.0 && lng == 0.0)) return null

        val heading = if (!row.isNull("heading")) row.optDouble("heading").takeIf { it.isFinite() } else null
        val speed = if (!row.isNull("speed")) row.optDouble("speed").takeIf { it.isFinite() } else null
        val updatedMillis = WasaliFormatters.parseIsoMillis(row.optClean("updated_at"))
            ?: System.currentTimeMillis()

        return CourierLocationPing(
            lat = lat,
            lng = lng,
            heading = heading,
            speed = speed,
            updatedAtMillis = updatedMillis,
        )
    }

    suspend fun fetchCourierAccountDetails(): CourierAccountDetails {
        val session = client.getSession() ?: return CourierAccountDetails(
            isAvailable = client.isDriverAvailableLocal(),
        )
        val profile = fetchProfile(session.userId, session.accessToken)
        val courierRow = client.getFirstObject(
            pathWithQuery = "couriers?select=code,active,vehicle&profile_id=eq.${session.userId}&limit=1",
            authToken = session.accessToken,
        ).getOrNull()
        val availRow = client.getFirstObject(
            pathWithQuery = "courier_availability?select=is_available&profile_id=eq.${session.userId}&limit=1",
            authToken = session.accessToken,
        ).getOrNull()

        val fullName = profile?.optClean("full_name")
            ?.ifBlank { session.fullName }
            ?.ifBlank { profile.optClean("phone") }
            ?.ifBlank { session.phone }
            ?.ifBlank { "مندوب" }
            ?: session.fullName.ifBlank { session.phone.ifBlank { "مندوب" } }
        val phone = profile?.optClean("phone")?.ifBlank { session.phone } ?: session.phone
        val code = courierRow?.optClean("code")?.ifBlank { "—" } ?: "—"
        val active = courierRow == null || courierRow.isNull("active") || courierRow.optBoolean("active", true)
        val vehicle = courierRow?.optClean("vehicle")?.ifBlank { "مندوب توصيل" } ?: "مندوب توصيل"

        val remoteAvail = if (availRow != null && !availRow.isNull("is_available")) {
            availRow.optBoolean("is_available", true).also { client.setDriverAvailableLocal(it) }
        } else {
            client.isDriverAvailableLocal()
        }

        if (fullName != session.fullName || phone != session.phone) {
            client.saveSession(session.copy(fullName = fullName, phone = phone))
        }

        return CourierAccountDetails(
            fullName = fullName,
            phone = phone,
            code = code,
            active = active,
            vehicle = vehicle,
            isAvailable = remoteAvail,
        )
    }

    suspend fun syncCourierAvailability(available: Boolean): Result<Unit> {
        client.setDriverAvailableLocal(available)
        val session = client.getSession()
            ?: return Result.failure(SupabaseHttpException(401, "الجلسة قديمة، سجّل خروج وادخل تاني"))
        val payload = JSONObject()
            .put("profile_id", session.userId)
            .put("is_available", available)
            .put("is_online", available)
            .put("updated_at", nowIsoUtc())
        return client.upsertTableJson(
            tableAndConflict = "courier_availability?on_conflict=profile_id",
            payload = payload,
            authToken = session.accessToken,
            preferReturn = false,
        ).map { }
    }

    suspend fun acceptOrderAsCourier(orderUuid: String): OrderMutationOutcome {
        val session = client.getSession()
            ?: return OrderMutationOutcome.Failure(MutationErrorCode.SESSION_OLD)
        val rows = client.patchTableJson(
            tableAndFilter = "orders?id=eq.$orderUuid",
            payload = JSONObject().put("courier_id", session.userId),
            authToken = session.accessToken,
            preferReturn = true,
        ).getOrElse { ex ->
            return OrderMutationOutcome.Failure(mapCourierMutationError(ex), ex.message.orEmpty())
        }
        val row = if (rows.length() > 0) rows.optJSONObject(0) else null
        return if (row != null) {
            OrderMutationOutcome.Updated(mapOrder(row))
        } else {
            OrderMutationOutcome.Failure(MutationErrorCode.GENERIC)
        }
    }

    suspend fun updateCourierOrderStatus(orderUuid: String, step: OrderStatus): OrderMutationOutcome {
        val session = client.getSession()
            ?: return OrderMutationOutcome.Failure(MutationErrorCode.SESSION_OLD)
        val rows = client.patchTableJson(
            tableAndFilter = "orders?id=eq.$orderUuid",
            payload = JSONObject().put("status", step.dbValue),
            authToken = session.accessToken,
            preferReturn = true,
        ).getOrElse { ex ->
            return OrderMutationOutcome.Failure(mapCourierMutationError(ex), ex.message.orEmpty())
        }
        val row = if (rows.length() > 0) rows.optJSONObject(0) else null
        return if (row != null) {
            OrderMutationOutcome.Updated(mapOrder(row))
        } else {
            OrderMutationOutcome.Failure(MutationErrorCode.GENERIC)
        }
    }

    suspend fun upsertCourierLocation(
        orderUuid: String,
        lat: Double,
        lng: Double,
        heading: Float?,
        speed: Float?,
        accuracy: Float?,
    ): Result<Unit> {
        val session = client.getSession()
            ?: return Result.failure(SupabaseHttpException(401, "الجلسة قديمة، سجّل خروج وادخل تاني"))
        val payload = JSONObject()
            .put("order_id", orderUuid)
            .put("courier_id", session.userId)
            .put("lat", lat)
            .put("lng", lng)
            .put("heading", heading?.takeIf { it.isFinite() }?.toDouble() ?: JSONObject.NULL)
            .put("speed", speed?.takeIf { it.isFinite() }?.toDouble() ?: JSONObject.NULL)
            .put("accuracy", accuracy?.takeIf { it.isFinite() }?.toInt() ?: JSONObject.NULL)
            .put("updated_at", nowIsoUtc())

        val existing = client.getFirstObject(
            pathWithQuery = "courier_locations?select=id&order_id=eq.$orderUuid&limit=1",
            authToken = session.accessToken,
        ).getOrNull()
        val existingId = existing?.optClean("id").orEmpty()
        return if (existingId.isNotBlank()) {
            client.patchTableJson(
                tableAndFilter = "courier_locations?id=eq.$existingId",
                payload = payload,
                authToken = session.accessToken,
                preferReturn = false,
            ).map { }
        } else {
            client.postTableJson(
                table = "courier_locations",
                payload = payload,
                authToken = session.accessToken,
                preferReturn = false,
            ).map { }
        }
    }

    private fun mapCourierMutationError(ex: Throwable): MutationErrorCode {
        val raw = ex.message.orEmpty()
        val lower = raw.lowercase()
        val pgCode = (ex as? SupabaseHttpException)?.pgCode.orEmpty()
        val status = (ex as? SupabaseHttpException)?.statusCode ?: 0
        val hasArabic = raw.any { it in '\u0600'..'\u06FF' }
        return when {
            "not approved yet" in lower -> MutationErrorCode.NOT_APPROVED_YET
            "does not belong to you" in lower || "not your order" in lower -> MutationErrorCode.NOT_YOUR_ORDER
            status == 401 || pgCode == "42501" || "row-level security" in lower || "foreign key" in lower ->
                MutationErrorCode.SESSION_OLD
            pgCode == "22023" || "22023" in lower ->
                if (hasArabic) MutationErrorCode.SERVER_ARABIC else MutationErrorCode.STATUS_CHANGED
            hasArabic -> MutationErrorCode.SERVER_ARABIC
            else -> MutationErrorCode.GENERIC
        }
    }

    private fun nowIsoUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    // -------------------------------------------------------------------------
    // Admin Operations (mirroring wasali-admin HTML contract)
    // -------------------------------------------------------------------------

    suspend fun adminSetOrderPrice(orderUuid: String, price: Double): OrderMutationOutcome {
        val session = client.getSession() ?: return OrderMutationOutcome.Failure(MutationErrorCode.SESSION_OLD)
        val patch = JSONObject()
            .put("price", price)
            .put("delivery_fee", price)
            .put("status", "awaiting_payment")
        val res = client.patchTableJson(
            tableAndFilter = "orders?id=eq.$orderUuid&select=*",
            payload = patch,
            authToken = session.accessToken,
        )
        return res.fold(
            onSuccess = { arr ->
                val obj = arr.optJSONObject(0)
                if (obj != null) OrderMutationOutcome.Updated(mapOrder(obj))
                else OrderMutationOutcome.Failure(MutationErrorCode.GENERIC, "الطلب مش موجود")
            },
            onFailure = { ex -> OrderMutationOutcome.Failure(mapCourierMutationError(ex), ex.message.orEmpty()) },
        )
    }

    suspend fun fetchPendingPaymentProofs(): Result<List<PendingPaymentProof>> {
        val session = client.getSession() ?: return Result.success(emptyList())
        return client.getJsonArray(
            pathWithQuery = "payment_proofs?select=id,order_id,sender_phone,receipt_path,status&status=eq.pending",
            authToken = session.accessToken,
        ).map { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optClean("id")
                    val orderId = obj.optClean("order_id")
                    if (id.isBlank() || orderId.isBlank()) continue
                    add(
                        PendingPaymentProof(
                            id = id,
                            orderId = orderId,
                            senderPhone = obj.optClean("sender_phone"),
                            receiptPath = obj.optClean("receipt_path").ifBlank { null },
                            status = obj.optClean("status"),
                        ),
                    )
                }
            }
        }
    }

    suspend fun fetchSignedReceiptUrl(receiptPath: String): Result<String> {
        val session = client.getSession() ?: return Result.failure(IllegalStateException("مفيش جلسة"))
        return client.createSignedStorageUrl(
            bucket = "receipts",
            objectPath = receiptPath,
            expiresInSeconds = 3600,
            authToken = session.accessToken,
        )
    }

    suspend fun fetchReceiptBytes(signedUrl: String): Result<ByteArray> =
        client.fetchExternalBytes(signedUrl)

    suspend fun adminApproveProof(proofId: String): Result<Unit> {
        val session = client.getSession() ?: return Result.failure(IllegalStateException("مفيش جلسة"))
        val payload = JSONObject().put("p_proof_id", proofId)
        return client.postRpcRaw(
            rpcName = "admin_approve_proof",
            params = payload,
            authToken = session.accessToken,
        ).map { Unit }
    }

    suspend fun adminRejectProof(proofId: String, reason: String): Result<Unit> {
        val session = client.getSession() ?: return Result.failure(IllegalStateException("مفيش جلسة"))
        val payload = JSONObject()
            .put("p_proof_id", proofId)
            .put("p_reason", reason.trim())
        return client.postRpcRaw(
            rpcName = "admin_reject_proof",
            params = payload,
            authToken = session.accessToken,
        ).map { Unit }
    }

    suspend fun fetchAdminCouriers(): Result<List<AdminCourierItem>> {
        val session = client.getSession() ?: return Result.success(emptyList())
        val couriersArr = client.getJsonArray(
            pathWithQuery = "couriers?select=profile_id,vehicle,active&active=eq.true&limit=40",
            authToken = session.accessToken,
        ).getOrElse { return Result.failure(it) }

        val ids = mutableListOf<String>()
        data class RawCourier(val id: String, val vehicle: String)
        val rawRows = buildList {
            for (i in 0 until couriersArr.length()) {
                val obj = couriersArr.optJSONObject(i) ?: continue
                val id = obj.optClean("profile_id")
                if (id.isBlank()) continue
                ids += id
                add(RawCourier(id = id, vehicle = obj.optClean("vehicle")))
            }
        }
        if (rawRows.isEmpty()) return Result.success(emptyList())

        val peopleMap = mutableMapOf<String, Pair<String, String>>()
        val inFilter = ids.distinct().joinToString(",")
        client.getJsonArray(
            pathWithQuery = "profiles?select=id,full_name,phone&id=in.($inFilter)",
            authToken = session.accessToken,
        ).getOrNull()?.let { arr ->
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                val id = p.optClean("id")
                if (id.isNotBlank()) {
                    peopleMap[id] = p.optClean("full_name") to p.optClean("phone")
                }
            }
        }

        val availMap = mutableMapOf<String, Boolean>()
        client.getJsonArray(
            pathWithQuery = "courier_availability?select=profile_id,is_available,is_online",
            authToken = session.accessToken,
        ).getOrNull()?.let { arr ->
            for (i in 0 until arr.length()) {
                val a = arr.optJSONObject(i) ?: continue
                val id = a.optClean("profile_id")
                if (id.isNotBlank()) {
                    availMap[id] = a.optBoolean("is_available", false)
                }
            }
        }

        return Result.success(
            rawRows.map { row ->
                val person = peopleMap[row.id]
                val name = person?.first.orEmpty().ifBlank { "مندوب من غير اسم" }
                val phone = person?.second.orEmpty()
                AdminCourierItem(
                    id = row.id,
                    name = name,
                    phone = phone,
                    vehicle = row.vehicle,
                    available = availMap[row.id] == true,
                )
            },
        )
    }

    suspend fun fetchAdminCustomers(): Result<List<AdminCustomerItem>> {
        val session = client.getSession() ?: return Result.success(emptyList())
        return client.getJsonArray(
            pathWithQuery = "profiles?select=id,full_name,phone,created_at&role=eq.customer&order=created_at.desc&limit=60",
            authToken = session.accessToken,
        ).map { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optClean("id")
                    if (id.isBlank()) continue
                    add(
                        AdminCustomerItem(
                            id = id,
                            name = obj.optClean("full_name").ifBlank { "من غير اسم" },
                            phone = obj.optClean("phone"),
                            createdAtRaw = obj.optClean("created_at").ifBlank { null },
                        ),
                    )
                }
            }
        }
    }

    suspend fun adminCreateCourierAccount(
        fullName: String,
        phone: String,
        password: String,
        code: String,
        vehicle: String,
    ): CreateCourierOutcome {
        val session = client.getSession()
            ?: return CreateCourierOutcome.Failure("مفيش جلسة صالحة")
        val payload = JSONObject()
            .put("p_role", "courier")
            .put("p_full_name", fullName.trim())
            .put("p_phone", phone.trim())
            .put("p_password", password)
        if (code.isNotBlank()) payload.put("p_code", code.trim())
        if (vehicle.isNotBlank()) payload.put("p_vehicle", vehicle.trim())

        return client.postRpcRaw(
            rpcName = "admin_create_account",
            params = payload,
            authToken = session.accessToken,
        ).fold(
            onSuccess = { raw ->
                val obj = runCatching { JSONObject(raw) }.getOrNull()
                CreateCourierOutcome.Created(
                    fullName = obj?.optClean("full_name").orEmpty().ifBlank { fullName.trim() },
                    phone = obj?.optClean("phone").orEmpty().ifBlank { phone.trim() },
                    code = obj?.optClean("code")?.ifBlank { null } ?: code.trim().ifBlank { null },
                )
            },
            onFailure = { ex ->
                val httpEx = ex as? SupabaseHttpException
                val pgCode = httpEx?.pgCode.orEmpty()
                val msg = ex.message.orEmpty()
                val friendly = when {
                    pgCode == "23505" || msg.contains("already exists", ignoreCase = true) ->
                        "في حساب بنفس رقم الموبايل ده بالفعل"
                    pgCode == "22023" ->
                        "البيانات ناقصة أو الباسورد أقل من ٦ حروف"
                    httpEx?.statusCode == 403 || pgCode == "42501" || msg.contains("only an admin", ignoreCase = true) ->
                        "الحساب ده مش صاحب الشغل، مش مسموح يعمل حسابات"
                    else -> "مقدرناش نعمل الحساب — ${msg.ifBlank { "جرب تاني" }}"
                }
                CreateCourierOutcome.Failure(friendly)
            },
        )
    }

    suspend fun adminSavePaymentSettings(settings: PaymentSettings): Result<PaymentSettings> {
        val session = client.getSession()
            ?: return Result.failure(IllegalStateException("مفيش جلسة صالحة"))
        val payload = JSONObject()
            .put("updated_by", session.userId)
            .put("updated_at", nowIsoUtc())
            .put("holder_name", settings.holderName.trim())
            .put("etisalat_number", settings.etisalatNumber.trim())
            .put("vodafone_number", settings.vodafoneNumber.trim())
            .put("instapay_handle", settings.instapayHandle.trim())
            .put("service_area", settings.serviceArea.trim())
            .put("delivery_scope", settings.deliveryScope.trim())
            .put("working_hours", settings.workingHours.trim())
            .put("whatsapp_number", settings.whatsappNumber.trim())

        return client.patchTableJson(
            tableAndFilter = "payment_settings?id=eq.true&select=*",
            payload = payload,
            authToken = session.accessToken,
        ).map { arr ->
            val row = arr.optJSONObject(0) ?: payload
            PaymentSettings(
                holderName = row.optClean("holder_name"),
                etisalatNumber = row.optClean("etisalat_number"),
                vodafoneNumber = row.optClean("vodafone_number"),
                instapayHandle = row.optClean("instapay_handle"),
                etisalatName = row.optClean("etisalat_name"),
                vodafoneName = row.optClean("vodafone_name"),
                instapayName = row.optClean("instapay_name"),
                instructions = row.optClean("instructions"),
                cashEnabled = row.isNull("cash_enabled") || row.optBoolean("cash_enabled", true),
                serviceArea = row.optClean("service_area"),
                deliveryScope = row.optClean("delivery_scope"),
                workingHours = row.optClean("working_hours"),
                whatsappNumber = row.optClean("whatsapp_number"),
            )
        }
    }

    /**
     * Calls RPC `customer_confirm_price` per contract (never updates price/status directly).
     */
    suspend fun confirmOrderPrice(orderUuid: String): ConfirmPriceOutcome {
        val session = client.getSession()
            ?: return ConfirmPriceOutcome.Failure(MutationErrorCode.SESSION_OLD)
        val raw = client.postRpcRaw(
            rpcName = "customer_confirm_price",
            params = JSONObject().put("p_order_id", orderUuid),
            authToken = session.accessToken,
            includeSessionAuth = true,
        ).getOrElse { ex ->
            return ConfirmPriceOutcome.Failure(mapConfirmPriceError(ex), ex.message.orEmpty())
        }

        val parsedStatus = runCatching {
            val trimmed = raw.trim()
            if (trimmed.startsWith("{")) {
                val obj = JSONObject(trimmed)
                val st = obj.optClean("status").ifBlank { obj.optClean("order_status") }
                st.takeIf { it.isNotBlank() }?.let { OrderStatus.fromDb(it) }
            } else {
                null
            }
        }.getOrNull()

        return ConfirmPriceOutcome.Confirmed(parsedStatus)
    }

    /**
     * Cancels an order by patching status='cancelled' (DB trigger enforces allowed states).
     */
    suspend fun cancelOrder(orderUuid: String): OrderMutationOutcome {
        val session = client.getSession()
            ?: return OrderMutationOutcome.Failure(MutationErrorCode.SESSION_OLD)
        val rows = client.patchTableJson(
            tableAndFilter = "orders?id=eq.$orderUuid",
            payload = JSONObject().put("status", "cancelled"),
            authToken = session.accessToken,
            preferReturn = true,
        ).getOrElse { ex ->
            return OrderMutationOutcome.Failure(mapCancelError(ex), ex.message.orEmpty())
        }
        val row = if (rows.length() > 0) rows.optJSONObject(0) else null
        return if (row != null) {
            OrderMutationOutcome.Updated(mapOrder(row))
        } else {
            OrderMutationOutcome.Failure(MutationErrorCode.GENERIC)
        }
    }

    suspend fun uploadReceipt(
        orderUuid: String,
        fileName: String,
        contentType: String,
        bytes: ByteArray,
    ): Result<String> {
        val session = client.getSession()
            ?: return Result.failure(SupabaseHttpException(401, "مفيش اتصال"))
        val safe = fileName.replace(Regex("""[^\w.\-]+"""), "_").ifBlank { "receipt.jpg" }
        val key = "$orderUuid/${System.currentTimeMillis()}-$safe"
        return client.postStorageBytes(
            bucket = "receipts",
            objectPath = key,
            bytes = bytes,
            contentType = contentType.ifBlank { "image/png" },
            authToken = session.accessToken,
        )
    }

    suspend fun submitPaymentProof(
        orderUuid: String,
        method: String,
        amount: Double?,
        receiptPath: String?,
        senderPhone: String?,
    ): Result<Unit> {
        val session = client.getSession()
            ?: return Result.failure(SupabaseHttpException(401, "الجلسة قديمة، سجّل خروج وادخل تاني"))
        val params = JSONObject()
            .put("p_order_id", orderUuid)
            .put("p_method", method.ifBlank { "wallet" })
            .put("p_amount", amount ?: JSONObject.NULL)
            .put("p_receipt_path", receiptPath ?: JSONObject.NULL)
        val cleanSender = senderPhone?.trim().orEmpty()
        if (cleanSender.isNotBlank()) {
            params.put("p_sender_phone", cleanSender)
        }

        val firstAttempt = client.postRpcRaw(
            rpcName = "submit_payment_proof",
            params = params,
            authToken = session.accessToken,
            includeSessionAuth = true,
        )
        if (firstAttempt.isSuccess) return Result.success(Unit)

        val ex = firstAttempt.exceptionOrNull()
        val msg = ex?.message.orEmpty()
        val pgCode = (ex as? SupabaseHttpException)?.pgCode.orEmpty()
        if (cleanSender.isNotBlank() &&
            (msg.contains("could not find the function", ignoreCase = true) ||
                msg.contains("does not exist", ignoreCase = true) ||
                pgCode.equals("PGRST202", ignoreCase = true) ||
                msg.contains("PGRST202", ignoreCase = true))
        ) {
            params.remove("p_sender_phone")
            return client.postRpcRaw(
                rpcName = "submit_payment_proof",
                params = params,
                authToken = session.accessToken,
                includeSessionAuth = true,
            ).map { }
        }
        return Result.failure(ex ?: Exception("rpc failed"))
    }

    suspend fun payCash(orderUuid: String): Result<Unit> {
        val session = client.getSession()
            ?: return Result.failure(SupabaseHttpException(401, "الجلسة قديمة، سجّل خروج وادخل تاني"))
        return client.postRpcRaw(
            rpcName = "pay_cash",
            params = JSONObject().put("p_order_id", orderUuid),
            authToken = session.accessToken,
            includeSessionAuth = true,
        ).map { }
    }

    fun dbErrorText(ex: Throwable?): String {
        val m = ex?.message.orEmpty()
        val lower = m.lowercase()
        val pgCode = (ex as? SupabaseHttpException)?.pgCode.orEmpty()
        val hasArabic = m.any { it in '\u0600'..'\u06FF' }
        return when {
            "orders_customer_id_fkey" in lower || "foreign key" in lower ->
                "الجلسة قديمة، سجّل خروج وادخل تاني"
            "duplicate key" in lower || "23505" in lower || pgCode == "23505" ->
                "الطلب اتسجل خلاص، افتح «طلباتي»"
            "row-level security" in lower || "42501" in lower || pgCode == "42501" ->
                "الجلسة قديمة، سجّل خروج وادخل تاني"
            "can no longer be cancelled" in lower ->
                "مبقاش ينفع تلغي الطلب، المندوب اتحرك خلاص"
            "not approved yet" in lower ->
                "الطلب لسه مستني موافقة صاحب الشغل"
            "not waiting for payment" in lower ->
                "الطلب مش مستني دفع دلوقتي — حالته اتغيرت"
            "not a cash order" in lower ->
                "ده مش طلب كاش"
            "does not belong to you" in lower || "not your order" in lower ->
                "الطلب ده مش بتاعك"
            "price has not been set" in lower ->
                "السعر لسه متحددش"
            "22023" in lower || pgCode == "22023" ->
                if (hasArabic) m else "الطلب حالته اتغيرت، جرب تحدّث الصفحة"
            hasArabic -> m
            else -> "حصلت مشكلة، جرب تاني"
        }
    }

    suspend fun fetchUnreadNotificationsCount(): Int {
        val session = client.getSession() ?: return 0
        val query = "notifications?select=id&user_id=eq.${session.userId}&read_at=is.null&limit=20"
        return client.getJsonArray(query, session.accessToken).getOrNull()?.length() ?: 0
    }

    /**
     * Inserts a new order into public.orders strictly following the backend contract.
     * NEVER sends price, total, status, or courier_id.
     */
    suspend fun createOrder(request: CreateOrderRequest): CreateOrderOutcome {
        val session = client.getSession()
            ?: return CreateOrderOutcome.Failure(OrderErrorCode.SESSION_OLD)

        val payload = JSONObject()
            .put("kind", request.kind.value)
            .put("title", request.title.trim())
            .put("pickup_address", request.pickupAddress.trim())
            .put("dropoff_address", request.dropoffAddress.trim())
            .put("customer_name", session.fullName.ifBlank { session.email.substringBefore('@') })
            .put("customer_phone", request.customerPhone.trim())
            .put("payment_method", request.paymentMethod)
            .put("pickup_lat", request.pickupLat)
            .put("pickup_lng", request.pickupLng)

        if (request.notes.isNotBlank()) {
            payload.put("notes", request.notes.trim())
        }
        if (request.dropoffNotes.isNotBlank()) {
            payload.put("dropoff_notes", request.dropoffNotes.trim())
        }
        if (request.dropoffLat != null && request.dropoffLng != null) {
            payload.put("dropoff_lat", request.dropoffLat)
            payload.put("dropoff_lng", request.dropoffLng)
        }

        val result = client.postTableJson(
            table = "orders",
            payload = payload,
            authToken = session.accessToken,
            preferReturn = true,
        )

        val rows = result.getOrElse { ex ->
            return mapOrderFailure(ex)
        }

        val row = if (rows.length() > 0) rows.optJSONObject(0) else null
        val orderNo = row?.optClean("order_no").orEmpty()
        return CreateOrderOutcome.Created(orderNo = orderNo.ifBlank { "WS" })
    }

    private fun mapConfirmPriceError(ex: Throwable): MutationErrorCode {
        val raw = ex.message.orEmpty()
        val lower = raw.lowercase()
        val pgCode = (ex as? SupabaseHttpException)?.pgCode.orEmpty()
        val status = (ex as? SupabaseHttpException)?.statusCode ?: 0
        val hasArabic = raw.any { it in '\u0600'..'\u06FF' }
        return when {
            pgCode == "42501" || "does not belong to you" in lower || "not your order" in lower ->
                MutationErrorCode.NOT_YOUR_ORDER
            "price has not been set" in lower ->
                MutationErrorCode.PRICE_NOT_SET
            "not waiting for your confirmation" in lower ->
                MutationErrorCode.NOT_WAITING_CONFIRM
            "not waiting for payment" in lower ->
                MutationErrorCode.NOT_WAITING_PAYMENT
            pgCode == "22023" || "22023" in lower ->
                if (hasArabic) MutationErrorCode.SERVER_ARABIC else MutationErrorCode.STATUS_CHANGED
            status == 401 -> MutationErrorCode.SESSION_OLD
            hasArabic -> MutationErrorCode.SERVER_ARABIC
            else -> MutationErrorCode.GENERIC
        }
    }

    private fun mapCancelError(ex: Throwable): MutationErrorCode {
        val raw = ex.message.orEmpty()
        val lower = raw.lowercase()
        val pgCode = (ex as? SupabaseHttpException)?.pgCode.orEmpty()
        val status = (ex as? SupabaseHttpException)?.statusCode ?: 0
        val hasArabic = raw.any { it in '\u0600'..'\u06FF' }
        return when {
            "can no longer be cancelled" in lower -> MutationErrorCode.CANNOT_CANCEL
            "not approved yet" in lower -> MutationErrorCode.NOT_APPROVED_YET
            "not waiting for payment" in lower -> MutationErrorCode.NOT_WAITING_PAYMENT
            "does not belong to you" in lower || "not your order" in lower -> MutationErrorCode.NOT_YOUR_ORDER
            status == 401 || pgCode == "42501" || "row-level security" in lower || "foreign key" in lower ->
                MutationErrorCode.SESSION_OLD
            pgCode == "22023" || "22023" in lower -> MutationErrorCode.STATUS_CHANGED
            hasArabic -> MutationErrorCode.SERVER_ARABIC
            else -> MutationErrorCode.GENERIC
        }
    }

    private fun mapOrderFailure(ex: Throwable): CreateOrderOutcome.Failure {
        val raw = ex.message.orEmpty()
        val lower = raw.lowercase()
        val hasArabic = raw.any { it in '\u0600'..'\u06FF' }
        val status = (ex as? SupabaseHttpException)?.statusCode ?: 0
        return when {
            status == 401 ||
                "orders_customer_id_fkey" in lower ||
                "foreign key" in lower ||
                "violates foreign key" in lower ||
                "row-level security" in lower ||
                "42501" in lower -> CreateOrderOutcome.Failure(OrderErrorCode.SESSION_OLD, raw)

            "duplicate key" in lower || "23505" in lower ->
                CreateOrderOutcome.Failure(OrderErrorCode.DUPLICATE, raw)

            "22023" in lower ->
                CreateOrderOutcome.Failure(OrderErrorCode.STATUS_CHANGED, raw)

            hasArabic ->
                CreateOrderOutcome.Failure(OrderErrorCode.SERVER_ARABIC, raw)

            else -> CreateOrderOutcome.Failure(OrderErrorCode.GENERIC, raw)
        }
    }

    private fun mapAuthFailure(ex: Throwable): AuthOutcome.Failure {
        if (ex is SupabaseHttpException) {
            val msg = ex.message.lowercase()
            val hasArabic = ex.message.any { it in '\u0600'..'\u06FF' }
            return when {
                hasArabic -> AuthOutcome.Failure(AuthErrorCode.SERVER_ARABIC, ex.message)
                "already registered" in msg || "user_already_exists" in msg ->
                    AuthOutcome.Failure(AuthErrorCode.ALREADY_REGISTERED)
                "invalid login credentials" in msg || "invalid_grant" in msg || ex.statusCode == 400 ->
                    AuthOutcome.Failure(AuthErrorCode.INVALID_CREDENTIALS)
                else -> AuthOutcome.Failure(AuthErrorCode.NETWORK)
            }
        }
        return AuthOutcome.Failure(AuthErrorCode.NETWORK)
    }

    private fun mapOrder(obj: JSONObject): WasaliOrder {
        val itemsTitle = obj.optJSONArray("items")
            ?.optJSONObject(0)
            ?.optClean("name")
            .orEmpty()
        val priceVal = when {
            !obj.isNull("price") -> obj.optDouble("price")
            !obj.isNull("delivery_fee") -> obj.optDouble("delivery_fee")
            else -> null
        }?.takeIf { it.isFinite() }

        val pickupPin = WasaliFormatters.fixCoordinatePair(
            rawLat = if (!obj.isNull("pickup_lat")) obj.optDouble("pickup_lat") else null,
            rawLng = if (!obj.isNull("pickup_lng")) obj.optDouble("pickup_lng") else null,
        )
        val dropoffPin = WasaliFormatters.fixCoordinatePair(
            rawLat = if (!obj.isNull("dropoff_lat")) obj.optDouble("dropoff_lat") else null,
            rawLng = if (!obj.isNull("dropoff_lng")) obj.optDouble("dropoff_lng") else null,
        )

        return WasaliOrder(
            uuid = obj.optClean("id"),
            orderNo = obj.optClean("order_no"),
            kind = OrderKind.from(obj.optClean("kind")),
            title = obj.optClean("title").ifBlank { itemsTitle.ifBlank { "طلب" } },
            pickupAddress = WasaliFormatters.addressText(obj.optClean("pickup_address")),
            dropoffAddress = WasaliFormatters.addressText(obj.optClean("dropoff_address")),
            status = OrderStatus.fromDb(obj.optClean("status")),
            price = priceVal,
            paymentMethod = obj.optClean("payment_method"),
            approved = obj.optBoolean("approved", false),
            courierId = obj.optClean("courier_id").ifBlank { null },
            createdAtRaw = obj.optClean("created_at").ifBlank { null },
            customerPhone = obj.optClean("customer_phone"),
            pickupLat = pickupPin?.lat,
            pickupLng = pickupPin?.lng,
            dropoffLat = dropoffPin?.lat,
            dropoffLng = dropoffPin?.lng,
            rejectionReason = obj.optClean("rejection_reason").ifBlank { null },
            confirmedAt = obj.optClean("confirmed_at").ifBlank { null },
            preparingAt = obj.optClean("preparing_at").ifBlank { null },
            pickedUpAt = obj.optClean("picked_up_at").ifBlank { null },
            onTheWayAt = obj.optClean("on_the_way_at").ifBlank { null },
            arrivedAt = obj.optClean("arrived_at").ifBlank { null },
            deliveredAt = obj.optClean("delivered_at").ifBlank { null },
            priceAgreedAt = obj.optClean("price_agreed_at").ifBlank { null },
            paymentRef = obj.optClean("payment_ref").ifBlank { null },
            pickupNotes = obj.optClean("pickup_notes").ifBlank { null },
            dropoffNotes = obj.optClean("dropoff_notes").ifBlank { null },
            shopPhone = obj.optClean("shop_phone").ifBlank { null },
            updatedAtRaw = obj.optClean("updated_at").ifBlank { null },
            customerId = obj.optClean("customer_id").ifBlank { null },
            customerName = obj.optClean("customer_name"),
        )
    }

    private fun JSONObject.optClean(key: String): String =
        if (isNull(key)) "" else optString(key, "").trim()
}
