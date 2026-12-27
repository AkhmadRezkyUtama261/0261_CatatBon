package com.example.catatbon.data.remote

import com.example.catatbon.data.model.AdminCreateUserRequest
import com.example.catatbon.data.model.AdminUpdateUserRequest
import com.example.catatbon.data.model.ApiResponse
import com.example.catatbon.data.model.ContactDto
import com.example.catatbon.data.model.ContactRequest
import com.example.catatbon.data.model.CreateDebtRequest
import com.example.catatbon.data.model.CreatePaymentRequest
import com.example.catatbon.data.model.DashboardSummaryDto
import com.example.catatbon.data.model.DebtDto
import com.example.catatbon.data.model.DeletePaymentData
import com.example.catatbon.data.model.LoginData
import com.example.catatbon.data.model.LoginRequest
import com.example.catatbon.data.model.PaymentActionData
import com.example.catatbon.data.model.PaymentDto
import com.example.catatbon.data.model.RefreshData
import com.example.catatbon.data.model.RefreshRequest
import com.example.catatbon.data.model.RegisterRequest
import com.example.catatbon.data.model.UpdateDebtRequest
import com.example.catatbon.data.model.UpdatePaymentRequest
import com.example.catatbon.data.model.UserDto
import com.example.catatbon.data.model.UserWrapper
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface CatatBonApiService {
    // === Auth ===
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<UserWrapper>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<ApiResponse<RefreshData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Any>>

    @GET("auth/me")
    suspend fun getMe(): Response<ApiResponse<UserWrapper>>

    // === Dashboard ===
    @GET("dashboard/summary")
    suspend fun getDashboardSummary(): Response<ApiResponse<DashboardSummaryDto>>

    // === Contacts ===
    @GET("contacts")
    suspend fun getContacts(@Query("search") search: String? = null): Response<ApiResponse<List<ContactDto>>>

    @GET("contacts/{id}")
    suspend fun getContactById(@Path("id") id: Int): Response<ApiResponse<ContactDto>>

    @POST("contacts")
    suspend fun createContact(@Body request: ContactRequest): Response<ApiResponse<ContactDto>>

    @PUT("contacts/{id}")
    suspend fun updateContact(
        @Path("id") id: Int,
        @Body request: ContactRequest
    ): Response<ApiResponse<ContactDto>>

    @DELETE("contacts/{id}")
    suspend fun deleteContact(@Path("id") id: Int): Response<ApiResponse<Any>>

    // === Debts ===
    @GET("debts")
    suspend fun getDebts(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("overdue") overdue: Boolean? = null
    ): Response<ApiResponse<List<DebtDto>>>

    @GET("debts/{id}")
    suspend fun getDebtById(@Path("id") id: Int): Response<ApiResponse<DebtDto>>

    @POST("debts")
    suspend fun createDebt(@Body request: CreateDebtRequest): Response<ApiResponse<DebtDto>>

    @PUT("debts/{id}")
    suspend fun updateDebt(
        @Path("id") id: Int,
        @Body request: UpdateDebtRequest
    ): Response<ApiResponse<DebtDto>>

    @DELETE("debts/{id}")
    suspend fun deleteDebt(@Path("id") id: Int): Response<ApiResponse<Any>>

    // === Payments ===
    @GET("payments")
    suspend fun getPayments(
        @Query("debt_id") debtId: Int? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<PaymentDto>>>

    @POST("payments")
    suspend fun createPayment(@Body request: CreatePaymentRequest): Response<ApiResponse<PaymentActionData>>

    @PUT("payments/{id}")
    suspend fun updatePayment(
        @Path("id") id: Int,
        @Body request: UpdatePaymentRequest
    ): Response<ApiResponse<PaymentActionData>>

    @DELETE("payments/{id}")
    suspend fun deletePayment(@Path("id") id: Int): Response<ApiResponse<DeletePaymentData>>

    // === Admin ===
    @GET("admin/users")
    suspend fun getAdminUsers(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("role") role: String? = null
    ): Response<ApiResponse<List<UserDto>>>

    @POST("admin/users")
    suspend fun createAdminUser(@Body request: AdminCreateUserRequest): Response<ApiResponse<UserDto>>

    @PUT("admin/users/{id}")
    suspend fun updateAdminUser(
        @Path("id") id: Int,
        @Body request: AdminUpdateUserRequest
    ): Response<ApiResponse<UserDto>>

    @PATCH("admin/users/{id}/verify")
    suspend fun verifyUser(@Path("id") id: Int): Response<ApiResponse<UserDto>>

    @PATCH("admin/users/{id}/freeze")
    suspend fun freezeUser(@Path("id") id: Int): Response<ApiResponse<UserDto>>

    @PATCH("admin/users/{id}/activate")
    suspend fun activateUser(@Path("id") id: Int): Response<ApiResponse<UserDto>>

    @DELETE("admin/users/{id}")
    suspend fun deleteAdminUser(@Path("id") id: Int): Response<ApiResponse<Any>>
}
