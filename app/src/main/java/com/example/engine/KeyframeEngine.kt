package com.example.engine

import com.example.model.AnimatableProperty
import com.example.model.EasingCurve
import com.example.model.EditorLayer
import com.example.model.KeyframePoint
import com.example.model.TransformProperties
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

object KeyframeEngine {

    /**
     * Interpolates an animatable property value at a specific time in milliseconds.
     */
    fun interpolateProperty(
        keyframes: List<KeyframePoint>,
        property: AnimatableProperty,
        currentTimeMs: Long,
        fallbackValue: Float
    ): Float {
        val propertyKeyframes = keyframes
            .filter { it.property == property }
            .sortedBy { it.timeMs }

        if (propertyKeyframes.isEmpty()) {
            return fallbackValue
        }

        if (currentTimeMs <= propertyKeyframes.first().timeMs) {
            return propertyKeyframes.first().value
        }

        if (currentTimeMs >= propertyKeyframes.last().timeMs) {
            return propertyKeyframes.last().value
        }

        // Find the adjacent keyframes surrounding currentTimeMs
        for (i in 0 until propertyKeyframes.size - 1) {
            val kfA = propertyKeyframes[i]
            val kfB = propertyKeyframes[i + 1]

            if (currentTimeMs in kfA.timeMs..kfB.timeMs) {
                val span = (kfB.timeMs - kfA.timeMs).toFloat()
                if (span <= 0f) return kfA.value

                val rawT = ((currentTimeMs - kfA.timeMs) / span).coerceIn(0f, 1f)
                val easedT = applyEasing(rawT, kfA.easing)
                return kfA.value + (kfB.value - kfA.value) * easedT
            }
        }

        return fallbackValue
    }

    /**
     * Applies After Effects-grade interpolation easing curves.
     */
    fun applyEasing(t: Float, curve: EasingCurve): Float {
        return when (curve) {
            EasingCurve.LINEAR -> t
            EasingCurve.EASE_IN -> t * t * t
            EasingCurve.EASE_OUT -> 1f - (1f - t).pow(3)
            EasingCurve.EASE_IN_OUT -> {
                if (t < 0.5f) {
                    4f * t * t * t
                } else {
                    1f - (-2f * t + 2f).pow(3) / 2f
                }
            }
            EasingCurve.BOUNCE -> {
                val n1 = 7.5625f
                val d1 = 2.75f
                var x = t
                when {
                    x < 1f / d1 -> n1 * x * x
                    x < 2f / d1 -> {
                        x -= 1.5f / d1
                        n1 * x * x + 0.75f
                    }
                    x < 2.5f / d1 -> {
                        x -= 2.25f / d1
                        n1 * x * x + 0.9375f
                    }
                    else -> {
                        x -= 2.625f / d1
                        n1 * x * x + 0.984375f
                    }
                }
            }
            EasingCurve.ELASTIC -> {
                val c4 = (2f * PI.toFloat()) / 3f
                when (t) {
                    0f -> 0f
                    1f -> 1f
                    else -> -(2f.pow(10f * t - 10f)) * sin((t * 10f - 10.75f) * c4)
                }
            }
        }
    }

