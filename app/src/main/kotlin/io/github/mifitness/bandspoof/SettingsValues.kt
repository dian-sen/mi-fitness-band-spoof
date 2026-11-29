package io.github.mifitness.bandspoof

internal enum class ModelField(val title: String, val emptyLabel: String) {
    SOURCE("真实设备机型", "选择你正在使用的机型"),
    TARGET("商店显示机型", "选择想在表盘商店查看的机型"),
}

internal enum class SettingsIssue(val message: String) {
    SOURCE("请选择真实设备机型，或输入有效的型号代码。"),
    TARGET("请选择商店显示机型，或输入有效的型号代码。"),
    // Retained only to decode saved activity state from 0.6.2; never returned by issue().
    SAME_MODEL("同机型可直接使用仅下载模式。"),
}

internal data class SettingsValues(val enabled: Boolean, val source: String, val target: String) {
    fun normalized() = copy(source = source.normalizeModel(), target = target.normalizeModel())

    val downloadOnly: Boolean
        get() = enabled && source == target && ModelPolicy.isValidToken(source)

    // Call on normalized values. Disabled configurations may keep empty fields.
    fun issue(): SettingsIssue? = when {
        !enabled -> null
        !ModelPolicy.isValidToken(source) -> SettingsIssue.SOURCE
        !ModelPolicy.isValidToken(target) -> SettingsIssue.TARGET
        else -> null
    }
}

// Match Java String.trim() from the original settings screen.
internal fun String.normalizeModel() = trim { it <= ' ' }

internal fun filterModels(entries: List<ModelCatalog.Entry>, query: String): List<ModelCatalog.Entry> {
    val terms = query.splitToSequence(Regex("[\\s\\u3000]+"))
        .filter(String::isNotBlank).toList()
    if (terms.isEmpty()) return entries
    return entries.filter { entry ->
        val label = entry.label.filterNot(Char::isWhitespace)
        val family = entry.family.filterNot(Char::isWhitespace)
        terms.all { term ->
            label.contains(term, ignoreCase = true) || family.contains(term, ignoreCase = true) ||
                entry.model.contains(term, ignoreCase = true)
        }
    }
}
