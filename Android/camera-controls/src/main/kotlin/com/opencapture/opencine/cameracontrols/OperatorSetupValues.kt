package com.opencapture.opencine.cameracontrols

import android.content.Context
import com.opencapture.monitorui.MonitorLinkHealth
import com.opencapture.opencine.vocabulary.ConnectionPhase
import com.opencapture.opencine.vocabulary.LutLookResolver
import com.opencapture.opencine.vocabulary.MediaClipFormatting
import java.io.File
import java.util.Locale

/** Live link health for the settings link tile and the FPS chip. */
object OperatorLinkHealth {
    const val TARGET_FPS = 25.0

    fun bars(
        isLive: Boolean,
        videoPackets: Int,
        hasVideoFormat: Boolean,
        measuredFps: Double = -1.0,
    ): Int {
        if (!isLive) return 0
        if (measuredFps > 0.0) {
            val score = ((measuredFps / TARGET_FPS) * 100.0).coerceIn(0.0, 100.0)
            val rounded = kotlin.math.round(score).toInt()
            if (rounded <= 0) return 1
            return ((rounded + 24) / 25).coerceIn(1, 4)
        }
        return when {
            hasVideoFormat && videoPackets > 0 -> 4
            videoPackets >= 400 -> 4
            videoPackets >= 120 -> 3
            videoPackets >= 1 -> 2
            else -> 1
        }
    }

    fun score(bars: Int): Int = MonitorLinkHealth.score(bars)

    fun caption(isLive: Boolean, bars: Int): String {
        if (!isLive) return "无实时链路。"
        if (bars <= 0) return "等待链路。"
        return when (MonitorLinkHealth.band(score(bars))) {
            MonitorLinkHealth.Band.STABLE -> "链路正常 · 稳定"
            MonitorLinkHealth.Band.WATCH -> "链路有丢包 · 注意"
            MonitorLinkHealth.Band.POOR -> "链路较弱 · 较差"
        }
    }

    @Deprecated("Use MonitorLinkMeter.compactFPS")
    fun compactFps(incoming: String): String = MonitorLinkMeter.compactFPS(incoming)

    @Deprecated("Use MonitorLinkMeter.formatMeasuredFPS")
    fun formatMeasuredFps(fps: Double): String = MonitorLinkMeter.formatMeasuredFPS(fps)

    @Deprecated("Use MonitorLinkMeter.chipLabel")
    fun fpsChipLabel(isLive: Boolean, recovering: Boolean, measuredFps: Double,
        phase: ConnectionPhase): String {
        val label = MonitorLinkMeter.chipLabel(phase, recovering, false,
            MonitorLinkMeter.compactFPS(MonitorLinkMeter.formatMeasuredFPS(measuredFps)), measuredFps)
        return if (isLive && phase == ConnectionPhase.IDLE && !recovering && measuredFps <= 0.0) "LINK" else label
    }

    fun liveTileDetail(
        isLive: Boolean,
        cameraName: String,
        fpsLabel: String,
        phaseLabel: String,
    ): String = if (isLive) "$cameraName · BLE + Wi-Fi · $fpsLabel FPS" else phaseLabel
}

fun connectionPhaseLabel(phase: ConnectionPhase, failure: String?): String =
    when (phase) {
        ConnectionPhase.IDLE -> "空闲"
        ConnectionPhase.SCANNING -> "正在扫描相机…"
        ConnectionPhase.CONNECTING_GATT -> "蓝牙连接中…"
        ConnectionPhase.PAIRING -> "配对中…"
        ConnectionPhase.AWAITING_APPROVAL -> "请在相机屏幕上确认"
        ConnectionPhase.READING_WIFI_CREDS -> "正在读取 Wi-Fi 信息…"
        ConnectionPhase.JOINING_WIFI -> "正在连接相机 Wi-Fi…"
        ConnectionPhase.OPENING_DATALINK -> "正在打开数据链路…"
        ConnectionPhase.LIVE -> "已连接"
        ConnectionPhase.FAILED ->
            if (failure.isNullOrBlank()) "失败" else "失败：$failure"
    }

/** The assists a clean view can keep pinned, by stored key. */
enum class CleanPinTool(val key: String, val title: String) {
    LUT("LUT", "LUT"),
    PEAKING("PEAK", "峰值对焦"),
    FALSE_COLOR("FALSE", "伪色"),
    ZEBRA("ZEBRA", "斑马纹"),
    WAVEFORM("WAVE", "波形"),
    PARADE("PARADE", "RGB 波形"),
    HISTOGRAM("HISTO", "直方图"),
    VECTORSCOPE("VECTOR", "矢量示波器"),
    TRAFFIC_LIGHTS("LIGHTS", "交通灯"),
    ND("ND", "ND 建议"),
    GUIDES("GUIDES", "参考线"),
    GRID("GRID", "网格"),
    CROSSHAIR("CROSS", "十字线"),
    DESQUEEZE("DESQ", "变形宽银幕还原"),
    MIRROR("MIRROR", "镜像"),
    AUDIO("AUDIO", "音频电平"),
}

