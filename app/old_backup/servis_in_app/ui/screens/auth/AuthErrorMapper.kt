package org.umn.servis_in_app.ui.screens.auth

import java.io.IOException

object AuthErrorMapper {
    fun toLoginMessage(throwable: Throwable): String {
        val raw = throwable.message.orEmpty()
        return when {
            throwable is IOException ||
                    raw.contains("Unable to resolve host", ignoreCase = true) ||
                    raw.contains("timeout", ignoreCase = true) ||
                    raw.contains("network", ignoreCase = true) ->
                "Koneksi internet bermasalah. Coba periksa jaringan lalu ulangi."

            raw.contains("Invalid login credentials", ignoreCase = true) ->
                "Email atau password salah."

            raw.contains("Email not confirmed", ignoreCase = true) ->
                "Email belum terkonfirmasi."

            raw.contains("rate limit", ignoreCase = true) ||
                    raw.contains("too many requests", ignoreCase = true) ->
                "Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi."

            else -> raw.takeIf { it.isNotBlank() } ?: "Login gagal. Silakan coba lagi."
        }
    }

    fun toSignupMessage(throwable: Throwable): String {
        val raw = throwable.message.orEmpty()
        return when {
            throwable is IOException ||
                    raw.contains("Unable to resolve host", ignoreCase = true) ||
                    raw.contains("timeout", ignoreCase = true) ||
                    raw.contains("network", ignoreCase = true) ->
                "Koneksi internet bermasalah. Coba periksa jaringan lalu ulangi."

            raw.contains("User already registered", ignoreCase = true) ||
                    raw.contains("already exists", ignoreCase = true) ->
                "Email ini sudah terdaftar. Silakan masuk."

            raw.contains("Password should be at least", ignoreCase = true) ->
                "Password minimal 6 karakter."

            raw.contains("invalid input value for enum", ignoreCase = true) ||
                    raw.contains("invalid enum value", ignoreCase = true) ->
                "Role pengguna tidak valid di database."

            raw.contains("row-level security", ignoreCase = true) ->
                "Gagal menyimpan profil karena aturan akses database (RLS)."

            else -> raw.takeIf { it.isNotBlank() } ?: "Pendaftaran gagal. Silakan coba lagi."
        }
    }
}