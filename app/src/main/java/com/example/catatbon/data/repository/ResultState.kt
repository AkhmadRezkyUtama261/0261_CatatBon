package com.example.catatbon.data.repository

import com.example.catatbon.data.model.ApiResponse
import com.example.catatbon.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T, val message: String = "") : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

object SafeApiCaller {
    private val gson = Gson()

    suspend fun <T> execute(call: suspend () -> Response<ApiResponse<T>>): Resource<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success && body.data != null) {
                    Resource.Success(body.data, body.message)
                } else {
                    Resource.Error(body?.message ?: "Respons server kosong.", response.code())
                }
            } else {
                val errorMsg = parseErrorMessage(response)
                Resource.Error(errorMsg, response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Terjadi kesalahan tidak terduga.")
        }
    }

    suspend fun executeMessageOnly(call: suspend () -> Response<ApiResponse<Any>>): Resource<String> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                Resource.Success(body?.message ?: "Berhasil.", body?.message ?: "Berhasil.")
            } else {
                Resource.Error(parseErrorMessage(response), response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Terjadi kesalahan tidak terduga.")
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrBlank()) {
                "Permintaan gagal (HTTP ${response.code()})."
            } else {
                val parsed = gson.fromJson(raw, ErrorResponse::class.java)
                parsed?.message?.ifBlank { "Permintaan gagal (HTTP ${response.code()})." }
                    ?: "Permintaan gagal (HTTP ${response.code()})."
            }
        } catch (_: Exception) {
            "Permintaan gagal (HTTP ${response.code()})."
        }
    }
}