/** The cache size line: the shared decimal byte label, "Empty" for nothing cached. */
fun formatCacheSize(bytes: Long): String = if (bytes <= 0L) "空" else MediaClipFormatting.byteLabel(bytes)

fun formatAppVersion(versionName: String, versionCode: Long): String = "$versionName ($versionCode)"

/** The operator setup help copy both apps show; [appName] fills the lines that name the app. */
@Suppress("PropertyName")
open class OperatorHelpCopy(appName: String) {
    val CURRENT_TRANSPORT =
        "Pocket 先通过蓝牙配对，再连接相机自身的 Wi-Fi 传输 HEVC。此版本不包含 USB-C、热点和 HDMI 采集。"
    val PHASE = "显示 BLE → Wi-Fi → 数据链路握手当前所处的阶段。"
    val CAMERA_WIFI =
        "本次会话已加入的 SSID。密码保存在此手机的 Android Keystore 中。"
    val SAVED_CAMERAS =
        "请从首页列表开始配对。设置页不会发起新的配对，该操作位于“我的相机”。"
    val EDIT_VIEW = "打开监看界面，并标识每个可显示或隐藏的界面元素。"
    val FRAME_IO =
        "登录后可从分享弹窗上传片段。Frame.io 需要联网，因此上传时手机会暂时离开相机 Wi-Fi。"
    val RECORD_CONFIRMATION = "开始或停止录制前先确认，避免误触。"
    val SHOOTING_MODE =
        "在视频、照片和定时模式之间切换。相机回报当前模式，因此机身端做出的更改也会同步显示。" +
            ""
    val HAPTICS =
        "开关、设置和云台限位操作时提供短促确认振动；连接的控制器到达限位时也会振动。"
    val JOYSTICK_SENSITIVITY =
        "控制摇杆推动云台的幅度，适用于屏幕摇杆和已连接的游戏手柄。小幅推动移动较慢，推到底最快。4 为默认手感，5 更快达到全速，1 最慢。"
    val VIRTUAL_JOYSTICK_SIZE =
        "设置屏幕摇杆的大小。默认“中”；“大”更易操作，“小”可减少对画面的遮挡。"
    val VIRTUAL_JOYSTICK_INVERT_PAN =
        "反转屏幕摇杆的左右方向。默认关闭，不影响游戏手柄。"
    val VIRTUAL_JOYSTICK_INVERT_TILT =
        "反转屏幕摇杆的上下方向。默认关闭，不影响游戏手柄。"
    val VIRTUAL_JOYSTICK_DEADZONE =
        "忽略摇杆中心附近的轻微移动。默认 8%，提高该值可降低中心区域灵敏度。"
    val VIRTUAL_JOYSTICK_RESPONSE =
        "“标准”保持当前手感；“线性”响应均匀；“精细”让小幅移动更柔和。"
    val GIMBAL_JOYSTICK =
        "选择控制云台平移和俯仰的摇杆。默认为左摇杆，另一个摇杆不会移动云台。"
    val GAMEPAD =
        "连接游戏手柄后，所选云台摇杆控制平移和俯仰。叉/A 开始录制，圆/B 回中，方/X 旋转 180°，三角/Y 追踪人脸。L1/R1 跳变缩小/放大，L2/R2 按住变焦（按得越深越快）。方向键上下调 ISO，左右调快门。拔出手柄后摇杆复位；按住屏幕摇杆时优先使用屏幕摇杆。"
    val KEEP_SCREEN_AWAKE =
        MonitorSettingsCopy.keepScreenAwake
    val HDR_DISPLAY =
        "提高户外屏幕亮度，不改变调色。波形、直方图、RGB 波形、矢量示波器、斑马纹和假色仍读取解码后的相机信号，因此请根据这些工具判断曝光，而不是只看画面亮度。录屏会回退到普通 SDR，避免文件被 HDR 提亮。这并非相机的 HDR/HLG 色彩模式，默认关闭。"
    val THEME = "炭黑色现场监看界面配天蓝色点缀，适合片场低反射环境。"
    val SUPPORT = "连接、实时画面、控制与故障排除。"
    val REPORT = "在 GitHub 打开本项目的公开问题表单。"
    val REPORT_PROBLEM =
        "请描述遇到的问题。除非主动勾选，否则不会附带技术信息。最多可附加三张照片。发送报告不会开启自动报告。"
    val RELIABILITY_REPORTS = MonitorSettingsCopy.automaticReports
    val RELIABILITY_UNAVAILABLE =
        "此版本无法发送自动报告。你仍可分享或删除保存在本机的报告。"
    val FEATURE = "在本项目的功能建议讨论区提出想法。"
    val SOURCE =
        "在 GitHub 查看 $appName 项目。如果当前仅连接相机 Wi-Fi，打开链接可能会离开该网络。"
    val LINK_HEALTH = "显示当前相机链路的健康程度，依据画面数据送达情况，而非无线信号 RSSI。"
    val CLEAR_CACHE =
        "删除所有相机的缓存片段、缩略图和相机索引。重新连接相机后会重新加载媒体库。"
    val LUT_LOOK = "风格仅在手机上应用，相机中的文件不会改变。"
    val APP_VERSION = "当前 $appName 的构建版本，来自原生项目元数据。"
    val LOCAL_CACHE = "此手机中所有相机的缓存片段、缩略图和相机索引。"
    val CACHE_FULL_RESOLUTION =
        "打开片段时下载相机原始文件。关闭后仅保留 720p 代理文件以节省空间。分享需要原始文件；若未缓存，请连接相机。"
    val FEED_UPSCALER = MonitorSettingsCopy.feedUpscaler
    val FALSE_COLOR_SCALE =
        "相机会根据色彩模式自动选择 D-Log、D-Log2、Rec.709 或 HLG。" +
            "CineStop 通过相机 Log 曲线读取以 18% 灰为中心的五个曝光档：" +
            "暗绿 −2、黄绿 −1、灰色 18%、浅粉 +1（肤色）、" +
            "柔黄 +2（肤色上限）。红色表示过曝，紫色表示暗部压缩；" +
            "其他阴影显示为深灰，其他高光显示为浅灰。" +
            "Video 模式在亮度灰阶上绘制视频级 IRE 条纹（绿色 41–48、粉色 61–70、红色过曝），" +
            "IRE 模式在亮度灰阶上绘制六个视频级区域：" +
            "紫色暗部压缩、蓝色近黑、绿色 18% 灰、粉色高出一档、" +
            "黄色接近过曝、红色过曝。在 Log 模式下，Video 和 IRE 会读取相机的" +
            "Rec.709 风格（709）或原始信号（LOG），可在“读取”中设置。Limits 仅绘制阴影和高光警告，其他颜色保持不变。"
    val FALSE_COLOR_REFERENCE =
        "启用假色时，在实时画面上显示紧凑的颜色图例。"
    val PEAKING_SENSITIVITY =
        "灵敏度越高越容易识别细小边缘，但在复杂场景中噪点也会更多。"
    val PEAKING_COLOR = "选择在常见场景中清晰可辨的边缘颜色。"
    val ZEBRA_UNITS =
        "在原生 0–255 编码值和 0–100 监看 IRE 标尺之间切换。"
    val ZEBRA_HIGHLIGHT =
        "高斑马纹会在补偿当前 Log 曲线后、明亮细节接近过曝时发出提示。"
    val ZEBRA_MIDTONE =
        "中灰斑马纹提供经过曲线补偿的参考带，用于人脸或主体曝光。"
    val WAVEFORM_BRIGHTNESS =
        "在强光下难以看清波形时，提高轨迹亮度。"
    val PARADE_BRIGHTNESS = "难以分辨通道分离时，提高轨迹亮度。"
    val VECTORSCOPE_ZOOM =
        "仅放大色度轨迹，刻度网格保持原比例。无论是否启用 LUT，矢量示波器都会通过内置显示色调映射读取相机信号，因此色度读数仍然有效。"
    val VECTORSCOPE_BRIGHTNESS =
        "难以看清色度图时，提高轨迹亮度。"
    val TRAFFIC_LIGHTS_COMPENSATION =
        "设置通道指示灯亮起前的暗部压缩/高光过曝容差档位，与直方图信号灯共用该设置。"}

