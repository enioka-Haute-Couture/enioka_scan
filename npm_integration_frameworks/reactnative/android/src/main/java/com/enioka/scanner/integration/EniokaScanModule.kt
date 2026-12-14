package com.enioka.scanner.integration

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import android.util.Log

import com.enioka.scanner.api.Scanner
import com.enioka.scanner.api.ScannerSearchOptions
import com.enioka.scanner.api.callbacks.ScannerStatusCallback
import com.enioka.scanner.data.Barcode
import com.enioka.scanner.service.ScannerClient
import com.enioka.scanner.service.ScannerService
import com.enioka.scanner.service.ScannerService.LocalBinder
import com.enioka.scanner.service.ScannerServiceApi
import com.enioka.scanner.service.ScannerServiceBinderHelper

import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.ReadableMap
import com.facebook.react.bridge.ReadableArray
import com.facebook.react.modules.core.DeviceEventManagerModule

class EniokaScanModule(val reactContext: ReactApplicationContext) :
    ReactContextBaseJavaModule(reactContext), ScannerClient {
    private val LOG_TAG = "eniokaScanIntegrationPlugin"
    override fun getName() = "EniokaScanModule"

    private var serviceBound = false
    private var scannerService: ScannerServiceApi? = null

    private val connectedProviders: MutableList<String> = mutableListOf<String>()

    /**
     * Plugin methods
     */

    @ReactMethod
    fun startActivityByName(targetActivity: String, intentExtras: ReadableMap, promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::startActivityByName")

        val activity = getReactApplicationContext().getCurrentActivity()
        try {
            val klass = Class.forName(targetActivity)
            val intent = Intent(activity, klass)
            applyExtras(intent, intentExtras)
            activity!!.startActivity(intent)
            promise.resolve(Arguments.createMap())
        } catch (e: Throwable) {
            Log.e(LOG_TAG, e.toString())
            promise.reject(e)
        }
    }

    @ReactMethod
    fun bindScanService(intentExtras: ReadableMap, promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::bindScanService")

        if (serviceBound) {
            promise.reject("ServiceAlreadyBound", "Scanner Service is already bound")
        }

        val activity = getReactApplicationContext().getCurrentActivity()
        val intent: Intent = Intent(activity, ScannerService::class.java)
        applyExtras(intent, intentExtras)
        activity!!.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        promise.resolve(Arguments.createMap())
    }

    @ReactMethod
    fun unbindScanService(promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::unbindScanService")

        if (serviceBound) {
            val activity = getReactApplicationContext().getCurrentActivity()
            scannerService!!.unregisterClient(this)
            activity!!.unbindService(connection)
            serviceBound = false
            promise.resolve(Arguments.createMap())
        } else {
            promise.reject("ServiceNotBound", "Scanner Service is not bound")
        }
    }

    @ReactMethod
    fun restartScannerDiscovery(promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::restartScannerDiscovery")

        if (serviceBound) {
            scannerService!!.restartScannerDiscovery()
            promise.resolve(Arguments.createMap())
        } else {
            promise.reject("ServiceNotBound", "Scanner Service is not bound")
        }
    }

    @ReactMethod
    fun restartProviderDiscovery(promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::restartProviderDiscovery")

        if (serviceBound) {
            scannerService!!.restartProviderDiscovery()
            promise.resolve(Arguments.createMap())
        } else {
            promise.reject("ServiceNotBound", "Scanner Service is not bound")
        }
    }

    @ReactMethod
    fun getAvailableProviders(promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::getAvailableProviders")

        if (serviceBound) {
            val providers = scannerService!!.getAvailableProviders()
            promise.resolve(Arguments.fromList(providers))
        } else {
            promise.reject("ServiceNotBound", "Scanner Service is not bound")
        }
    }

    @ReactMethod
    fun updateScannerSearchOptions(intentExtras: ReadableMap, promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::updateScannerSearchOptions")

        if (serviceBound) {
            val activity = getReactApplicationContext().getCurrentActivity()
            val intent: Intent = Intent(activity, ScannerService::class.java)
            applyExtras(intent, intentExtras)
            scannerService!!.updateScannerSearchOptions(ScannerSearchOptions().fromIntentExtras(intent))
            promise.resolve(Arguments.createMap())
        } else {
            promise.reject("ServiceNotBound", "Scanner Service is not bound")
        }
    }

    @ReactMethod
    fun pause(promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::pause")

        if (serviceBound) {
            scannerService!!.pause()
            promise.resolve(Arguments.createMap())
        } else {
            promise.reject("ServiceNotBound", "Scanner Service is not bound")
        }
    }

    @ReactMethod
    fun resume(promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::resume")

        if (serviceBound) {
            scannerService!!.resume()
            promise.resolve(Arguments.createMap())
        } else {
            promise.reject("ServiceNotBound", "Scanner Service is not bound")
        }
    }

    @ReactMethod
    fun disconnect(promise: Promise) {
        Log.d(LOG_TAG, "EniokaScanModule::disconnect")

        if (serviceBound) {
            scannerService!!.disconnect()
            promise.resolve(Arguments.createMap())
        } else {
            promise.reject("ServiceNotBound", "Scanner Service is not bound")
        }
    }

    /**
     * Service methods
     */

    override fun onStatusChanged(scanner: Scanner?, newStatus: ScannerStatusCallback.Status) {
        if (scanner != null) {
            val params = Arguments.createMap().apply {
                putString("provider", scanner.getProviderKey())
                putString("newStatus", newStatus.toString())
            }
            this.reactContext
                .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
                .emit("ScannerStatusChanged", params)
        }
        if (scanner != null && (newStatus == ScannerStatusCallback.Status.CONNECTED || newStatus == ScannerStatusCallback.Status.DISCONNECTED)) {
            val provider = scanner.getProviderKey()

            if (newStatus == ScannerStatusCallback.Status.CONNECTED) {
                if (!connectedProviders.contains(provider)) {
                    connectedProviders.add(provider)
                }
            } else if (connectedProviders.contains(provider)) {
                connectedProviders.remove(provider)
            }
        }
    }

    override fun onScannerInitEnded(scannerCount: Int) {
        Log.i(LOG_TAG, "Scanner service finished initializing all received scanners (" + scannerCount + ")")
        this.reactContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit("ScannerInitEnded", Arguments.createMap())
    }

    override fun onProviderDiscoveryEnded() {
        Log.d(LOG_TAG, "Scanner service finished provider discovery")
        this.reactContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit("ProviderDiscoveryEnded", Arguments.createMap())
    }

    override fun onData(scanResults: List<Barcode>) {
        val resultBarcodes = Arguments.createArray()
        for (b in scanResults) {
            Log.d(LOG_TAG, "Received barcode from scanner: " + b.getBarcode() + " - " + b.getBarcodeType().code)
            resultBarcodes.pushMap(Arguments.createMap().apply {
                putString("barcode", b.getBarcode())
                putString("symbology", b.getBarcodeType().code)
            })
        }
        this.reactContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit("ScanResult", resultBarcodes)
    }

    /**
     * Callbacks for service binding
     */

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            // We've bound to ScannerService, cast the IBinder and get the ScannerServiceApi instance
            Log.d(LOG_TAG, "Service is connected to plugin")
            this@EniokaScanModule.reactContext
                .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
                .emit("ServiceConnected", Arguments.createMap())
            val binder: LocalBinder = service as LocalBinder
            scannerService = binder.getService()
            serviceBound = true
            scannerService!!.registerClient(this@EniokaScanModule)
            scannerService!!.resume()
        }

        override fun onServiceDisconnected(className: ComponentName) {
            Log.d(LOG_TAG, "Service is disconnected from plugin")
            this@EniokaScanModule.reactContext
                .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
                .emit("ServiceDisconnected", Arguments.createMap())
            scannerService = null
            serviceBound = false
        }
    }

    /**
     * Helper methods
     */

    private fun applyExtras(intent: Intent, intentExtras: ReadableMap) {
        intent.putExtra(
            "startSearchOnServiceBind",
            if (intentExtras.hasKey("startSearchOnServiceBind")) intentExtras.getBoolean("startSearchOnServiceBind") else true
        )
        intent.putExtra(
            "useBlueTooth",
            if (intentExtras.hasKey("useBlueTooth")) intentExtras.getBoolean("useBlueTooth") else true
        )
        intent.putExtra(
            "allowIntentDevices",
            if (intentExtras.hasKey("allowIntentDevices")) intentExtras.getBoolean("allowIntentDevices") else true
        )
        intent.putExtra(
            "allowLaterConnections",
            if (intentExtras.hasKey("allowLaterConnections")) intentExtras.getBoolean("allowLaterConnections") else true
        )
        intent.putExtra(
            "allowInitialSearch",
            if (intentExtras.hasKey("allowInitialSearch")) intentExtras.getBoolean("allowInitialSearch") else true
        )
        intent.putExtra(
            "allowPairingFlow",
            if (intentExtras.hasKey("allowPairingFlow")) intentExtras.getBoolean("allowPairingFlow") else true
        )

        val allowedProviderKeysJs =
            if (intentExtras.hasKey("allowedProviderKeys")) intentExtras.getArray("allowedProviderKeys") else null
        val allowedProviderKeysKt = mutableListOf<String>()
        if (allowedProviderKeysJs != null && allowedProviderKeysJs.size() > 0) {
            for (i in 0..<allowedProviderKeysJs.size()) {
                if (allowedProviderKeysJs.getString(i) != null) allowedProviderKeysKt.add(
                    allowedProviderKeysJs.getString(i)!!
                )
            }
        }
        intent.putExtra("allowedProviderKeys", allowedProviderKeysKt.toTypedArray())

        val excludedProviderKeysJs =
            if (intentExtras.hasKey("excludedProviderKeys")) intentExtras.getArray("excludedProviderKeys") else null
        val excludedProviderKeysKt = mutableListOf<String>()
        if (excludedProviderKeysJs != null && excludedProviderKeysJs.size() > 0) {
            for (i in 0..<excludedProviderKeysJs.size()) {
                if (excludedProviderKeysJs.getString(i) != null) excludedProviderKeysKt.add(
                    excludedProviderKeysJs.getString(i)!!
                )
            }
        }
        intent.putExtra("excludedProviderKeys", excludedProviderKeysKt.toTypedArray())

        val symbologySelectionJs =
            if (intentExtras.hasKey("symbologySelection")) intentExtras.getArray("symbologySelection") else null
        val symbologySelectionKt = mutableListOf<String>()
        if (symbologySelectionJs != null && symbologySelectionJs.size() > 0) {
            for (i in 0..<symbologySelectionJs.size()) {
                if (symbologySelectionJs.getString(i) != null) symbologySelectionKt.add(
                    symbologySelectionJs.getString(i)!!
                )
            }
        }
        intent.putExtra("symbologySelection", symbologySelectionKt.toTypedArray())
    }
}
