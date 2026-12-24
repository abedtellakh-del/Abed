package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.DecisionMode
import com.example.data.model.FilterConfig
import com.example.data.model.ThemePreference
import com.example.domain.OrderDecisionEngine
import com.example.domain.OrderParser
import com.example.ui.components.ValueStepperRow
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RulesScreen(
    config: FilterConfig,
    onMinPriceChange: (Double) -> Unit,
    onUseMaxPriceChange: (Boolean) -> Unit,
    onMaxPriceChange: (Double) -> Unit,
    onMaxEtaChange: (Int) -> Unit,
    onUseMinRateChange: (Boolean) -> Unit,
    onMinRateChange: (Double) -> Unit,
    onModeChange: (DecisionMode) -> Unit,
    onDelayChange: (Int) -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onNotifyChange: (Boolean) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onNotifyChange(granted)
    }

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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.nav_rules),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "حدد سعر الطلب المناسب ومدة الوصول القصوى للعميل بدقة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live Natural-Language Rule Preview
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "ملخص القاعدة النشطة",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = OrderDecisionEngine.buildRuleSummaryAr(config),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Minimum Price Card
            item {
                RuleCard(
                    icon = Icons.Rounded.AttachMoney,
                    title = stringResource(R.string.rule_min_price),
                    subtitle = "يرفض أي طلب تقل قيمته عن هذا المبلغ بالدينار الأردني",
                    accentColor = MaterialTheme.colorScheme.primary
                ) {
                    ValueStepperRow(
                        valueText = OrderParser.formatJod(config.minPriceJod),
                        unitText = stringResource(R.string.currency_jod),
                        onDecrement = { onMinPriceChange(((config.minPriceJod - 0.25) * 4).roundToInt() / 4.0) },
                        onIncrement = { onMinPriceChange(((config.minPriceJod + 0.25) * 4).roundToInt() / 4.0) },
                        decrementTestTag = "min_price_dec",
                        incrementTestTag = "min_price_inc",
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = config.minPriceJod.toFloat(),
                        onValueChange = { raw ->
                            val snapped = (raw * 4f).roundToInt() / 4.0
                            onMinPriceChange(snapped)
                        },
                        valueRange = 0.75f..15.0f,
                        modifier = Modifier.testTag("min_price_slider")
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(1.5, 2.0, 2.5, 3.0, 4.0, 5.0).forEach { preset ->
                            FilterChip(
                                selected = kotlin.math.abs(config.minPriceJod - preset) < 0.05,
                                onClick = { onMinPriceChange(preset) },
                                label = { Text("${OrderParser.formatJod(preset)} د.أ") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    ToggleRowItem(
                        title = "تفعيل سقف أقصى للسعر",
                        subtitle = "مفيد لتجنب الرحلات الطويلة جداً خارج المنطقة",
                        checked = config.useMaxPrice,
                        onCheckedChange = onUseMaxPriceChange
                    )
                    AnimatedVisibility(visible = config.useMaxPrice) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ValueStepperRow(
                                valueText = OrderParser.formatJod(config.maxPriceJod),
                                unitText = stringResource(R.string.currency_jod),
                                onDecrement = { onMaxPriceChange(config.maxPriceJod - 1.0) },
                                onIncrement = { onMaxPriceChange(config.maxPriceJod + 1.0) },
                                decrementTestTag = "max_price_dec",
                                incrementTestTag = "max_price_inc",
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                            Slider(
                                value = config.maxPriceJod.toFloat(),
                                onValueChange = { onMaxPriceChange(it.roundToInt().toDouble()) },
                                valueRange = 5f..60f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.secondary,
                                    activeTrackColor = MaterialTheme.colorScheme.secondary
                                )
                            )
                        }
                    }
                }
            }

            // Max Pickup ETA Card
            item {
                RuleCard(
                    icon = Icons.Rounded.AccessTime,
                    title = stringResource(R.string.rule_max_eta),
                    subtitle = "يرفض الطلب إذا كان العميل بعيداً ويستغرق أكثر من هذه المدة",
                    accentColor = MaterialTheme.colorScheme.tertiary
                ) {
                    ValueStepperRow(
                        valueText = config.maxPickupMinutes.toString(),
                        unitText = stringResource(R.string.unit_min),
                        onDecrement = { onMaxEtaChange(config.maxPickupMinutes - 1) },
                        onIncrement = { onMaxEtaChange(config.maxPickupMinutes + 1) },
                        decrementTestTag = "max_eta_dec",
                        incrementTestTag = "max_eta_inc",
                        accentColor = MaterialTheme.colorScheme.tertiary
                    )
                    Slider(
                        value = config.maxPickupMinutes.toFloat(),
                        onValueChange = { onMaxEtaChange(it.roundToInt()) },
                        valueRange = 2f..30f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.tertiary,
                            activeTrackColor = MaterialTheme.colorScheme.tertiary
                        ),
                        modifier = Modifier.testTag("max_eta_slider")
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(5, 8, 10, 12, 15, 20).forEach { mins ->
                            FilterChip(
                                selected = config.maxPickupMinutes == mins,
                                onClick = { onMaxEtaChange(mins) },
                                label = { Text("$mins د") }
                            )
                        }
                    }
                }
            }

            // Value per Minute Ratio Card
            item {
                RuleCard(
                    icon = Icons.Rounded.Speed,
                    title = stringResource(R.string.rule_min_rate),
                    subtitle = "يوازن بين سعر الطلب وزمن الوصول (مثلاً 2.50 د.أ ÷ 10 د = 0.25 د.أ/د)",
                    accentColor = MaterialTheme.colorScheme.secondary
                ) {
                    ToggleRowItem(
                        title = "تفعيل شرط العائد الزمني",
                        subtitle = "يمنع قبول طلب بسعر قليل إذا كان الوصول طويلاً",
                        checked = config.useMinJodPerMinute,
                        onCheckedChange = onUseMinRateChange
                    )
                    AnimatedVisibility(visible = config.useMinJodPerMinute) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ValueStepperRow(
                                valueText = OrderParser.formatJod(config.minJodPerMinute),
                                unitText = "د.أ/د",
                                onDecrement = {
                                    val next = ((config.minJodPerMinute - 0.05) * 20).roundToInt() / 20.0
                                    onMinRateChange(next)
                                },
                                onIncrement = {
                                    val next = ((config.minJodPerMinute + 0.05) * 20).roundToInt() / 20.0
                                    onMinRateChange(next)
                                },
                                decrementTestTag = "min_rate_dec",
                                incrementTestTag = "min_rate_inc",
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                            Slider(
                                value = config.minJodPerMinute.toFloat(),
                                onValueChange = { raw ->
                                    onMinRateChange(((raw * 20f).roundToInt()) / 20.0)
                                },
                                valueRange = 0.10f..1.50f,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.secondary,
                                    activeTrackColor = MaterialTheme.colorScheme.secondary
                                )
                            )
                        }
                    }
                }
            }

            // Mode & Timing Card
            item {
                RuleCard(
                    icon = Icons.Rounded.Timer,
                    title = "نمط التنفيذ ومهلة الأمان",
                    subtitle = "اختر كيفية التصرف على الشاشة ومهلة المشاهدة قبل النقر",
                    accentColor = MaterialTheme.colorScheme.primary
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DecisionMode.entries.forEach { mode ->
                            val selected = config.mode == mode
                            Surface(
                                onClick = { onModeChange(mode) },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
                                },
                                border = BorderStroke(
                                    if (selected) 1.5.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mode.labelAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = mode.descriptionAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    val secText = String.format(Locale.US, "%.1f", config.actionDelayMs / 1000.0)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.rule_delay),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$secText ${stringResource(R.string.unit_sec)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = config.actionDelayMs.toFloat(),
                        onValueChange = { onDelayChange((it / 100f).roundToInt() * 100) },
                        valueRange = 300f..3000f
                    )
                }
            }

            // Alerts & Theme
            item {
                RuleCard(
                    icon = Icons.Rounded.Vibration,
                    title = "التنبيهات والمظهر",
                    subtitle = "تحكم بالاهتزاز والإشعارات ووضع القيادة الليلي والنهاري",
                    accentColor = MaterialTheme.colorScheme.tertiary
                ) {
                    ToggleRowItem(
                        title = stringResource(R.string.rule_vibration),
                        subtitle = "نبضة مزدوجة للقبول ونبضة قصيرة للرفض",
                        checked = config.vibrateOnDecision,
                        onCheckedChange = onVibrateChange
                    )
                    ToggleRowItem(
                        title = stringResource(R.string.rule_notifications),
                        subtitle = "عرض سبب القبول أو الرفض في شريط الإشعارات",
                        checked = config.notifyOnDecision,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onNotifyChange(true)
                                } else {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                onNotifyChange(enable)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "مظهر التطبيق",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemePreference.entries.forEach { pref ->
                            val selected = config.themePreference == pref
                            Surface(
                                onClick = { onThemeChange(pref) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when (pref) {
                                            ThemePreference.SYSTEM -> Icons.Rounded.SettingsSuggest
                                            ThemePreference.DARK -> Icons.Rounded.DarkMode
                                            ThemePreference.LIGHT -> Icons.Rounded.LightMode
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        text = pref.labelAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun RuleCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accentColor: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = accentColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun ToggleRowItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
