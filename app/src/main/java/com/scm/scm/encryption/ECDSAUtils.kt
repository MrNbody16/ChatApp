package com.scm.scm.encryption

import android.annotation.SuppressLint
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object ECDSAUtils {

    fun generateECDSAKeyPair(): KeyPair {
        val keyGen = KeyPairGenerator.getInstance("EC") // Elliptic Curve
        keyGen.initialize(ECGenParameterSpec("secp256r1")) // Standard curve
        return keyGen.generateKeyPair()
    }

    // Sign Data with ECDSA
    fun signData(data: ByteArray, privateKey: PrivateKey): ByteArray {
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initSign(privateKey)
        signature.update(data)
        return signature.sign()
    }

    // Verify Signature
    fun verifySignature(data: ByteArray, signatureBytes: ByteArray, publicKey: PublicKey): Boolean {
        val signature = Signature.getInstance("SHA256withECDSA")
        signature.initVerify(publicKey)
        signature.update(data)
        return signature.verify(signatureBytes)
    }


}




object AES256CBC {

    private const val ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/CBC/PKCS5Padding"
    private const val IV_SIZE = 16
    private const val SALT_SIZE = 16
    private const val KEY_SIZE = 256
    private const val ITERATION_COUNT = 65536

    fun generateRandomIV(): ByteArray {
        val iv = ByteArray(IV_SIZE)
        SecureRandom().nextBytes(iv)
        return iv
    }

    fun deriveKey(password: String, salt: ByteArray): SecretKey {
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATION_COUNT, KEY_SIZE)
        return SecretKeySpec(factory.generateSecret(spec).encoded, ALGORITHM)
    }

    @SuppressLint("NewApi")
    fun encrypt(plainText: String, password: String): String {
        val salt = ByteArray(SALT_SIZE)
        SecureRandom().nextBytes(salt)
        val iv = generateRandomIV()
        val key = deriveKey(password, salt)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(iv))
        val encryptedData = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        val combined = salt + iv + encryptedData
        return Base64.getEncoder().encodeToString(combined)
    }

    @SuppressLint("NewApi")
    fun decrypt(encryptedText: String, password: String): String {
        val decodedBytes = Base64.getDecoder().decode(encryptedText)
        val salt = decodedBytes.copyOfRange(0, SALT_SIZE)
        val iv = decodedBytes.copyOfRange(SALT_SIZE, SALT_SIZE + IV_SIZE)
        val encryptedData = decodedBytes.copyOfRange(SALT_SIZE + IV_SIZE, decodedBytes.size)

        val key = deriveKey(password, salt)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, IvParameterSpec(iv))
        val decryptedBytes = cipher.doFinal(encryptedData)

        return String(decryptedBytes, Charsets.UTF_8)
    }

    object ECDHUtils{
        fun generateSharedSecret(privateKey: PrivateKey, publicKey: PublicKey): ByteArray {
            val keyAgreement = KeyAgreement.getInstance("ECDH")
            keyAgreement.init(privateKey)
            keyAgreement.doPhase(publicKey, true)
            return keyAgreement.generateSecret()
        }
    }

}