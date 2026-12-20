package org.umn.servis_in_app.data.model

import org.umn.servis_in_project.R

object CategoryItemDataSource {
    val CategoryItem = listOf(
        CategoryItemData(
            imageRes = R.drawable.cat_ac,
            title = "AC & Cooling",
            description = "Cuci AC, Isi Freon, Bongkar Pasang AC, Perbaikan AC Tidak Dingin/Bocor.",
            categoryRoute = "ac_route"
        ),
        CategoryItemData(
            imageRes = R.drawable.cat_home,
            title = "Home Electronic",
            description = "Perbaikan Kulkas, Mesin Cuci, TV, Microwave, Dispenser, dan Kompor Gas.",
            categoryRoute = "appliances_route"
        ),
        CategoryItemData(
            imageRes = R.drawable.cat_plumber,
            title = "Plumbing & Sanitation",
            description = "Perbaikan Pipa Bocor, Saluran Mampet, Sedot WC, Pemasangan Pompa Air, dan Water Heater.",
            categoryRoute = "plumbing_route"
        ),
        CategoryItemData(
            imageRes = R.drawable.cat_electric,
            title = "Electrician",
            description = "Perbaikan Korsleting, Pemasangan Sakelar/Stopkontak, Instalasi Lampu, dan Panel Listrik.",
            categoryRoute = "electrical_route"
        ),
        CategoryItemData(
            imageRes = R.drawable.cat_builder,
            title = "Builder & Constructor",
            description = "Perbaikan Atap/Bocor, Cat Dinding, Perbaikan Pintu/Jendela, Tukang Kayu, dan Keramik.",
            categoryRoute = "renovation_route"
        ),
        CategoryItemData(
            imageRes = R.drawable.cat_cleaner,
            title = "Cleaning & Pest Control",
            description = "Deep Cleaning Rumah, Cuci Kasur/Sofa/Karpet, Pembasmi Rayap/Serangga, dan Disinfeksi.",
            categoryRoute = "cleaning_route"
        )
    )
}