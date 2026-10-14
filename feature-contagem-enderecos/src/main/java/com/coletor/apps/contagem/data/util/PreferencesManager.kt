package com.coletor.apps.contagem.data.util

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(@ApplicationContext context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("contagem_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_OPERATOR_NAME = "key_operator_name"
        private const val KEY_BEEP_ENABLED = "key_beep_enabled"
    }

    var operatorName: String
        get() = prefs.getString(KEY_OPERATOR_NAME, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_OPERATOR_NAME, value.trim()).apply()
        }

    var isBeepEnabled: Boolean
        get() = prefs.getBoolean(KEY_BEEP_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_BEEP_ENABLED, value).apply()
        }
}