/**
 * The clip cache directories: the app's [mediaRoots] (per-camera folders, each keeping its `index.json`)
 * first, then the older flat caches.
 */
open class OperatorMediaCacheDirs(private val mediaRoots: (Context) -> List<File>) {
    fun candidates(context: Context): List<File> =
        mediaRoots(context) + listOf(
            File(context.filesDir, "media-cache"),
            File(context.cacheDir, "media-cache"),
        )

    fun existingDir(context: Context): File? = candidates(context).firstOrNull { it.isDirectory }

    fun byteCount(context: Context): Long {
        val dir = existingDir(context) ?: return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun clear(context: Context) {
        val mediaRoot = mediaRoots(context).firstOrNull { it.isDirectory }
        if (mediaRoot != null) {
            mediaRoot.listFiles()?.forEach { cameraDir ->
                if (!cameraDir.isDirectory) return@forEach
                cameraDir.listFiles()?.forEach { child ->
                    if (child.name != "index.json") child.deleteRecursively()
                }
            }
            return
        }
        existingDir(context)?.listFiles()?.forEach { it.deleteRecursively() }
    }
}

fun lutLookLabel(
    selection: String,
    enabled: Boolean = true,
    colorMode: Int = -1,
    profile: com.opencapture.opencine.vocabulary.CameraLUTProfile? = null,
): String {
    val source =
        LutLookResolver.resolve(
            selection = selection,
            lutOn = true,
            colorMode = colorMode,
            profile = profile,
        )
    return LutLookResolver.statusLabel(enabled, selection, source)
}
