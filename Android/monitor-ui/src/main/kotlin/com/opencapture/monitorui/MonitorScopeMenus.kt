package com.opencapture.monitorui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opencapture.monitorui.settings.MonitorSettingsInlineRow
import com.opencapture.monitorui.settings.MonitorSettingsPercentSlider
import com.opencapture.monitorui.settings.MonitorSettingsChoices
import com.opencapture.monitorui.settings.MonitorSettingsSwitchInlineRow

@Composable
fun <Mode> MonitorScopeTraceMenu(
    modes: List<Mode>, mode: Mode, onMode: (Mode) -> Unit, title: (Mode) -> String,
    brightness: Int, onBrightness: (Int) -> Unit, guides: MonitorScopeGuides,
    onGuides: (MonitorScopeGuides) -> Unit, supportsCalibratedReferences: Boolean = true,
) {
    MonitorOptionGroup {
        MonitorSettingsInlineRow("模式", showTopDivider = false) {
            MonitorSettingsChoices(modes, mode, compact = false, accentSelection = true,
                title = title, onSelect = onMode)
        }
        MonitorSettingsInlineRow("亮度", help = "在明亮环境中提高轨迹亮度。", stacked = true) {
            MonitorSettingsPercentSlider(brightness, 0..200, onBrightness)
        }
    }
    Spacer(Modifier.height(11.dp))
    if (!supportsCalibratedReferences) {
        Text("显示编码百分比；当前信号源没有校准数据。", color = MonitorPalette.faint)
        return
    }
    Text("参考线", modifier = Modifier.padding(start = 12.dp, bottom = 5.dp),
        style = MonitorTypography.text(7.5f, FontWeight.Medium).copy(letterSpacing = 1.sp), color = MonitorPalette.faint)
    MonitorOptionGroup {
        MonitorSettingsSwitchInlineRow("高光安全线", isOn = guides.clip, showTopDivider = false) {
            onGuides(guides.copy(clip = !guides.clip))
        }
        MonitorSettingsSwitchInlineRow("暗部安全线", isOn = guides.crush) {
            onGuides(guides.copy(crush = !guides.crush))
        }
        MonitorSettingsSwitchInlineRow("中灰线", isOn = guides.middle) {
            onGuides(guides.copy(middle = !guides.middle))
        }
    }
}

@Composable
fun MonitorVectorscopeMenu(zoom: MonitorVectorscopeZoom, onZoom: (MonitorVectorscopeZoom) -> Unit,
    brightness: Int, onBrightness: (Int) -> Unit) {
    MonitorSettingsInlineRow("轨迹缩放", help = "仅放大色度轨迹，刻度网格保持原比例。",
        showTopDivider = false, stacked = true) {
        MonitorSettingsChoices(MonitorVectorscopeZoom.entries, zoom, accentSelection = true,
            title = { it.label }, onSelect = onZoom)
    }
    MonitorSettingsInlineRow("亮度", help = "难以看清色度图时，提高轨迹亮度。", stacked = true) {
        MonitorSettingsPercentSlider(brightness, 0..200, onBrightness)
    }
}
