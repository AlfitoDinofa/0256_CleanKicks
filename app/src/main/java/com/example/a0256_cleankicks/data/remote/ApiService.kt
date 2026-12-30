package com.example.a0256_cleankicks.data.remote

import com.example.a0256_cleankicks.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    // AUTH
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): MessageResponse
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("auth/refresh") fun refresh(@Body body: RefreshRequest): Call<AuthResponse>
    @GET("auth/me") suspend fun me(): User
    @PUT("auth/me") suspend fun updateMe(@Body body: UpdateProfileRequest): User

    // LAYANAN
    @GET("services") suspend fun getServices(@Query("search") search: String?): List<ServiceType>
    @POST("services") suspend fun createService(@Body body: ServiceRequest): MessageResponse
    @PUT("services/{id}") suspend fun updateService(@Path("id") id: Int, @Body body: ServiceRequest): MessageResponse
    @DELETE("services/{id}") suspend fun deleteService(@Path("id") id: Int): MessageResponse

    // PESANAN (CUSTOMER)
    @Multipart @POST("orders")
    suspend fun createOrder(
        @Part("service_type_id") serviceTypeId: RequestBody,
        @Part("merek_sepatu") merek: RequestBody,
        @Part("catatan") catatan: RequestBody?,
        @Part foto: MultipartBody.Part
    ): MessageResponse
    @GET("orders") suspend fun getMyOrders(): List<Order>
    @GET("orders/{id}") suspend fun getOrder(@Path("id") id: Int): Order
    @PUT("orders/{id}") suspend fun updateOrder(@Path("id") id: Int, @Body body: UpdateNoteRequest): MessageResponse
    @DELETE("orders/{id}") suspend fun deleteOrder(@Path("id") id: Int): MessageResponse
    @GET("orders/{id}/tracking") suspend fun getTracking(@Path("id") id: Int): List<TrackingLog>

    // ADMIN
    @GET("admin/orders")
    suspend fun getAllOrders(@Query("status") status: String?, @Query("search") search: String?): List<Order>
    @PATCH("admin/orders/{id}/status")
    suspend fun updateStatus(@Path("id") id: Int, @Body body: StatusRequest): MessageResponse
    @Multipart @POST("admin/orders/{id}/tracking")
    suspend fun addTracking(
        @Path("id") id: Int,
        @Part("catatan_progres") catatan: RequestBody,
        @Part before: MultipartBody.Part?,
        @Part after: MultipartBody.Part?
    ): MessageResponse
    @Multipart @PUT("admin/tracking/{id}")
    suspend fun updateTracking(
        @Path("id") id: Int,
        @Part("catatan_progres") catatan: RequestBody,
        @Part before: MultipartBody.Part?,
        @Part after: MultipartBody.Part?
    ): MessageResponse
}