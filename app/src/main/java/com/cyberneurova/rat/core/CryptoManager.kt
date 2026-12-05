private const val AES_ALGORITHM = "AES"
private const val TRANSFORMATION = "AES/CBC/PKCS5Padding"
private const val IV_LENGTH = 16

/**
 * Generates a new random AES-256 Key.
 * Used during initial handshake or if key rotation is required.
 */
fun generateAesKey(): String {
    val keyGenerator = KeyGenerator.getInstance(AES_ALGORITHM)
    keyGenerator.init(256) // 256-bit key
    val key: SecretKey = keyGenerator.generateKey()
    return Base64.encodeToString(key.encoded, Base64.NO_WRAP)
}

/**
 * Encrypts a plain text string using AES-256-CBC.
 * @param plaintext The data to encrypt.
 * @param keyBase64 The Base64 encoded AES key.
 * @return Base64 encoded string containing IV + CipherText.
 */
fun encrypt(plaintext: String, keyBase64: String): String {
    try {
        val keyBytes = Base64.decode(keyBase64, Base64.NO_WRAP)
        val secretKey = SecretKeySpec(keyBytes, AES_ALGORITHM)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        // Generate a random IV for each encryption
        val iv = ByteArray(IV_LENGTH)
        java.security.SecureRandom().nextBytes(iv)
        val ivSpec = IvParameterSpec(iv)

        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
        val encryptedBytes = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))

        // Prepend IV to the encrypted data
        val combined = ByteArray(iv.size + encryptedBytes.size)
        iv.copyInto(combined)
        encryptedBytes.copyInto(combined, iv.size)

        return Base64.encodeToString(combined, Base64.NO_WRAP)
    } catch (e: Exception) {
        e.printStackTrace()
        return ""
    }
}

/**
 * Decrypts a Base64 encoded string (IV + CipherText) using AES-256-CBC.
 * @param ciphertextBase64 The encrypted data.
 * @param keyBase64 The Base64 encoded AES key.
 * @return The original plain text.
 */
fun decrypt(ciphertextBase64: String, keyBase64: String): String {
    try {
        val keyBytes = Base64.decode(keyBase64, Base64.NO_WRAP)
        val secretKey = SecretKeySpec(keyBytes, AES_ALGORITHM)

        val combined = Base64.decode(ciphertextBase64, Base64.NO_WRAP)

        // Extract IV
        val iv = combined.copyOfRange(0, IV_LENGTH)
        val ivSpec = IvParameterSpec(iv)

        // Extract CipherText
        val encryptedBytes = combined.copyOfRange(IV_LENGTH, combined.size)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
        val decryptedBytes = cipher.doFinal(encryptedBytes)

        return String(decryptedBytes, Charsets.UTF_8)
    } catch (e: Exception) {
        e.printStackTrace()
        return ""
    }
}

/**
 * Simple XOR obfuscation for storing keys in SharedPreferences if needed,
 * though AES is preferred for transmission.
 */
fun obfuscateKey(key: String): String {
    return key.reversed()
}

fun deobfuscateKey(obfuscatedKey: String): String {
    return obfuscatedKey.reversed()
}
