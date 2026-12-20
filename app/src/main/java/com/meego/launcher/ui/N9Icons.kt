package com.meego.launcher.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

/**
 * N9 风格内置图标：鲜艳纯色圆角底 + 白色极简图形，无文字。
 *
 * 只用于能识别的常用应用（按包名关键字匹配）；匹配不到的应用用其自带图标，
 * 因为第三方图标的像素只有应用自己能提供，重画就成了假图标。
 */
class N9Glyph(val bg: Color, val draw: DrawScope.(Float) -> Unit)

object N9Icons {

    fun glyphFor(packageName: String, label: String = ""): N9Glyph? {
        val p = packageName.lowercase()
        val l = label.lowercase()
        fun has(vararg keys: String) = keys.any { p.contains(it) || l.contains(it) }
        return when {
            p == "com.tencent.mm" -> wechat()
            p.contains("tencent.mobileqq") -> bubbles(Color(0xFF12B7F5))
            has("dialer", "telecom") -> phone()
            has("mms", "messaging", "短信") -> message(Color(0xFF2196F3))
            has("contacts", "通讯录") -> contact()
            has("camera", "相机") -> camera()
            has("gallery", "photos", "相册", "图库") -> gallery()
            has("browser", "chrome", "浏览器") -> browser()
            has("settings", "设置") -> settings()
            has("clock", "deskclock", "闹钟", "时钟") -> clock()
            has("calendar", "日历") -> calendar()
            has("calculator", "计算器") -> calculator()
            has("music", "音乐") -> music()
            has("mail", "email", "gmail", "邮件") -> mail()
            else -> null
        }
    }

    // ---- 图形 ----

