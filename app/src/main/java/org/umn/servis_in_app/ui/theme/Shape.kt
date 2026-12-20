package org.umn.servis_in_app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraLarge = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    medium = RoundedCornerShape(32.dp), //ori 50.dp
    small = RoundedCornerShape(12.dp),  //original 20.dp
    // Define other slots as needed
)