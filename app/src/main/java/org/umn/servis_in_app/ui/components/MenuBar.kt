package org.umn.servis_in_app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.umn.servis_in_app.ui.theme.Servis_In_AppTheme

@Composable
fun MenuBar(
    onHomeClick: () -> Unit,
    onOrderClick: () -> Unit,
    modifier: Modifier = Modifier,
    initialSelectedTab: Int = 0
) {
    var selectedTab by remember(initialSelectedTab) { mutableIntStateOf(initialSelectedTab) }

    Surface(
        modifier = modifier.padding(24.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MenuBarItem(
                icon = Icons.Outlined.Home,
                contentDescription = "Home",
                selected = selectedTab == 0,
                onClick = {
                    selectedTab = 0
                    onHomeClick()
                }
            )

            MenuBarItem(
                icon = Icons.Outlined.ListAlt,
                contentDescription = "Order",
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                    onOrderClick()
                }
            )

            MenuBarItem(
                icon = Icons.Outlined.Person,
                contentDescription = "Profile",
                selected = selectedTab == 2,
                onClick = {
                    selectedTab = 2
                    onOrderClick()
                }
            )
        }
    }
}

@Composable
private fun MenuBarItem(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.background,
        animationSpec = tween(durationMillis = 200),
        label = "MenuItemContainerColor"
    )

    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.surface
        else MaterialTheme.colorScheme.primary,
        animationSpec = tween(durationMillis = 200),
        label = "MenuItemContentColor"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "MenuItemPressScale"
    )

    Box(
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MenuBarPreview() {
    Servis_In_AppTheme {
        MenuBar(
            onHomeClick = {},
            onOrderClick = {},
            initialSelectedTab = 0
        )
    }
}