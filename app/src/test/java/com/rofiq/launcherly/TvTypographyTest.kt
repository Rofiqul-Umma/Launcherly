package com.rofiq.launcherly

import androidx.compose.ui.text.font.FontWeight
import com.rofiq.launcherly.common.text_style.GoogleSansFlexFontFamily
import com.rofiq.launcherly.common.text_style.OneUiSansFontFamily
import com.rofiq.launcherly.common.text_style.materialTypographyForTheme
import com.rofiq.launcherly.common.text_style.tvFontFamilyForTheme
import com.rofiq.launcherly.common.text_style.tvTypographyTokensForTheme
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TvTypographyTest {

    @Test
    fun tvFontFamilyForTheme_mapsThemesToExpectedFontFamilies() {
        assertNotEquals(GoogleSansFlexFontFamily, OneUiSansFontFamily)
        assertEquals(GoogleSansFlexFontFamily, tvFontFamilyForTheme(LauncherThemeStyle.GLASSMORPHISM))
        assertEquals(OneUiSansFontFamily, tvFontFamilyForTheme(LauncherThemeStyle.TIZEN_OS))
        assertEquals(GoogleSansFlexFontFamily, tvFontFamilyForTheme(LauncherThemeStyle.FIRE_TV))
        assertEquals(GoogleSansFlexFontFamily, tvFontFamilyForTheme(LauncherThemeStyle.ZEN_MODE))
    }

    @Test
    fun tvTypographyTokensForTheme_appliesActiveFontFamilyToAllTokens() {
        val glassTokens = tvTypographyTokensForTheme(LauncherThemeStyle.GLASSMORPHISM)
        assertEquals(GoogleSansFlexFontFamily, glassTokens.headerLarge.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, glassTokens.bodyLarge.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, glassTokens.bodyRegular.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, glassTokens.bodySmall.fontFamily)

        val tizenTokens = tvTypographyTokensForTheme(LauncherThemeStyle.TIZEN_OS)
        assertEquals(OneUiSansFontFamily, tizenTokens.headerLarge.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTokens.bodyLarge.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTokens.bodyRegular.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTokens.bodySmall.fontFamily)

        val fireTvTokens = tvTypographyTokensForTheme(LauncherThemeStyle.FIRE_TV)
        assertEquals(GoogleSansFlexFontFamily, fireTvTokens.headerLarge.fontFamily)
        assertEquals(FontWeight.SemiBold, fireTvTokens.headerLarge.fontWeight)
        assertEquals(FontWeight.Medium, fireTvTokens.bodyLarge.fontWeight)

        val zenTokens = tvTypographyTokensForTheme(LauncherThemeStyle.ZEN_MODE)
        assertEquals(GoogleSansFlexFontFamily, zenTokens.headerLarge.fontFamily)
        assertEquals(FontWeight.Light, zenTokens.headerLarge.fontWeight)
        assertEquals(GoogleSansFlexFontFamily, zenTokens.bodyLarge.fontFamily)
    }

    @Test
    fun materialTypographyForTheme_appliesActiveFontFamilyAcrossMaterialSlots() {
        val glassTypography = materialTypographyForTheme(LauncherThemeStyle.GLASSMORPHISM)
        assertEquals(GoogleSansFlexFontFamily, glassTypography.displayLarge.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, glassTypography.headlineMedium.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, glassTypography.titleMedium.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, glassTypography.bodyLarge.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, glassTypography.bodyMedium.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, glassTypography.labelSmall.fontFamily)

        val tizenTypography = materialTypographyForTheme(LauncherThemeStyle.TIZEN_OS)
        assertEquals(OneUiSansFontFamily, tizenTypography.displayLarge.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.headlineMedium.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.titleMedium.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.bodyLarge.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.bodyMedium.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.labelSmall.fontFamily)

        val fireTvTypography = materialTypographyForTheme(LauncherThemeStyle.FIRE_TV)
        assertEquals(GoogleSansFlexFontFamily, fireTvTypography.displayLarge.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, fireTvTypography.bodyLarge.fontFamily)

        val zenTypography = materialTypographyForTheme(LauncherThemeStyle.ZEN_MODE)
        assertEquals(GoogleSansFlexFontFamily, zenTypography.displayLarge.fontFamily)
        assertEquals(GoogleSansFlexFontFamily, zenTypography.bodyLarge.fontFamily)
    }
}
