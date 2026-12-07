package com.mouya.LiquidFrame.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.material.GlassShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousRoundedRectangle
import com.kyant.shapes.Capsule
import java.util.Locale

object LiquidColors {
    val blue = Color(0xFF007AFF)
    val lightBg = Color(0xFFFFFFFF)
    val darkBg = Color(0xFF0B0B0D)
    val lightSurface = Color(0xFFFFFFFF)
    val darkSurface = Color(0xFF1C1C1E)
    val lightTextPrimary = Color(0xFF111113)
    val darkTextPrimary = Color(0xFFF5F5F7)
    val lightTextSecondary = Color(0xFF6E6E73)
    val darkTextSecondary = Color(0xFF98989F)
    val lightSeparator = Color(0xFFE5E5EA)
    val darkSeparator = Color(0xFF2C2C2E)
    val success = Color(0xFF34C759)
    val warning = Color(0xFFFF9F0A)
    val error = Color(0xFFFF3B30)
}

object LiquidShapes {
    val capsule: Shape = Capsule()
    val card: Shape = ContinuousRoundedRectangle(22.dp)
    val compact: Shape = ContinuousRoundedRectangle(16.dp)
}

@Composable
fun isDark(): Boolean = androidx.compose.foundation.isSystemInDarkTheme()

@Composable
fun bgPrimary(): Color = if (isDark()) LiquidColors.darkBg else LiquidColors.lightBg

@Composable
fun textPrimary(): Color = if (isDark()) LiquidColors.darkTextPrimary else LiquidColors.lightTextPrimary

@Composable
fun textSecondary(): Color = if (isDark()) LiquidColors.darkTextSecondary else LiquidColors.lightTextSecondary

@Composable
fun separatorColor(): Color = if (isDark()) LiquidColors.darkSeparator else LiquidColors.lightSeparator

@Composable
fun surfaceColor(): Color = if (isDark()) LiquidColors.darkSurface else LiquidColors.lightSurface

@Composable
fun MaterialPresetTile(
    title: String,
    subtitle: String,
    selected: Boolean,
    variant: Int = 0,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    val swatchColors = remember(variant) {
        when (variant) {
            1 -> listOf(Color(0xFFE4F4FF), Color(0xFF4AA8F3), Color(0xFFF6FBFF))
            2 -> listOf(Color(0xFFF3EAFE), Color(0xFFA4A8E8), Color(0xFFE3EDFF))
            3 -> listOf(Color(0xFF1C2942), Color(0xFF4776A7), Color(0xFF111A2B))
            else -> listOf(Color(0xFFEAF3FF), Color(0xFFA9C9EC), Color(0xFFF4EDFF))
        }
    }
    val container by animateColorAsState(
        targetValue = if (selected) LiquidColors.blue.copy(alpha = 0.10f)
        else MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.48f),
        animationSpec = tween(durationMillis = 180),
        label = "presetTileSurface",
    )
    val outline by animateColorAsState(
        targetValue = if (selected) LiquidColors.blue.copy(alpha = 0.62f) else separatorColor(),
        animationSpec = tween(durationMillis = 180),
        label = "presetTileOutline",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp)
            .clip(shape)
            .background(container)
            .border(if (selected) 1.dp else 0.5.dp, outline, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (selected) {
                        Text(
                            "✓",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = LiquidColors.blue,
                        )
                    }
                }
                Text(
                    subtitle,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    color = textSecondary(),
                    maxLines = 2,
                )
            }
            Box(
                modifier = Modifier
                    .size(width = 42.dp, height = 30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(swatchColors))
                    .border(0.5.dp, Color.White.copy(alpha = 0.46f), RoundedCornerShape(10.dp)),
            ) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .fillMaxWidth(0.62f)
                        .height(3.dp)
                        .clip(Capsule())
                        .background(Color.White.copy(alpha = 0.88f)),
                )
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .size(13.dp, 6.dp)
                        .clip(Capsule())
                        .background(Color.White.copy(alpha = 0.26f)),
                )
            }
        }
    }
}

@Composable
fun LogFilterChip(
    label: String,
    count: Int,
    selected: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val container by animateColorAsState(
        targetValue = if (selected) tint.copy(alpha = 0.11f)
        else MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.42f),
        animationSpec = tween(durationMillis = 160),
        label = "logFilterSurface",
    )
    val outline by animateColorAsState(
        targetValue = if (selected) tint.copy(alpha = 0.34f) else separatorColor(),
        animationSpec = tween(durationMillis = 160),
        label = "logFilterOutline",
    )

    Row(
        modifier = modifier
            .clip(shape)
            .background(container)
            .border(0.5.dp, outline, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) textPrimary() else textSecondary(),
        )
        Text(
            count.toString(),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) tint else textSecondary(),
        )
    }
}

