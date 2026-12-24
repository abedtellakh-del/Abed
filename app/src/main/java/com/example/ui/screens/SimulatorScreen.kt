package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SupportedAppEntity
import com.example.data.model.DecisionResult
import com.example.data.model.FilterConfig
import com.example.data.model.ParsedOrder
import com.example.domain.OrderDecisionEngine
import com.example.domain.OrderParser
import com.example.ui.components.BrandDot
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private data class AmmanScenario(
    val title: String,
    val appId: String,
    val pickupArea: String,
    val dropoffArea: String,
    val priceJod: Double,
    val etaMinutes: Int,
    val distanceKm: Double
)

private val PRESET_SCENARIOS = listOf(
    AmmanScenario("طلب مربح وقريب", "jeeny", "الدوار السابع", "عبدون", 4.25, 5, 3.8),
    AmmanScenario("سعر منخفض", "petra_ride", "وسط البلد", "اللويبدة", 1.50, 7, 2.6),
    AmmanScenario("وصول بعيد", "jeeny", "الجبيهة", "مرج الحمام", 3.50, 17, 14.2),
    AmmanScenario("بترا رايد ممتاز", "petra_ride", "الصويفية", "الجامعة الأردنية", 5.75, 6, 8.4)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatorScreen(
    apps: List<SupportedAppEntity>,
    config: FilterConfig,
    onSaveResult: (SupportedAppEntity, ParsedOrder, DecisionResult) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = offer card, 1 = raw screen text
    var selectedAppIndex by remember { mutableIntStateOf(0) }
    val activeApp = apps.getOrNull(selectedAppIndex.coerceIn(0, (apps.size - 1).coerceAtLeast(0)))

    var simPrice by remember { mutableDoubleStateOf(3.75) }
    var simEta by remember { mutableIntStateOf(6) }
    var simDistance by remember { mutableDoubleStateOf(4.2) }
    var pickupArea by remember { mutableStateOf("الدوار السابع") }
    var dropoffArea by remember { mutableStateOf("عبدون") }

    var rawInput by remember {
        mutableStateOf("طلب جديد - جيني\nالأجرة: 3.75 د.أ\nالعميل يبعد 6 دقائق (3.2 كم)\nقبول   رفض")
    }

    var isScanning by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }
    var lastParsed by remember { mutableStateOf<ParsedOrder?>(null) }
    var lastResult by remember { mutableStateOf<DecisionResult?>(null) }
    var savedBannerVisible by remember { mutableStateOf(false) }

    fun runEvaluation(saveAfter: Boolean = false) {
        val targetApp = activeApp ?: return
        if (isScanning) return
        savedBannerVisible = false
        lastResult = null
        isScanning = true
        scanProgress = 0f

        scope.launch {
            val steps = 12
            val totalDelay = config.actionDelayMs.coerceIn(400, 1800)
            val stepDelay = (totalDelay / steps).toLong()
            for (i in 1..steps) {
                scanProgress = i / steps.toFloat()
                delay(stepDelay)
            }
            val textToParse = if (selectedTab == 0) {
                "طلب جديد - ${targetApp.displayName} السعر ${OrderParser.formatJod(simPrice)} د.أ الوصول $simEta دقيقة ${OrderParser.formatKm(simDistance)} كم قبول رفض"
            } else {
                rawInput
            }
            val parsed = OrderParser.parse(
                rawText = textToParse,
                acceptKeywords = targetApp.acceptKeywordList(),
                declineKeywords = targetApp.declineKeywordList()
            )
            val result = OrderDecisionEngine.evaluate(parsed, config, targetApp)
            lastParsed = parsed
            lastResult = result
            isScanning = false
            if (saveAfter) {
                onSaveResult(targetApp, parsed, result)
                savedBannerVisible = true
            }
        }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("simulator_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "رجوع"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.sim_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.sim_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Tab Switcher
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            lastResult = null
                        },
                        text = { Text(stringResource(R.string.sim_offer_card_tab)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            lastResult = null
                        },
                        text = { Text(stringResource(R.string.sim_raw_text_tab)) }
                    )
                }
            }

            // App selector chips
            if (apps.isNotEmpty()) {
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        apps.forEachIndexed { idx, app ->
                            FilterChip(
                                selected = selectedAppIndex == idx,
                                onClick = {
                                    selectedAppIndex = idx
                                    lastResult = null
                                },
                                leadingIcon = { BrandDot(colorHex = app.brandColorHex, sizeDp = 10) },
                                label = { Text(app.displayName) }
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0 && activeApp != null) {
                // Quick Scenario Chips
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PRESET_SCENARIOS.forEach { scenario ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    val idx = apps.indexOfFirst { it.id == scenario.appId }
                                    if (idx >= 0) selectedAppIndex = idx
                                    simPrice = scenario.priceJod
                                    simEta = scenario.etaMinutes
                                    simDistance = scenario.distanceKm
                                    pickupArea = scenario.pickupArea
                                    dropoffArea = scenario.dropoffArea
                                    lastResult = null
                                    savedBannerVisible = false
                                },
                                label = { Text(scenario.title) }
                            )
                        }
                        FilterChip(
                            selected = false,
                            onClick = {
                                val areas = listOf("عبدون", "الدوار السادس", "الصويفية", "تلاع العلي", "الجبيهة", "وسط البلد", "الشميساني")
                                simPrice = (Random.nextInt(5, 28) * 0.25)
                                simEta = Random.nextInt(2, 20)
                                simDistance = Random.nextInt(15, 160) / 10.0
                                pickupArea = areas.random()
                                dropoffArea = areas.filter { it != pickupArea }.random()
                                lastResult = null
                                savedBannerVisible = false
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("عشوائي") }
                        )
                    }
                }

                // Mock Incoming Ride Offer Card
                item {
                    MockOfferCard(
                        app = activeApp,
                        pickupArea = pickupArea,
                        dropoffArea = dropoffArea,
                        priceJod = simPrice,
                        etaMinutes = simEta,
                        distanceKm = simDistance,
                        isScanning = isScanning,
                        scanProgress = scanProgress,
                        decisionResult = lastResult
                    )
                }

                // Adjust simulated offer sliders
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("سعر الطلب التجريبي", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${OrderParser.formatJod(simPrice)} د.أ",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = simPrice.toFloat(),
                                onValueChange = {
                                    simPrice = (it * 4f).roundToInt() / 4.0
                                    lastResult = null
                                },
                                valueRange = 0.75f..12.0f
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("مدة الوصول للعميل", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "$simEta دقيقة",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Slider(
                                value = simEta.toFloat(),
                                onValueChange = {
                                    simEta = it.roundToInt()
                                    lastResult = null
                                },
                                valueRange = 1f..25f
                            )
                        }
                    }
                }
            } else {
                // Raw Screen Text Tester
                item {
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
                            Text(
                                text = "الصق نص شاشة الطلب كما يظهر في جيني أو بترا رايد",
                                style = MaterialTheme.typography.titleSmall
                            )
                            OutlinedTextField(
                                value = rawInput,
                                onValueChange = {
                                    rawInput = it
                                    lastResult = null
                                },
                                minLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("raw_text_input")
                            )
                            Text(
                                text = "يدعم الأرقام العربية (٣.٥٠ د.أ / ٦ دقائق) والإنجليزية (JOD 4.25 / 8 min).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { runEvaluation(saveAfter = false) },
                        enabled = !isScanning && activeApp != null,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("run_simulator_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isScanning) "جاري التحليل..." else stringResource(R.string.sim_run_auto),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Detailed Result Card
            lastResult?.let { result ->
                item {
                    val accent = if (result.matchesRules) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = accent.copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("simulator_result_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (result.matchesRules) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = result.decision.labelAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accent
                                    )
                                    Text(
                                        text = result.reasonAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            lastParsed?.let { parsed ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ParsedChip("السعر: ${parsed.priceJod?.let { "${OrderParser.formatJod(it)} د.أ" } ?: "—"}")
                                    ParsedChip("الوقت: ${parsed.pickupMinutes?.let { "$it د" } ?: "—"}")
                                    parsed.distanceKm?.let { ParsedChip("${OrderParser.formatKm(it)} كم") }
                                }
                            }
                            if (activeApp != null && lastParsed != null && !savedBannerVisible) {
                                OutlinedButton(
                                    onClick = {
                                        onSaveResult(activeApp, lastParsed!!, result)
                                        savedBannerVisible = true
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("save_sim_result_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Save,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.sim_save_to_log))
                                }
                            } else if (savedBannerVisible) {
                                Text(
                                    text = "تم حفظ النتيجة التجريبية في السجل ✓",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun MockOfferCard(
    app: SupportedAppEntity,
    pickupArea: String,
    dropoffArea: String,
    priceJod: Double,
    etaMinutes: Int,
    distanceKm: Double,
    isScanning: Boolean,
    scanProgress: Float,
    decisionResult: DecisionResult?
) {
    val brandColor = Color(app.brandColorHex)
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(
                width = 2.dp,
                color = when {
                    decisionResult?.matchesRules == true -> MaterialTheme.colorScheme.primary
                    decisionResult?.matchesRules == false -> MaterialTheme.colorScheme.error
                    else -> brandColor.copy(alpha = 0.6f)
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrandDot(colorHex = app.brandColorHex, sizeDp = 12)
                        Text(
                            text = "طلب جديد • ${app.displayName}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${OrderParser.formatJod(priceJod)} د.أ",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "يبعد $etaMinutes دقيقة",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Route,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${OrderParser.formatKm(distanceKm)} كم",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("الاستلام: $pickupArea", style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("الوجهة: $dropoffArea", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                if (isScanning) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "جاري فحص السعر ومدة الوصول...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LinearProgressIndicator(
                            progress = { scanProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(
                            disabledContainerColor = if (decisionResult?.matchesRules == true) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            },
                            disabledContentColor = if (decisionResult?.matchesRules == true) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("قبول الطلب")
                    }
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        border = BorderStroke(
                            1.5.dp,
                            if (decisionResult?.matchesRules == false) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "رفض",
                            color = if (decisionResult?.matchesRules == false) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }

        // Animated Decision Stamp Overlay
        AnimatedVisibility(
            visible = decisionResult != null,
            enter = fadeIn() + scaleIn(initialScale = 0.7f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(12.dp)
        ) {
            decisionResult?.let { res ->
                val badgeColor = if (res.matchesRules) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
                Surface(
                    color = badgeColor.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (res.matchesRules) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = res.decision.labelAr,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParsedChip(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
