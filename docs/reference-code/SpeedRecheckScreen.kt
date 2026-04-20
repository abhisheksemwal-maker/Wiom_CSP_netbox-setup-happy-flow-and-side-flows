package com.wiom.csp.feature.installation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.composables.WiomButton
import com.wiom.csp.core.common.composables.WiomButtonType
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.feature.installation.ui.components.WizardCtaBar
import com.wiom.csp.feature.installation.ui.components.WizardTopBar

/**
 * S29b Speed Recheck — Flutter parity (`check_configuration_for_speed_test.dart`).
 *
 * Two checkboxes guide the agent through verification steps before re-running
 * the speed test:
 *   1. "Optical fiber is OK"     / "1. फाइबर की ऑप्टिकल पॉवर सही है"
 *   2. "Check logs on ISP portal" / "2. ISP पोर्टल पर लॉग्स चेक करें"
 *
 * Flutter layout: close (top-left) + Trust Line link (top-right) + "Check
 * following points" heading + 2 checkboxes. CTA "Re-check speed" appears
 * ONLY when both boxes are ticked (Flutter sets bottomNavigationBar to null
 * otherwise); we disable the button instead of hiding it so the user
 * understands the blocker.
 *
 * On recheck → host pops back to S29 and retriggers the speed test.
 */
@Composable
fun SpeedRecheckScreen(
    onRecheck: () -> Unit,
    onClose: () -> Unit,
) {
    var opticalFiberOk by remember { mutableStateOf(false) }
    var ispPortalChecked by remember { mutableStateOf(false) }
    val bothChecked = opticalFiberOk && ispPortalChecked

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WiomColors.bgScreen),
    ) {
        WizardTopBar(
            title = "",
            onClose = onClose,
            helpLabel = WiomLabels.pick("ट्रस्ट लाइन", "Trust Line"),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(WiomSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(WiomSpacing.lg),
        ) {
            Text(
                text = WiomLabels.pick(
                    "नीचे बताई गई चीजें चेक करें",
                    "Check following points",
                ),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = WiomColors.textPrimary,
            )

            ChecklistRow(
                label = WiomLabels.pick(
                    "1. फाइबर की ऑप्टिकल पॉवर सही है",
                    "1. Optical fiber is OK",
                ),
                checked = opticalFiberOk,
                onToggle = { opticalFiberOk = !opticalFiberOk },
            )

            ChecklistRow(
                label = WiomLabels.pick(
                    "2. ISP पोर्टल पर लॉग्स चेक करें",
                    "2. Check logs on ISP portal",
                ),
                checked = ispPortalChecked,
                onToggle = { ispPortalChecked = !ispPortalChecked },
            )
        }

        WizardCtaBar {
            WiomButton(
                text = WiomLabels.pick("दोबारा स्पीड चेक करें", "Re-check speed"),
                onClick = onRecheck,
                type = if (bothChecked) WiomButtonType.Primary else WiomButtonType.Secondary,
                enabled = bothChecked,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ChecklistRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WiomRadius.card))
            .border(
                width = 1.dp,
                color = if (checked) WiomColors.brandPrimary else WiomColors.strokePrimary,
                shape = RoundedCornerShape(WiomRadius.card),
            )
            .background(WiomColors.bgSurface)
            .clickable(onClick = onToggle)
            .padding(WiomSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = if (checked) WiomColors.brandPrimary else WiomColors.strokePrimary,
                    shape = CircleShape,
                )
                .background(if (checked) WiomColors.brandPrimary else WiomColors.bgSurface),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Text(
                    text = "✓",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = WiomColors.textInverse,
                )
            }
        }
        Spacer(Modifier.size(WiomSpacing.md))
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = WiomColors.textPrimary,
        )
    }
}
