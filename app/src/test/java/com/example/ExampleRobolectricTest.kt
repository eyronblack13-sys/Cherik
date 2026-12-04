package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.example.model.CosmeticsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name localized in english and persian`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Shadow Crew", context.getString(R.string.app_name))

        val faConfig = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("fa"))
        }
        val faContext = context.createConfigurationContext(faConfig)
        assertEquals("خدمه سایه", faContext.getString(R.string.app_name))
    }

    @Test
    fun `presets catalog resolves non blank bilingual labels`() {
        assertTrue(CosmeticsCatalog.presets.size >= 24)
        CosmeticsCatalog.presets.forEach { preset ->
            assertTrue(preset.nameEn.isNotBlank())
            assertTrue(preset.nameFa.isNotBlank())
        }
    }
}
