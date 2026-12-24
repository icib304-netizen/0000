package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Single shared Supabase REST/Auth client for the Wasali Android app.
 * Reuses one OkHttpClient and one SharedPreferences-backed session across all screens.
 */
class WasaliSupabaseClient private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(
            WasaliConfig.PREFS_SESSION,
            Context.MODE_PRIVATE,
        )

    private val accountPrefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(
            PREFS_ACCOUNT,
            Context.MODE_PRIVATE,
        )

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun getSession(): WasaliSession? {
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        if (userId.isBlank() || accessToken.isBlank()) return null
        return WasaliSession(
            userId = userId,
            email = prefs.getString(KEY_EMAIL, "").orEmpty(),
            accessToken = accessToken,
            refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null),
            role = prefs.getString(KEY_ROLE, "customer").orEmpty().ifBlank { "customer" },
            fullName = prefs.getString(KEY_FULL_NAME, "").orEmpty(),
            phone = prefs.getString(KEY_PHONE, "").orEmpty(),
        )
    }

    fun saveSession(session: WasaliSession) {
        prefs.edit()
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_EMAIL, session.email)
            .putString(KEY_ACCESS_TOKEN, session.accessToken)
            .putString(KEY_REFRESH_TOKEN, session.refreshToken)
            .putString(KEY_ROLE, session.role)
            .putString(KEY_FULL_NAME, session.fullName)
            .putString(KEY_PHONE, session.phone)
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
        accountPrefs.edit().clear().apply()
    }

    fun getAccountProfile(): AccountProfile {
        val session = getSession()
        val savedName = accountPrefs.getString(KEY_ACC_NAME, null)?.trim().orEmpty()
        val savedPhone = accountPrefs.getString(KEY_ACC_PHONE, null)?.trim()
        val savedPlace = accountPrefs.getString(KEY_ACC_PLACE, null)?.trim().orEmpty()
        return AccountProfile(
            fullName = savedName.ifBlank { session?.fullName.orEmpty() },
            phone = savedPhone ?: session?.phone.orEmpty(),
            place = savedPlace.ifBlank { WasaliConfig.DEFAULT_AREA },
        )
    }

    fun saveAccountProfile(profile: AccountProfile) {
        val cleanName = profile.fullName.trim()
        val cleanPhone = profile.phone.trim()
        val cleanPlace = profile.place.trim().ifBlank { WasaliConfig.DEFAULT_AREA }
        accountPrefs.edit()
            .putString(KEY_ACC_NAME, cleanName)
            .putString(KEY_ACC_PHONE, cleanPhone)
            .putString(KEY_ACC_PLACE, cleanPlace)
            .apply()
        getSession()?.let { current ->
            saveSession(current.copy(fullName = cleanName, phone = cleanPhone))
        }
    }

    fun getSavedAddresses(): List<SavedAddress> {
        val raw = accountPrefs.getString(KEY_ACC_ADDRESSES, null) ?: return DEFAULT_ADDRESSES
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val label = obj.optString("label", "").trim()
                    val details = obj.optString("details", "").trim()
                    if (label.isNotBlank() || details.isNotBlank()) {
                        add(SavedAddress(label = label, details = details))
                    }
                }
            }
        }.getOrDefault(DEFAULT_ADDRESSES)
    }

    fun saveAddresses(addresses: List<SavedAddress>) {
        val arr = JSONArray()
        addresses.forEach { addr ->
            arr.put(
                JSONObject()
                    .put("label", addr.label.trim())
                    .put("details", addr.details.trim()),
            )
        }
        accountPrefs.edit().putString(KEY_ACC_ADDRESSES, arr.toString()).apply()
    }

    fun isDriverAvailableLocal(): Boolean =
        accountPrefs.getBoolean(KEY_DRIVER_AVAILABLE, true)

    fun setDriverAvailableLocal(available: Boolean) {
        accountPrefs.edit().putBoolean(KEY_DRIVER_AVAILABLE, available).apply()
    }

    fun isDriverLocationShareEnabled(): Boolean =
        accountPrefs.getBoolean(KEY_DRIVER_SHARE, true)

    fun setDriverLocationShareEnabled(enabled: Boolean) {
        accountPrefs.edit().putBoolean(KEY_DRIVER_SHARE, enabled).apply()
    }

    suspend fun getJsonArray(pathWithQuery: String, authToken: String? = null): Result<JSONArray> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = buildGetRequest(pathWithQuery, authToken)
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code}: ${extractServerMessage(body)}")
                    }
                    if (body.isBlank()) JSONArray() else JSONArray(body)
                }
            }
        }

    suspend fun getFirstObject(pathWithQuery: String, authToken: String? = null): Result<JSONObject?> =
        getJsonArray(pathWithQuery, authToken).map { arr ->
            if (arr.length() > 0) arr.optJSONObject(0) else null
        }

    /**
     * Calls a Supabase Auth endpoint (e.g. token?grant_type=password, signup).
     */
    suspend fun postAuthJson(endpoint: String, payload: JSONObject): Result<JSONObject> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${WasaliConfig.SUPABASE_URL.trimEnd('/')}/auth/v1/${endpoint.trimStart('/')}"
                val request = Request.Builder()
                    .url(url)
                    .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val (msg, pgCode) = extractServerError(body)
                        throw SupabaseHttpException(response.code, msg, pgCode)
                    }
                    if (body.isBlank()) JSONObject() else JSONObject(body)
                }
            }
        }

    /**
     * Calls a Postgres RPC endpoint. Works signed out (apikey only) when includeSessionAuth is false or no session exists.
     */
    suspend fun postRpcRaw(
        rpcName: String,
        params: JSONObject,
        authToken: String? = null,
        includeSessionAuth: Boolean = true,
    ): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${WasaliConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/rpc/$rpcName"
                val bearer = authToken ?: if (includeSessionAuth) getSession()?.accessToken else null
                val builder = Request.Builder()
                    .url(url)
                    .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                if (!bearer.isNullOrBlank()) {
                    builder.addHeader("Authorization", "Bearer $bearer")
                }
                val request = builder
                    .post(params.toString().toRequestBody(jsonMediaType))
                    .build()
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val (msg, pgCode) = extractServerError(body)
                        throw SupabaseHttpException(response.code, msg, pgCode)
                    }
                    body
                }
            }
        }

    /**
     * Inserts a row into a Supabase PostgREST table (e.g. orders) using the signed-in user JWT.
     * Never sends price/total/status/courier_id when called for customer orders.
     */
    suspend fun postTableJson(
        table: String,
        payload: JSONObject,
        authToken: String? = null,
        preferReturn: Boolean = true,
    ): Result<JSONArray> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${WasaliConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/${table.trimStart('/')}"
                val bearer = authToken ?: getSession()?.accessToken
                val builder = Request.Builder()
                    .url(url)
                    .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                if (preferReturn) {
                    builder.addHeader("Prefer", "return=representation")
                }
                if (!bearer.isNullOrBlank()) {
                    builder.addHeader("Authorization", "Bearer $bearer")
                }
                val request = builder
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val (msg, pgCode) = extractServerError(body)
                        throw SupabaseHttpException(response.code, msg, pgCode)
                    }
                    when {
                        body.isBlank() -> JSONArray()
                        body.trimStart().startsWith("[") -> JSONArray(body)
                        else -> JSONArray().put(JSONObject(body))
                    }
                }
            }
        }

    /**
     * Patches matching rows in a Supabase PostgREST table using the signed-in user JWT.
     */
    suspend fun patchTableJson(
        tableAndFilter: String,
        payload: JSONObject,
        authToken: String? = null,
        preferReturn: Boolean = true,
    ): Result<JSONArray> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${WasaliConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/${tableAndFilter.trimStart('/')}"
                val bearer = authToken ?: getSession()?.accessToken
                val builder = Request.Builder()
                    .url(url)
                    .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                if (preferReturn) {
                    builder.addHeader("Prefer", "return=representation")
                }
                if (!bearer.isNullOrBlank()) {
                    builder.addHeader("Authorization", "Bearer $bearer")
                }
                val request = builder
                    .patch(payload.toString().toRequestBody(jsonMediaType))
                    .build()
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val (msg, pgCode) = extractServerError(body)
                        throw SupabaseHttpException(response.code, msg, pgCode)
                    }
                    when {
                        body.isBlank() -> JSONArray()
                        body.trimStart().startsWith("[") -> JSONArray(body)
                        else -> JSONArray().put(JSONObject(body))
                    }
                }
            }
        }

    /**
     * Upserts a row into a Supabase PostgREST table using `Prefer: resolution=merge-duplicates`.
     */
    suspend fun upsertTableJson(
        tableAndConflict: String,
        payload: JSONObject,
        authToken: String? = null,
        preferReturn: Boolean = true,
    ): Result<JSONArray> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${WasaliConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/${tableAndConflict.trimStart('/')}"
                val bearer = authToken ?: getSession()?.accessToken
                val preferValue = if (preferReturn) {
                    "resolution=merge-duplicates,return=representation"
                } else {
                    "resolution=merge-duplicates,return=minimal"
                }
                val builder = Request.Builder()
                    .url(url)
                    .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .addHeader("Prefer", preferValue)
                if (!bearer.isNullOrBlank()) {
                    builder.addHeader("Authorization", "Bearer $bearer")
                }
                val request = builder
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val (msg, pgCode) = extractServerError(body)
                        throw SupabaseHttpException(response.code, msg, pgCode)
                    }
                    when {
                        body.isBlank() -> JSONArray()
                        body.trimStart().startsWith("[") -> JSONArray(body)
                        else -> JSONArray().put(JSONObject(body))
                    }
                }
            }
        }

    /**
     * Performs a lightweight GET request to external public services (Photon / Nominatim / OSRM)
     * reusing the single shared OkHttpClient without leaking Supabase credentials.
     */
    suspend fun fetchExternalText(url: String, userAgent: String = EXTERNAL_USER_AGENT): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url(url)
                    .addHeader("User-Agent", userAgent)
                    .addHeader("Accept", "application/json")
                    .addHeader("Accept-Language", "ar")
                    .get()
                    .build()
                http.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code}")
                    }
                    response.body?.string().orEmpty()
                }
            }
        }

    /**
     * Uploads raw binary data to Supabase Storage bucket (`receipts`) with `x-upsert: true`.
     */
    suspend fun postStorageBytes(
        bucket: String,
        objectPath: String,
        bytes: ByteArray,
        contentType: String,
        authToken: String? = null,
    ): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "${WasaliConfig.SUPABASE_URL.trimEnd('/')}/storage/v1/object/${bucket.trim('/')}/${objectPath.trimStart('/')}"
                val bearer = authToken ?: getSession()?.accessToken
                val builder = Request.Builder()
                    .url(url)
                    .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
                    .addHeader("x-upsert", "true")
                    .addHeader("Content-Type", contentType)
                if (!bearer.isNullOrBlank()) {
                    builder.addHeader("Authorization", "Bearer $bearer")
                }
                val request = builder
                    .post(bytes.toRequestBody(contentType.toMediaType()))
                    .build()
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val (msg, pgCode) = extractServerError(body)
                        throw SupabaseHttpException(response.code, msg, pgCode)
                    }
                    objectPath
                }
            }
        }

    /**
     * Generates a short-lived signed URL for a private Supabase Storage object (e.g. `receipts`).
     */
    suspend fun createSignedStorageUrl(
        bucket: String,
        objectPath: String,
        expiresInSeconds: Int = 3600,
        authToken: String? = null,
    ): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val base = WasaliConfig.SUPABASE_URL.trimEnd('/')
                val cleanPath = objectPath.trimStart('/')
                val url = "$base/storage/v1/object/sign/${bucket.trim('/')}/$cleanPath"
                val bearer = authToken ?: getSession()?.accessToken
                val payload = JSONObject().put("expiresIn", expiresInSeconds)
                val builder = Request.Builder()
                    .url(url)
                    .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
                    .addHeader("Content-Type", "application/json")
                if (!bearer.isNullOrBlank()) {
                    builder.addHeader("Authorization", "Bearer $bearer")
                }
                val request = builder
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
                http.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val (msg, pgCode) = extractServerError(body)
                        throw SupabaseHttpException(response.code, msg, pgCode)
                    }
                    val json = JSONObject(body)
                    val rawSigned = json.optString("signedURL").ifBlank { json.optString("signedUrl") }
                    if (rawSigned.isBlank()) error("Missing signed URL")
                    when {
                        rawSigned.startsWith("http://") || rawSigned.startsWith("https://") -> rawSigned
                        rawSigned.startsWith("/storage/v1/") -> "$base$rawSigned"
                        rawSigned.startsWith("/") -> "$base/storage/v1$rawSigned"
                        else -> "$base/storage/v1/$rawSigned"
                    }
                }
            }
        }

    /**
     * Downloads raw image bytes (e.g. OpenStreetMap raster tiles) using the shared OkHttpClient.
     */
    suspend fun fetchExternalBytes(url: String, userAgent: String = EXTERNAL_USER_AGENT): Result<ByteArray> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url(url)
                    .addHeader("User-Agent", userAgent)
                    .get()
                    .build()
                http.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code}")
                    }
                    response.body?.bytes() ?: ByteArray(0)
                }
            }
        }

    suspend fun signOutRemote() = withContext(Dispatchers.IO) {
        val token = getSession()?.accessToken ?: run {
            clearSession()
            return@withContext
        }
        runCatching {
            val url = "${WasaliConfig.SUPABASE_URL.trimEnd('/')}/auth/v1/logout"
            val request = Request.Builder()
                .url(url)
                .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer $token")
                .post("{}".toRequestBody(jsonMediaType))
                .build()
            http.newCall(request).execute().close()
        }
        clearSession()
    }

    private fun buildGetRequest(pathWithQuery: String, authToken: String?): Request {
        val url = "${WasaliConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/${pathWithQuery.trimStart('/')}"
        val bearer = authToken ?: getSession()?.accessToken
        val builder = Request.Builder()
            .url(url)
            .addHeader("apikey", WasaliConfig.SUPABASE_ANON_KEY)
            .addHeader("Accept", "application/json")
        if (!bearer.isNullOrBlank()) {
            builder.addHeader("Authorization", "Bearer $bearer")
        }
        return builder.get().build()
    }

    private fun extractServerMessage(body: String): String = extractServerError(body).first

    private fun extractServerError(body: String): Pair<String, String?> = runCatching {
        val obj = JSONObject(body)
        val msg = obj.optString("msg")
            .ifBlank { obj.optString("message") }
            .ifBlank { obj.optString("error_description") }
            .ifBlank { obj.optString("error") }
            .ifBlank { body }
        val code = obj.optString("code").takeIf { it.isNotBlank() }
        msg to code
    }.getOrDefault(body to null)

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_ROLE = "role"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_PHONE = "phone"
        private const val PREFS_ACCOUNT = "wasali_account_prefs"
        private const val KEY_ACC_NAME = "wz_profile_name"
        private const val KEY_ACC_PHONE = "wz_profile_phone"
        private const val KEY_ACC_PLACE = "wz_profile_place"
        private const val KEY_ACC_ADDRESSES = "wz_addresses"
        private const val KEY_DRIVER_AVAILABLE = "wz_driver_available"
        private const val KEY_DRIVER_SHARE = "wz_driver_share"
        const val EXTERNAL_USER_AGENT = "WasaliAndroid/1.0 (com.aistudio.wasali.kqmxrv)"

        private val DEFAULT_ADDRESSES = listOf(
            SavedAddress(
                label = "البيت",
                details = "القناطر الخيرية، شارع النيل، أمام مسجد الرحمن",
            ),
            SavedAddress(
                label = "الشغل",
                details = "المنطقة الصناعية، بوابة ٢، القناطر الخيرية",
            ),
        )

        @Volatile
        private var instance: WasaliSupabaseClient? = null

        fun getInstance(context: Context): WasaliSupabaseClient =
            instance ?: synchronized(this) {
                instance ?: WasaliSupabaseClient(context.applicationContext).also { instance = it }
            }
    }
}

class SupabaseHttpException(
    val statusCode: Int,
    override val message: String,
    val pgCode: String? = null,
) : Exception(message)
