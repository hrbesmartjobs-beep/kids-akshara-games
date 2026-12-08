package com.hrbesmartjobs.aksharakali.game

import android.content.Context
import androidx.core.content.edit

/** Total stars earned, kept only on this phone (no account, no internet). */
class StarStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("progress", Context.MODE_PRIVATE)

    fun total(): Int = prefs.getInt(KEY_TOTAL, 0)

    fun add(stars: Int): Int {
        require(stars >= 0) { "stars must be >= 0" }
        val updated = total() + stars
        prefs.edit { putInt(KEY_TOTAL, updated) }
        return updated
    }

    private companion object {
        const val KEY_TOTAL = "total_stars"
    }
}
