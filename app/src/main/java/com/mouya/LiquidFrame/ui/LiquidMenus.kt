package com.mouya.LiquidFrame.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.material.GlassShape

/** Continuous-corner shape shared by every glass menu, so popups match the cards. */
internal fun menuGlassShape(radius: Dp = 24.dp): GlassShape = GlassShape(
    topStart = CornerSize(radius),
    topEnd = CornerSize(radius),
    bottomEnd = CornerSize(radius),
    bottomStart = CornerSize(radius),
)

/**
 * A settings row that expands into a glass panel of choices.
 *
 * Miuix draws the whole popup: blur, refraction, edge stroke and the spring that grows
 * it out of the row. It samples the backdrop handed in here, which is why the page
 * behind has to expose itself as a layer backdrop rather than a flat colour.
 */
@Composable
fun LiquidDropdownRow(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    if (options.isEmpty()) {
        // Nothing to pick from: a dropdown that opens an empty panel is worse than a
        // static row that states the value is unavailable.
        Text(label, modifier = Modifier.fillMaxWidth())
        return
    }
    GlassDropdownPreference(
        onSelectedIndexChange = onSelected,
        items = options,
        selectedIndex = selectedIndex.coerceIn(0, options.lastIndex),
        title = label,
        backdrop = miuixGlassBackdrop(),
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        summary = subtitle,
        showValue = true,
    )
}