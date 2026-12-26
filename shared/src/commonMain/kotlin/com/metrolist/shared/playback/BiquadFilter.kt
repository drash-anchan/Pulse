/*
 * Pulse / Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 *
 * Biquad IIR filter (LPF/HPF) ported from Spotui / SimpMusic.
 * Based on Robert Bristow-Johnson's Audio EQ Cookbook.
 */

package com.metrolist.shared.playback

import kotlin.concurrent.Volatile
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Two cascaded Butterworth biquad stages (4th order, 24 dB/octave) for smooth
 * DJ-style crossfade transitions:
 * - Outgoing track: [FilterType.LOW_PASS] sweeps 20 kHz -> ~200 Hz
 * - Incoming track: [FilterType.HIGH_PASS] sweeps ~2 kHz -> 20 Hz
 */
class BiquadFilter {
    enum class FilterType {
        LOW_PASS,
        HIGH_PASS,
    }

    // Stage 1 coefficients
    @Volatile private var b0_1 = 1.0
    @Volatile private var b1_1 = 0.0
    @Volatile private var b2_1 = 0.0
    @Volatile private var a1_1 = 0.0
    @Volatile private var a2_1 = 0.0

    // Stage 2 coefficients
    @Volatile private var b0_2 = 1.0
    @Volatile private var b1_2 = 0.0
    @Volatile private var b2_2 = 0.0
    @Volatile private var a1_2 = 0.0
    @Volatile private var a2_2 = 0.0

    // Stage 1 per-channel state
    private var s1x1L = 0.0
    private var s1x2L = 0.0
    private var s1y1L = 0.0
    private var s1y2L = 0.0
    private var s1x1R = 0.0
    private var s1x2R = 0.0
    private var s1y1R = 0.0
    private var s1y2R = 0.0

    // Stage 2 per-channel state
    private var s2x1L = 0.0
    private var s2x2L = 0.0
    private var s2y1L = 0.0
    private var s2y2L = 0.0
    private var s2x1R = 0.0
    private var s2x2R = 0.0
    private var s2y1R = 0.0
    private var s2y2R = 0.0

    fun updateCoefficients(
        cutoffHz: Float,
        sampleRate: Int,
        q: Float = BUTTERWORTH_Q,
        type: FilterType,
    ) {
        val clampedCutoff = cutoffHz.coerceIn(20f, (sampleRate / 2f) - 1f)
        val omega = 2.0 * PI * clampedCutoff / sampleRate
        val sinOmega = sin(omega)
        val cosOmega = cos(omega)
        val alpha = sinOmega / (2.0 * q)

        val rawA0 = 1.0 + alpha
        when (type) {
            FilterType.LOW_PASS -> {
                val v = (1.0 - cosOmega) / 2.0
                b0_1 = v / rawA0
                b0_2 = b0_1
                b1_1 = (1.0 - cosOmega) / rawA0
                b1_2 = b1_1
                b2_1 = b0_1
                b2_2 = b0_1
            }

            FilterType.HIGH_PASS -> {
                val v = (1.0 + cosOmega) / 2.0
                b0_1 = v / rawA0
                b0_2 = b0_1
                b1_1 = -(1.0 + cosOmega) / rawA0
                b1_2 = b1_1
                b2_1 = b0_1
                b2_2 = b0_1
            }
        }
        a1_1 = (-2.0 * cosOmega) / rawA0
        a1_2 = a1_1
        a2_1 = (1.0 - alpha) / rawA0
        a2_2 = a2_1
    }

    fun processSampleMono(input: Double): Double {
        val mid = b0_1 * input + b1_1 * s1x1L + b2_1 * s1x2L - a1_1 * s1y1L - a2_1 * s1y2L
        s1x2L = s1x1L
        s1x1L = input
        s1y2L = s1y1L
        s1y1L = mid

        val output = b0_2 * mid + b1_2 * s2x1L + b2_2 * s2x2L - a1_2 * s2y1L - a2_2 * s2y2L
        s2x2L = s2x1L
        s2x1L = mid
        s2y2L = s2y1L
        s2y1L = output
        return output
    }

    fun processStereo(
        inputLeft: Double,
        inputRight: Double,
    ): Pair<Double, Double> {
        val midL = b0_1 * inputLeft + b1_1 * s1x1L + b2_1 * s1x2L - a1_1 * s1y1L - a2_1 * s1y2L
        s1x2L = s1x1L
        s1x1L = inputLeft
        s1y2L = s1y1L
        s1y1L = midL
        val outL = b0_2 * midL + b1_2 * s2x1L + b2_2 * s2x2L - a1_2 * s2y1L - a2_2 * s2y2L
        s2x2L = s2x1L
        s2x1L = midL
        s2y2L = s2y1L
        s2y1L = outL

        val midR = b0_1 * inputRight + b1_1 * s1x1R + b2_1 * s1x2R - a1_1 * s1y1R - a2_1 * s1y2R
        s1x2R = s1x1R
        s1x1R = inputRight
        s1y2R = s1y1R
        s1y1R = midR
        val outR = b0_2 * midR + b1_2 * s2x1R + b2_2 * s2x2R - a1_2 * s2y1R - a2_2 * s2y2R
        s2x2R = s2x1R
        s2x1R = midR
        s2y2R = s2y1R
        s2y1R = outR
        return outL to outR
    }

    fun reset() {
        s1x1L = 0.0
        s1x2L = 0.0
        s1y1L = 0.0
        s1y2L = 0.0
        s1x1R = 0.0
        s1x2R = 0.0
        s1y1R = 0.0
        s1y2R = 0.0
        s2x1L = 0.0
        s2x2L = 0.0
        s2y1L = 0.0
        s2y2L = 0.0
        s2x1R = 0.0
        s2x2R = 0.0
        s2y1R = 0.0
        s2y2R = 0.0
    }

    companion object {
        const val BUTTERWORTH_Q = 0.707f
    }
}
