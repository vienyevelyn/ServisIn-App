package org.umn.servis_in_app.data.model

import org.umn.servis_in_app.R

/** Temporary sample data. Delete once WorkerViewModel loads from Supabase. */
object WorkerDataSource {
    val sampleWorkers = listOf(
        Worker(id = "1", name = "Siti Rohani", category = "cleaning", rating = 4.9, reviewCount = 120, photoRes = R.drawable.cleaner1),
        Worker(id = "2", name = "Budi Santoso", category = "cleaning", rating = 4.8, reviewCount = 98, photoRes = R.drawable.cleaner2),
        Worker(id = "3", name = "Dewi Lestari", category = "cleaning", rating = 4.5, reviewCount = 76, photoRes = R.drawable.cleaner3),
        Worker(id = "4", name = "Agus Pratama", category = "cleaning", rating = 4.7, reviewCount = 64, photoRes = R.drawable.cleaner2),
        Worker(id = "5", name = "Rina Wulandari", category = "cleaning", rating = 4.6, reviewCount = 51, photoRes = R.drawable.cleaner1),
        Worker(id = "6", name = "Joko Susilo", category = "cleaning", rating = 4.3, reviewCount = 33, photoRes = R.drawable.cleaner2),
        Worker(id = "7", name = "Maya Putri", category = "cleaning", rating = 4.9, reviewCount = 142, photoRes = R.drawable.cleaner3),
        Worker(id = "8", name = "Dedi Kurniawan", category = "cleaning", rating = 4.2, reviewCount = 21, photoRes = R.drawable.cleaner2)
    )
}
