//package com.scm.scm.encryption
//
//import org.bouncycastle.openssl.PEMWriter
//import org.bouncycastle.util.encoders.Base64
//import java.io.StringWriter
//import java.io.IOException
//import java.security.KeyPair
//import java.security.KeyPairGenerator
//import java.security.PublicKey
//
//class PublicKeyExporter {
//
//    companion object {
//        /**
//         * Exports a PublicKey to a PEM-encoded string using Bouncy Castle's PEMWriter.
//         *
//         * @param publicKey The public key to be exported.
//         * @return PEM-encoded string of the public key.
//         * @throws IOException If an I/O error occurs.
//         */
//        @Throws(IOException::class)
//        fun exportPublicKeyToPEM(publicKey: PublicKey): String {
//            val stringWriter = StringWriter()
//            PEMWriter(stringWriter).use { it.writeObject(publicKey) }
//            return stringWriter.toString()
//        }
//
//        /**
//         * Manually constructs a PEM-encoded string from a PublicKey for educational purposes or more control.
//         *
//         * @param publicKey The public key to encode.
//         * @return Manually PEM-encoded public key string.
//         * @throws IOException If an I/O error occurs (though unlikely in this context).
//         */
//        @Throws(IOException::class)
//        fun manuallyEncodeToPEM(publicKey: PublicKey): String {
//            val encodedPublicKey = publicKey.encoded
//            return """
//                -----BEGIN PUBLIC KEY-----
//                ${Base64.toBase64String(encodedPublicKey)}
//                -----END PUBLIC KEY-----
//                """.trimIndent()
//        }
//
//        /**
//         * Example method to generate an RSA key pair.
//         *
//         * @return A newly generated KeyPair.
//         * @throws Exception If key pair generation fails.
//         */
//        @Throws(Exception::class)
//        fun generateKeyPair(): KeyPair {
//            val kpg = KeyPairGenerator.getInstance("RSA")
//            kpg.initialize(2048) // Key size
//            return kpg.generateKeyPair()
//        }
//    }
//}
//
//fun main() {
//    try {
//        // Example usage
//        val keyPair = PublicKeyExporter.generateKeyPair()
//        val publicKey = keyPair.public
//
//        val pem = PublicKeyExporter.exportPublicKeyToPEM(publicKey)
//        println(pem)
//
//        // Alternatively, using the manual method
//        // val manualPem = PublicKeyExporter.manuallyEncodeToPEM(publicKey)
//        // println(manualPem)
//    } catch (e: Exception) {
//        println("An error occurred: $e")
//    }
//}