    private fun phone() = N9Glyph(Color(0xFF0F9D58)) { s ->
        val w = s * 0.26f
        val h = s * 0.62f
        rotate(-32f) {
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(-w / 2f, -h / 2f),
                size = Size(w, h),
                cornerRadius = CornerRadius(w * 0.5f, w * 0.5f),
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(-w / 2f - w * 0.28f, -h / 2f - w * 0.05f),
                size = Size(w * 0.75f, w * 0.62f),
                cornerRadius = CornerRadius(w * 0.3f, w * 0.3f),
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(-w / 2f + w * 0.06f, h / 2f - w * 0.55f),
                size = Size(w * 0.75f, w * 0.62f),
                cornerRadius = CornerRadius(w * 0.3f, w * 0.3f),
            )
        }
    }

    private fun message(bg: Color) = N9Glyph(bg) { s ->
        val w = s * 0.60f
        val h = s * 0.42f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-w / 2f, -h / 2f - s * 0.04f),
            size = Size(w, h),
            cornerRadius = CornerRadius(s * 0.09f, s * 0.09f),
        )
        val tail = Path().apply {
            moveTo(-w * 0.18f, h / 2f - s * 0.05f)
            lineTo(-w * 0.30f, h / 2f + s * 0.13f)
            lineTo(w * 0.04f, h / 2f - s * 0.05f)
            close()
        }
        drawPath(tail, Color.White)
    }

    private fun bubbles(bg: Color) = N9Glyph(bg) { s -> bubblesImpl(s) }

    private fun wechat() = N9Glyph(Color(0xFF07C160)) { s -> bubblesImpl(s) }

    private fun DrawScope.bubblesImpl(s: Float) {
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-s * 0.34f, -s * 0.28f),
            size = Size(s * 0.46f, s * 0.34f),
            cornerRadius = CornerRadius(s * 0.09f, s * 0.09f),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.72f),
            topLeft = Offset(-s * 0.10f, -s * 0.02f),
            size = Size(s * 0.46f, s * 0.34f),
            cornerRadius = CornerRadius(s * 0.09f, s * 0.09f),
        )
    }

    private fun contact() = N9Glyph(Color(0xFF00897B)) { s ->
        drawCircle(color = Color.White, radius = s * 0.15f, center = Offset(0f, -s * 0.13f))
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-s * 0.27f, s * 0.06f),
            size = Size(s * 0.54f, s * 0.26f),
            cornerRadius = CornerRadius(s * 0.20f, s * 0.20f),
        )
    }

    private fun camera() = N9Glyph(Color(0xFF546E7A)) { s ->
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-s * 0.32f, -s * 0.22f),
            size = Size(s * 0.64f, s * 0.46f),
            cornerRadius = CornerRadius(s * 0.08f, s * 0.08f),
        )
        drawCircle(color = Color(0xFF546E7A), radius = s * 0.13f, center = Offset(0f, s * 0.01f))
        drawCircle(color = Color.White, radius = s * 0.06f, center = Offset(0f, s * 0.01f))
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-s * 0.10f, -s * 0.29f),
            size = Size(s * 0.20f, s * 0.08f),
            cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
        )
    }

    private fun gallery() = N9Glyph(Color(0xFF8E24AA)) { s ->
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-s * 0.32f, -s * 0.26f),
            size = Size(s * 0.64f, s * 0.52f),
            cornerRadius = CornerRadius(s * 0.06f, s * 0.06f),
        )
        drawCircle(color = Color(0xFF8E24AA), radius = s * 0.05f, center = Offset(s * 0.16f, -s * 0.14f))
        val hill = Path().apply {
            moveTo(-s * 0.26f, s * 0.20f)
            lineTo(-s * 0.06f, -s * 0.02f)
            lineTo(s * 0.06f, s * 0.10f)
            lineTo(s * 0.16f, s * 0.00f)
            lineTo(s * 0.26f, s * 0.20f)
            close()
        }
        drawPath(hill, Color(0xFF8E24AA))
    }

    private fun browser() = N9Glyph(Color(0xFF0288D1)) { s ->
        drawCircle(
            color = Color.White,
            radius = s * 0.26f,
            center = Offset.Zero,
            style = Stroke(width = s * 0.055f),
        )
        drawLine(
            color = Color.White,
            start = Offset(-s * 0.26f, 0f),
            end = Offset(s * 0.26f, 0f),
            strokeWidth = s * 0.05f,
        )
        drawLine(
            color = Color.White,
            start = Offset(0f, -s * 0.26f),
            end = Offset(0f, s * 0.26f),
            strokeWidth = s * 0.05f,
        )
    }

    private fun settings() = N9Glyph(Color(0xFF607D8B)) { s ->
        drawCircle(
            color = Color.White,
            radius = s * 0.22f,
            center = Offset.Zero,
            style = Stroke(width = s * 0.07f),
        )
        drawCircle(color = Color.White, radius = s * 0.07f, center = Offset.Zero)
        for (i in 0 until 4) {
            val a = i * 45f * (Math.PI / 180.0)
            val dx = (Math.cos(a)).toFloat()
            val dy = (Math.sin(a)).toFloat()
            drawLine(
                color = Color.White,
                start = Offset(dx * s * 0.20f, dy * s * 0.20f),
                end = Offset(dx * s * 0.30f, dy * s * 0.30f),
                strokeWidth = s * 0.06f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color.White,
                start = Offset(-dx * s * 0.20f, -dy * s * 0.20f),
                end = Offset(-dx * s * 0.30f, -dy * s * 0.30f),
                strokeWidth = s * 0.06f,
                cap = StrokeCap.Round,
            )
        }
    }

    private fun clock() = N9Glyph(Color(0xFFE53935)) { s ->
        drawCircle(
            color = Color.White,
            radius = s * 0.25f,
            center = Offset.Zero,
            style = Stroke(width = s * 0.055f),
        )
        drawLine(
            color = Color.White,
            start = Offset.Zero,
            end = Offset(0f, -s * 0.15f),
            strokeWidth = s * 0.05f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White,
            start = Offset.Zero,
            end = Offset(s * 0.11f, s * 0.04f),
            strokeWidth = s * 0.05f,
            cap = StrokeCap.Round,
        )
    }

    private fun calendar() = N9Glyph(Color(0xFFEF6C00)) { s ->
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-s * 0.26f, -s * 0.24f),
            size = Size(s * 0.52f, s * 0.50f),
            cornerRadius = CornerRadius(s * 0.06f, s * 0.06f),
        )
        drawRect(
            color = Color(0xFFEF6C00),
            topLeft = Offset(-s * 0.20f, -s * 0.10f),
            size = Size(s * 0.40f, s * 0.30f),
        )
    }

    private fun calculator() = N9Glyph(Color(0xFFFB8C00)) { s ->
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-s * 0.24f, -s * 0.28f),
            size = Size(s * 0.48f, s * 0.56f),
            cornerRadius = CornerRadius(s * 0.06f, s * 0.06f),
        )
        for (r in 0 until 3) for (c in 0 until 2) {
            drawCircle(
                color = Color(0xFFFB8C00),
                radius = s * 0.035f,
                center = Offset(-s * 0.09f + c * s * 0.18f, s * 0.02f + r * s * 0.10f),
            )
        }
        drawRect(
            color = Color(0xFFFB8C00),
            topLeft = Offset(-s * 0.14f, -s * 0.20f),
            size = Size(s * 0.28f, s * 0.12f),
        )
    }

    private fun music() = N9Glyph(Color(0xFFD81B60)) { s ->
        drawLine(
            color = Color.White,
            start = Offset(s * 0.02f, -s * 0.24f),
            end = Offset(s * 0.02f, s * 0.12f),
            strokeWidth = s * 0.05f,
        )
        drawLine(
            color = Color.White,
            start = Offset(s * 0.18f, -s * 0.20f),
            end = Offset(s * 0.18f, s * 0.14f),
            strokeWidth = s * 0.05f,
        )
        drawLine(
            color = Color.White,
            start = Offset(s * 0.02f, -s * 0.24f),
            end = Offset(s * 0.18f, -s * 0.20f),
            strokeWidth = s * 0.06f,
        )
        drawCircle(color = Color.White, radius = s * 0.07f, center = Offset(-s * 0.04f, s * 0.14f))
        drawCircle(color = Color.White, radius = s * 0.07f, center = Offset(s * 0.12f, s * 0.16f))
    }

    private fun mail() = N9Glyph(Color(0xFF1E88E5)) { s ->
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-s * 0.30f, -s * 0.20f),
            size = Size(s * 0.60f, s * 0.40f),
            cornerRadius = CornerRadius(s * 0.05f, s * 0.05f),
        )
        val v = Path().apply {
            moveTo(-s * 0.30f, -s * 0.16f)
            lineTo(0f, s * 0.04f)
            lineTo(s * 0.30f, -s * 0.16f)
        }
        drawPath(v, Color(0xFF1E88E5), style = Stroke(width = s * 0.05f))
    }
}
