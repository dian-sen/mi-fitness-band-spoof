package io.github.dian_sen.bandspoof

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeController

internal val PageWidth = 560.dp
internal val PageGutter = 16.dp

private enum class SaveFeedback(val text: String, val error: Boolean = false) {
    SAVED("已保存。强制停止并重开小米运动健康后生效。"),
    DISABLED("已停用。强制停止并重开小米运动健康后恢复原目录和安装流程。"),
    FAILED("保存未获框架确认，请查看连接提示；不要立即重启目标应用。", error = true),
}

@Composable
internal fun SettingsScreen(
    initial: SettingsValues,
    catalog: List<ModelCatalog.Entry>,
    shared: Boolean,
    frameworkStatus: String,
    frameworks: List<FrameworkChoice>,
    onSelectFramework: (Int) -> Unit,
    onSave: (SettingsValues) -> Boolean,
    onDisable: () -> Boolean,
) {
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    val homeScroll = rememberScrollState()
    var saved by remember { mutableStateOf(initial.normalized()) }
    var enabled by rememberSaveable { mutableStateOf(initial.enabled) }
    var source by rememberSaveable { mutableStateOf(initial.source) }
    var target by rememberSaveable { mutableStateOf(initial.target) }
    var editor by rememberSaveable { mutableStateOf<ModelField?>(null) }
    var issue by rememberSaveable { mutableStateOf<SettingsIssue?>(null) }
    var feedback by rememberSaveable { mutableStateOf<SaveFeedback?>(null) }
    val draft = SettingsValues(enabled, source, target).normalized()
    androidx.compose.runtime.LaunchedEffect(initial) {
        val clean = SettingsValues(enabled, source, target).normalized() == saved
        saved = initial.normalized()
        if (clean) {
            enabled = initial.enabled
            source = initial.source
            target = initial.target
        }
    }
    val catalogByCode = remember(catalog) { catalog.associateBy { it.model } }

    fun clearFeedback() {
        issue = null
        feedback = null
    }

    COUITheme(controller = controller) {
        val activeEditor = editor
        if (activeEditor != null) {
            key(activeEditor) {
                ModelPickerScreen(
                    field = activeEditor,
                    current = if (activeEditor == ModelField.SOURCE) source else target,
                    catalog = catalog,
                    onClose = { editor = null },
                    onSelect = { code ->
                        if (activeEditor == ModelField.SOURCE) source = code else target = code
                        editor = null
                        clearFeedback()
                    },
                )
            }
        } else {
            val scrollBehavior = COUIScrollBehavior()
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    TopAppBar(
                        title = "表盘机型",
                        subtitle = "小米运动健康",
                        scrollBehavior = scrollBehavior,
                    )
                },
                bottomBar = {
                    SettingsActions(
                        shared = shared,
                        message = issue?.message ?: feedback?.text,
                        isError = issue != null || feedback?.error == true,
                        onSave = {
                            feedback = null
                            issue = draft.issue()
                            if (issue == null) {
                                if (onSave(draft)) {
                                    saved = draft
                                    source = draft.source
                                    target = draft.target
                                    feedback = SaveFeedback.SAVED
                                } else {
                                    feedback = SaveFeedback.FAILED
                                }
                            }
                        },
                        onDisable = {
                            issue = null
                            if (onDisable()) {
                                saved = saved.copy(enabled = false)
                                enabled = false
                                feedback = SaveFeedback.DISABLED
                            } else {
                                feedback = SaveFeedback.FAILED
                            }
                        },
                    )
                },
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize()
                        .padding(padding)
                        .consumeWindowInsets(padding)
                        .nestedScroll(scrollBehavior.nestedScrollConnection)
                        .verticalScroll(homeScroll),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(Modifier.widthIn(max = PageWidth).fillMaxWidth().padding(horizontal = PageGutter)) {
                        SectionTitle("自适配测试版 · ${BuildConfig.VERSION_NAME}")
                        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
                            Text("按能力检测兼容性", style = COUITheme.textStyles.bodyM)
                            SupportText(
                                text = "新版本号不会单独停用模块；各入口须通过签名或完整脚本指纹核验，安装保护完整就绪后才启用伪装。不保证任意未来版本兼容。诊断不记录链接、账号、型号值、签名或正文。请勿清除健康数据或解除安装阻断。",
                                modifier = Modifier.padding(top = 7.dp),
                            )
                        }
                        SectionTitle("框架连接")
                        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
                            Text("LSPosed API 102", style = COUITheme.textStyles.bodyM)
                            SupportText(frameworkStatus, Modifier.padding(top = 5.dp))
                            if (frameworks.size > 1) {
                                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                                frameworks.forEach { framework ->
                                    TextButton(
                                        text = (if (framework.selected) "✓ " else "") + framework.label,
                                        onClick = { onSelectFramework(framework.id) },
                                        enabled = framework.usable,
                                        modifier = Modifier.fillMaxWidth(),
                                        maxLines = 2,
                                    )
                                }
                            }
                            SupportText(
                                "只写入所选框架；本地草稿不是框架已保存或 Hook 已生效的证明。",
                                Modifier.padding(top = 7.dp),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            SectionTitle("运行模式", Modifier.weight(1f))
                            SettingsBadge(shared, draft != saved, saved.enabled, saved.downloadOnly)
                        }
                        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
                            SwitchPreference(
                                title = "启用表盘工具",
                                summary = if (draft.downloadOnly) "同机型：仅下载资源，不更改目录"
                                    else "不同机型：替换目录与详情，同时启用仅下载保护",
                                checked = enabled,
                                enabled = shared,
                                onCheckedChange = { enabled = it; clearFeedback() },
                                startAction = { WatchBadge() },
                            )
                            if (!shared) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                SupportText(
                                    text = "未确认 API 102 框架连接，不能保存或启用。请在支持该 API 的框架中启用模块，只勾选小米运动健康，再重开本设置应用。",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                )
                            }
                        }

                        SectionTitle("选择机型", Modifier.padding(top = 14.dp))
                        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
                            CardListGroup {
                                item {
                                    ModelRow(ModelField.SOURCE, source, catalogByCode[source.normalizeModel()]) {
                                        editor = ModelField.SOURCE
                                    }
                                }
                                item {
                                    ModelRow(ModelField.TARGET, target, catalogByCode[target.normalizeModel()]) {
                                        editor = ModelField.TARGET
                                    }
                                }
                            }
                        }
                        SupportText(
                            text = if (catalog.isEmpty()) "预置机型加载失败，仍可手动输入已核对的型号代码。"
                            else "${catalog.size} 个离线预置 · 支持按系列、名称、地区或代码查找",
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 9.dp),
                        )

                        SectionTitle("表盘下载保护", Modifier.padding(top = 14.dp))
                        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
                            Text(text = "仅下载资源，不写入手环", style = COUITheme.textStyles.bodyM)
                            SupportText(
                                text = "相同机型：不改目录，只保留安装阻断与资源保存。不同机型：目录和详情使用目标机型，同时保持仅下载保护。下载与试用仍由原应用核验资格。",
                                modifier = Modifier.padding(top = 5.dp),
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                            SupportText(
                                text = "保护入口未核验通过时不会启用伪装。资源导出到 Download/MiFitness-DownloadOnly；导出失败时副本留在小米运动健康私有目录，请勿清理其应用数据。停用并重开后恢复原流程。",
                            )
                        }

                        SectionTitle("兼容性与使用", Modifier.padding(top = 14.dp))
                        Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
                            Text(
                                text = "小米运动健康 ${ConfigContract.SUPPORTED_VERSION}",
                                style = COUITheme.textStyles.bodyM,
                            )
                            SupportText(
                                text = "需要 Android 8.1 及以上、真正支持 Modern API 102 的 LSPosed 框架及远程配置服务。保存确认后须强制停止并重开小米运动健康；配置标记不是实际保护成功证明。按入口能力独立核验，无法确认的能力会跳过；目录与试用仍受原有地区、固件、设备能力和授权规则约束。",
                                modifier = Modifier.padding(top = 5.dp),
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                            Text(text = "不要跨硬件安装表盘", style = COUITheme.textStyles.bodyM)
                            SupportText(
                                text = "模块不转换表盘格式。仅下载不代表跨机型兼容；不要使用其他工具把不同硬件的表盘写入手环。",
                                modifier = Modifier.padding(top = 5.dp),
                            )
                        }
                        SupportText(
                            text = "模块 ${BuildConfig.VERSION_NAME} · COUI 界面",
                            modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    SmallTitle(
        text = text,
        modifier = modifier.semantics { heading() },
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 5.dp),
    )
}

