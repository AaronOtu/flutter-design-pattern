package com.example.method_channel

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telecom.TelecomManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val CHANNEL = "com.example.method_channel/ussd"
    private val TAG = "USSD_DIALER"
    private val REQUEST_CALL_PHONE_PERMISSION = 1

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL).setMethodCallHandler { call, result ->
            when (call.method) {
                "dialWithEncryptedData" -> {
                    val fourteenDigitNumber = call.argument<String>("fourteenDigitNumber")
                    if (fourteenDigitNumber != null) {
                        if (ContextCompat.checkSelfPermission(
                                this,
                                android.Manifest.permission.CALL_PHONE
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            ActivityCompat.requestPermissions(
                                this,
                                arrayOf(android.Manifest.permission.CALL_PHONE),
                                REQUEST_CALL_PHONE_PERMISSION
                            )
                            result.error("PERMISSION_DENIED", "CALL_PHONE permission not granted", null)
                        } else {
                            try {
                                dialUssdCode(fourteenDigitNumber)
                                Log.d(TAG, "USSD dial initiated successfully for: $fourteenDigitNumber")
                                result.success("USSD dial initiated successfully for: $fourteenDigitNumber")
                            } catch (e: Exception) {
                                Log.e(TAG, "Error dialing USSD: ${e.message}")
                                result.error("USSD_ERROR", "Failed to dial USSD code", e.message)
                            }
                        }
                    } else {
                        Log.e(TAG, "Invalid argument: fourteenDigitNumber is null")
                        result.error("INVALID_ARGUMENT", "Missing fourteenDigitNumber parameter", null)
                    }
                }
                else -> {
                    Log.e(TAG, "Method not implemented: ${call.method}")
                    result.notImplemented()
                }
            }
        }
    }

    private val simSlotName = arrayOf(
        "extra_asus_dial_use_dualsim",
        "com.android.phone.extra.slot",
        "slot",
        "simslot",
        "sim_slot",
        "subscription",
        "Subscription",
        "phone",
        "com.android.phone.DialingMode",
        "simSlot",
        "slot_id",
        "sim_slot_id",
        "sim_slot",
        "subscription_id"
    )

    private fun isTelephonyEnabled(): Boolean {
        val packageManager = context?.packageManager
        return packageManager?.hasSystemFeature(PackageManager.FEATURE_TELEPHONY) ?: false
    }

    private fun dialUssdCode(fourteenDigitNumber: String, subscriptionId: Int = -1) {
        if (ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.CALL_PHONE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.CALL_PHONE),
                REQUEST_CALL_PHONE_PERMISSION
            )
            Log.w(TAG, "CALL_PHONE permission not granted.")
            return
        }

        try {
            val useDefault: Boolean = subscriptionId == -1
            val sim: Int = if (subscriptionId > 0) subscriptionId - 1 else 0
            
            val ussdCode = "*389*83*$fourteenDigitNumber#"
            var number = ussdCode.replace("#", "%23")
            if (!number.startsWith("tel:")) {
                number = "tel:$number"
            }

            val intent = Intent(if (isTelephonyEnabled()) Intent.ACTION_CALL else Intent.ACTION_VIEW)
            intent.data = Uri.parse(number)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            if (!useDefault) {
                intent.putExtra("com.android.phone.force.slot", true)
                intent.putExtra("Cdma_Supp", true)
                
                for (s in simSlotName) {
                    intent.putExtra(s, sim)
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (ContextCompat.checkSelfPermission(
                            this,
                            android.Manifest.permission.READ_PHONE_STATE
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        ActivityCompat.requestPermissions(
                            this,
                            arrayOf(android.Manifest.permission.READ_PHONE_STATE),
                            2
                        )
                    }

                    val telecomManager = getSystemService(Context.TELECOM_SERVICE) as TelecomManager
                    val phoneAccountHandleList = telecomManager.callCapablePhoneAccounts
                    if (phoneAccountHandleList != null && phoneAccountHandleList.isNotEmpty()) {
                        intent.putExtra(
                            "android.telecom.extra.PHONE_ACCOUNT_HANDLE",
                            phoneAccountHandleList[sim]
                        )
                    }
                }
            }

            startActivity(intent)
            Log.i(TAG, "USSD dial intent started: $number")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting USSD dial: ${e.message}")
            throw e
        }
    }
}
