package com.wiom.csp.feature.installation.ui.debug

import android.content.Context
import android.content.SharedPreferences

/**
 * Debug-only controller for the derailment walk-through.
 *
 * The debug panel's "▶ Walk derailment flow" button sets [isActive] = true and
 * resets every per-screen attempt counter. Each derailment-aware entry point in
 * InstallationViewModelNew reads [attemptsFor] before deciding the outcome for
 * that attempt, then calls [incrementAttempts] once the attempt has been staged.
 *
 * Mapping:
 *   attempt 0 → derail (timer runs out on S26, optical OoR on S28, low speed on S29)
 *   attempt 1+ → succeed (internet verified / in-range / good speed)
 *
 * Flag lives in the same `wiom_netbox_flow` SharedPreferences that the wizard's
 * resume state lives in, so a single prefs.clear() wipes both.
 */
object DebugDerailmentController {

    private const val PREFS = "wiom_netbox_flow"
    private const val KEY_ACTIVE = "derailment_active"
    private const val KEY_ATTEMPTS_PREFIX = "derailment_attempts_"

    /** Screens participating in the walk-through. */
    const val SCREEN_S26 = "s26"
    const val SCREEN_S28 = "s28"
    const val SCREEN_S29 = "s29"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isActive(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ACTIVE, false)

    fun attemptsFor(context: Context, screen: String): Int =
        prefs(context).getInt(KEY_ATTEMPTS_PREFIX + screen, 0)

    fun incrementAttempts(context: Context, screen: String) {
        val current = attemptsFor(context, screen)
        prefs(context).edit().putInt(KEY_ATTEMPTS_PREFIX + screen, current + 1).apply()
    }

    /**
     * Activate derailment mode and zero every attempt counter. The panel should
     * call this right before navigating to s26.
     */
    fun activate(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_ACTIVE, true)
            .putInt(KEY_ATTEMPTS_PREFIX + SCREEN_S26, 0)
            .putInt(KEY_ATTEMPTS_PREFIX + SCREEN_S28, 0)
            .putInt(KEY_ATTEMPTS_PREFIX + SCREEN_S29, 0)
            .apply()
    }

    /** Called by the Reset button on the panel. */
    fun reset(context: Context) {
        prefs(context).edit()
            .remove(KEY_ACTIVE)
            .remove(KEY_ATTEMPTS_PREFIX + SCREEN_S26)
            .remove(KEY_ATTEMPTS_PREFIX + SCREEN_S28)
            .remove(KEY_ATTEMPTS_PREFIX + SCREEN_S29)
            .apply()
    }
}
