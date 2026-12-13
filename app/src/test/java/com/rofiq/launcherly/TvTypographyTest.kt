package com.rofiq.launcherly

import androidx.compose.ui.text.font.FontWeight
import com.rofiq.launcherly.common.text_style.OneUiSansFontFamily
import com.rofiq.launcherly.common.text_style.RobotoFontFamily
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
        assertNotEquals(RobotoFontFamily, OneUiSansFontFamily)
        assertEquals(RobotoFontFamily, tvFontFamilyForTheme(LauncherThemeStyle.GLASSMORPHISM))
        assertEquals(OneUiSansFontFamily, tvFontFamilyForTheme(LauncherThemeStyle.TIZEN_OS))
        assertEquals(RobotoFontFamily, tvFontFamilyForTheme(LauncherThemeStyle.FIRE_TV))
    }

    @Test
    fun tvTypographyTokensForTheme_appliesActiveFontFamilyToAllTokens() {
        val glassTokens = tvTypographyTokensForTheme(LauncherThemeStyle.GLASSMORPHISM)
        assertEquals(RobotoFontFamily, glassTokens.headerLarge.fontFamily)
        assertEquals(RobotoFontFamily, glassTokens.bodyLarge.fontFamily)
        assertEquals(RobotoFontFamily, glassTokens.bodyRegular.fontFamily)
        assertEquals(RobotoFontFamily, glassTokens.bodySmall.fontFamily)

        val tizenTokens = tvTypographyTokensForTheme(LauncherThemeStyle.TIZEN_OS)
        assertEquals(OneUiSansFontFamily, tizenTokens.headerLarge.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTokens.bodyLarge.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTokens.bodyRegular.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTokens.bodySmall.fontFamily)

        val fireTvTokens = tvTypographyTokensForTheme(LauncherThemeStyle.FIRE_TV)
        assertEquals(RobotoFontFamily, fireTvTokens.headerLarge.fontFamily)
        assertEquals(FontWeight.SemiBold, fireTvTokens.headerLarge.fontWeight)
        assertEquals(FontWeight.Medium, fireTvTokens.bodyLarge.fontWeight)
    }

    @Test
    fun materialTypographyForTheme_appliesActiveFontFamilyAcrossMaterialSlots() {
        val glassTypography = materialTypographyForTheme(LauncherThemeStyle.GLASSMORPHISM)
        assertEquals(RobotoFontFamily, glassTypography.displayLarge.fontFamily)
        assertEquals(RobotoFontFamily, glassTypography.headlineMedium.fontFamily)
        assertEquals(RobotoFontFamily, glassTypography.titleMedium.fontFamily)
        assertEquals(RobotoFontFamily, glassTypography.bodyLarge.fontFamily)
        assertEquals(RobotoFontFamily, glassTypography.bodyMedium.fontFamily)
        assertEquals(RobotoFontFamily, glassTypography.labelSmall.fontFamily)

        val tizenTypography = materialTypographyForTheme(LauncherThemeStyle.TIZEN_OS)
        assertEquals(OneUiSansFontFamily, tizenTypography.displayLarge.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.headlineMedium.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.titleMedium.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.bodyLarge.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.bodyMedium.fontFamily)
        assertEquals(OneUiSansFontFamily, tizenTypography.labelSmall.fontFamily)

        val fireTvTypography = materialTypographyForTheme(LauncherThemeStyle.FIRE_TV)
        assertEquals(RobotoFontFamily, fireTvTypography.displayLarge.fontFamily)
        assertEquals(RobotoFontFamily, fireTvTypography.bodyLarge.fontFamily)
    }
}
