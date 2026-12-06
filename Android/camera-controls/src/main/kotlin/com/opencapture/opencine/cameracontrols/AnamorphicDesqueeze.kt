package com.opencapture.opencine.cameracontrols

import com.opencapture.opencine.media.MonitorAnamorphicDesqueeze
import com.opencapture.opencine.media.MonitorDesqueezeDirection

/** Presentation only: the source pixels, scope samples and delivered files stay unchanged. */
object AnamorphicDesqueeze {
    const val HELP = "校正实时监看和回放中变形宽银幕画面的显示比例。" +
        "水平方向会使画面变宽，垂直方向会使画面变高；完整画面仍保持在显示区域内。" +
        "录制文件、照片、导出文件和示波器测量均不会改变。"

    fun snap(value: Double): Double = MonitorAnamorphicDesqueeze.snap(value)
    fun label(value: Double): String = MonitorAnamorphicDesqueeze.label(value)
    fun aspect(sourceAspect: Float, enabled: Boolean, factor: Double, direction: MonitorDesqueezeDirection): Float {
        val source = sourceAspect.takeIf { it.isFinite() && it > 0f } ?: (16f / 9f)
        return requireNotNull(MonitorAnamorphicDesqueeze.aspect(source, enabled, factor, direction))
    }
}
