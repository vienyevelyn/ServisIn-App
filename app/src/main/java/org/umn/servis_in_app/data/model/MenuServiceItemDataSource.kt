package org.umn.servis_in_app.data.model

import org.umn.servis_in_app.R

object MenuServiceItemDataSource {
    val MenuServiceItem = listOf(
        MenuServiceItemData(R.drawable.menu_cleaning, "Cleaning", "cleaning_route"),
        MenuServiceItemData(R.drawable.menu_ac, "AC Service", "ac_route"),
        MenuServiceItemData(R.drawable.menu_electric, "Electrical", "electrical_route"),
        MenuServiceItemData(R.drawable.menu_plumber, "Plumbing", "plumbing_route"),
        MenuServiceItemData(R.drawable.menu_builder, "Renovation", "renovation_route"),
        MenuServiceItemData(R.drawable.menu_electric, "Appliances", "appliances_route")
    )
}