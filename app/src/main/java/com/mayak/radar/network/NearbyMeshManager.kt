package com.mayak.radar.network

import android.content.Context
import android.util.Log
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

class NearbyMeshManager(
    context: Context,
    private val localDeviceId: String,
    private val onPacketReceived: (json: JSONObject, isRelayed: Boolean) -> Unit
) {
    companion object {
        private const val TAG = "MayakMesh"
        private const val SERVICE_ID = "com.mayak.radar.mesh.v1"
        private const val MAX_HOPS = 3
    }

    private val client = Nearby.getConnectionsClient(context.applicationContext)
    private val connectedEndpoints = ConcurrentHashMap<String, String>()
    private val seenPacketIds = ConcurrentHashMap.newKeySet<String>()

    private val _connectedPeerCount = MutableStateFlow(0)
    val connectedPeerCount: StateFlow<Int> = _connectedPeerCount

    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            if (payload.type != Payload.Type.BYTES) return
            val bytes = payload.asBytes() ?: return
            try {
                val raw = String(bytes, StandardCharsets.UTF_8)
                val obj = JSONObject(raw)
                val packetId = obj.optString("id", "")
                if (packetId.isBlank() || !seenPacketIds.add(packetId)) return

                val hops = obj.optInt("hops", 0)
                onPacketReceived(obj, hops > 0)

                if (hops < MAX_HOPS && connectedEndpoints.size > 1) {
                    val relayObj = JSONObject(raw).apply { put("hops", hops + 1) }
                    val relayBytes = relayObj.toString().toByteArray(StandardCharsets.UTF_8)
                    val targets = connectedEndpoints.keys.filter { it != endpointId }
                    if (targets.isNotEmpty()) {
                        client.sendPayload(targets, Payload.fromBytes(relayBytes))
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to parse mesh packet", e)
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            client.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.statusCode == ConnectionsStatusCodes.STATUS_OK) {
                connectedEndpoints[endpointId] = endpointId
                _connectedPeerCount.value = connectedEndpoints.size
            }
        }

        override fun onDisconnected(endpointId: String) {
            connectedEndpoints.remove(endpointId)
            _connectedPeerCount.value = connectedEndpoints.size
        }
    }

    private val discoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            if (!connectedEndpoints.containsKey(endpointId)) {
                client.requestConnection(localDeviceId, endpointId, connectionLifecycleCallback)
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Mesh requestConnection skipped: ${e.message}")
                    }
            }
        }

        override fun onEndpointLost(endpointId: String) {
            connectedEndpoints.remove(endpointId)
            _connectedPeerCount.value = connectedEndpoints.size
        }
    }

    fun start() {
        if (_isActive.value) return
        val advOptions = AdvertisingOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()
        val discOptions = DiscoveryOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()

        try {
            client.startAdvertising(localDeviceId, SERVICE_ID, connectionLifecycleCallback, advOptions)
                .addOnSuccessListener { _isActive.value = true }
                .addOnFailureListener { e -> Log.w(TAG, "Advertising failed: ${e.message}") }

            client.startDiscovery(SERVICE_ID, discoveryCallback, discOptions)
                .addOnSuccessListener { _isActive.value = true }
                .addOnFailureListener { e -> Log.w(TAG, "Discovery failed: ${e.message}") }
        } catch (se: SecurityException) {
            Log.w(TAG, "Missing Bluetooth/Location permissions for Mesh", se)
        }
    }

    fun stop() {
        try {
            client.stopAdvertising()
            client.stopDiscovery()
            client.stopAllEndpoints()
        } catch (_: Exception) {
        }
        connectedEndpoints.clear()
        _connectedPeerCount.value = 0
        _isActive.value = false
    }

    fun broadcast(json: JSONObject) {
        val packetId = json.optString("id", "")
        if (packetId.isNotBlank()) seenPacketIds.add(packetId)
        val targets = connectedEndpoints.keys.toList()
        if (targets.isEmpty()) return
        val payload = Payload.fromBytes(json.toString().toByteArray(StandardCharsets.UTF_8))
        client.sendPayload(targets, payload)
    }
}
