package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.ui.auth.GoogleSignInHelper
import com.example.utils.createLocalizedContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name and tagline match SPARDHA LIVE`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("SPARDHA LIVE", context.getString(R.string.app_name))
    assertEquals("तयारी आजची, यश उद्याचे!", context.getString(R.string.app_tagline))
  }

  @Test
  fun `localized context switches between Marathi, Hindi, and English`() {
    val baseContext = ApplicationProvider.getApplicationContext<Context>()

    val marathiContext = baseContext.createLocalizedContext(AppLanguage.MARATHI)
    assertEquals("मुख्यपृष्ठ", marathiContext.getString(R.string.nav_home))
    assertEquals("ही सुविधा लवकरच उपलब्ध होईल.", marathiContext.getString(R.string.coming_soon_message))

    val hindiContext = baseContext.createLocalizedContext(AppLanguage.HINDI)
    assertEquals("होम", hindiContext.getString(R.string.nav_home))
    assertEquals("यह सुविधा जल्द ही उपलब्ध होगी।", hindiContext.getString(R.string.coming_soon_message))

    val englishContext = baseContext.createLocalizedContext(AppLanguage.ENGLISH)
    assertEquals("Home", englishContext.getString(R.string.nav_home))
    assertEquals("This feature will be available soon.", englishContext.getString(R.string.coming_soon_message))
  }

  @Test
  fun `resolveWebClientId returns null or non-blank client id without throwing`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val clientId = GoogleSignInHelper.resolveWebClientId(context)
    assertTrue(clientId == null || clientId.isNotBlank())
  }
}
