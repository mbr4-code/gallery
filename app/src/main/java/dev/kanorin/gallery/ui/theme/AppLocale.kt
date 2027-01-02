package dev.kanorin.gallery.ui.theme

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import dev.kanorin.gallery.settings.AppLanguage
import java.util.Locale

/**
 * Provides an instant in-app locale and layout direction override so switching between
 * System / العربية / English updates every `stringResource()` and RTL/LTR layout immediately
 * without restarting the Activity or losing navigation state.
 */
@Composable
fun ProvideAppLocale(language: AppLanguage, content: @Composable () -> Unit) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val systemLocale = remember { Locale.getDefault() }

    val targetLocale = remember(language, systemLocale) {
        when (language) {
            AppLanguage.SYSTEM -> systemLocale
            AppLanguage.AR -> Locale.forLanguageTag("ar")
            AppLanguage.EN -> Locale.ENGLISH
        }
    }

    val localizedConfig = remember(baseConfig, targetLocale) {
        Configuration(baseConfig).apply {
            setLocale(targetLocale)
            setLayoutDirection(targetLocale)
        }
    }

    val localizedContext = remember(baseContext, localizedConfig) {
        val configContext = baseContext.createConfigurationContext(localizedConfig)
        LocalizedContextWrapper(baseContext, configContext.resources)
    }

    val layoutDirection = if (localizedConfig.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig,
        LocalLayoutDirection provides layoutDirection,
        content = content,
    )
}

/** Keeps the Activity context chain intact while serving resources from the overridden locale. */
private class LocalizedContextWrapper(
    base: Context,
    private val localizedResources: Resources,
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
}
