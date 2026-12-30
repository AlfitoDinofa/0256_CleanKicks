package com.example.a0256_cleankicks.data.model

data class User(val id: Int, val nama: String, val email: String, val no_hp: String?, val role: String)
data class AuthResponse(val accessToken: String, val refreshToken: String, val user: User)
data class RegisterRequest(val nama: String, val email: String, val password: String, val no_hp: String?)
data class LoginRequest(val email: String, val password: String)
data class RefreshRequest(val refreshToken: String)
data class UpdateProfileRequest(val nama: String, val no_hp: String?)
data class MessageResponse(val message: String)

data class ServiceType(
    val id: Int, val nama_paket: String, val deskripsi: String?,
    val harga: Double, val estimasi_hari: Int, val is_active: Int
)
data class ServiceRequest(val nama_paket: String, val deskripsi: String?, val harga: Double, val estimasi_hari: Int)

data class Order(
    val id: Int, val user_id: Int, val service_type_id: Int, val merek_sepatu: String,
    val catatan: String?, val foto_awal_path: String, val status: String,
    val created_at: String, val updated_at: String,
    val nama_paket: String?, val harga: Double?, val nama_pelanggan: String?
)
data class UpdateNoteRequest(val catatan: String?)
data class StatusRequest(val status: String)

data class TrackingLog(
    val id: Int, val order_id: Int, val catatan_progres: String,
    val before_photo_path: String?, val after_photo_path: String?, val created_at: String
)