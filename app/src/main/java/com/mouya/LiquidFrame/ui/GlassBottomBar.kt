package com.mouya.LiquidFrame.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassSegmentedTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.glass.GlassTabRowDefaults

val DockHostHeight = 72.dp
val DockContentClearance = 86.dp

enum class LiquidPage {
    Home, Glass, Capsule, Log, About
}

private data class DockTab(val page: LiquidPage, val icon: ImageVector, val label: String)

private val dockTabs = listOf(
    DockTab(LiquidPage.Home, Icons.Outlined.Home, "概览"),
    DockTab(LiquidPage.Glass, Icons.Outlined.Tune, "设置"),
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
    val dockPage = if (currentPage == LiquidPage.Capsule) LiquidPage.Glass else currentPage
    val selectedIndex = dockTabs.indexOfFirst { it.page == dockPage }.coerceAtLeast(0)
    val backdrop = miuixGlassBackdrop()

    if (backdrop != null) {
        GlassNavigationBar(
            items = glassDockItems,
            selectedIndex = selectedIndex,
            onSelect = { index -> onPageSelected(dockTabs[index].page) },
            backdrop = backdrop,
            modifier = modifier,
            defaultWindowInsetsPadding = false,
            alpha = 0.72f,
        )
    } else {
        NavigationBar(modifier = modifier) {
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

@Composable
fun GlassSettingsTabRow(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val backdrop = miuixGlassBackdrop()
    if (backdrop != null) {
        GlassSegmentedTabRow(
            tabs = listOf("材质", "胶囊"),
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = backdrop,
            modifier = modifier,
        )
    } else {
        GlassTabRow(
            tabs = listOf("材质", "胶囊"),
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            backdrop = null,
            modifier = modifier,
            height = GlassTabRowDefaults.NeutralHeight,
            colors = GlassTabRowDefaults.neutralColors(),
        )
    }
}
