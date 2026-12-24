package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.OrderDecisionEntity
import com.example.data.local.SupportedAppEntity
import com.example.data.model.DecisionMode
import com.example.data.model.DecisionType
import com.example.domain.OrderParser
import com.example.ui.components.BrandDot
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HeroSurfaceScrim
import com.example.ui.viewmodel.MainUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onToggleMaster: (Boolean) -> Unit,
    onSelectMode: (DecisionMode) -> Unit,
    onToggleApp: (String, Boolean) -> Unit,
    onOpenDisclosure: () -> Unit,
    onOpenSimulator: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = uiState.config
    val serviceReady = uiState.isServiceConnected || uiState.isServiceEnabledInSettings

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Top Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadgePill(
                        text = if (serviceReady) {
                            stringResource(R.string.status_connected)
                        } else {
                            stringResource(R.string.status_disconnected)
                        },
                        isActive = serviceReady
                    )
                }
            }

            // Hero Cockpit Card with generated radar map background
            item {
                CockpitHeroCard(
                    isFilterEnabled = config.isMasterEnabled,
                    isServiceReady = serviceReady,
                    mode = config.mode,
                    onToggleMaster = onToggleMaster,
                    onOpenDisclosure = onOpenDisclosure
                )
            }

            // Accessibility setup prompt banner when not yet enabled
            if (!serviceReady) {
                item {
                    Surface(
                        onClick = onOpenDisclosure,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enable_service_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.action_enable_service),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "فعّل إذن إمكانية الوصول ليتمكن التطبيق من قراءة شاشة جيني وبترا رايد.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ArrowBackIosNew,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Quick Mode Selector Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.mode_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DecisionMode.entries.forEach { mode ->
                            val selected = config.mode == mode
                            val containerColor by animateColorAsState(
                                targetValue = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                animationSpec = tween(220),
                                label = "modeBg"
                            )
                            val borderColor = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                onClick = { onSelectMode(mode) },
                                color = containerColor,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("mode_chip_${mode.storageKey}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = when (mode) {
                                            DecisionMode.AUTO_BOTH -> Icons.Rounded.AutoAwesome
                                            DecisionMode.ACCEPT_ONLY -> Icons.Rounded.CheckCircle
                                            DecisionMode.NOTIFY_ONLY -> Icons.Rounded.NotificationsActive
                                        },
                                        contentDescription = null,
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = mode.labelAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Rule Snapshot (Min Price + Max ETA + Rate)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "شروط القبول الحالية",
                        actionText = "تعديل",
                        onActionClick = onOpenRules
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThresholdMetricCard(
                            icon = Icons.Rounded.AttachMoney,
                            label = "أقل سعر",
                            value = OrderParser.formatJod(config.minPriceJod),
                            unit = stringResource(R.string.currency_jod),
                            accentColor = MaterialTheme.colorScheme.primary,
                            onClick = onOpenRules,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("snapshot_min_price_card")
                        )
                        ThresholdMetricCard(
                            icon = Icons.Rounded.AccessTime,
                            label = "أقصى وصول",
                            value = config.maxPickupMinutes.toString(),
                            unit = stringResource(R.string.unit_min),
                            accentColor = MaterialTheme.colorScheme.tertiary,
                            onClick = onOpenRules,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("snapshot_max_eta_card")
                        )
                    }
                    if (config.useMinJodPerMinute) {
                        Surface(
                            onClick = onOpenRules,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "الحد الأدنى للعائد: ${OrderParser.formatJod(config.minJodPerMinute)} د.أ لكل دقيقة وصول",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Primary Simulator CTA Card
            item {
                Card(
                    onClick = onOpenSimulator,
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_simulator_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.home_launch_simulator),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = stringResource(R.string.home_simulator_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Quick App Toggles
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.home_active_apps))
                    uiState.apps.forEach { app ->
                        QuickAppToggleRow(
                            app = app,
                            globalMinPrice = config.minPriceJod,
                            globalMaxMin = config.maxPickupMinutes,
                            onToggle = { enabled -> onToggleApp(app.id, enabled) }
                        )
                    }
                }
            }

            // Stats Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = stringResource(R.string.home_today_stats))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatCard(
                            label = stringResource(R.string.home_accepted),
                            value = uiState.stats.acceptedCount.toString(),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatCard(
                            label = stringResource(R.string.home_declined),
                            value = uiState.stats.declinedCount.toString(),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatCard(
                            label = stringResource(R.string.home_total_value),
                            value = "${OrderParser.formatJod(uiState.stats.totalAcceptedValueJod)}",
                            unit = "د.أ",
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }
            }

            // Recent Decisions Preview
            if (uiState.decisions.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.home_recent_title),
                        actionText = stringResource(R.string.home_view_all),
                        onActionClick = onOpenHistory
                    )
                }
                items(uiState.decisions.take(3), key = { it.id }) { decision ->
                    CompactDecisionRow(decision = decision)
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CockpitHeroCard(
    isFilterEnabled: Boolean,
    isServiceReady: Boolean,
    mode: DecisionMode,
    onToggleMaster: (Boolean) -> Unit,
    onOpenDisclosure: () -> Unit
) {
    val accent = if (isFilterEnabled) Color(0xFF1ED78D) else Color(0xFFF5A623)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(HeroSurfaceScrim)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_cockpit_banner),
            contentDescription = "خلفية خريطة قيادة ليلية",
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            HeroSurfaceScrim.copy(alpha = 0.25f),
                            HeroSurfaceScrim.copy(alpha = 0.88f),
                            HeroSurfaceScrim.copy(alpha = 0.96f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Text(
                            text = if (isFilterEnabled) {
                                stringResource(R.string.status_filter_active)
                            } else {
                                stringResource(R.string.status_filter_paused)
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    Text(
                        text = if (isFilterEnabled) {
                            "النمط: ${mode.labelAr} • يراقب جيني وبترا رايد"
                        } else {
                            "اضغط لتفعيل القبول والرفض التلقائي حسب قواعدك"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD1E2DD)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    onClick = { onToggleMaster(!isFilterEnabled) },
                    shape = CircleShape,
                    color = if (isFilterEnabled) accent else Color(0xFF233834),
                    border = BorderStroke(
                        2.dp,
                        if (isFilterEnabled) Color.White.copy(alpha = 0.45f) else accent.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .size(64.dp)
                        .testTag("master_power_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = if (isFilterEnabled) "إيقاف الفلتر" else "تشغيل الفلتر",
                            tint = if (isFilterEnabled) Color(0xFF06261A) else Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (!isServiceReady && !isFilterEnabled) {
                            onOpenDisclosure()
                        } else {
                            onToggleMaster(!isFilterEnabled)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFilterEnabled) Color(0xFF1F3832) else accent,
                        contentColor = if (isFilterEnabled) Color.White else Color(0xFF081F15)
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("hero_primary_cta")
                ) {
                    Icon(
                        imageVector = if (isFilterEnabled) Icons.Rounded.PowerSettingsNew else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFilterEnabled) {
                            stringResource(R.string.action_pause_filter)
                        } else if (!isServiceReady) {
                            stringResource(R.string.action_enable_service)
                        } else {
                            stringResource(R.string.action_start_filter)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ThresholdMetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    unit: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodySmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickAppToggleRow(
    app: SupportedAppEntity,
    globalMinPrice: Double,
    globalMaxMin: Int,
    onToggle: (Boolean) -> Unit
) {
    val effPrice = app.customMinPriceJod ?: globalMinPrice
    val effEta = app.customMaxMinutes ?: globalMaxMin
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(app.brandColorHex).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                BrandDot(colorHex = app.brandColorHex, sizeDp = 14)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "≥ ${OrderParser.formatJod(effPrice)} د.أ • ≤ $effEta د",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = app.isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("home_app_switch_${app.id}")
            )
        }
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    unit: String? = null
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = color
                )
                if (unit != null) {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = color,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CompactDecisionRow(decision: OrderDecisionEntity) {
    val type = DecisionType.fromKey(decision.decisionKey)
    val accent = if (type.isPositive) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }
    val timeStr = SimpleDateFormat("HH:mm", Locale.US).format(Date(decision.timestampMs))
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (type.isPositive) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                contentDescription = type.labelAr,
                tint = accent,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = decision.appName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (decision.isSimulated) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "تجريبي",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = decision.reasonAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = decision.priceJod?.let { "${OrderParser.formatJod(it)} د.أ" } ?: "—",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent
                )
                Text(
                    text = "${decision.pickupMinutes?.let { "$it د • " } ?: ""}$timeStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
