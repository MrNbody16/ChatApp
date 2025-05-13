package com.scm.scm.encryption

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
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

        // Encode PrivateKey to Base64
//        fun encodePrivateKeyToBase64(privateKey: PrivateKey): String {
//            return Base64.getEncoder().encodeToString(privateKey.encoded)
//        }
//
//        // Encode PublicKey to Base64
//        fun encodePublicKeyToBase64(publicKey: PublicKey): String {
//            org.bouncycastle.util.encoders.Base64.toBase64String(publicKey.encoded)
//            return Base64.getEncoder().encodeToString(publicKey.encoded)
//        }
//
//
//        private fun decodePrivateKey(base64Key: String): PrivateKey {
//            val keyBytes = Base64.getDecoder().decode(base64Key)
//            val keySpec = PKCS8EncodedKeySpec(keyBytes)
//            val keyFactory = KeyFactory.getInstance("EC")
//            return keyFactory.generatePrivate(keySpec)
//        }
//
//        private fun decodePublicKey(base64Key: String): PublicKey {
//            val keyBytes = Base64.getDecoder().decode(base64Key)
//            val keySpec = X509EncodedKeySpec(keyBytes)
//            val keyFactory = KeyFactory.getInstance("EC")
//            return keyFactory.generatePublic(keySpec)
//        }

        // Encode PrivateKey to Base64 using Bouncy Castle
        fun encodePrivateKeyToBase64(privateKey: PrivateKey): String {
            return String(org.bouncycastle.util.encoders.Base64.encode(privateKey.encoded))
        }

        // Encode PublicKey to Base64 using Bouncy Castle
        fun encodePublicKeyToBase64(publicKey: PublicKey): String {
            return String(org.bouncycastle.util.encoders.Base64.encode(publicKey.encoded))
        }

        // Decode Base64 to PrivateKey using Bouncy Castle
        fun decodePrivateKeyFromBase64(base64Key: String): PrivateKey {
            val keyBytes = org.bouncycastle.util.encoders.Base64.decode(base64Key)
            val keySpec = PKCS8EncodedKeySpec(keyBytes)
            val keyFactory = KeyFactory.getInstance("EC")
            return keyFactory.generatePrivate(keySpec)
        }

        // Decode Base64 to PublicKey using Bouncy Castle
        fun decodePublicKeyFromBase64(base64Key: String): PublicKey {
            val keyBytes = org.bouncycastle.util.encoders.Base64.decode(base64Key)
            val keySpec = X509EncodedKeySpec(keyBytes)
            val keyFactory = KeyFactory.getInstance("EC")
            return keyFactory.generatePublic(keySpec)
        }

        fun testCryptography(){
            // just to test the cryptographic algorithm

                var encrypted = AES256CBC.encrypt("salam" , "hihi")
                Log.i("encrypt",  encrypted)
                Log.i("decrypt",  AES256CBC.decrypt(encrypted , "hihi"))
                println("encrypt" + encrypted)
                println("decrypt" + AES256CBC.decrypt(encrypted , "hihi"))
                var myPublic = ECDSAUtils.generateECDSAKeyPair().public
                Log.i("public", myPublic.toString())
//            Log.i("public", java.util.Base64.getEncoder().encodeToString(myPublic.encoded))


                var myPrivate = ECDSAUtils.generateECDSAKeyPair().private
                Log.i("private", myPrivate.toString())

                var encodedPublic = AES256CBC.ECDHUtils.encodePublicKeyToBase64(myPublic)
                var encodedPrivate = AES256CBC.ECDHUtils.encodePrivateKeyToBase64(myPrivate)

                val decodedPublicKey: PublicKey = AES256CBC.ECDHUtils.decodePublicKeyFromBase64(encodedPublic)
                val decodedPrivateKey: PrivateKey = AES256CBC.ECDHUtils.decodePrivateKeyFromBase64(encodedPrivate)


                Log.i("encodedpublic", encodedPublic)
                Log.i("encodedprivate", encodedPrivate)
                Log.i("decodedpublic", decodedPublicKey.toString())
                Log.i("decodedpublic", decodedPrivateKey.toString())
//            Log.i("decodedprivate", java.util.Base64.getEncoder().encodeToString(AES256CBC.ECDHUtils.decodePrivateKeyFromBase64(encodedPrivate).encoded))

                Log.i("shared", AES256CBC.ECDHUtils.generateSharedSecret(myPrivate,myPublic).toString())


        }
    }

}