@Composable
internal fun SupportText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = COUITheme.colorScheme.labelSecondary,
        style = COUITheme.textStyles.bodyS,
    )
}

@Composable
private fun ModelRow(field: ModelField, code: String, item: ModelCatalog.Entry?, onClick: () -> Unit) {
    ArrowPreference(
        title = field.title,
        summary = when {
            code.isBlank() -> field.emptyLabel
            item != null -> "${item.label}\n${item.model}"
            else -> "手动输入 · $code"
        },
        onClick = onClick,
    )
}

@Composable
private fun WatchBadge() {
    val colors = COUITheme.colorScheme
    Box(
        modifier = Modifier.padding(end = 8.dp).size(38.dp)
            .background(colors.primary.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ic_watch), null, Modifier.size(22.dp), tint = colors.primary)
    }
}

@Composable
private fun SettingsBadge(shared: Boolean, dirty: Boolean, enabled: Boolean, downloadOnly: Boolean) {
    val colors = COUITheme.colorScheme
    val text = when {
        !shared -> "不可保存"
        dirty -> "有未保存修改"
        enabled && downloadOnly -> "配置：仅下载"
        enabled -> "配置：机型替换"
        else -> "配置已停用"
    }
    val accent = when {
        !shared -> colors.error
        dirty || enabled -> colors.primaryText
        else -> colors.labelSecondary
    }
    Text(
        text = text,
        modifier = Modifier.background(accent.copy(alpha = 0.10f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = accent,
        style = COUITheme.textStyles.bodyXS,
    )
}

@Composable
private fun SettingsActions(
    shared: Boolean,
    message: String?,
    isError: Boolean,
    onSave: () -> Unit,
    onDisable: () -> Unit,
) {
    val colors = COUITheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().background(colors.backgroundWithCard)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.displayCutout)
                .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider()
        Column(
            modifier = Modifier.widthIn(max = PageWidth).fillMaxWidth()
                .padding(horizontal = PageGutter, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (message != null) {
                Text(
                    text = message,
                    modifier = Modifier.padding(horizontal = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    color = if (isError) colors.error else colors.labelSecondary,
                    style = COUITheme.textStyles.bodyS,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(
                    text = "停用并保存", enabled = shared, onClick = onDisable,
                    modifier = Modifier.weight(1f), minWidth = 0.dp, minHeight = 48.dp, maxLines = 2,
                )
                TextButton(
                    text = "保存设置", enabled = shared, onClick = onSave,
                    modifier = Modifier.weight(1.25f), minWidth = 0.dp, minHeight = 48.dp, maxLines = 2,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}
