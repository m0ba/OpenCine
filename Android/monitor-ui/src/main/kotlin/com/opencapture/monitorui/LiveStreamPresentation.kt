package com.opencapture.monitorui

import java.util.Locale

/**
 * The shared live stream surface's values and copy: the Compose twin of
 * `Sources/MonitorPresentation/LiveStreamPresentation.swift`, written to `docs/streaming/ui-contract.md`.
 * Values and actions only: nothing here imports the engine, a camera integration or an app.
 */

/** One service in the picker, built by composition from the engine's presets then the custom server. */
data class LiveStreamServiceOption(
    val id: String,
    val name: String,
    val keyHint: String,
    val needsServer: Boolean,
    val acceptsPlainServer: Boolean,
    val vertical: Boolean,
)

/** Whether a key is saved for the selected service. Unavailable is never treated as absent. */
enum class LiveStreamKeyState { ABSENT, SAVED, UNAVAILABLE }

/** Whether the connection route can reach the internet besides the camera link. */
enum class LiveStreamEligibility { ALLOWED, CAMERA_WIFI, NO_CAMERA }

/** Where the stream's picture size comes from. */
enum class LiveStreamQualityKind {
    /** The camera picture at its own size. */
    SOURCE,

    /** The camera picture scaled up: always named as upscaled. */
    UPSCALED,

    /** The camera's own encoded picture, relayed: standard color, no LUT. */
    CAMERA,
}

/** While the stream carries the camera's own picture: one line under the Go live control. */
enum class LiveStreamCameraStatus {
    STARTING, LIVE, RECOVERING, LOST, NOT_RESPONDING;

    /** The operator may ask the camera to start again (the outgoing stream stays up meanwhile). */
    val offersRetry: Boolean get() = this == LOST || this == NOT_RESPONDING
}

/** A shared network the camera can join for its own stream, offered when there are several. */
data class LiveStreamNetworkChoice(val id: String, val name: String)

data class LiveStreamQuality(
    val width: Int,
    val height: Int,
    val framesPerSecond: Double,
    val videoBitrateBps: Int,
    val kind: LiveStreamQualityKind = LiveStreamQualityKind.SOURCE,
)

/**
 * One Quality choice on the settings card. An unavailable choice is listed but cannot be chosen;
 * its reason shows under the row.
 */
data class LiveStreamQualityOption(
    val id: String,
    val title: String,
    /** One line under the row while this choice is selected. */
    val detail: String? = null,
    val unavailableReason: String? = null,
) {
    val enabled: Boolean get() = unavailableReason == null
}

sealed interface LiveStreamEnd {
    data object Stopped : LiveStreamEnd

    data class Refused(val reason: String) : LiveStreamEnd

    data object GaveUp : LiveStreamEnd

    data object Unreachable : LiveStreamEnd

    data object Background : LiveStreamEnd

    data object MicrophoneDenied : LiveStreamEnd

    /** The camera did not start publishing its own stream, after one retry. */
    data object CameraDidNotStart : LiveStreamEnd

    /** The camera stopped answering while it was asked to start or end its own stream. */
    data object CameraNotResponding : LiveStreamEnd
}

sealed interface LiveStreamPhase {
    data object Idle : LiveStreamPhase

    data object Connecting : LiveStreamPhase

    data object Live : LiveStreamPhase

    data class Reconnecting(val attempt: Int) : LiveStreamPhase

    data class Ended(val end: LiveStreamEnd) : LiveStreamPhase
}

/** Connecting, live or reconnecting: a stream runs and settings are locked. */
val LiveStreamPhase.isRunning: Boolean
    get() = this == LiveStreamPhase.Connecting || this == LiveStreamPhase.Live || this is LiveStreamPhase.Reconnecting

enum class LiveStreamHealth { GOOD, CONGESTED, OFFLINE }

data class LiveStreamStatusState(
    val phase: LiveStreamPhase,
    val elapsedSeconds: Int,
    val sentBitrateBps: Int,
    val droppedGroups: Int,
    val health: LiveStreamHealth,
) {
    /**
     * The one caption under the live Go live control: quality, bitrate, drops when there are any,
     * and link health, as `1080p · 6 Mbps · good`. The quality's number is its short side.
     */
    fun compactLine(quality: LiveStreamQuality?): String = listOfNotNull(
        quality?.let { "${minOf(it.width, it.height)}p" },
        LiveStreamCopy.bitrate(sentBitrateBps),
        "$droppedGroups 次丢帧".takeIf { droppedGroups > 0 },
        LiveStreamCopy.health(health).lowercase(),
    ).joinToString(" · ")
}

