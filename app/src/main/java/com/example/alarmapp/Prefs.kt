package com.example.alarmapp

import android.content.Context

object Prefs {
    private const val PREF = "alarmapp_pref"
    private const val KEY = "user_id"

    fun getId(ctx: Context): String? =
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString(KEY, null)

    fun setId(ctx: Context, id: String) {
        ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .edit().putString(KEY, id).apply()
    }
}
