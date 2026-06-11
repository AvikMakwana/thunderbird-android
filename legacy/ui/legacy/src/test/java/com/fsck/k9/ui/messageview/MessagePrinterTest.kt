package com.fsck.k9.ui.messageview

import android.content.Context
import android.os.Build
import android.provider.Settings
import assertk.assertThat
import assertk.assertions.isEqualTo
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import net.thunderbird.core.android.testing.RobolectricTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@Config(
    qualifiers = "de-rDE",
    sdk = [Build.VERSION_CODES.S],
)
class MessagePrinterTest : RobolectricTest() {

    private val context: Context = RuntimeEnvironment.getApplication().applicationContext
    private val testSubject = MessagePrinter(
        context = context,
        appName = "Thunderbird",
        noSubjectText = "No subject",
    )

    private lateinit var originalLocale: Locale
    private lateinit var originalTimeZone: TimeZone
    private var originalTimeFormat: String? = null

    @Before
    fun setUp() {
        originalLocale = Locale.getDefault()
        originalTimeZone = TimeZone.getDefault()
        originalTimeFormat = Settings.System.getString(context.contentResolver, Settings.System.TIME_12_24)

        Locale.setDefault(Locale.GERMANY)
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Berlin"))
        Settings.System.putString(context.contentResolver, Settings.System.TIME_12_24, "24")
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
        TimeZone.setDefault(originalTimeZone)
        Settings.System.putString(context.contentResolver, Settings.System.TIME_12_24, originalTimeFormat)
    }

    @Test
    fun `formatSentDate should use device locale and time format preference`() {
        val date = LocalDateTime.parse("2020-12-31T15:45")
            .atZone(ZoneId.of("Europe/Berlin"))
            .toInstant()
            .let(Date::from)

        val result = testSubject.formatSentDate(date)

        assertThat(result).isEqualTo("31.12.20, 15:45")
    }
}
