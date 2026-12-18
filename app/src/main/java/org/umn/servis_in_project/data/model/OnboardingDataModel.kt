package org.umn.servis_in_project.data.model

import org.umn.servis_in_project.R

data class OnboardingPageData(
    val imageRes: Int,
    val title: String,
    val subtitle: String
)

object OnboardingDataSource {

    val pages = listOf(
        OnboardingPageData(
            imageRes = R.drawable.cleaner1,
            title = "Solusi Berkelas,\nRumah Bebas Cemas",
            subtitle = "Teknisi profesional untuk semua kebutuhan perbaikan dan perawatan rumah"
        ),
        OnboardingPageData(
            imageRes = R.drawable.cleaner2,
            title = "Layanan Terjamin,\nHarga Transparan",
            subtitle = "Harga pasti tanpa biaya tersembunyi dengan garansi pekerjaan terjamin"
        ),
        OnboardingPageData(
            imageRes = R.drawable.cleaner3,
            title = "Keahlian Terbaik Di\nUjung Jari Anda",
            subtitle = "Pesan beragam mitra teknisi berpengalaman hanya dalam hitungan detik"
        ),

        )

}