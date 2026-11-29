package io.github.mifitness.bandspoof

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.libxposed.service.XposedService
import io.github.libxposed.service.XposedServiceHelper
import java.util.concurrent.atomic.AtomicBoolean

internal data class FrameworkChoice(val id: Int, val label: String, val usable: Boolean, val selected: Boolean)
internal data class FrameworkSnapshot(
    val values: SettingsValues = SettingsValues(false, "", ""),
    val available: Boolean = false,
    val status: String = "等待支持远程配置的 API 102 框架连接。",
    val choices: List<FrameworkChoice> = emptyList(),
)

/** Official service binding is process-wide; rotating Activity never overwrites the SDK listener. */
internal object FrameworkBridge {
    private const val MIRROR = "_api102_confirmed_mirror"
    private val initialized = AtomicBoolean()
    private val main = Handler(Looper.getMainLooper())
    private val sessions = linkedMapOf<XposedService, Session>()
    private var nextId = 0
    private var selected: Int? = null
    private var local: SharedPreferences? = null
    private var notice = ""
    var snapshot by mutableStateOf(FrameworkSnapshot())
        private set

    private class Session(
        val id: Int,
        val service: XposedService,
        val label: String,
        val prefs: SharedPreferences?,
        val writer: ConfirmedWrite = ConfirmedWrite(),
    ) {
        val usable: Boolean get() = prefs != null && writer.usable()
    }

    fun initialize(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        local = context.applicationContext.getSharedPreferences(ConfigContract.PREFERENCES, Context.MODE_PRIVATE)
        publish()
        XposedServiceHelper.registerListener(object : XposedServiceHelper.OnServiceListener {
            override fun onServiceBind(service: XposedService) {
                main.post { bind(service) }
            }
            override fun onServiceDied(service: XposedService) {
                main.post {
                    val removed = sessions.remove(service)
                    if (removed?.id == selected) selected = null
                    notice = "框架连接已断开；未保存的配置不会自动写入。"
                    chooseSoleSession()
                    publish()
                }
            }
        })
    }

    private fun bind(service: XposedService) {
        // Replayed same service object must not resurrect its optimistic cache after failed commit.
        if (sessions.containsKey(service)) return
        val id = ++nextId
        try {
            val api = service.apiVersion
            val label = "${service.frameworkName} ${service.frameworkVersion} · API $api"
            val remote = api >= 102 && (service.frameworkProperties and XposedService.PROP_CAP_REMOTE) != 0L
            val prefs: SharedPreferences? = if (remote) service.getRemotePreferences(ConfigContract.PREFERENCES) else null
            sessions[service] = Session(id, service, label, prefs)
            notice = if (remote) "" else "此框架未提供 API 102 远程配置能力，不能保存。"
        } catch (failure: Throwable) {
            sessions[service] = Session(id, service, "框架连接不可用", null)
            notice = "读取框架配置失败，请重新连接或重开设置应用。"
        }
        val usable = sessions.values.filter { it.usable }
        // Multiple framework bindings require an explicit choice; never write to all of them.
        if (usable.size > 1) selected = null else chooseSoleSession()
        publish()
    }

    private fun chooseSoleSession() {
        if (sessions.values.any { it.id == selected && it.usable }) return
        selected = sessions.values.filter { it.usable }.singleOrNull()?.id
    }

    fun select(id: Int) {
        if (sessions.values.none { it.id == id && it.usable }) return
        selected = id
        notice = "切换框架会保留当前未保存草稿；保存只写入所选框架。"
        publish()
    }

    private fun selectedSession(): Session? = sessions.values.firstOrNull { it.id == selected && it.usable }

    private fun mirror(): SettingsValues {
        val cache = local ?: return SettingsValues(false, "", "")
        return try {
            // Legacy source/target codes may be imported as an OFF draft, never auto-enabled remotely.
            SettingsValues(false, cache.getString(ConfigContract.SOURCE, "") ?: "",
                cache.getString(ConfigContract.TARGET, "") ?: "").normalized()
        } catch (ignored: Throwable) { SettingsValues(false, "", "") }
    }

    private fun read(session: Session?): SettingsValues {
        val fallback = mirror()
        val prefs = session?.prefs ?: return fallback
        return try {
            val remote = RemoteConfigSnapshot.read(prefs.all)
            if (remote.incomplete) {
                notice = "所选框架配置尚未完整确认；请补全机型并确认保存后再启用。"
            }
            val policy = remote.policy
            SettingsValues(policy.enabled, policy.sourceModel, policy.targetModel).normalized()
        } catch (failure: Throwable) {
            session.writer.commit { false }
            notice = "框架配置读取失败；该连接已隔离，请重新连接。"
            fallback
        }
    }

    private fun publish() {
        val session = selectedSession()
        val values = read(session)
        val available = session?.usable == true
        val choices = sessions.values.map { FrameworkChoice(it.id, it.label, it.usable, it.id == selected) }
        val status = when {
            notice.isNotEmpty() -> notice
            available -> "已连接 ${session!!.label}。配置由框架共享，保存需收到远程提交确认。"
            choices.count { it.usable } > 1 -> "检测到多个框架，请选择要写入配置的框架。"
            else -> "等待支持远程配置的 API 102 框架；请启用本模块并重开设置应用。"
        }
        snapshot = FrameworkSnapshot(values, available, status, choices)
    }

    fun save(values: SettingsValues): Boolean {
        val normalized = values.normalized()
        if (normalized.issue() != null) return false
        val session = selectedSession() ?: return false
        val prefs = session.prefs ?: return false
        val success = session.writer.commit {
            prefs.edit().putBoolean(ConfigContract.ENABLED, normalized.enabled)
                .putString(ConfigContract.SOURCE, normalized.source)
                .putString(ConfigContract.TARGET, normalized.target).commit()
        }
        return finish(session, success, normalized)
    }

    fun disable(): Boolean {
        val session = selectedSession() ?: return false
        val prefs = session.prefs ?: return false
        val values = read(session).copy(enabled = false)
        val success = session.writer.commit { prefs.edit().putBoolean(ConfigContract.ENABLED, false).commit() }
        return finish(session, success, values)
    }

    private fun finish(session: Session, success: Boolean, values: SettingsValues): Boolean {
        if (!success) {
            // commit() false is not proof the remote state is unchanged; the RPC may have lost its reply.
            // Do not use getAll()/read-back of the SDK's already-updated local map as confirmation.
            notice = "保存未获远程确认，该连接已隔离。请重新连接后核对配置；不要立即重启目标应用。"
            if (selected == session.id) selected = null
            publish()
            return false
        }
        try {
            local?.edit()?.putBoolean(MIRROR, true)?.putBoolean(ConfigContract.ENABLED, values.enabled)
                ?.putString(ConfigContract.SOURCE, values.source)?.putString(ConfigContract.TARGET, values.target)?.apply()
        } catch (ignored: Throwable) { /* Remote commit is already confirmed; mirror is only a local draft cache. */ }
        notice = ""
        publish()
        return true
    }
}
