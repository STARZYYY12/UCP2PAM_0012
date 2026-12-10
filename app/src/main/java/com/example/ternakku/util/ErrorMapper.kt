package com.example.ternakku.util

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun Throwable.isAuthError(): Boolean =
    this is HttpException && (code() == 401 || code() == 403)

fun Throwable.toUserMessage(): String {
    return when (this) {
        is HttpException -> when (code()) {
            401, 403 -> "Sesi berakhir. Login kembali."
            404 -> "Data tidak ditemukan."
            400 -> errorBodyMessage() ?: "Data tidak valid atau request tidak sesuai."
            500 -> "Server sedang bermasalah. Coba lagi."
            else -> "Terjadi kesalahan (${code()})."
        }
        is SocketTimeoutException -> "Respons terlalu lama. Coba lagi."
        is UnknownHostException -> "Server tidak dapat diakses. Periksa koneksi atau server."
        is IOException -> "Koneksi terputus atau server tidak dapat diakses."
        is com.google.gson.JsonSyntaxException -> "Respons API tidak sesuai."
        else -> "Terjadi kesalahan. Coba lagi."
    }
}

private fun HttpException.errorBodyMessage(): String? {
    return try {
        val body = response()?.errorBody()?.string() ?: return null
        val json = JsonParser.parseString(body).asJsonObject
        json.get("message")?.takeIf { !it.isJsonNull }?.asString
    } catch (e: Exception) {
        null
    }
}