enum class LiveStreamWarning { HOT, LOW_BATTERY }

/** Every string the live stream surface shows or speaks (contract copy, word for word). */
object LiveStreamCopy {
    const val CARD_TITLE = "直播"
    const val SERVICE = "直播平台"
    const val SERVER = "服务器地址"
    const val SERVER_PLACEHOLDER = "rtmps://"
    const val SERVER_PLACEHOLDER_PLAIN = "rtmps:// or rtmp://"
    const val STREAM_KEY = "直播密钥"
    const val KEY_PLACEHOLDER = "粘贴直播密钥"
    const val PASTE = "粘贴"
    const val SAVE = "保存"
    const val SAVED = "已保存"
    const val REMOVE = "移除"
    const val QUALITY = "画质"
    const val SHOW_ON_MONITOR = "在监看界面显示直播按钮"
    /** The start confirmation's second paragraph for a plain rtmp:// server. */
    const val PLAIN_WARNING = "未加密：直播画面和密钥会以明文传输。"

    /** The card's note under a plain rtmp:// server. */
    const val PLAIN_SERVER_WARNING = "未加密。rtmp:// 会以明文发送画面和直播密钥，" +
        "网络路径上的任何人都可能读取密钥。平台支持时请使用 rtmps://。"
    const val KEY_UNAVAILABLE = "请解锁手机以读取已保存的直播密钥。"
    const val LOCKED_WHILE_LIVE = "直播进行中，设置已锁定。"

    const val REMOVE_TITLE = "移除直播密钥？"
    fun removeMessage(service: String) =
        "将从本机删除 $service 的直播密钥，之后可重新粘贴。"
    const val CANCEL = "取消"

    const val GO_LIVE = "开始直播"
    const val CONNECTING = "正在连接"
    const val RECONNECTING = "正在重新连接"
    const val GO_LIVE_UNAVAILABLE = "无法开始直播"
    fun goLiveHint(service: String) = "开始向 $service 推流"
    const val ENDS_THE_STREAM = "结束直播"
    fun connectingLabel(service: String) = "正在连接 $service"
    fun liveTitle(elapsedSeconds: Int) = "直播中 ${elapsed(elapsedSeconds)}"
    fun liveLabel(elapsedSeconds: Int) = "已直播 ${spokenElapsed(elapsedSeconds)}"
    fun reconnectingLabel(attempt: Int) = "正在重新连接，第 $attempt 次"

    /** The root Live pill's accessibility label. */
    fun pillLabel(pill: LiveStreamPillState): String = when (val phase = pill.phase) {
        LiveStreamPhase.Live -> "正在 $pill.serviceName 直播，已直播 ${spokenElapsed(pill.elapsedSeconds)}"
        is LiveStreamPhase.Reconnecting -> "正在重新连接 $pill.serviceName，第 ${phase.attempt} 次"
        else -> connectingLabel(pill.serviceName)
    }

    /** The root Live pill's title. */
    fun pillTitle(pill: LiveStreamPillState): String = when (pill.phase) {
        LiveStreamPhase.Live -> liveTitle(pill.elapsedSeconds)
        is LiveStreamPhase.Reconnecting -> RECONNECTING
        else -> CONNECTING
    }

    /** The root Live pill's Stop button label. */
    fun pillStopLabel(service: String) = "停止向 $service 推流"

    fun startTitle(service: String) = "在 $service 开始直播？"
    /** The start confirmation for [quality]: the camera's own picture is described as it goes out. */
    fun startMessage(quality: LiveStreamQuality?, plain: Boolean): String {
        if (quality?.kind != LiveStreamQualityKind.CAMERA) return startMessage(quality(quality), plain)
        val first = "${quality(quality)}。直播使用相机自身画面和标准色彩，不应用监看 " +
            "LUT，包含相机声音。相机录制与直播相互独立。"
        return if (plain) "$first\n\n$PLAIN_WARNING" else first
    }

