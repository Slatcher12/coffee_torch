package com.example.coffee_torch

import android.content.Context
import android.hardware.camera2.CameraManager
import android.os.Build
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result

class CoffeeTorchPlugin : FlutterPlugin, MethodCallHandler {
    private lateinit var channel: MethodChannel
    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private var isTorchOn = false

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(binding.binaryMessenger, "coffee_torch")
        channel.setMethodCallHandler(this)
        cameraManager =
            binding.applicationContext.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cameraId = cameraManager.cameraIdList.firstOrNull()
    }

    override fun onMethodCall(call: MethodCall, result: Result) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            result.error("UNSUPPORTED", "Requires Android 6.0 (API 23)", null)
            return
        }
        val id = cameraId ?: run {
            result.error("UNAVAILABLE", "No camera found", null)
            return
        }
        try {
            when (call.method) {
                "turnOn" -> {
                    isTorchOn = true
                    cameraManager.setTorchMode(id, true)
                    result.success(null)
                }
                "turnOff" -> {
                    isTorchOn = false
                    cameraManager.setTorchMode(id, false)
                    result.success(null)
                }
                "toggle" -> {
                    isTorchOn = !isTorchOn
                    cameraManager.setTorchMode(id, isTorchOn)
                    result.success(isTorchOn)
                }
                else -> result.notImplemented()
            }
        } catch (e: Exception) {
            result.error("TORCH_ERROR", e.message, null)
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
    }
}
