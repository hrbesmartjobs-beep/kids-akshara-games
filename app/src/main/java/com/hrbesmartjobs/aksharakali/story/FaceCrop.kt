package com.hrbesmartjobs.aksharakali.story

import kotlin.math.max
import kotlin.math.min

/** A circle in image pixel coordinates that frames a face. */
data class CropCircle(val cx: Float, val cy: Float, val r: Float)

/** Pure math for choosing and adjusting the face circle (unit-tested). */
object FaceCrop {

    /** Smallest allowed circle, as a fraction of the shorter image side. */
    private const val MIN_RADIUS_FRACTION = 0.06f

    /**
     * Circle around a face detected from the eye midpoint and eye distance.
     * The face centre sits a little below the eyes; the circle covers forehead to chin.
     */
    fun fromEyes(midX: Float, midY: Float, eyeDistance: Float, width: Int, height: Int): CropCircle {
        require(width > 0 && height > 0) { "Image size must be positive" }
        val r = if (eyeDistance > 0f) eyeDistance * 1.7f else min(width, height) * 0.35f
        return clamp(CropCircle(midX, midY + eyeDistance * 0.45f, r), width, height)
    }

    /** Used when no face is found: centred, slightly high (faces are usually in the upper part). */
    fun fallback(width: Int, height: Int): CropCircle {
        require(width > 0 && height > 0) { "Image size must be positive" }
        return clamp(CropCircle(width / 2f, height * 0.4f, min(width, height) * 0.35f), width, height)
    }

    /** Keeps the circle fully inside the image and within size limits. */
    fun clamp(c: CropCircle, width: Int, height: Int): CropCircle {
        val maxR = min(width, height) / 2f
        val minR = min(max(1f, min(width, height) * MIN_RADIUS_FRACTION), maxR)
        val r = c.r.coerceIn(minR, maxR)
        val cx = c.cx.coerceIn(r, width - r)
        val cy = c.cy.coerceIn(r, height - r)
        return CropCircle(cx, cy, r)
    }

    /**
     * Finger dragged the photo by (dx, dy) screen pixels inside a viewport of [viewportPx].
     * The photo follows the finger, so the circle centre moves the opposite way.
     */
    fun pan(c: CropCircle, dx: Float, dy: Float, viewportPx: Float, width: Int, height: Int): CropCircle {
        require(viewportPx > 0f) { "viewport must be positive" }
        val imagePxPerScreenPx = (2f * c.r) / viewportPx
        return clamp(c.copy(cx = c.cx - dx * imagePxPerScreenPx, cy = c.cy - dy * imagePxPerScreenPx), width, height)
    }

    /** Pinch zoom: factor > 1 zooms in (smaller circle on the photo). */
    fun zoom(c: CropCircle, factor: Float, width: Int, height: Int): CropCircle {
        if (factor <= 0f || factor.isNaN()) return clamp(c, width, height)
        return clamp(c.copy(r = c.r / factor), width, height)
    }
}
