package com.opencapture.monitorui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.opencapture.monitorui.MonitorPalette

/** The host supplies cache scope, current IO state and actions. */
@Composable
public fun MonitorCacheSettings(
    cacheOriginals: Boolean? = null, sizeLabel: String, clearing: Boolean = false,
    cacheHelp: String = "", scopeHelp: String, clearHelp: String,
    onCacheOriginals: ((Boolean) -> Unit)? = null, clear: () -> Unit, feedback: () -> Unit = {},
) {
    MonitorSettingsRowCard {
        if (cacheOriginals != null && onCacheOriginals != null) {
            MonitorSettingsSwitchInlineRow(
                title = "全分辨率缓存", help = cacheHelp,
                showTopDivider = false, isOn = cacheOriginals,
            ) { feedback(); onCacheOriginals(!cacheOriginals) }
        }
        MonitorSettingsInlineRow("本地媒体缓存", scopeHelp,
            showTopDivider = cacheOriginals != null && onCacheOriginals != null) {
            MonitorSettingsValueText(sizeLabel)
        }
        MonitorSettingsInlineRow("清空缓存", clearHelp) {
            if (clearing) MonitorSettingsValueText("正在清理…")
            else MonitorSettingsTextAction("清空", color = MonitorPalette.recording, onClick = clear)
        }
    }
}

/** App identity and protocol descriptions are supplied as content. */
@Composable
public fun MonitorAppInformationSettings(
    theme: String, protocolName: String, version: String,
    themeHelp: String, protocolHelp: String, versionHelp: String,
) {
    MonitorSettingsRowCard(title = "应用信息") {
        MonitorSettingsInlineRow("主题", themeHelp, showTopDivider = false) { MonitorSettingsValueText(theme) }
        MonitorSettingsInlineRow("协议实现", protocolHelp) { MonitorSettingsValueText(protocolName) }
        MonitorSettingsInlineRow("应用版本", versionHelp) { MonitorSettingsValueText(version) }
    }
}

/** App-owned document and external navigation actions. */
@Composable
public fun MonitorProjectLegalSettings(
    sourceHelp: String, termsHelp: String,
    source: () -> Unit, privacy: () -> Unit, terms: () -> Unit,
    licenses: (() -> Unit)? = null, notice: (() -> Unit)? = null,
) {
    MonitorSettingsRowCard(title = "项目与法律") {
        MonitorSettingsInlineRow("源代码", sourceHelp, showTopDivider = false) {
            MonitorSettingsActionPill("打开", onClick = source,
                modifier = Modifier.semantics { contentDescription = "打开源代码" })
        }
        MonitorSettingsInlineRow("隐私", "本应用在此手机上保存的内容。") {
            MonitorSettingsActionPill("打开", onClick = privacy,
                modifier = Modifier.semantics { contentDescription = "打开隐私政策" })
        }
        MonitorSettingsInlineRow("条款", termsHelp) {
            MonitorSettingsActionPill("打开", onClick = terms,
                modifier = Modifier.semantics { contentDescription = "打开使用条款" })
        }
        licenses?.let { action ->
            MonitorSettingsInlineRow("许可证", "Apache 2.0 与第三方声明。") {
                MonitorSettingsActionPill("打开", onClick = action,
                    modifier = Modifier.semantics { contentDescription = "打开许可证" })
            }
        }
        notice?.let { action ->
            MonitorSettingsInlineRow("版权声明", "随应用发布的版权归属说明。") {
                MonitorSettingsActionPill("打开", onClick = action,
                    modifier = Modifier.semantics { contentDescription = "打开版权声明" })
            }
        }
    }
}
