package com.example.planora.data.security
import android.content.Context
import androidx.biometric.BiometricManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
@Singleton class AppLockManager @Inject constructor(@ApplicationContext private val context:Context){
 private val p=context.getSharedPreferences("app_lock",Context.MODE_PRIVATE)
 val enabled get()=p.getBoolean("enabled",false)
 fun biometricAvailable()=BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL)==BiometricManager.BIOMETRIC_SUCCESS
 fun setPin(pin:String){require(pin.length>=4);p.edit().putString("pin",hash(pin)).putBoolean("enabled",true).apply()}
 fun verifyPin(pin:String)=p.getString("pin",null)==hash(pin)
 fun disable(){p.edit().clear().apply()}
 private fun hash(v:String)=MessageDigest.getInstance("SHA-256").digest(v.toByteArray()).joinToString(""){"%02x".format(it)}
}
