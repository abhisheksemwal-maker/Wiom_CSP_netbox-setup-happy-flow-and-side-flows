package com.wiom.csp.feature.installation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Wizard top bar — brand-secondary background, optional close (X) on the right,
 * optional back arrow on the left, optional `मदद` help link on the right (before close),
 * and a title.
 *
 * Spec invariants (v2.1 §3.5 + reference repo patterns):
 * - Background extends edge-to-edge behind the system status bar
 * - `statusBarsPadding` pushes content below the status bar so it doesn't collide with
 *   the clock / battery indicators
 * - When `onClose` is null, no close icon renders — the user can only exit via system
 *   back, which should trigger an ExitConfirmDialog at the screen level via BackHandler
 * - `showHelp = true` renders a `मदद` link on the right — no handler wired per reference
 *   (PC-06 in v2.1 spec — help content design is TBD)
 *
 * Uses core/common theme tokens, matching drilldown / ModuleHeader style.
 */
@Composable
fun WizardTopBar(
    title: String = "",
    onBack: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    showHelp: Boolean = true,
    helpLabel: String? = null,
    onHelpClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(WiomColors.brandSecondary)
            .statusBarsPadding()
            .defaultMinSize(minHeight = WiomComponent.headerHeight)
            .padding(horizontal = WiomComponent.headerIconMargin),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = WiomColors.textInverse,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBack)
                    .semantics { contentDescription = WiomLabels.pick("वापस", "Back") },
            )
            Spacer(Modifier.size(WiomSpacing.md))
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    style = WiomTextStyle.headerTitle,
                    color = WiomColors.textInverse,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Help link (left of close) — PC-06 per spec; Flutter-parity screens
        // (S29 Speed Test, S29b Recheck, S28 OoR) override with "Trust Line"
        // label via `helpLabel` and can wire a tap-to-dial via `onHelpClick`.
        if (showHelp) {
            Text(
                text = helpLabel ?: WiomLabels.pick("मदद", "Help"),
                fontWeight = FontWeight.SemiBold,
                color = WiomColors.textInverse,
                modifier = Modifier
                    .clickable { onHelpClick?.invoke() }
                    .padding(horizontal = WiomSpacing.sm),
            )
            Spacer(Modifier.size(WiomSpacing.xs))
        }

        if (onClose != null) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose)
                    .semantics { contentDescription = WiomLabels.pick("बंद करें", "Close") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = WiomColors.textInverse,
                )
            }
        }
    }
}
