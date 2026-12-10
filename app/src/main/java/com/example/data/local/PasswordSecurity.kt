package com.example.data.local

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Local password hashing and readable temporary password generator for CICSTrack.
 * Uses salted SHA-256 hashes stored in Room SQLite.
 */
object PasswordSecurity {
  private val secureRandom = SecureRandom()
  // Excludes ambiguous characters (0/O, 1/I/L) so users can easily read and type temporary passwords.
  private const val TEMP_CHARSET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

  fun generateSalt(): String {
    val bytes = ByteArray(16)
    secureRandom.nextBytes(bytes)
    return bytes.joinToString(separator = "") { "%02x".format(it) }
  }

  fun hashPassword(password: String, salt: String): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val input = "$salt:$password".toByteArray(Charsets.UTF_8)
    val hashed = digest.digest(input)
    return hashed.joinToString(separator = "") { "%02x".format(it) }
  }

  fun verifyPassword(password: String, salt: String, expectedHash: String): Boolean {
    val computed = hashPassword(password, salt)
    return MessageDigest.isEqual(
      computed.toByteArray(Charsets.UTF_8),
      expectedHash.toByteArray(Charsets.UTF_8),
    )
  }

  /**
   * Generates a readable temporary password like "CICS-7K4M" for newly provisioned accounts.
   */
  fun generateTemporaryPassword(): String {
    val suffix = buildString(4) {
      repeat(4) {
        append(TEMP_CHARSET[secureRandom.nextInt(TEMP_CHARSET.length)])
      }
    }
    return "CICS-$suffix"
  }
}
