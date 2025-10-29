package com.jdacodes.apikeyrotation

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadKeyTemplates
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.flow.first

class SecureStorage(private val context: Context) {

    private val Context.dataStore by preferencesDataStore(name = "secure_prefs")

    // AES-GCM key stored in Android Keystore by Tink
    private val keysetHandle: KeysetHandle = AndroidKeysetManager.Builder()
        .withSharedPref(context, "master_keyset", "master_pref")
        .withKeyTemplate(AeadKeyTemplates.AES256_GCM)
        .withMasterKeyUri("android-keystore://master_key")
        .build()
        .keysetHandle

    private val aead = keysetHandle.getPrimitive(Aead::class.java)

    suspend fun saveApiKey(apiKey: String) {
        val encryptedBytes = aead.encrypt(apiKey.toByteArray(), null)
        val encryptedBase64 = Base64.encodeToString(encryptedBytes, Base64.DEFAULT)

        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey("api_key")] = encryptedBase64
        }
    }

    suspend fun getApiKey(): String? {
        val prefs = context.dataStore.data.first()
        val encryptedBase64 = prefs[stringPreferencesKey("api_key")] ?: return null

        val decryptedBytes = aead.decrypt(Base64.decode(encryptedBase64, Base64.DEFAULT), null)
        return String(decryptedBytes)
    }
}
