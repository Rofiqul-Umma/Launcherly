package com.rofiq.launcherly.common.text_style

import androidx.annotation.FontRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rofiq.launcherly.R
import com.rofiq.launcherly.features.home_layout.model.LauncherThemeStyle

@OptIn(ExperimentalTextApi::class)
private fun buildVariableWeightFontFamily(@FontRes resId: Int): FontFamily = FontFamily(
    listOf(
        FontWeight.Thin,
        FontWeight.ExtraLight,
        FontWeight.Light,
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.SemiBold,
        FontWeight.Bold,
        FontWeight.ExtraBold,
        FontWeight.Black,
    ).map { weight ->
        Font(
            resId = resId,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    },
)

val GoogleSansFlexFontFamily: FontFamily = buildVariableWeightFontFamily(R.font.google_sans_flex_vf)

val OneUiSansFontFamily: FontFamily = buildVariableWeightFontFamily(R.font.one_ui_sans_vf)

@Immutable
data class TvTypographyTokens(
    val headerLarge: TextStyle,
    val bodyLarge: TextStyle,
    val bodyRegular: TextStyle,
    val bodySmall: TextStyle,
)

private fun buildTvTypographyTokens(fontFamily: FontFamily): TvTypographyTokens = TvTypographyTokens(
    headerLarge = TextStyle(
        fontFamily = fontFamily,
        fontSize = 28.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp,
    ),
    bodyRegular = TextStyle(
        fontFamily = fontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = fontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp,
    ),
)

private fun buildMaterialTypography(fontFamily: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily),
    )
}

private val GoogleSansFlexTypographyTokens = buildTvTypographyTokens(GoogleSansFlexFontFamily)
private val OneUiSansTypographyTokens = buildTvTypographyTokens(OneUiSansFontFamily)
private val FireTvTypographyTokens = TvTypographyTokens(
    headerLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontSize = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.4).sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp,
    ),
    bodyRegular = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
    ),
)

private val GoogleSansFlexMaterialTypography = buildMaterialTypography(GoogleSansFlexFontFamily)
private val OneUiSansMaterialTypography = buildMaterialTypography(OneUiSansFontFamily)
private val ZenTypographyTokens = TvTypographyTokens(
    headerLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontSize = 28.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = 0.25.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.2.sp,
    ),
    bodyRegular = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.2.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = GoogleSansFlexFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.25.sp,
    ),
)

fun tvFontFamilyForTheme(themeStyle: LauncherThemeStyle): FontFamily = when (themeStyle) {
    LauncherThemeStyle.TIZEN_OS -> OneUiSansFontFamily
    LauncherThemeStyle.GLASSMORPHISM, LauncherThemeStyle.FIRE_TV, LauncherThemeStyle.ZEN_MODE ->
        GoogleSansFlexFontFamily
}

fun tvTypographyTokensForTheme(themeStyle: LauncherThemeStyle): TvTypographyTokens = when (themeStyle) {
    LauncherThemeStyle.TIZEN_OS -> OneUiSansTypographyTokens
    LauncherThemeStyle.FIRE_TV -> FireTvTypographyTokens
    LauncherThemeStyle.ZEN_MODE -> ZenTypographyTokens
    LauncherThemeStyle.GLASSMORPHISM -> GoogleSansFlexTypographyTokens
}

fun materialTypographyForTheme(themeStyle: LauncherThemeStyle): Typography = when (themeStyle) {
    LauncherThemeStyle.TIZEN_OS -> OneUiSansMaterialTypography
    LauncherThemeStyle.GLASSMORPHISM, LauncherThemeStyle.FIRE_TV, LauncherThemeStyle.ZEN_MODE ->
        GoogleSansFlexMaterialTypography
}

val LocalTvTypography = staticCompositionLocalOf { GoogleSansFlexTypographyTokens }

object TVTypography {
    val HeaderLarge: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalTvTypography.current.headerLarge

    val BodyLarge: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalTvTypography.current.bodyLarge

    val BodyRegular: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalTvTypography.current.bodyRegular

    val BodySmall: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalTvTypography.current.bodySmall
}

@Composable
fun ProvideTvTypography(
    themeStyle: LauncherThemeStyle,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalTvTypography provides tvTypographyTokensForTheme(themeStyle),
    ) {
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme,
            shapes = MaterialTheme.shapes,
            typography = materialTypographyForTheme(themeStyle),
            content = content,
        )
    }
}
