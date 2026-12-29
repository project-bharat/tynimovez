package com.projectbharat.counterapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectbharat.counterapp.ui.theme.BilanTheme

data class NavTabSpec(
    val key: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun StageFloatingPillNavBar(
    tabs: List<NavTabSpec>,
    selectedKey: String,
    centerIcon: ImageVector,
    centerContentDescription: String,
    onSelect: (String) -> Unit,
    onCenterAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = BilanTheme.palette
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(68.dp),
            shape = CircleShape,
            color = palette.navSurface,
            border = BorderStroke(1.dp, palette.hairlineStrong.copy(alpha = 0.7f)),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                tabs.take(2).forEach { tab ->
                    StageNavItem(tab, tab.key == selectedKey, Modifier.weight(1f)) { onSelect(tab.key) }
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .size(width = 56.dp, height = 48.dp)
                        .clip(CircleShape)
                        .background(palette.auraBrush, CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = onCenterAction
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = centerIcon,
                        contentDescription = centerContentDescription,
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }

                tabs.drop(2).take(2).forEach { tab ->
                    StageNavItem(tab, tab.key == selectedKey, Modifier.weight(1f)) { onSelect(tab.key) }
                }
            }
        }
    }
}

@Composable
private fun StageNavItem(
    tab: NavTabSpec,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val palette = BilanTheme.palette
    val tint by animateColorAsState(
        targetValue = if (selected) palette.ink else palette.inkDim,
        animationSpec = tween(160),
        label = "stageNavTint"
    )
    Column(
        modifier = modifier
            .height(52.dp)
            .clip(CircleShape)
            .clickable(role = Role.Tab, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            text = tab.label,
            color = tint,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
