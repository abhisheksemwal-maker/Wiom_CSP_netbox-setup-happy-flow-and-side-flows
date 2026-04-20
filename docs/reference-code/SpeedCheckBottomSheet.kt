package com.wiom.csp.feature.installation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.composables.WiomButton
import com.wiom.csp.core.common.composables.WiomButtonType
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing

/**
 * S29 speed-check bottom sheet — Flutter-parity "Are you getting correct speed?".
 *
 * Port of `_showSpeedCheckBottomSheet` in
 * `installation-supply-view/lib/modules/tasks/installation/view/speed_test_gauge_ssh.dart`.
 *
 * Modal type, Illustration CTA size per the Wiom bottom-sheet skill:
 *   - 120×120 brand-tint circle with a ⚡ glyph (icon-library equivalent pending)
 *   - Heading (type/heading/md, centered)
 *   - Subtext (type/body/md, centered)
 *   - Action bar: Secondary "No" + Primary "Yes"
 *
 * Yes → host advances to S30. No → host navigates to SpeedRecheckScreen.
 * Dismiss is intentionally wired to onNo so the user can't slip past the
 * confirmation by swiping down — this matches Flutter's `isDismissible: false`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedCheckBottomSheet(
    onYes: () -> Unit,
    onNo: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onNo,
        sheetState = sheetState,
        containerColor = WiomColors.bgSurface,
        shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WiomSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(WiomColors.bgBrandTint),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "⚡", fontSize = 56.sp)
            }
            Spacer(Modifier.height(WiomSpacing.lg))
            Text(
                text = WiomLabels.pick(
                    "क्या स्पीड सही आ रही है?",
                    "Are you getting 30 to 40 Mbps of speed?",
                ),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = WiomColors.textPrimary,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            Text(
                text = WiomLabels.pick(
                    "कस्टमर से कन्फर्म करें और फिर आगे बढ़ें।",
                    "Confirm with the connection before proceeding.",
                ),
                fontSize = 14.sp,
                color = WiomColors.textSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(WiomSpacing.xl))

            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(WiomSpacing.md),
            ) {
                WiomButton(
                    text = WiomLabels.pick("नहीं", "No"),
                    onClick = onNo,
                    type = WiomButtonType.Secondary,
                    modifier = Modifier.weight(1f),
                )
                WiomButton(
                    text = WiomLabels.pick("हाँ", "Yes"),
                    onClick = onYes,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(WiomSpacing.xl))
        }
    }
}