    fun startMessage(quality: String, plain: Boolean): String {
        val first = "$quality。直播画面会应用监看 LUT；监看辅助和相机控制不会出现在直播中。" +
            "相机录制与直播相互独立。"
        return if (plain) "$first\n\n$PLAIN_WARNING" else first
    }
    const val STOP_TITLE = "结束直播？"
    const val STOP_MESSAGE = "观众将看到直播结束，相机录制不会受到影响。"
    const val END_STREAM = "结束直播"
    const val KEEP_STREAMING = "继续直播"

    /** The root pill's stop button, shown wherever the stream outlives the monitor screen. */
    const val STOP = "停止"

    const val DISMISS = "关闭"
    const val RESTART = "重新开始直播"

    /** The notice after a stream ends, or null when it needs none (the operator stopped it). */
    fun notice(end: LiveStreamEnd): String? = when (end) {
        LiveStreamEnd.Stopped -> null
        is LiveStreamEnd.Refused -> "直播平台拒绝了推流：${end.reason}。请检查直播密钥和服务器地址。"
        LiveStreamEnd.GaveUp -> "直播已结束：网络在 2 分钟内未恢复。"
        LiveStreamEnd.Unreachable ->
            "无法连接直播服务器。请检查手机网络后重新开始直播。"
        LiveStreamEnd.Background -> "应用离开屏幕后，直播已结束。"
        LiveStreamEnd.MicrophoneDenied -> "请在系统设置中允许麦克风权限后再开始直播。"
        LiveStreamEnd.CameraDidNotStart ->
            "相机未能开始推流。请重试，或在直播设置中选择“相机画面”。"
        LiveStreamEnd.CameraNotResponding ->
            "相机停止响应。请按住电源键约 10 秒重启相机，然后重新开始直播。"
    }

    fun cameraStatus(status: LiveStreamCameraStatus): String = when (status) {
        LiveStreamCameraStatus.STARTING -> "正在启动相机推流。"
        LiveStreamCameraStatus.LIVE -> "当前为相机 1080p 推流模式，此模式不启用监看辅助、示波器和相机控制。"
        LiveStreamCameraStatus.RECOVERING -> "相机推流已停止，正在重试。"
        LiveStreamCameraStatus.LOST -> "相机推流未能恢复。"
        LiveStreamCameraStatus.NOT_RESPONDING ->
            "相机无响应。请按住电源键约 10 秒重启。"
    }

    const val CAMERA_RETRY = "重试"

    fun startOnNetwork(name: String) = "通过 $name 开始直播"

    fun warning(warning: LiveStreamWarning): String = when (warning) {
        LiveStreamWarning.HOT -> "手机温度过高。直播会继续，请保持通风或遮阳。"
        LiveStreamWarning.LOW_BATTERY -> "电量较低。直播会继续，直到手机停止推流。"
    }

    fun eligibilityShort(eligibility: LiveStreamEligibility): String? = when (eligibility) {
        LiveStreamEligibility.ALLOWED -> null
        LiveStreamEligibility.CAMERA_WIFI -> "相机 Wi-Fi 无互联网连接"
        LiveStreamEligibility.NO_CAMERA -> "未连接相机"
    }

    fun eligibilityLong(eligibility: LiveStreamEligibility): String? = when (eligibility) {
        LiveStreamEligibility.ALLOWED -> null
        LiveStreamEligibility.CAMERA_WIFI ->
            "此手机连接的是相机自身 Wi-Fi，无法访问互联网。如需直播，请让相机通过" +
                "共享 Wi-Fi、本机热点或数据线连接。"
        LiveStreamEligibility.NO_CAMERA -> "连接相机后才能开始直播。"
    }

    const val QUALITY_UNKNOWN = "开始直播时由相机确定。"
    const val QUALITY_CAMERA_FEED = "相机画面"
    const val QUALITY_UPSCALED = "1080p 放大"
    const val QUALITY_UPSCALED_DETAIL = "将相机画面放大到 1080p，并应用当前 LUT。"
    const val QUALITY_CAMERA = "相机原生 1080p"
    const val QUALITY_CAMERA_DETAIL = "由相机直接编码，画面更清晰，使用标准色彩且不应用 LUT。"
    const val QUALITY_CAMERA_NEEDS_NETWORK = "请在相机 Wi-Fi 设置中保存共享网络后再使用此选项。"

