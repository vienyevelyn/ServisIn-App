package org.umn.servis_in_app.data.model

import org.umn.servis_in_app.R

// Data contoh sementara, id sama dengan WorkerDataSource. Hapus setelah pakai Supabase
object WorkerDetailDataSource {
    val sampleDetails = listOf(
        WorkerDetail(
            id = "1", name = "Siti Rohani", hourlyPay = 65000.0, rating = 4.9,
            description = "Saya telah bekerja dengan banyak proyek besar dan terbiasa membersihkan rumah hingga ke sudut terkecil.",
            skills = listOf("Membersihkan karat", "Kamar mandi", "Lantai", "Detailing dapur"),
            experienceYears = 5, photoRes = R.drawable.cleaner1
        ),
        WorkerDetail(
            id = "2", name = "Budi Santoso", hourlyPay = 80000.0, rating = 4.8,
            description = "Berpengalaman memoles lantai dan mencuci sofa dengan alat profesional.",
            skills = listOf("Poles lantai", "Cuci sofa", "Detailing dapur"),
            experienceYears = 4, photoRes = R.drawable.cleaner2
        ),
        WorkerDetail(
            id = "3", name = "Dewi Lestari", hourlyPay = 95000.0, rating = 4.5,
            description = "Teliti dan rapi, fokus pada area toilet dan dapur.",
            skills = listOf("Membersihkan karat", "Area toilet", "Detailing dapur"),
            experienceYears = 3, photoRes = R.drawable.cleaner3
        ),
        WorkerDetail(
            id = "4", name = "Agus Pratama", hourlyPay = 110000.0, rating = 4.7,
            description = "Melayani deep cleaning untuk rumah dan apartemen.",
            skills = listOf("Deep cleaning", "Cuci karpet"),
            experienceYears = 6, photoRes = R.drawable.cleaner2
        ),
        WorkerDetail(
            id = "5", name = "Rina Wulandari", hourlyPay = 125000.0, rating = 4.6,
            description = "Spesialis kebersihan kamar tidur, kasur, dan disinfeksi ruangan.",
            skills = listOf("Cuci kasur", "Disinfeksi", "Lantai"),
            experienceYears = 2, photoRes = R.drawable.cleaner1
        ),
        WorkerDetail(
            id = "6", name = "Joko Susilo", hourlyPay = 50000.0, rating = 4.3,
            description = "Melayani pembasmian serangga dan disinfeksi rumah.",
            skills = listOf("Pembasmi serangga", "Disinfeksi"),
            experienceYears = null, photoRes = R.drawable.cleaner2
        ),
        WorkerDetail(
            id = "7", name = "Maya Putri", hourlyPay = 140000.0, rating = 4.9,
            description = "Deep cleaning satu rumah penuh, dari kamar mandi sampai dapur.",
            skills = listOf("Deep cleaning rumah", "Kamar mandi", "Dapur"),
            experienceYears = 7, photoRes = R.drawable.cleaner3
        ),
        WorkerDetail(
            id = "8", name = "Dedi Kurniawan", hourlyPay = 65000.0, rating = 4.2,
            description = "Mencuci sofa dan karpet dengan hasil bersih dan cepat kering.",
            skills = listOf("Cuci sofa", "Cuci karpet"),
            experienceYears = 1, photoRes = R.drawable.cleaner2
        )
    )
}
