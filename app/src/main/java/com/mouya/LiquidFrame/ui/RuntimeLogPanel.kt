package com.mouya.LiquidFrame.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mouya.LiquidFrame.LFLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.overlay.OverlayDialog

@Composable
fun RuntimeLogPanel() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val logScroll = rememberScrollState()
    var logText by remember { mutableStateOf<List<String>>(emptyList()) }
    var refreshId by remember { mutableIntStateOf(0) }
    var logFilter by remember { mutableStateOf("ALL") }
    var clearDialog by remember { mutableStateOf(false) }

    fun isError(line: String) =
        line.contains("ERROR", ignoreCase = true) || line.contains("E/LiquidFrame")

    fun isWarning(line: String) =
        line.contains("WARN", ignoreCase = true) || line.contains("W/LiquidFrame")

    fun isInfo(line: String) =
        line.contains("INFO", ignoreCase = true) || line.contains("I/LiquidFrame")

    val counts = remember(logText) {
        mapOf(
            "ALL" to logText.size,
            "INFO" to logText.count(::isInfo),
            "WARN" to logText.count(::isWarning),
            "ERROR" to logText.count(::isError),
        )
    }
    val visible = remember(logText, logFilter) {
        when (logFilter) {
            "INFO" -> logText.filter(::isInfo)
            "WARN" -> logText.filter(::isWarning)
            "ERROR" -> logText.filter(::isError)
            else -> logText
        }
    }

    LaunchedEffect(refreshId) {
        while (true) {
            logText = withContext(Dispatchers.IO) { LFLogger.readTail(200) }
            delay(3_000)
        }
    }

    OverlayDialog(
        show = clearDialog,
        title = "清空运行日志？",
        summary = "清空当前日志缓存，不会更改模块配置或自定义预设。",
        onDismissRequest = { clearDialog = false },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MiuixTextButton(text = "取消", onClick = { clearDialog = false }, modifier = Modifier.weight(1f))
            MiuixTextButton(
                text = "清空日志",
                onClick = {
                    scope.launch {
                        val cleared = runCatching {
                            withContext(Dispatchers.IO) { LFLogger.clear() }
                        }.isSuccess
                        if (cleared) {
                            logText = emptyList()
                            refreshId++
                        }
                        Toast.makeText(
                            context,
                            if (cleared) "日志已清空" else "清空失败，请重试",
                            Toast.LENGTH_SHORT,
                        ).show()
                        clearDialog = false
                    }
                },
                modifier = Modifier.weight(1f),
                colors = MiuixButtonDefaults.textButtonColors(textColor = LiquidColors.error),
            )
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("最近记录", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textPrimary())
                Text("自动更新 · logcat -s LiquidFrame", fontSize = 11.sp, color = textSecondary())
            }
            MiuixTextButton(text = "刷新", onClick = { refreshId++ })
        }

        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("ALL" to "全部", "INFO" to "信息", "WARN" to "警告", "ERROR" to "错误").forEach { (key, label) ->
                LogFilterChip(
                    label = label,
                    count = counts[key] ?: 0,
                    selected = logFilter == key,
                    tint = when (key) {
                        "WARN" -> LiquidColors.warning
                        "ERROR" -> LiquidColors.error
                        else -> LiquidColors.blue
                    },
                    modifier = Modifier.weight(1f),
                    onClick = { logFilter = key },
                )
            }
        }

        GlassCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp, max = 220.dp)
                    .verticalScroll(logScroll)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (logText.isEmpty()) {
                    Text("等待日志…启动相机并触发一次拍摄后，这里会显示模块运行记录。", fontSize = 13.sp, color = textSecondary())
                } else if (visible.isEmpty()) {
                    Text("当前级别没有日志", fontSize = 13.sp, color = textSecondary())
                } else {
                    visible.forEach { line ->
                        Text(
                            line,
                            fontSize = 11.sp,
                            color = when {
                                isError(line) -> LiquidColors.error
                                isWarning(line) -> LiquidColors.warning
                                isInfo(line) -> LiquidColors.blue
                                else -> textSecondary()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MiuixTextButton(
                text = "复制",
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(
                        ClipData.newPlainText("LiquidFrame Log", visible.takeLast(500).joinToString("\n")),
                    )
                    Toast.makeText(context, "日志已复制", Toast.LENGTH_SHORT).show()
                },
            )
            MiuixTextButton(
                text = "清空",
                onClick = { clearDialog = true },
                colors = MiuixButtonDefaults.textButtonColors(textColor = LiquidColors.error),
            )
        }
    }
}
