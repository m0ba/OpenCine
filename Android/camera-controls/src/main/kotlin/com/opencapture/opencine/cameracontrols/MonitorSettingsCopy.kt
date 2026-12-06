package com.opencapture.opencine.cameracontrols

/** Operator help shared by the settings compositions (Swift `MonitorSettingsCopy`). */
public object MonitorSettingsCopy {
    /** The Feed Upscaler help on the Link tab's Processing card, in every app (A2-78). */
    public const val feedUpscaler: String =
        "实时画面会被放大以填满显示区域。相机输出的像素通常远少于屏幕，因此必须进行放大处理。“关闭”为普通采样，“快速”为固定锐化核，“高质量”为系统空间缩放。\n\nAI 属于完全不同的方式：它通过机器学习模型推测相机并未记录的细节，画面看起来最锐利，但新增的细纹是推测而非真实纹理。因此判断焦点时请使用“高质量”或“快速”，将 AI 仅视为观看辅助，不作为对焦依据。\n\n此处仅显示本设备支持的选项。"

    public const val keepScreenAwake: String =
        "应用使用期间保持屏幕常亮。关闭后将使用设备的自动锁屏设置；设备过热时系统仍可能降低屏幕亮度。"

    /**
     * Automatic reports, one disclosure on every platform (A2-37). It states what the shared
     * reporter sends: crashes and hangs, live-feed reports and session health counts, with no
     * images, footage or location.
     */
    public const val automaticReports: String =
        "可选：通过 Sentry 向 OpenCapture 发送崩溃、卡死、实时画面报告和会话健康计数。默认关闭。可随时关闭且不影响应用功能。上传会等到离开相机 Wi-Fi 后进行。自动报告不包含任何图片、视频或 GPS 位置，Sentry 会接收连接 IP。详情请查看下方“报告隐私说明”。"

    /**
     * Shown in place of the false colour and zebra settings while the camera has not named its colour
     * curve (product ruling 2026-10-16). Swift twin: `MonitorSettingsCopy.sourceCurveUnknown`.
     */
    public const val sourceCurveUnknown: String =
        "正在等待相机报告色彩曲线。相机报告后，假色、斑马纹和 LUT 曝光会自动恢复。"

    /**
     * The reliability-report paragraph of every app's bundled privacy text, the same facts as the
     * websites: the random install identifier made on opt-in and deleted on opt-out, and the toggle's place.
     */
    public const val reliabilityReportsPrivacy: String =
        "可选可靠性报告\n经你同意后，已配置的版本会通过 Sentry 发送崩溃、卡死和画面诊断、应用/系统/设备版本及会话健康计数，并附带一个随机安装标识符；该标识符在你选择启用时创建，退出时删除。自动报告不包含任何图片，也不包含视频、截图、原始相机数据包或 GPS 位置。Sentry 会接收连接 IP。事件存储位于德国，部分服务商处理可能跨境进行。\n可随时在“操作设置 > 系统”中关闭报告且不影响应用功能。关闭后会清除待上传的 SDK 内容并删除安装标识符，但不会删除已经收到的报告。如需申请删除，请私下联系我们。网站政策说明了保存期限、传输和你的权利。"
}
