package com.opencapture.opencine.appkit

import androidx.compose.runtime.Composable
import com.opencapture.monitorui.MonitorAssistTool
import com.opencapture.monitorui.settings.MonitorDisplaySectionStyle
import com.opencapture.monitorui.settings.MonitorDisplaySections
import com.opencapture.monitorui.settings.MonitorDisplayToggle
import com.opencapture.monitorui.settings.MonitorDisplaySection as DisplaySection

/** Common display composition over existing, app-namespaced preference values, one section per
 * DISP mode the source offers. */
@Composable
public fun MonitorOperatorDisplaySections(
    modes: List<MonitorDisplayMode>,
    chrome: (MonitorDisplayMode) -> MonitorDisplayChrome,
    assist: MonitorAssistState,
    onChange: (MonitorDisplayMode, MonitorDisplayChrome) -> Unit,
    available: Set<MonitorDisplaySection> = MonitorDisplaySection.entries.toSet(),
    pinnable: Set<MonitorAssistTool> = MonitorAssistTool.cleanPinCases.toSet(),
    onPinsChanged: ((Set<MonitorAssistTool>) -> Unit)? = null,
    edit: ((MonitorDisplayMode) -> Unit)? = null,
    feedback: () -> Unit = {},
): Unit {
    val order = listOf(MonitorDisplaySection.STATUS_BAR, MonitorDisplaySection.TOOL_BAR,
        MonitorDisplaySection.CAMERA_VALUES, MonitorDisplaySection.LOCK_BUTTON, MonitorDisplaySection.BATTERIES,
        MonitorDisplaySection.REC_READOUT, MonitorDisplaySection.TIMECODE, MonitorDisplaySection.FORMAT,
        MonitorDisplaySection.CODEC, MonitorDisplaySection.COLOR, MonitorDisplaySection.STORAGE, MonitorDisplaySection.FPS,
        MonitorDisplaySection.RAIL_RECORD, MonitorDisplaySection.RAIL_MEDIA, MonitorDisplaySection.RAIL_SETTINGS,
        MonitorDisplaySection.ZOOM_CHIP, MonitorDisplaySection.GIMBAL_STICK, MonitorDisplaySection.FOCUS_BOX)
    MonitorDisplaySections(modes.map { mode ->
        val value = chrome(mode)
        DisplaySection(id = mode.name, title = mode.settingsTitle, caption = mode.settingsCaption,
            reset = {
                feedback()
                onChange(mode, MonitorDisplayChrome.defaults(mode))
            }, editHint = "直接在监看画面上排列状态栏、读数和工具。",
            edit = edit?.let { action -> { action(mode) } },
            unavailableEditHelp = "连接相机后才能在此排列监看界面。",
            visibility = order.filter { it in available && MonitorDisplayChrome.isConfigurable(it, mode) }.map { section ->
                MonitorDisplayToggle(id = mode.name + "." + section.name,
                    title = if (section == MonitorDisplaySection.FOCUS_BOX) "自动对焦框" else section.title,
                    isOn = value.isVisible(section), help = displayHelp(section)) {
                    feedback(); onChange(mode, value.toggling(section))
                }
            }, pinsTitle = "在纯净视图中保留的监看辅助",
            pins = if (mode != MonitorDisplayMode.CLEAN) emptyList() else MonitorAssistTool.cleanPinCases.filter { it in pinnable }.map { tool ->
                MonitorDisplayToggle(id = "clean.pin." + tool.name, title = tool.title,
                    isOn = tool in assist.pinned, accessibilityLabel = "在纯净视图中保留${tool.title}") {
                    feedback()
                    if (onPinsChanged == null) assist.togglePin(tool)
                    else {
                        val next = if (tool in assist.pinned) assist.pinned - tool else assist.pinned + tool
                        assist.pinned = next; onPinsChanged(next)
                    }
                }
            }, style = MonitorDisplaySectionStyle.CONTROLS)
    })
}

private fun displayHelp(section: MonitorDisplaySection): String = when (section) {
    MonitorDisplaySection.STATUS_BAR -> "画面顶部的录制状态、时码、格式和帧率。"
    MonitorDisplaySection.TOOL_BAR -> "画面下方的监看辅助栏。"
    MonitorDisplaySection.CAMERA_VALUES -> "ISO、快门、白平衡以及拍摄参数栏的其他内容。"
    MonitorDisplaySection.LOCK_BUTTON -> "侧边栏锁定按钮；界面锁定时仍会重新挂载。"
    MonitorDisplaySection.BATTERIES -> "手机和相机电池状态。"
    MonitorDisplaySection.REC_READOUT -> "状态栏中的待机/录制标志。"
    MonitorDisplaySection.TIMECODE -> "状态栏中的运行时码。"
    MonitorDisplaySection.FORMAT -> "录制分辨率和帧率。"
    MonitorDisplaySection.CODEC -> "状态栏中的录制编码标志。"
    MonitorDisplaySection.COLOR -> "状态栏中的色彩模式标志。"
    MonitorDisplaySection.STORAGE -> "状态栏中的剩余可录制时间。"
    MonitorDisplaySection.FPS -> "实时画面帧率和链路信号条。"
    MonitorDisplaySection.RAIL_RECORD -> "侧边栏录制灯，录制过程中始终可用。"
    MonitorDisplaySection.RAIL_MEDIA -> "侧边栏媒体库按钮。"
    MonitorDisplaySection.RAIL_SETTINGS -> "侧边栏设置按钮，始终作为返回设置的入口。"
    MonitorDisplaySection.ZOOM_CHIP -> "画面上的实时变焦读数。"
    MonitorDisplaySection.GIMBAL_STICK -> "屏幕云台摇杆。"
    MonitorDisplaySection.FOCUS_BOX -> "画面上的对焦框和人脸追踪框。"
}
