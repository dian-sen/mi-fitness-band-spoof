package io.github.mifitness.bandspoof

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardListGroup
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TextFieldMode
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.MarkPreference
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
internal fun ModelPickerScreen(
    field: ModelField,
    current: String,
    catalog: List<ModelCatalog.Entry>,
    onClose: () -> Unit,
    onSelect: (String) -> Unit,
) {
    val families = remember(catalog) { catalog.groupBy { it.family } }
    val focusManager = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    var family by rememberSaveable { mutableStateOf<String?>(null) }
    var manual by rememberSaveable { mutableStateOf(false) }
    var input by rememberSaveable { mutableStateOf(current) }
    val scroll = rememberScrollState()
    val activeFamily = family
    val searching = query.isNotBlank()
    val matches = remember(catalog, query) { filterModels(catalog, query) }

    fun goBack() {
        focusManager.clearFocus()
        when {
            manual -> manual = false
            activeFamily != null -> family = null
            searching -> query = ""
            else -> onClose()
        }
    }

    fun useModel(code: String) {
        focusManager.clearFocus()
        onSelect(code)
    }

    BackHandler { goBack() }
    // Internal page transitions should reveal the header, while rotation retains the current view.
    var previousPage by rememberSaveable { mutableStateOf("series") }
    val page = when {
        manual -> "manual"
        activeFamily != null -> "family:$activeFamily"
        searching -> "search"
        else -> "series"
    }
    LaunchedEffect(page) {
        if (previousPage != page) {
            scroll.scrollTo(0)
            previousPage = page
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            SmallTopAppBar(
                title = when {
                    manual -> "手动输入"
                    activeFamily != null -> "选择版本"
                    else -> "选择机型"
                },
                subtitle = field.title,
                navigationIcon = {
                    IconButton(onClick = ::goBack, minWidth = 48.dp, minHeight = 48.dp) {
                        Icon(painterResource(R.drawable.ic_back), "返回", Modifier.size(24.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = PageWidth).fillMaxWidth()
                    .padding(horizontal = PageGutter, vertical = 12.dp),
            ) {
                when {
                    manual -> ManualModelEditor(input, current, { input = it }, ::useModel)
                    activeFamily != null -> {
                        SectionTitle(activeFamily)
                        CatalogResults(families[activeFamily].orEmpty(), current, ::useModel)
                    }
                    else -> {
                        if (catalog.isNotEmpty()) {
                            TextField(
                                value = query,
                                onValueChange = { query = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = "搜索机型、地区或代码",
                                backgroundMode = TextFieldMode.Rectangle,
                                maxCount = 96,
                                showClearButton = true,
                                singleLine = true,
                                leadingIcon = { Icon(painterResource(R.drawable.ic_search), null, Modifier.size(20.dp)) },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            )
                        }
                        Card(
                            Modifier.fillMaxWidth().padding(top = if (catalog.isEmpty()) 0.dp else 12.dp),
                            insideMargin = PaddingValues(0.dp),
                        ) {
                            ArrowPreference(
                                title = "手动输入型号代码",
                                summary = "适用于未收录的机型，也可清空当前选择",
                                onClick = {
                                    focusManager.clearFocus()
                                    input = current
                                    manual = true
                                },
                            )
                        }
                        if (catalog.isEmpty()) {
                            EmptyResults("离线目录不可用", "仍可手动输入已核对的型号代码。")
                        } else if (searching) {
                            SectionTitle("搜索结果 · ${matches.size} 项", Modifier.padding(top = 12.dp))
                            if (matches.isEmpty()) {
                                EmptyResults("没有匹配的机型", "换个关键词，或手动输入已知代码。")
                            } else {
                                CatalogResults(matches, current, ::useModel)
                            }
                        } else {
                            SectionTitle("按系列浏览", Modifier.padding(top = 12.dp))
                            Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
                                CardListGroup {
                                    families.forEach { (name, variants) ->
                                        item(key = name) {
                                            val chosen = variants.firstOrNull { it.model == current }
                                            ArrowPreference(
                                                title = name,
                                                summary = chosen?.let { "已选：${it.label}" } ?: "${variants.size} 个版本",
                                                onClick = {
                                                    focusManager.clearFocus()
                                                    family = name
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                            SupportText(
                                "国行、NFC 和国际版可能使用不同的型号代码。",
                                Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogResults(
    items: List<ModelCatalog.Entry>,
    current: String,
    onSelect: (String) -> Unit,
) {
    Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(0.dp)) {
        CardListGroup {
            items.forEach { item ->
                item(key = item.model) {
                    val checked = item.model == current
                    MarkPreference(
                        title = item.label,
                        summary = if (item.watchfaceConfirmed) item.model else item.model + "\n固件仓库预设 · 表盘能力未确认",
                        checked = checked,
                        modifier = Modifier.semantics { role = Role.RadioButton; selected = checked },
                        onClick = { onSelect(item.model) },
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyResults(title: String, summary: String) {
    Card(Modifier.fillMaxWidth().padding(top = 8.dp), insideMargin = PaddingValues(16.dp)) {
        Text(text = title, style = COUITheme.textStyles.bodyM)
        SupportText(summary, Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun ManualModelEditor(
    input: String,
    current: String,
    onInput: (String) -> Unit,
    onSelect: (String) -> Unit,
) {
    val normalized = input.normalizeModel()
    val valid = ModelPolicy.isValidToken(normalized)
    val invalid = normalized.isNotEmpty() && !valid
    val hint = "以英文字母或数字开头，可包含 . _ -，最多 96 个字符。"
    SectionTitle("型号代码")
    Card(Modifier.fillMaxWidth(), insideMargin = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            TextField(
                value = input,
                onValueChange = onInput,
                modifier = Modifier.fillMaxWidth().semantics { if (invalid) error(hint) },
                backgroundMode = TextFieldMode.Rectangle,
                label = "例如 miwear.watch.n67cn",
                maxCount = 96,
                showClearButton = true,
                singleLine = true,
                isError = invalid,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (valid) onSelect(normalized) }),
            )
            Text(
                text = hint,
                color = if (invalid) COUITheme.colorScheme.error else COUITheme.colorScheme.labelSecondary,
                style = COUITheme.textStyles.bodyS,
            )
            TextButton(
                text = "使用此代码",
                enabled = valid,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColorsPrimary(),
                onClick = { onSelect(normalized) },
            )
            if (current.isNotEmpty()) {
                TextButton(
                    text = "清空选择",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onSelect("") },
                )
            }
        }
    }
    SupportText("返回设置页后，点「保存设置」才会写入配置。", Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
}
