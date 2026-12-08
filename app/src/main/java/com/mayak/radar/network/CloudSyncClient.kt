package com.mayak.radar.network

import android.util.Log
import com.mayak.radar.model.ChatMessage
import com.mayak.radar.model.RadarSignal
import com.mayak.radar.model.TransportChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class CloudSyncClient {
    companion object {
        private const val TAG = "MayakCloud"
        private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()
    }

    private val http = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    suspend fun publishSignal(dbUrl: String, signal: RadarSignal): Boolean = withContext(Dispatchers.IO) {
        if (dbUrl.isBlank()) return@withContext false
        try {
            val url = "${dbUrl.trimEnd('/')}/signals/${signal.id}.json"
            val req = Request.Builder()
                .url(url)
                .put(signal.toJson().toString().toRequestBody(JSON_TYPE))
                .build()
            http.newCall(req).execute().use { it.isSuccessful }
        } catch (e: Exception) {
            Log.w(TAG, "publishSignal failed: ${e.message}")
            false
        }
    }

    suspend fun deleteSignal(dbUrl: String, signalId: String) = withContext(Dispatchers.IO) {
        if (dbUrl.isBlank()) return@withContext
        try {
            val url = "${dbUrl.trimEnd('/')}/signals/$signalId.json"
            http.newCall(Request.Builder().url(url).delete().build()).execute().close()
        } catch (_: Exception) {
        }
    }

    suspend fun fetchNearbySignals(
        dbUrl: String,
        myDeviceId: String,
        myLat: Double,
        myLng: Double,
        radiusMeters: Int = 500
    ): List<RadarSignal> = withContext(Dispatchers.IO) {
        if (dbUrl.isBlank()) return@withContext emptyList()
        try {
            val url = "${dbUrl.trimEnd('/')}/signals.json"
            http.newCall(Request.Builder().url(url).get().build()).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val body = resp.body?.string() ?: return@withContext emptyList()
                if (body == "null" || body.isBlank()) return@withContext emptyList()
                val root = JSONObject(body)
                val now = System.currentTimeMillis()
                val result = mutableListOf<RadarSignal>()
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val obj = root.optJSONObject(key) ?: continue
                    val expires = obj.optLong("expiresAtMillis", 0L)
                    if (expires <= now) continue
                    val lat = obj.optDouble("lat", 0.0)
                    val lng = obj.optDouble("lng", 0.0)
                    val dist = if (myLat != 0.0 && lat != 0.0) {
                        haversineMeters(myLat, myLng, lat, lng)
                    } else 120
                    if (dist <= radiusMeters || obj.optString("senderId") == myDeviceId) {
                        result.add(
                            RadarSignal.fromJson(
                                obj = obj,
                                channel = TransportChannel.ONLINE_GPS,
                                myDeviceId = myDeviceId,
                                distanceMeters = dist.coerceAtLeast(10)
                            )
                        )
                    }
                }
                result
            }
        } catch (e: Exception) {
            Log.w(TAG, "fetchNearbySignals failed: ${e.message}")
            emptyList()
        }
    }

    suspend fun sendChatMessage(dbUrl: String, roomId: String, message: ChatMessage): Boolean =
        withContext(Dispatchers.IO) {
            if (dbUrl.isBlank()) return@withContext false
            try {
                val url = "${dbUrl.trimEnd('/')}/rooms/$roomId/messages/${message.id}.json"
                val req = Request.Builder()
                    .url(url)
                    .put(message.toJson().toString().toRequestBody(JSON_TYPE))
                    .build()
                http.newCall(req).execute().use { it.isSuccessful }
            } catch (e: Exception) {
                Log.w(TAG, "sendChatMessage failed: ${e.message}")
                false
            }
        }

    suspend fun fetchRoomMessages(dbUrl: String, roomId: String, myDeviceId: String): List<ChatMessage> =
        withContext(Dispatchers.IO) {
            if (dbUrl.isBlank()) return@withContext emptyList()
            try {
                val url = "${dbUrl.trimEnd('/')}/rooms/$roomId/messages.json"
                http.newCall(Request.Builder().url(url).get().build()).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val body = resp.body?.string() ?: return@withContext emptyList()
                    if (body == "null" || body.isBlank()) return@withContext emptyList()
                    val root = JSONObject(body)
                    val list = mutableListOf<ChatMessage>()
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val obj = root.optJSONObject(keys.next()) ?: continue
                        list.add(ChatMessage.fromJson(obj, myDeviceId))
                    }
                    list.sortedBy { it.timestampMillis }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

    suspend fun deleteRoom(dbUrl: String, roomId: String) = withContext(Dispatchers.IO) {
        if (dbUrl.isBlank()) return@withContext
        try {
            val url = "${dbUrl.trimEnd('/')}/rooms/$roomId.json"
            http.newCall(Request.Builder().url(url).delete().build()).execute().close()
        } catch (_: Exception) {
        }
    }

    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return (2 * r * atan2(sqrt(a), sqrt(1 - a))).toInt()
    }
}