    fun quality(quality: LiveStreamQuality?): String {
        quality ?: return QUALITY_UNKNOWN
        val vertical = quality.height > quality.width
        val short = minOf(quality.width, quality.height)
        val upscaled = when (quality.kind) {
            LiveStreamQualityKind.SOURCE -> ""
            LiveStreamQualityKind.UPSCALED -> " 放大"
            LiveStreamQualityKind.CAMERA -> " 来自相机"
        }
        val shape = (if (vertical) "${short}p 竖屏" else "${short}p") + upscaled
        return "$shape，${framesPerSecond(quality.framesPerSecond)} fps，${bitrate(quality.videoBitrateBps)}"
    }

    /** `<w>` is the source height times 9 / 16, rounded down. */
    fun verticalNote(sourceHeight: Int): String =
        "此平台使用竖屏画面：直播会将相机画面按 9:16 居中裁切，" +
            "缩放前约为 ${sourceHeight * 9 / 16} 像素宽，源画面高度为 ${sourceHeight}p。"

    /** Server and key problems, by engine error name; [custom] for the Custom server's wording. */
    fun problem(engineError: String, custom: Boolean): String = when (engineError) {
        "notRTMPS" -> if (custom) "请使用 rtmps:// 或 rtmp:// 地址。" else "请使用直播平台提供的 rtmps:// 地址。"
        "emptyKey" -> "请粘贴直播密钥。"
        "keyLooksLikeURL" -> "这看起来像服务器地址而不是密钥。请将地址填入“服务器地址”，密钥填入此处。"
        else -> "地址必须包含主机和路径，例如 rtmps://live.example.com/app。"
    }

    fun health(health: LiveStreamHealth): String = when (health) {
        LiveStreamHealth.GOOD -> "良好"
        LiveStreamHealth.CONGESTED -> "网络较慢"
        LiveStreamHealth.OFFLINE -> "离线"
    }

    fun dropped(count: Int) = "丢帧 $count 次"

    fun statusLabel(status: LiveStreamStatusState): String {
        val connection = when (status.health) {
            LiveStreamHealth.GOOD -> "良好"
            LiveStreamHealth.CONGESTED -> "较慢"
            LiveStreamHealth.OFFLINE -> "离线"
        }
        return "已直播 ${spokenElapsed(status.elapsedSeconds)}，当前发送 ${spokenBitrate(status.sentBitrateBps)}。" +
            "丢帧 ${status.droppedGroups} 次，连接状态$connection。"
    }

    /** `m:ss` under an hour, `h:mm:ss` from an hour. */
    fun elapsed(seconds: Int): String {
        val s = seconds.coerceAtLeast(0)
        val hours = s / 3600
        val minutes = s % 3600 / 60
        val rest = s % 60
        return if (hours > 0) {
            String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, rest)
        } else {
            String.format(Locale.ROOT, "%d:%02d", minutes, rest)
        }
    }

    fun spokenElapsed(seconds: Int): String {
        val s = seconds.coerceAtLeast(0)
        fun unit(value: Int, name: String) = "$value $name" + if (value == 1) "" else "s"
        val parts = mutableListOf<String>()
        if (s >= 3600) parts += unit(s / 3600, "小时")
        if (s >= 60) parts += unit(s % 3600 / 60, "分钟")
        parts += unit(s % 60, "秒")
        return parts.joinToString(" ")
    }

    /** One decimal in Mbps from 1 Mbps, whole kbps below; `3 Mbps` when the decimal is zero. */
    fun bitrate(bps: Int): String = if (bps >= 1_000_000) "${megabits(bps)} Mbps" else "${bps / 1000} kbps"

    fun spokenBitrate(bps: Int): String =
        if (bps >= 1_000_000) "${megabits(bps)} megabits per second" else "${bps / 1000} kilobits per second"

    private fun megabits(bps: Int): String {
        val tenths = (bps + 50_000) / 100_000
        return if (tenths % 10 == 0) "${tenths / 10}" else "${tenths / 10}.${tenths % 10}"
    }

    private fun framesPerSecond(fps: Double): String {
        val rounded = Math.round(fps)
        if (kotlin.math.abs(fps - rounded) < 0.005) return rounded.toString()
        return String.format(Locale.ROOT, "%.2f", fps).trimEnd('0').trimEnd('.')
    }
}

