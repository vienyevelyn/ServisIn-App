package org.umn.servis_in_app.data.model

import androidx.annotation.DrawableRes

// Data halaman profil pekerja.
// Gabungan workerProfile (hourly_pay, rating, description), userProfile (name, picture)
// dan workerSkill -> skill (nama keahlian)
data class WorkerDetail(
    val id: String,
    val name: String,
    val hourlyPay: Double,
    val rating: Double,
    val description: String,
    val skills: List<String> = emptyList(),
    // Belum ada kolomnya di workerProfile, tambah experience_years kalau mau dipakai
    val experienceYears: Int? = null,
    val photoUrl: String? = null,

    // Hanya lokal untuk data contoh
    @DrawableRes val photoRes: Int? = null
)