@Composable
fun WorkspaceHeader(
    title: String,
    subtitle: String,
    eyebrow: String = "",
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (eyebrow.isNotBlank()) {
            Text(
                eyebrow.uppercase(Locale.ROOT),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.35.sp,
                color = textSecondary(),
            )
        }
        Text(
            title,
            fontSize = 29.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.65).sp,
            color = textPrimary(),
        )
        Text(
            subtitle,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = textSecondary(),
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassCard(shape = LiquidShapes.card, cornerRadius = 22.dp, glass = glassContainer())
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun SettingSection(
    title: String,
    modifier: Modifier = Modifier,
    collapsible: Boolean = false,
    initiallyExpanded: Boolean = true,
    surfaceAlpha: Float? = null,
    softBlur: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    var expanded by remember(title) { mutableStateOf(initiallyExpanded) }
    val visible = !collapsible || expanded

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val headerScale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "sectionHeaderScale",
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (visible) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "sectionChevron",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = headerScale
                    scaleY = headerScale
                }
                .then(
                    if (collapsible) Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                    ) { expanded = !expanded } else Modifier
                )
                .padding(start = 4.dp, end = 4.dp, bottom = 8.dp, top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallTitle(
                text = title,
                modifier = Modifier.weight(1f),
                textColor = textSecondary(),
                insideMargin = PaddingValues(0.dp),
            )
            if (collapsible) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = textSecondary(),
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = chevronRotation },
                )
            }
        }
        AnimatedVisibility(
            visible = visible,

            enter = expandVertically(expandFrom = Alignment.Top) +
                    fadeIn(animationSpec = tween(durationMillis = 170, delayMillis = 55)),
            exit = shrinkVertically(shrinkTowards = Alignment.Top) +
                    fadeOut(animationSpec = tween(durationMillis = 110)),
        ) {
            val radius = LiquidShapes.compact
            val backdrop = miuixGlassBackdrop()
            val surface = glassContainer(surfaceAlpha)
            val cardLayer = when {
                softBlur -> Modifier
                    .shadow(
                        16.dp,
                        radius,
                        ambientColor = Color.Black.copy(alpha = 0.10f),
                        spotColor = Color.Black.copy(alpha = 0.10f),
                    )
                    .liquidBackdropBlur(
                        shape = radius,
                        blurRadius = 22.dp,
                        surfaceColor = surface,
                    )
                    .border(0.5.dp, separatorColor().copy(alpha = 0.55f), radius)

                backdrop != null -> Modifier.glass(
                    backdrop = backdrop,
                    shape = GlassShape(18.dp),
                )

                else -> Modifier
            }
            val cardColor = if (softBlur || backdrop != null) {
                Color.Transparent
            } else {
                MiuixTheme.colorScheme.surfaceContainer.copy(
                    alpha = (surfaceAlpha ?: 0.72f).coerceIn(0.08f, 1f),
                )
            }

            MiuixCard(
                modifier = Modifier.fillMaxWidth().then(cardLayer),
                cornerRadius = 18.dp,
                insideMargin = PaddingValues(0.dp),
                colors = CardDefaults.defaultColors(color = cardColor),
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled && onClick != null) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 1100f),
        label = "settingRowPress",
    )
    val mod = Modifier
        .fillMaxWidth()
        .graphicsLayer {
            scaleX = pressScale
            scaleY = pressScale
        }
        .then(
            if (onClick != null) Modifier.clickable(
                enabled = enabled,
                indication = null,
                interactionSource = interactionSource,
                onClick = onClick,
            ) else Modifier,
        )
        .padding(horizontal = 16.dp, vertical = 13.dp)

    Row(
        modifier = mod,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (leading != null) {
            Box(
                modifier = Modifier.padding(end = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                leading()
            }
        }
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                title,
                color = if (enabled) textPrimary() else textSecondary(),
                fontSize = 16.sp,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    subtitle,
                    color = textSecondary(),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
            }
        }
        trailing()
    }
}

@Composable
fun SettingDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(start = 16.dp),
        thickness = 0.5.dp,
        color = separatorColor(),
    )
}

@Composable
fun LiquidPageTransition(
    page: LiquidPage,
    modifier: Modifier = Modifier,
    content: @Composable (LiquidPage) -> Unit,
) {
    AnimatedContent(
        targetState = page,
        modifier = modifier,
        transitionSpec = {
            val forward = targetState.ordinal >= initialState.ordinal
            val shift = 18
            (slideInHorizontally(
                animationSpec = spring(dampingRatio = 0.88f, stiffness = 620f),
                initialOffsetX = { if (forward) shift else -shift },
            ) + fadeIn(animationSpec = tween(durationMillis = 180))) togetherWith
                (slideOutHorizontally(
                    animationSpec = spring(dampingRatio = 1f, stiffness = 900f),
                    targetOffsetX = { if (forward) -shift else shift },
                ) + fadeOut(animationSpec = tween(durationMillis = 110)))
        },
        label = "liquidPage",
    ) { current ->

        content(current)
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = tween(durationMillis = 260),
        label = "statusPillColor",
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(animatedColor.copy(alpha = 0.12f))
            .border(0.5.dp, animatedColor.copy(alpha = 0.18f), RoundedCornerShape(20.dp))
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(50))
                .background(animatedColor),
        )
        Crossfade(
            targetState = text,
            animationSpec = tween(durationMillis = 200),
            label = "statusPillText",
        ) { label: String ->
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = animatedColor)
        }
    }
}

@Composable
fun SettingDropdownRow(
    title: String,
    subtitle: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
) {
    // Miuix renders the panel and its spring; this row only maps the value/label pairs
    // onto the index-based API it expects.
    val values = remember(options) { options.map { it.first } }
    val labels = remember(options) { options.map { it.second } }
    LiquidDropdownRow(
        label = title,
        subtitle = subtitle,
        options = labels,
        selectedIndex = values.indexOf(selected).coerceAtLeast(0),
        onSelected = { index -> onSelected(values[index]) },
    )
}