/** Everything the live stream card, the Go live control, the status readout and notices show. */
/**
 * The root Live pill (contract "Live pill"): a running stream's phase, service and elapsed time.
 * [phase] is connecting, live or reconnecting.
 */
data class LiveStreamPillState(val phase: LiveStreamPhase, val serviceName: String, val elapsedSeconds: Int)

/** The pill for [state], or null while no stream runs (idle or ended: the pill never shows). */
fun liveStreamPillState(state: LiveStreamState): LiveStreamPillState? =
    if (!state.phase.isRunning) null
    else LiveStreamPillState(state.phase, state.selected?.name.orEmpty(), state.status?.elapsedSeconds ?: 0)

data class LiveStreamState(
    val services: List<LiveStreamServiceOption> = emptyList(),
    val selectedServiceId: String? = null,
    /** The server field's text: entered, or the saved one. Only for services that need a server. */
    val server: String = "",
    /** After a failed Save, the problem copy. */
    val problem: String? = null,
    val keyState: LiveStreamKeyState = LiveStreamKeyState.ABSENT,
    /** The output the stream would have now, or null before a camera states its picture. */
    val quality: LiveStreamQuality? = null,
    /** The selected camera's picture height, for the vertical note. */
    val sourceHeight: Int? = null,
    val showOnMonitor: Boolean = true,
    val eligibility: LiveStreamEligibility = LiveStreamEligibility.NO_CAMERA,
    val phase: LiveStreamPhase = LiveStreamPhase.Idle,
    val status: LiveStreamStatusState? = null,
    val warnings: Set<LiveStreamWarning> = emptySet(),
    /** The Quality choices for the connected source; a picker shows with two or more. */
    val qualityOptions: List<LiveStreamQualityOption> = emptyList(),
    val selectedQualityId: String = "cameraFeed",
    /** While the stream carries the camera's own picture. */
    val cameraStatus: LiveStreamCameraStatus? = null,
    /** With two or more, the start confirmation offers one button per network, hotspot first. */
    val networkChoices: List<LiveStreamNetworkChoice> = emptyList(),
) {
    val showsQualityPicker: Boolean get() = qualityOptions.size > 1
    val selectedQuality: LiveStreamQualityOption? get() = qualityOptions.firstOrNull { it.id == selectedQualityId }

    /** Under the Quality row: why the selected choice is unavailable, or its one-line detail. */
    val qualityDetail: String? get() = selectedQuality?.let { it.unavailableReason ?: it.detail }

    val selected: LiveStreamServiceOption? get() = services.firstOrNull { it.id == selectedServiceId } ?: services.firstOrNull()

    /** The server is plain `rtmp://` on a service that accepts it: the stream travels unencrypted. */
    val plainServer: Boolean
        get() = selected?.acceptsPlainServer == true && selected?.needsServer == true &&
            server.trim().lowercase().startsWith("rtmp://")

    /** The Go live control is shown over the monitor. */
    val showsControl: Boolean
        get() = phase.isRunning || (showOnMonitor && keyState == LiveStreamKeyState.SAVED)

    /** The notice after a stream ended, if it needs one. */
    val notice: String? get() = (phase as? LiveStreamPhase.Ended)?.end?.let(LiveStreamCopy::notice)
}

/** What the live stream surface can ask for. Starting or stopping never sends a camera command. */
interface LiveStreamActions {
    fun selectService(id: String)

    fun setServer(text: String)

    /** Saves [key] (and the entered server) for the selected service; a problem shows on the card. */
    fun saveKey(key: String)

    fun removeKey()

    fun setShowOnMonitor(show: Boolean)

    /** Chooses a Quality option by id; ignored while a stream runs or for an unknown id. */
    fun selectQuality(id: String) {}

    /** Starts over the network [id] after the operator confirmed (one of [LiveStreamState.networkChoices]). */
    fun goLive(network: String) = goLive()

    /** Asks the camera to start its own stream again while the outgoing stream stays up. */
    fun retryCamera() {}

    /** Starts after the operator confirmed. */
    fun goLive()

    /** Stops after the operator confirmed. */
    fun stop()

    /** Starts again with the same settings, without a confirmation (after a background end). */
    fun restart()

    fun dismissNotice()
}
