package com.mouya.LiquidFrame.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationBar

enum class LiquidPage {
    Home, Glass, Capsule, Log, About
}

private data class DockTab(val page: LiquidPage, val icon: ImageVector, val label: String)

private val dockTabs = listOf(
    DockTab(LiquidPage.Home, Icons.Outlined.Home, "概览"),
    DockTab(LiquidPage.Glass, Icons.Outlined.Tune, "材质"),
    DockTab(LiquidPage.Capsule, Icons.Outlined.CameraAlt, "胶囊"),
    DockTab(LiquidPage.Log, Icons.Outlined.Description, "日志"),
    DockTab(LiquidPage.About, Icons.Outlined.Info, "关于"),
)
private val glassDockItems = dockTabs.map { tab ->
    GlassNavigationItem(icon = tab.icon, label = tab.label)
}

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
    val selectedIndex = dockTabs.indexOfFirst { it.page == currentPage }.coerceAtLeast(0)
    val backdrop = miuixGlassBackdrop()

    if (backdrop != null) {
        GlassNavigationBar(
            items = glassDockItems,
            selectedIndex = selectedIndex,
            onSelect = { index -> onPageSelected(dockTabs[index].page) },
            backdrop = backdrop,
            modifier = modifier,
        )
    } else {
        NavigationBar(
            modifier = modifier.windowInsetsPadding(
                WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
            ),
        ) {
            dockTabs.forEachIndexed { index, tab ->
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { onPageSelected(tab.page) },
                    icon = tab.icon,
                    label = tab.label,
                )
            }
        }
    }
}