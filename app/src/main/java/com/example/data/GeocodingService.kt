package com.example.data

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

data class GeoPoint(
    val lat: Double,
    val lng: Double,
    val accuracyMeters: Float? = null,
)

data class PlaceSearchResult(
    val title: String,
    val subtitle: String,
    val lat: Double,
    val lng: Double,
)

/**
 * Pure Kotlin geocoding and OpenStreetMap tile caching service reusing the shared OkHttpClient.
 * Supports Photon autocomplete (Egypt bbox) with Nominatim fallback, reverse geocoding,
 * last-position persistence (matching HTML key `wz_last_pos`), and in-memory tile LRU caching.
 */
class GeocodingService(
    context: Context,
    private val client: WasaliSupabaseClient,
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_GEO, Context.MODE_PRIVATE)
    private val tileCache = LruCache<String, ImageBitmap>(120)

    fun saveLastPosition(point: GeoPoint) {
        prefs.edit()
            .putString(KEY_LAST_LAT, point.lat.toString())
            .putString(KEY_LAST_LNG, point.lng.toString())
            .apply()
    }

    fun getLastPosition(): GeoPoint? {
        val lat = prefs.getString(KEY_LAST_LAT, null)?.toDoubleOrNull() ?: return null
        val lng = prefs.getString(KEY_LAST_LNG, null)?.toDoubleOrNull() ?: return null
        return if (lat.isFinite() && lng.isFinite()) GeoPoint(lat, lng) else null
    }

    suspend fun searchPlaces(query: String): List<PlaceSearchResult> {
        val clean = query.trim()
        if (clean.length < 2) return emptyList()
        val encoded = withContext(Dispatchers.IO) {
            URLEncoder.encode(clean, "UTF-8")
        }

        // 1) Photon API bounded to Egypt (matches HTML bbox=24.6,22.0,36.9,31.8)
        val photonUrl = "https://photon.komoot.io/api/?q=$encoded&limit=6&bbox=24.6,22.0,36.9,31.8"
        val photonResults = client.fetchExternalText(photonUrl).getOrNull()?.let { parsePhoton(it) }.orEmpty()
        if (photonResults.isNotEmpty()) return photonResults

        // 2) Fallback: Nominatim Egypt search in Arabic
        val nominatimUrl =
            "https://nominatim.openstreetmap.org/search?format=jsonv2&q=$encoded&limit=6&accept-language=ar&countrycodes=eg"
        return client.fetchExternalText(nominatimUrl).getOrNull()?.let { parseNominatimSearch(it) }.orEmpty()
    }

    suspend fun reverseGeocode(lat: Double, lng: Double): String? {
        val url =
            "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=$lat&lon=$lng&accept-language=ar"
        val body = client.fetchExternalText(url).getOrNull() ?: return null
        return runCatching {
            val obj = JSONObject(body)
            val addr = obj.optJSONObject("address")
            val shortParts = buildList {
                addr?.optString("road").takeIf { !it.isNullOrBlank() }?.let { add(it) }
                addr?.optString("neighbourhood").takeIf { !it.isNullOrBlank() }?.let { add(it) }
                    ?: addr?.optString("suburb").takeIf { !it.isNullOrBlank() }?.let { add(it) }
                addr?.optString("city").takeIf { !it.isNullOrBlank() }?.let { add(it) }
                    ?: addr?.optString("town").takeIf { !it.isNullOrBlank() }?.let { add(it) }
                    ?: addr?.optString("village").takeIf { !it.isNullOrBlank() }?.let { add(it) }
                    ?: addr?.optString("state").takeIf { !it.isNullOrBlank() }?.let { add(it) }
            }.distinct()

            if (shortParts.isNotEmpty()) {
                shortParts.joinToString("، ")
            } else {
                obj.optString("display_name").takeIf { it.isNotBlank() }
            }
        }.getOrNull()
    }

    fun getCachedTile(z: Int, x: Int, y: Int): ImageBitmap? = tileCache.get("$z/$x/$y")

    suspend fun loadTile(z: Int, x: Int, y: Int): ImageBitmap? {
        val key = "$z/$x/$y"
        tileCache.get(key)?.let { return it }
        val url = "https://tile.openstreetmap.org/$z/$x/$y.png"
        val bytes = client.fetchExternalBytes(url).getOrNull() ?: return null
        if (bytes.isEmpty()) return null
        return withContext(Dispatchers.Default) {
            runCatching {
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@runCatching null
                val image = bmp.asImageBitmap()
                tileCache.put(key, image)
                image
            }.getOrNull()
        }
    }

    private fun parsePhoton(raw: String): List<PlaceSearchResult> = runCatching {
        val features = JSONObject(raw).optJSONArray("features") ?: return emptyList()
        buildList {
            for (i in 0 until features.length()) {
                val f = features.optJSONObject(i) ?: continue
                val coords = f.optJSONObject("geometry")?.optJSONArray("coordinates") ?: continue
                if (coords.length() < 2) continue
                val lng = coords.optDouble(0)
                val lat = coords.optDouble(1)
                if (!lat.isFinite() || !lng.isFinite()) continue
                val p = f.optJSONObject("properties") ?: continue
                val name = p.optString("name").ifBlank { p.optString("street") }.ifBlank { continue }
                val sub = listOf(
                    p.optString("district"),
                    p.optString("city"),
                    p.optString("state"),
                    p.optString("country"),
                ).filter { it.isNotBlank() && it != name }.distinct().joinToString("، ")
                add(PlaceSearchResult(title = name, subtitle = sub, lat = lat, lng = lng))
            }
        }
    }.getOrDefault(emptyList())

    private fun parseNominatimSearch(raw: String): List<PlaceSearchResult> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val lat = o.optString("lat").toDoubleOrNull() ?: continue
                val lng = o.optString("lon").toDoubleOrNull() ?: continue
                val display = o.optString("display_name").ifBlank { continue }
                val parts = display.split(",").map { it.trim() }.filter { it.isNotBlank() }
                val title = parts.firstOrNull() ?: display
                val sub = parts.drop(1).take(3).joinToString("، ")
                add(PlaceSearchResult(title = title, subtitle = sub, lat = lat, lng = lng))
            }
        }
    }.getOrDefault(emptyList())

    private val etaCache = mutableMapOf<String, DrivingLeg>()

    suspend fun fetchDrivingLeg(
        fromLat: Double,
        fromLng: Double,
        toLat: Double,
        toLng: Double,
    ): DrivingLeg {
        val key = String.format(
            java.util.Locale.US,
            "%.4f,%.4f>%.4f,%.4f",
            fromLat,
            fromLng,
            toLat,
            toLng,
        )
        etaCache[key]?.let { return it }

        val url = String.format(
            java.util.Locale.US,
            "https://router.project-osrm.org/route/v1/driving/%.6f,%.6f;%.6f,%.6f?overview=false&alternatives=false&steps=false",
            fromLng,
            fromLat,
            toLng,
            toLat,
        )
        val body = client.fetchExternalText(url).getOrNull()
        val parsed = body?.let { raw ->
            runCatching {
                val route = JSONObject(raw).optJSONArray("routes")?.optJSONObject(0) ?: return@runCatching null
                val duration = route.optDouble("duration")
                val distance = route.optDouble("distance")
                if (duration.isFinite() && distance.isFinite()) {
                    DrivingLeg(
                        durationSeconds = duration,
                        distanceMeters = distance,
                        isStraightLineFallback = false,
                    )
                } else {
                    null
                }
            }.getOrNull()
        }
        val leg = parsed ?: run {
            val d = haversineMeters(fromLat, fromLng, toLat, toLng)
            DrivingLeg(
                durationSeconds = d / 1000.0 / 25.0 * 3600.0,
                distanceMeters = d,
                isStraightLineFallback = true,
            )
        }
        etaCache[key] = leg
        return leg
    }

    private fun haversineMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val r = 6371000.0
        val rad = Math.PI / 180.0
        val dLat = (lat2 - lat1) * rad
        val dLng = (lng2 - lng1) * rad
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
            kotlin.math.cos(lat1 * rad) * kotlin.math.cos(lat2 * rad) *
            kotlin.math.sin(dLng / 2) * kotlin.math.sin(dLng / 2)
        return 2.0 * r * kotlin.math.asin(kotlin.math.min(1.0, kotlin.math.sqrt(a)))
    }

    companion object {
        private const val PREFS_GEO = "wz_last_pos"
        private const val KEY_LAST_LAT = "lat"
        private const val KEY_LAST_LNG = "lng"

        // Default center matching HTML fallback (Al-Qanatir / Qalyubia region)
        val DEFAULT_CENTER = GeoPoint(lat = 30.1846, lng = 31.1355)
    }
}
