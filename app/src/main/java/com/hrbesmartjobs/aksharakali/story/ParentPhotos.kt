package com.hrbesmartjobs.aksharakali.story

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.RectF
import android.media.ExifInterface
import android.media.FaceDetector
import android.net.Uri
import android.util.Log
import java.io.File
import java.io.IOException
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Parent photos for story mode.
 *
 * Privacy: photos are chosen with the system photo picker (no storage permission),
 * cropped to a small face image and saved ONLY in this app's private storage.
 * They are never uploaded, shared or included in cloud backup.
 * Face detection uses Android's built-in on-device [FaceDetector] (no extra library, no network).
 */
object ParentPhotos {

    private const val TAG = "ParentPhotos"
    private const val DIR = "parents"
    private const val FACE_SIZE = 512
    private const val EDIT_MAX_SIDE = 1600
    private const val DETECT_MAX_SIDE = 640

    fun file(context: Context, role: Role): File =
        File(File(context.filesDir, DIR), "${role.fileName}.png")

    /** Saved face for [role], or null. Call off the main thread. */
    fun loadFace(context: Context, role: Role): Bitmap? {
        val f = file(context, role)
        if (!f.isFile) return null
        return try {
            BitmapFactory.decodeFile(f.absolutePath)
        } catch (e: OutOfMemoryError) {
            Log.w(TAG, "Out of memory reading face", e)
            null
        }
    }

    fun delete(context: Context, role: Role): Boolean {
        val f = file(context, role)
        return !f.exists() || f.delete()
    }

    /**
     * Decodes the picked photo for editing: downscaled to at most [EDIT_MAX_SIDE] px
     * and rotated upright using EXIF. Returns null if it can't be read. Call off the main thread.
     */
    fun decodeForEditing(context: Context, uri: Uri): Bitmap? = try {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            null
        } else {
            var sample = 1
            while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= EDIT_MAX_SIDE) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            decoded?.let { rotateUpright(it, readOrientation(context, uri)) }
                ?.let { scaleDown(it, EDIT_MAX_SIDE) }
        }
    } catch (e: IOException) {
        Log.w(TAG, "Could not read photo", e)
        null
    } catch (e: SecurityException) {
        Log.w(TAG, "No permission for photo", e)
        null
    } catch (e: OutOfMemoryError) {
        Log.w(TAG, "Photo too large", e)
        null
    }

    /** Finds the biggest face; falls back to a centred circle if none is found. */
    fun detectFace(photo: Bitmap): CropCircle {
        return try {
            val scale = DETECT_MAX_SIDE.toFloat() / max(photo.width, photo.height)
            val s = if (scale < 1f) scale else 1f
            var w = (photo.width * s).roundToInt().coerceAtLeast(2)
            if (w % 2 != 0) w -= 1 // FaceDetector requires an even width
            val h = (photo.height * s).roundToInt().coerceAtLeast(1)
            val small = Bitmap.createScaledBitmap(photo, w, h, true)
            val rgb565 = small.copy(Bitmap.Config.RGB_565, false)
            if (small !== photo) small.recycle()

            val faces = arrayOfNulls<FaceDetector.Face>(MAX_FACES)
            val count = FaceDetector(w, h, MAX_FACES).findFaces(rgb565, faces)
            rgb565.recycle()

            val best = faces.take(count).filterNotNull()
                .filter { it.confidence() >= MIN_CONFIDENCE }
                .maxByOrNull { it.eyesDistance() }
            if (best == null) {
                FaceCrop.fallback(photo.width, photo.height)
            } else {
                val mid = PointF().also { best.getMidPoint(it) }
                val sx = photo.width.toFloat() / w
                val sy = photo.height.toFloat() / h
                FaceCrop.fromEyes(mid.x * sx, mid.y * sy, best.eyesDistance() * sx, photo.width, photo.height)
            }
        } catch (e: RuntimeException) {
            Log.w(TAG, "Face detection failed", e)
            FaceCrop.fallback(photo.width, photo.height)
        }
    }

    /** Crops [photo] to [crop], saves it as the face for [role]. Atomic write. Call off the main thread. */
    fun saveFace(context: Context, role: Role, photo: Bitmap, crop: CropCircle): Boolean {
        val c = FaceCrop.clamp(crop, photo.width, photo.height)
        val out = Bitmap.createBitmap(FACE_SIZE, FACE_SIZE, Bitmap.Config.ARGB_8888)
        return try {
            val src = Rect(
                (c.cx - c.r).roundToInt(), (c.cy - c.r).roundToInt(),
                (c.cx + c.r).roundToInt(), (c.cy + c.r).roundToInt(),
            )
            Canvas(out).drawBitmap(photo, src, RectF(0f, 0f, FACE_SIZE.toFloat(), FACE_SIZE.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
            val target = file(context, role)
            val dir = target.parentFile ?: return false
            if (!dir.isDirectory && !dir.mkdirs()) return false
            val tmp = File(dir, "${role.fileName}.tmp")
            tmp.outputStream().use { stream ->
                if (!out.compress(Bitmap.CompressFormat.PNG, 100, stream)) return false
            }
            if (target.exists() && !target.delete()) return false
            tmp.renameTo(target)
        } catch (e: IOException) {
            Log.w(TAG, "Could not save face", e)
            false
        } finally {
            out.recycle()
        }
    }

    private fun readOrientation(context: Context, uri: Uri): Int = try {
        context.contentResolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL
    } catch (e: IOException) {
        ExifInterface.ORIENTATION_NORMAL
    }

    private fun rotateUpright(bmp: Bitmap, orientation: Int): Bitmap {
        val m = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> m.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> m.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> m.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> m.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> m.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> { m.postRotate(90f); m.postScale(-1f, 1f) }
            ExifInterface.ORIENTATION_TRANSVERSE -> { m.postRotate(270f); m.postScale(-1f, 1f) }
            else -> return bmp
        }
        val rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        if (rotated !== bmp) bmp.recycle()
        return rotated
    }

    private fun scaleDown(bmp: Bitmap, maxSide: Int): Bitmap {
        val longest = max(bmp.width, bmp.height)
        if (longest <= maxSide) return bmp
        val f = maxSide.toFloat() / longest
        val scaled = Bitmap.createScaledBitmap(bmp, (bmp.width * f).roundToInt(), (bmp.height * f).roundToInt(), true)
        if (scaled !== bmp) bmp.recycle()
        return scaled
    }

    private const val MAX_FACES = 3
    private const val MIN_CONFIDENCE = 0.3f
}