    /**
     * Evaluates procedural code formulas / expressions (e.g. wiggle(freq, amp), sin(time * speed) * amp).
     */
    fun evaluateExpression(
        expression: String?,
        property: AnimatableProperty,
        baseValue: Float,
        timeMs: Long
    ): Float {
        if (expression.isNullOrBlank()) return baseValue

        val timeSec = timeMs / 1000f
        val cleanExpr = expression.trim().lowercase()

        return try {
            when {
                // Wiggle function: wiggle(frequency, amplitude)
                cleanExpr.startsWith("wiggle") -> {
                    val args = extractArgs(cleanExpr)
                    val freq = args.getOrNull(0) ?: 3.0f
                    val amp = args.getOrNull(1) ?: 20.0f
                    // Multi-octave continuous pseudo-noise
                    val noise = (sin(timeSec * freq * 2.1f) * 0.6f +
                            cos(timeSec * freq * 3.7f) * 0.3f +
                            sin(timeSec * freq * 5.9f) * 0.1f)
                    baseValue + noise * amp
                }

                // Pulse function: pulse(speed, amp)
                cleanExpr.startsWith("pulse") -> {
                    val args = extractArgs(cleanExpr)
                    val speed = args.getOrNull(0) ?: 2.0f
                    val amp = args.getOrNull(1) ?: 0.3f
                    val wave = (sin(timeSec * speed * PI.toFloat() * 2f) + 1f) / 2f
                    baseValue + wave * amp
                }

                // Bounce decay: bounce(decay)
                cleanExpr.startsWith("bounce") -> {
                    val args = extractArgs(cleanExpr)
                    val decay = args.getOrNull(0) ?: 4.0f
                    val cycleTime = timeSec % 2.0f
                    val damped = exp(-decay * cycleTime) * cos(cycleTime * 14f)
                    baseValue + damped * 30f
                }

                // Camera Shake: shake(amplitude)
                cleanExpr.startsWith("shake") -> {
                    val args = extractArgs(cleanExpr)
                    val amp = args.getOrNull(0) ?: 15.0f
                    val jitter = (sin(timeSec * 37.3f) + cos(timeSec * 51.7f)) * 0.5f
                    baseValue + jitter * amp
                }

                // Sinusoidal wave: sin(time * rate)
                cleanExpr.contains("sin") -> {
                    val rate = 3.0f
                    val amp = 25.0f
                    baseValue + sin(timeSec * rate) * amp
                }

                // Continuous Spin / Linear Scroll: spin(degreesPerSec)
                cleanExpr.startsWith("spin") -> {
                    val args = extractArgs(cleanExpr)
                    val dps = args.getOrNull(0) ?: 90.0f
                    baseValue + (timeSec * dps) % 360f
                }

                else -> baseValue
            }
        } catch (_: Exception) {
            baseValue
        }
    }

    private fun extractArgs(expr: String): List<Float> {
        val start = expr.indexOf('(')
        val end = expr.lastIndexOf(')')
        if (start in 0 until end) {
            val inside = expr.substring(start + 1, end)
            return inside.split(",")
                .mapNotNull { it.trim().toFloatOrNull() }
        }
        return emptyList()
    }

    /**
     * Resolves the full current transform of an EditorLayer at timeMs, applying
     * base properties, animated keyframes, and procedural expressions in harmony.
     */
    fun resolveLayerTransform(layer: EditorLayer, timeMs: Long): TransformProperties {
        val base = layer.transform

        val posX = evaluateExpression(
            layer.expression,
            AnimatableProperty.POSITION_X,
            interpolateProperty(layer.keyframes, AnimatableProperty.POSITION_X, timeMs, base.posX),
            timeMs
        )

        val posY = evaluateExpression(
            layer.expression,
            AnimatableProperty.POSITION_Y,
            interpolateProperty(layer.keyframes, AnimatableProperty.POSITION_Y, timeMs, base.posY),
            timeMs
        )

        val scale = evaluateExpression(
            layer.expression,
            AnimatableProperty.SCALE,
            interpolateProperty(layer.keyframes, AnimatableProperty.SCALE, timeMs, base.scaleX),
            timeMs
        ).coerceAtLeast(0.01f)

        val rotation = evaluateExpression(
            layer.expression,
            AnimatableProperty.ROTATION,
            interpolateProperty(layer.keyframes, AnimatableProperty.ROTATION, timeMs, base.rotation),
            timeMs
        )

        val opacity = evaluateExpression(
            layer.expression,
            AnimatableProperty.OPACITY,
            interpolateProperty(layer.keyframes, AnimatableProperty.OPACITY, timeMs, base.opacity),
            timeMs
        ).coerceIn(0f, 1f)

        return base.copy(
            posX = posX,
            posY = posY,
            scaleX = scale,
            scaleY = scale,
            rotation = rotation,
            opacity = opacity
        )
    }
}
