package com.hrbesmartjobs.aksharakali.ui.story

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.hrbesmartjobs.aksharakali.story.Animal
import com.hrbesmartjobs.aksharakali.story.Feature

/**
 * Draws a simple cartoon [animal] whose face is the parent's photo ([face]).
 * Without a photo, a friendly drawn face is used. Everything is vector-drawn (no image assets).
 */
@Composable
fun AnimalCharacter(animal: Animal, face: ImageBitmap?, modifier: Modifier = Modifier) {
    Canvas(modifier) { drawAnimal(animal, face) }
}

private val Outline = Color(0xFF37474F)

private fun DrawScope.drawAnimal(animal: Animal, face: ImageBitmap?) {
    val s = size.minDimension
    val ox = (size.width - s) / 2f
    val oy = (size.height - s) / 2f
    fun p(x: Float, y: Float) = Offset(ox + x * s, oy + y * s)
    fun sz(w: Float, h: Float) = Size(w * s, h * s)

    val body = Color(animal.bodyColor)
    val darker = body.copy(red = body.red * 0.8f, green = body.green * 0.8f, blue = body.blue * 0.8f)
    val f = animal.features
    val headC = p(0.5f, 0.36f)
    val headR = 0.2f * s

    // --- behind the head ---
    if (Feature.MANE in f) {
        val mane = Color(0xFFE65100)
        for (i in 0 until 14) {
            val a = Math.toRadians(i * (360.0 / 14))
            val c = Offset(headC.x + (headR * 1.15f) * kotlin.math.cos(a).toFloat(), headC.y + (headR * 1.15f) * kotlin.math.sin(a).toFloat())
            drawCircle(mane, radius = headR * 0.42f, center = c)
        }
        drawCircle(Color(0xFFFF8F00), radius = headR * 1.2f, center = headC)
    }
    if (Feature.LONG_EARS in f) {
        for (side in listOf(-1f, 1f)) {
            rotate(degrees = side * 12f, pivot = Offset(headC.x + side * headR * 0.45f, headC.y - headR * 0.8f)) {
                val tl = Offset(headC.x + side * headR * 0.45f - 0.05f * s, headC.y - headR * 0.8f - 0.3f * s)
                drawOval(body, topLeft = tl, size = sz(0.1f, 0.32f))
                drawOval(Color(0xFFF8BBD0), topLeft = tl + Offset(0.025f * s, 0.04f * s), size = sz(0.05f, 0.22f))
                drawOval(Outline, topLeft = tl, size = sz(0.1f, 0.32f), style = Stroke(width = s * 0.008f))
            }
        }
    }
    if (Feature.ROUND_EARS in f) {
        for (side in listOf(-1f, 1f)) {
            val c = Offset(headC.x + side * headR * 0.95f, headC.y - headR * 0.85f)
            drawCircle(body, radius = headR * 0.55f, center = c)
            drawCircle(Color(0xFFF8BBD0), radius = headR * 0.33f, center = c)
        }
    }
    if (Feature.BIG_EARS in f) {
        for (side in listOf(-1f, 1f)) {
            val c = Offset(headC.x + side * headR * 1.15f, headC.y + headR * 0.1f)
            drawOval(darker, topLeft = c - Offset(headR * 0.6f, headR * 0.85f), size = Size(headR * 1.2f, headR * 1.7f))
        }
    }
    if (Feature.SIDE_EARS in f) {
        for (side in listOf(-1f, 1f)) {
            val c = Offset(headC.x + side * headR * 1.05f, headC.y)
            drawCircle(body, radius = headR * 0.35f, center = c)
            drawCircle(Color(0xFFFFCCBC), radius = headR * 0.2f, center = c)
        }
    }
    if (Feature.POINTED_EARS in f) {
        for (side in listOf(-1f, 1f)) {
            val path = Path().apply {
                moveTo(headC.x + side * headR * 0.25f, headC.y - headR * 0.85f)
                lineTo(headC.x + side * headR * 0.95f, headC.y - headR * 1.45f)
                lineTo(headC.x + side * headR * 0.95f, headC.y - headR * 0.45f)
                close()
            }
            drawPath(path, body)
            drawPath(path, Outline, style = Stroke(width = s * 0.008f))
        }
    }
    if (Feature.ANTENNAE in f) {
        for (side in listOf(-1f, 1f)) {
            val start = Offset(headC.x + side * headR * 0.35f, headC.y - headR * 0.9f)
            val end = Offset(headC.x + side * headR * 0.9f, headC.y - headR * 1.6f)
            drawLine(Outline, start, end, strokeWidth = s * 0.015f, cap = StrokeCap.Round)
            drawCircle(body, radius = s * 0.025f, center = end)
        }
    }

    // --- body ---
    if (Feature.SHELL in f) {
        val shellTl = p(0.18f, 0.52f)
        drawArc(Color(0xFF2E7D32), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = shellTl, size = sz(0.64f, 0.56f))
        for (x in listOf(0.32f, 0.5f, 0.68f)) drawCircle(Color(0xFF81C784), radius = 0.05f * s, center = p(x, 0.7f))
        drawRect(Color(0xFF66BB6A), topLeft = p(0.2f, 0.8f), size = sz(0.6f, 0.04f))
        for (x in listOf(0.26f, 0.68f)) drawOval(body, topLeft = p(x, 0.82f), size = sz(0.08f, 0.08f))
    } else if (Feature.ANTENNAE in f) {
        drawCircle(body, radius = 0.1f * s, center = p(0.5f, 0.66f))
        drawCircle(body, radius = 0.13f * s, center = p(0.5f, 0.84f))
        for (y in listOf(0.66f, 0.8f)) {
            drawLine(Outline, p(0.32f, y), p(0.68f, y + 0.04f), strokeWidth = s * 0.012f, cap = StrokeCap.Round)
        }
    } else {
        drawOval(body, topLeft = p(0.28f, 0.55f), size = sz(0.44f, 0.4f))
        drawOval(Outline, topLeft = p(0.28f, 0.55f), size = sz(0.44f, 0.4f), style = Stroke(width = s * 0.008f))
        drawOval(Color.White.copy(alpha = 0.35f), topLeft = p(0.37f, 0.63f), size = sz(0.26f, 0.26f))
        // feet
        for (x in listOf(0.33f, 0.55f)) drawOval(darker, topLeft = p(x, 0.9f), size = sz(0.12f, 0.06f))
    }
    if (Feature.WINGS in f) {
        for (side in listOf(-1f, 1f)) {
            rotate(degrees = side * -25f, pivot = p(0.5f + side * 0.2f, 0.68f)) {
                drawOval(darker, topLeft = p(0.5f + side * 0.2f - 0.07f, 0.6f), size = sz(0.14f, 0.26f))
            }
        }
    }
    if (Feature.TRUNK in f) {
        val trunk = Path().apply {
            moveTo(headC.x - headR * 0.18f, headC.y + headR * 0.75f)
            quadraticTo(headC.x - headR * 0.3f, headC.y + headR * 1.6f, headC.x + headR * 0.25f, headC.y + headR * 1.85f)
        }
        drawPath(trunk, darker, style = Stroke(width = headR * 0.32f, cap = StrokeCap.Round))
    }

    // --- head: photo or drawn face ---
    if (face != null) {
        val circle = Path().apply { addOval(Rect(headC, headR)) }
        clipPath(circle) {
            drawImage(
                image = face,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(face.width, face.height),
                dstOffset = IntOffset((headC.x - headR).toInt(), (headC.y - headR).toInt()),
                dstSize = IntSize((headR * 2).toInt(), (headR * 2).toInt()),
            )
        }
    } else {
        drawCircle(body, radius = headR, center = headC)
        val eye = headR * 0.12f
        drawCircle(Outline, radius = eye, center = headC + Offset(-headR * 0.35f, -headR * 0.1f))
        drawCircle(Outline, radius = eye, center = headC + Offset(headR * 0.35f, -headR * 0.1f))
        drawCircle(Color(0xFFF48FB1).copy(alpha = 0.6f), radius = headR * 0.15f, center = headC + Offset(-headR * 0.55f, headR * 0.25f))
        drawCircle(Color(0xFFF48FB1).copy(alpha = 0.6f), radius = headR * 0.15f, center = headC + Offset(headR * 0.55f, headR * 0.25f))
        drawArc(
            Outline, startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = headC + Offset(-headR * 0.35f, -headR * 0.05f), size = Size(headR * 0.7f, headR * 0.6f),
            style = Stroke(width = headR * 0.08f, cap = StrokeCap.Round),
        )
    }
    val ring = if (Feature.MANE in f) Color(0xFFE65100) else darker
    drawCircle(ring, radius = headR, center = headC, style = Stroke(width = s * 0.014f))
}
