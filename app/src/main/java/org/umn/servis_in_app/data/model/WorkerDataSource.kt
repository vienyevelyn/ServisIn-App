package org.umn.servis_in_app.data.model

import org.umn.servis_in_app.R

/** Temporary sample data. Delete once WorkerViewModel loads from Supabase. */
object WorkerDataSource {
    val sampleWorkers = listOf(
        Worker(id = "1", name = "Siti Rohani", category = "cleaning", reviewCount = 120, photoRes = R.drawable.cleaner1),
        Worker(id = "2", name = "Budi Santoso", category = "cleaning", reviewCount = 98, photoRes = R.drawable.cleaner2),
        Worker(id = "3", name = "Dewi Lestari", category = "cleaning", reviewCount = 76, photoRes = R.drawable.cleaner3),
        Worker(id = "4", name = "Agus Pratama", category = "cleaning", reviewCount = 64, photoRes = R.drawable.cleaner2),
        Worker(id = "5", name = "Rina Wulandari", category = "cleaning", reviewCount = 51, photoRes = R.drawable.cleaner1),
        Worker(id = "6", name = "Joko Susilo", category = "cleaning", reviewCount = 33, photoRes = R.drawable.cleaner2),
        Worker(id = "7", name = "Maya Putri", category = "cleaning", reviewCount = 142, photoRes = R.drawable.cleaner3),
        Worker(id = "8", name = "Dedi Kurniawan", category = "cleaning", reviewCount = 21, photoRes = R.drawable.cleaner2)
    )
}
