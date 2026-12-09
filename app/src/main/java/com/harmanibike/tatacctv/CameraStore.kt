package com.harmanibike.tatacctv

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class CameraEntry(
    val id: String,
    val name: String,
    val host: String,
    val port: Int,
    val protocol: String,
    val username: String,
    val password: String,
    val streamPath: String
)

class CameraStore(context: Context) {
    private val prefs = context.getSharedPreferences("camera_store", Context.MODE_PRIVATE)
    private val keyAlias = "tata_cctv_camera_key"

    fun load(): List<CameraEntry> {
        val array = JSONArray(prefs.getString("devices", "[]") ?: "[]")
        val result = mutableListOf<CameraEntry>()
        for (i in 0 until array.length()) {
            runCatching {
                val item = array.getJSONObject(i)
                val encrypted = item.getString("password")
                result += CameraEntry(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    host = item.getString("host"),
                    port = item.getInt("port"),
                    protocol = item.getString("protocol"),
                    username = item.getString("username"),
                    password = decrypt(encrypted),
                    streamPath = item.optString("streamPath", "/")
                )
            }
        }
        return result
    }

    fun save(camera: CameraEntry) {
        val current = load().filterNot { it.id == camera.id }.toMutableList()
        current += camera
        persist(current)
    }

    fun delete(id: String) {
        persist(load().filterNot { it.id == id })
    }

    private fun persist(cameras: List<CameraEntry>) {
        val array = JSONArray()
        cameras.forEach { camera ->
            array.put(JSONObject().apply {
                put("id", camera.id)
                put("name", camera.name)
                put("host", camera.host)
                put("port", camera.port)
                put("protocol", camera.protocol)
                put("username", camera.username)
                put("password", encrypt(camera.password))
                put("streamPath", camera.streamPath)
            })
        }
        prefs.edit().putString("devices", array.toString()).apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(keyAlias, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val combined = cipher.iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String {
        val combined = Base64.decode(value, Base64.NO_WRAP)
        require(combined.size > 12) { "Encrypted camera credential is invalid" }
        val iv = combined.copyOfRange(0, 12)
        val ciphertext = combined.copyOfRange(12, combined.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }
}
