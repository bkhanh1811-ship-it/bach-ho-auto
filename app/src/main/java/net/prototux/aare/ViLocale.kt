package net.prototux.aare

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/**
 * Bạch Hổ Auto always shows Vietnamese, whatever language the phone uses: the target
 * phones run a Chinese domestic ROM, so following the system language would leave the
 * whole app in Chinese or English. On Android 13+ the per-app language is set through
 * [LocaleManager] (covers services and notifications too); every entry point also wraps
 * its base context so the first screen is already Vietnamese.
 */
object ViLocale {
    val locale: Locale = Locale.forLanguageTag("vi-VN")

    fun wrap(base: Context): Context {
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLocales(LocaleList(locale))
        return base.createConfigurationContext(config)
    }

    /** Persist Vietnamese as this app's language (Android 13+), once. */
    fun applyAppLanguage(context: Context) {
        Locale.setDefault(locale)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        runCatching {
            val manager = context.getSystemService(LocaleManager::class.java) ?: return
            val current = manager.applicationLocales
            if (current.isEmpty || current[0]?.language != locale.language)
                manager.applicationLocales = LocaleList.forLanguageTags("vi-VN")
        }
    }
}
