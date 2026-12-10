package com.rishiz.stocklive.presentation.theme

import androidx.compose.runtime.Immutable
import com.rishiz.stocklive.domain.model.MotionMode


/** One extra outline stroke under the chart line; stacking a few of them reads as neon glow. */
@Immutable
data class GlowPass(val widthDp: Float, val alpha: Float)

/**
 * Every motion knob in one place. Calm is the realistic default; Lively adds ripples,
 * particles, price bubbles and the traveling row sweep.
 */
@Immutable
data class MotionSpec(
    val glow: List<GlowPass>,
    val lineAlpha: Float,
    val coreAlpha: Float,
    val idleRingAlpha: Float,
    val rippleCount: Int,
    val rippleAlpha: Float,
    val rippleMs: Int,
    val rippleRadiusDp: Float,
    val particlesPerTick: Int,
    val headHotMs: Int,
    val rollTravel: Float,
    val rowFlashMs: Int,
    val showSweep: Boolean,
    val showDeltaBubble: Boolean,
    val sparkGlow: Boolean,
    val tapeGlow: Boolean,
    val orbDriftMs: Int,
    val orbAlpha: Float,
) {
    companion object {
        val Calm = MotionSpec(
            glow = listOf(GlowPass(6f, 0.10f), GlowPass(3.5f, 0.20f)),
            lineAlpha = 0.80f,
            coreAlpha = 0.40f,
            idleRingAlpha = 0.16f,
            rippleCount = 1,
            rippleAlpha = 0.32f,
            rippleMs = 1_200,
            rippleRadiusDp = 20f,
            particlesPerTick = 0,
            headHotMs = 500,
            rollTravel = 0.32f,
            rowFlashMs = 1_100,
            showSweep = false,
            showDeltaBubble = false,
            sparkGlow = false,
            tapeGlow = false,
            orbDriftMs = 42_000,
            orbAlpha = 0.5f,
        )

        val Lively = MotionSpec(
            glow = listOf(GlowPass(10f, 0.10f), GlowPass(6.5f, 0.16f), GlowPass(4f, 0.26f)),
            lineAlpha = 0.90f,
            coreAlpha = 0.85f,
            idleRingAlpha = 0.35f,
            rippleCount = 6,
            rippleAlpha = 0.75f,
            rippleMs = 900,
            rippleRadiusDp = 28f,
            particlesPerTick = 5,
            headHotMs = 600,
            rollTravel = 0.5f,
            rowFlashMs = 900,
            showSweep = true,
            showDeltaBubble = true,
            sparkGlow = true,
            tapeGlow = true,
            orbDriftMs = 18_000,
            orbAlpha = 1f,
        )
    }
}

fun MotionMode.spec(): MotionSpec = when (this) {
    MotionMode.CALM -> MotionSpec.Calm
    MotionMode.LIVELY -> MotionSpec.Lively
}
