package com.mouya.LiquidFrame.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationBar

enum class LiquidPage {
    Home, Glass, Log, About
}

private data class DockTab(val page: LiquidPage, val icon: ImageVector, val label: String)

private val dockTabs = listOf(
    DockTab(LiquidPage.Home, Icons.Outlined.Home, "首页"),
    DockTab(LiquidPage.Glass, Icons.Outlined.Tune, "参数"),
    DockTab(LiquidPage.Log, Icons.Outlined.Description, "日志"),
    DockTab(LiquidPage.About, Icons.Outlined.Info, "关于"),
)

/**
 * The floating bottom dock. Rendering is delegated to Miuix's glass navigation bar:
 * it owns the backdrop sampling, the sliding indicator springs and the press
 * feedback, so a here-rolled capsule would only diverge from the HyperOS look.
 */
@Composable
fun GlassBottomBar(
    currentPage: LiquidPage,
    onPageSelected: (LiquidPage) -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassNavigationBar(
        items = dockTabs.map { tab ->
            GlassNavigationItem(icon = tab.icon, label = tab.label)
        },
        selectedIndex = dockTabs.indexOfFirst { it.page == currentPage }.coerceAtLeast(0),
        onSelect = { index -> onPageSelected(dockTabs[index].page) },
        backdrop = miuixGlassBackdrop(),
        modifier = modifier,
    )
}