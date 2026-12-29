package com.projectbharat.counterapp.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.projectbharat.counterapp.BuildConfig
import com.projectbharat.counterapp.ui.components.ScreenScaffoldHeader
import com.projectbharat.counterapp.ui.components.SunoCard
import com.projectbharat.counterapp.ui.components.SunoSectionHeader
import com.projectbharat.counterapp.ui.components.SunoSegmentedControl
import com.projectbharat.counterapp.ui.components.SunoStatusBadge
import com.projectbharat.counterapp.lifecycle.LifeStage
import com.projectbharat.counterapp.ui.theme.AppThemeMode
import com.projectbharat.counterapp.ui.theme.BilanTheme
import androidx.compose.material3.OutlinedTextField

@Composable
fun MoreSettingsScreen(
    english: Boolean,
    themeMode: AppThemeMode,
    lifeStage: LifeStage = LifeStage.PREGNANCY,
    babyName: String = "",
    voiceReady: Boolean,
    isPro: Boolean,
    onLanguageChange: (Boolean) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onLifeStageChange: (LifeStage) -> Unit = {},
    onBabyNameChange: (String) -> Unit = {},
    onOpenReminders: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenVoiceSetup: () -> Unit
) {
    val context = LocalContext.current
    val palette = BilanTheme.palette

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 142.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenScaffoldHeader(
            title = if (english) "Studio" else "सेटिंग्ज",
            subtitle = if (english) "Stage, voice, reminders, backups & appearance"
            else "टप्पा, आवाज, स्मरणपत्रे, बॅकअप आणि थीम"
        )

        // Life Stage Switcher Card (MC -> Pregnancy -> Baby Care)
        SunoCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(18.dp)
        ) {
            Text(
                if (english) "LIFE STAGE" else "जीवन टप्पा",
                color = palette.inkMuted,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp)
            )
            Spacer(Modifier.height(10.dp))
            SunoSegmentedControl(
                options = listOf(
                    LifeStage.CYCLE to (if (english) "Cycle" else "पाळी"),
                    LifeStage.PREGNANCY to (if (english) "Pregnancy" else "गर्भावस्था"),
                    LifeStage.BABY_CARE to (if (english) "Baby" else "बाळ")
                ),
                selected = lifeStage,
                onSelect = onLifeStageChange,
                modifier = Modifier.fillMaxWidth()
            )
            if (lifeStage == LifeStage.BABY_CARE) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = babyName,
                    onValueChange = onBabyNameChange,
                    label = { Text(if (english) "Baby’s name (optional)" else "बाळाचे नाव (पर्यायी)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Appearance & Language Card
        SunoCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(18.dp)
        ) {
            Text(
                if (english) "APPEARANCE" else "दिसणे",
                color = palette.inkMuted,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp)
            )
            Spacer(Modifier.height(10.dp))
            SunoSegmentedControl(
                options = listOf(
                    AppThemeMode.DARK to (if (english) "Dark" else "गडद"),
                    AppThemeMode.ROSE to (if (english) "Rose" else "गुलाबी"),
                    AppThemeMode.LIGHT to (if (english) "Light" else "उजळ"),
                    AppThemeMode.SYSTEM to (if (english) "Auto" else "ऑटो")
                ),
                selected = themeMode,
                onSelect = onThemeChange,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Text(
                if (english) "LANGUAGE" else "भाषा",
                color = palette.inkMuted,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp)
            )
            Spacer(Modifier.height(10.dp))
            SunoSegmentedControl(
                options = listOf(
                    false to "मराठी",
                    true to "English"
                ),
                selected = english,
                onSelect = onLanguageChange,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(4.dp))
        SunoSectionHeader(title = if (english) "Tools" else "साधने")

        StudioRowCard(
            icon = Icons.Default.GraphicEq,
            iconTint = palette.auraPink,
            iconBg = palette.pinkWash,
            title = if (english) "AI voice setup" else "AI आवाज सेटअप",
            subtitle = if (voiceReady) {
                if (english) "Offline models ready" else "ऑफलाइन मॉडेल्स तयार"
            } else {
                if (english) "Download once for hands-free counting" else "हात न लावता मोजणीसाठी डाउनलोड करा"
            },
            badgeText = if (voiceReady) (if (english) "READY" else "तयार") else null,
            badgeColor = palette.success,
            badgeBg = palette.successWash,
            onClick = onOpenVoiceSetup
        )

        StudioRowCard(
            icon = Icons.Default.NotificationsActive,
            iconTint = palette.auraOrange,
            iconBg = palette.warningWash,
            title = if (english) "Reminders" else "स्मरणपत्रे",
            subtitle = if (english) "Gentle daily session nudges" else "दररोजची वेळेवर आठवण",
            onClick = onOpenReminders
        )

        StudioRowCard(
            icon = Icons.Default.CloudUpload,
            iconTint = palette.ink,
            iconBg = palette.surfaceRaised,
            title = if (english) "Backup & sync" else "बॅकअप आणि सिंक",
            subtitle = if (english) "Device JSON, CSV export & Drive sync" else "JSON, CSV निर्यात आणि Google Drive",
            badgeText = if (isPro) "PRO" else null,
            badgeColor = palette.auraPink,
            badgeBg = palette.pinkWash,
            highlightBorder = isPro,
            onClick = onOpenBackup
        )

        Spacer(Modifier.height(4.dp))
        SunoSectionHeader(title = if (english) "Privacy & safety" else "गोपनीयता आणि सुरक्षितता")

        SunoCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.successWash),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = palette.success, modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        if (english) "On-device audio & local records" else "ऑन-डिव्हाइस ऑडिओ आणि खाजगी नोंदी",
                        color = palette.ink,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        if (english) "Voice counting runs locally on your phone. Microphone audio is never recorded, uploaded, or stored."
                        else "आवाज मोजणी पूर्णपणे फोनवर ऑफलाइन चालते. मायक्रोफोनचा ऑडिओ कधीही रेकॉर्ड किंवा अपलोड केला जात नाही.",
                        color = palette.inkMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        SunoCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            containerColor = palette.warningWash.copy(alpha = if (palette.isDark) 0.50f else 0.72f),
            borderColor = palette.warning.copy(alpha = 0.30f),
            onClick = {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://my.clevelandclinic.org/health/articles/23497-kick-counts")
                )
                runCatching { context.startActivity(intent) }
            },
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.warning.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MedicalInformation, contentDescription = null, tint = palette.warning, modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        if (english) "Personal diary · Not a medical device" else "वैयक्तिक नोंदवही · वैद्यकीय उपकरण नाही",
                        color = palette.ink,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        if (english) "Bilan does not diagnose fetal wellbeing or set a universal target. Contact your maternity-care team promptly if movements change or decrease."
                        else "Bilan हे गर्भाच्या आरोग्याचे निदान करत नाही. हालचाली कमी झाल्या किंवा बदलल्या वाटल्यास त्वरित डॉक्टरांशी संपर्क साधा.",
                        color = palette.inkSoft,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = if (english) "Bilan Pregnancy Tracker · v${BuildConfig.VERSION_NAME}\nDesigned & developed by Bharat Rasave"
            else "Bilan गर्भावस्था ट्रॅकर · v${BuildConfig.VERSION_NAME}\nनिर्मिती व संकल्पना · Bharat Rasave",
            color = palette.inkDim,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun StudioRowCard(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeColor: Color = Color.Transparent,
    badgeBg: Color = Color.Transparent,
    highlightBorder: Boolean = false,
    onClick: () -> Unit
) {
    val palette = BilanTheme.palette
    SunoCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderColor = if (highlightBorder) palette.auraPink.copy(alpha = 0.55f) else palette.hairline,
        onClick = onClick,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(title, color = palette.ink, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
                    if (badgeText != null) {
                        SunoStatusBadge(text = badgeText, color = badgeColor, backgroundColor = badgeBg)
                    }
                }
                Text(subtitle, color = palette.inkMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.inkDim,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
