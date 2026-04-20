package com.wiom.csp.feature.installation.ui.debug

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Debug-only control panel for the NetBox setup wizard.
 *
 * Lists every one of the 31 implemented screens grouped by phase. Tapping a button
 * navigates directly into the redesign graph and lands on that screen, bypassing all
 * prior steps. Useful for fast iteration on individual screens during the port work.
 *
 * Known scaffolding caveat: InstallationViewModelNew is per-screen in the current scaffolding pass,
 * so jumping to a screen that depends on prior state (e.g. S06 Selfie Review expects
 * `vm.selfieData` to be non-null) will land on a stub with empty state. Phase 2 will
 * migrate InstallationViewModelNew to graph-scope so debug jumps can rehydrate realistic state.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NetboxWizardControlPanelScreen(
    onBack: () -> Unit,
    onJumpToScreen: (String) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "NetBox Setup — Control Panel", style = WiomTextStyle.headerTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = WiomColors.brandSecondary,
                    titleContentColor = WiomColors.textInverse,
                    navigationIconContentColor = WiomColors.textInverse,
                ),
            )
        },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(WiomSpacing.lg),
        ) {
            Text(
                text = "Jump to any screen in the 33-screen NetBox setup wizard. Skips prior steps.",
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
            Spacer(Modifier.height(WiomSpacing.md))

            // ─── Derailment walk — seeds S26 timer → S28 OoR → S29 recheck ─
            Button(
                onClick = {
                    // Wipe saved resume + derailment state, then activate
                    // derailment mode so launchRouterConfig / optical read /
                    // speed test take the first-attempt-fails branch, and the
                    // VM's initPrefs seeds a placeholder inventoryModel so S26
                    // doesn't take the "device not verified" early-return path.
                    context.getSharedPreferences("wiom_netbox_flow", android.content.Context.MODE_PRIVATE)
                        .edit()
                        .clear()
                        .apply()
                    DebugDerailmentController.activate(context)
                    onJumpToScreen("s26")
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textInverse,
                ),
            ) {
                Text(
                    text = "▶ Walk derailment flow (S26 → S28 → S29)",
                    style = WiomTextStyle.bodySmall,
                )
            }
            Spacer(Modifier.height(WiomSpacing.sm))

            // ─── Reset state button ────────────────────────────────────────
            OutlinedButton(
                onClick = {
                    // Clear the SharedPreferences-backed wizard resume state so the
                    // next entry starts fresh at s3 PayG Acceptance. Does NOT navigate.
                    context.getSharedPreferences("wiom_netbox_flow", android.content.Context.MODE_PRIVATE)
                        .edit()
                        .clear()
                        .apply()
                    DebugDerailmentController.reset(context)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "🗑 Reset wizard state (clear saved resume)",
                    style = WiomTextStyle.bodySmall,
                )
            }
            Spacer(Modifier.height(WiomSpacing.md))

            phases.forEach { phase ->
                PhaseSection(phase = phase, onJumpToScreen = onJumpToScreen)
                Spacer(Modifier.height(WiomSpacing.md))
            }

            Spacer(Modifier.height(WiomSpacing.xl))
            Text(
                text = "Total: 31 screens (S07 / S09 / S10 are reserved enum slots).",
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textHint,
            )
            Spacer(Modifier.height(WiomSpacing.xl))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhaseSection(
    phase: WizardPhase,
    onJumpToScreen: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WiomRadius.card))
            .background(WiomColors.bgSurface)
            .padding(WiomSpacing.md),
    ) {
        Text(
            text = phase.label,
            style = WiomTextStyle.cardIdentity,
            color = WiomColors.textPrimary,
        )
        Spacer(Modifier.height(WiomSpacing.sm))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
        ) {
            phase.screens.forEach { stop ->
                OutlinedButton(
                    onClick = { onJumpToScreen(stop.route) },
                ) {
                    Text(
                        text = "${stop.code} · ${stop.label}",
                        style = WiomTextStyle.bodySmall,
                    )
                }
            }
        }
    }
}

private data class WizardStop(val code: String, val label: String, val route: String)

private data class WizardPhase(val label: String, val screens: List<WizardStop>)

private val phases: List<WizardPhase> = listOf(
    WizardPhase(
        label = "1 · PayG Entry",
        screens = listOf(
            WizardStop("S03", "PayG Acceptance", "s3"),
        ),
    ),
    WizardPhase(
        label = "2 · Arrival + Identity",
        screens = listOf(
            WizardStop("S04", "Transfer Info", "s4"),
            WizardStop("S04b", "Arrival Confirm (3-pin)", "s4b"),
            WizardStop("S05", "Selfie Camera", "s5"),
            WizardStop("S06", "Selfie Review", "s6"),
            WizardStop("S08", "Aadhaar Capture", "s8"),
            WizardStop("S08C", "PayG System Info", "s8c"),
        ),
    ),
    WizardPhase(
        label = "3 · Payment + Power-Up",
        screens = listOf(
            WizardStop("S12", "Payment Checklist", "s12"),
            WizardStop("S13", "Power-Up Timer", "s13"),
            WizardStop("S14", "Switch-On Confirm", "s14"),
        ),
    ),
    WizardPhase(
        label = "4 · Connection + ISP (100 Mbps plan)",
        screens = listOf(
            WizardStop("S11", "Customer Details", "s11"),
            WizardStop("S15", "ISP Recharge Brief", "s15"),
            WizardStop("S16", "ISP Form", "s16"),
        ),
    ),
    WizardPhase(
        label = "5 · NetBox Placement",
        screens = listOf(
            WizardStop("S17", "Placement Check", "s17"),
            WizardStop("S18", "NetBox Photo", "s18"),
            WizardStop("S19", "NetBox Review", "s19"),
        ),
    ),
    WizardPhase(
        label = "6 · 3-Pin Plug",
        screens = listOf(
            WizardStop("S20", "3-Pin Plug Info", "s20"),
            WizardStop("S21", "3-Pin Photo", "s21"),
            WizardStop("S22", "3-Pin Review", "s22"),
        ),
    ),
    WizardPhase(
        label = "7 · Wiring",
        screens = listOf(
            WizardStop("S23", "Wiring Check", "s23"),
            WizardStop("S24", "Wiring Photo", "s24"),
            WizardStop("S25", "Wiring Review", "s25"),
        ),
    ),
    WizardPhase(
        label = "8 · Provisioning + Validation",
        screens = listOf(
            WizardStop("S26", "Loading (provisioning)", "s26"),
            WizardStop("S27", "Provisioning Success", "s27"),
            WizardStop("S28", "Optical Power Check", "s28"),
            WizardStop("S29", "Speed Test", "s29"),
        ),
    ),
    WizardPhase(
        label = "9 · Close (Happy Code)",
        screens = listOf(
            WizardStop("S30", "Recharge Info", "s30"),
            WizardStop("S31", "Happy Code Rating", "s31"),
            WizardStop("S32", "OTP Entry", "s32"),
        ),
    ),
)
