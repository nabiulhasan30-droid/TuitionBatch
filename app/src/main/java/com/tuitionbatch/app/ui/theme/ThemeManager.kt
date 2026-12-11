package com.tuitionbatch.app.ui.theme

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.tuitionbatch.app.R
import java.util.Calendar

enum class ThemeArtType {
    CYBER_STARS,
    AURORA_WAVES,
    COSMIC_NEBULA,
    SUNSET_HORIZON,
    OCEAN_ABYSS,
    OBSIDIAN_GOLD,
    CYBERPUNK_GRID,
    TITANIUM_MATRIX,
    EMERALD_VELVET,
    FROST_LIGHT
}

enum class CardThickness(
    val label: String,
    val verticalPaddingDp: Int,
    val titleSizeSp: Float,
    val cornerRadiusDp: Int
) {
    SLIM("Slim", 7, 14.5f, 14),
    NORMAL("Balanced", 12, 16f, 18),
    THICK("Spacious", 19, 17.5f, 22)
}

enum class CardStyleType(val label: String, val subtitle: String) {
    GLASS("Frosted Glass", "Translucent blur & specular highlight"),
    NEON_OUTLINE("Neon Frame", "Deep core with glowing border"),
    GRADIENT_PILL("Gradient Sweep", "Rich dual-tone color blend"),
    MINIMAL_STRIPE("Minimal Stripe", "Clean flat card with bold bar"),
    ELEVATED_CLASSIC("Elevated Depth", "Crisp solid card with border")
}

data class AppThemeConfig(
    val id: Int,
    val name: String,
    val subtitle: String,
    val isDark: Boolean,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val statusBarColor: Color,
    val backgroundBrush: Brush,
    val cardBackground: Color,
    val cardGradientBrush: Brush,
    val cardBorderBrush: Brush,
    val textPrimary: Color,
    val textSecondary: Color,
    val liveGlowColor: Color,
    val previewColors: List<Color>,
    val backgroundType: ThemeArtType,
    val backgroundDrawableRes: Int = R.drawable.bg_theme_cyber_midnight,
    val fontFamily: FontFamily = FontFamily.SansSerif,
    val headerTitleColor: Color = primary,
    val englishDateColor: Color = textPrimary,
    val bengaliDateColor: Color = accent,
    val arabicDateColor: Color = secondary,
    val batchTitleColor: Color = textPrimary,
    val startTimeColor: Color = primary,
    val endTimeColor: Color = accent,
    val callIconColor: Color = secondary,
    val locationTextColor: Color = textSecondary,
    val tabSelectedBg: Color = primary,
    val tabSelectedTextColor: Color = if (isDark) Color(0xFF0F172A) else Color.White,
    val tabUnselectedTextColor: Color = textSecondary
) {
    val cardBorder: Color get() = primary.copy(alpha = 0.35f)
    val textColor: Color get() = textPrimary
    val subtextColor: Color get() = textSecondary
    val timeCapsuleColor: Color get() = startTimeColor
}

object ThemeManager {
    private const val PREFS_NAME = "tuition_theme_prefs"
    private const val KEY_THEME_ID = "selected_theme_id"
    private const val KEY_DAY_THICKNESS_PREFIX = "day_thickness_"
    private const val KEY_DAY_STYLE_PREFIX = "day_card_style_"

    private val allDays = listOf(
        Calendar.SATURDAY, Calendar.SUNDAY, Calendar.MONDAY,
        Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY
    )

    val themes = listOf(
        // 1. Cyber Midnight (Monospace Tech)
        AppThemeConfig(
            id = 0,
            name = "Cyber Midnight",
            subtitle = "Deep space cyan, emerald call & neon pink",
            isDark = true,
            primary = Color(0xFF00F0FF),
            secondary = Color(0xFF818CF8),
            accent = Color(0xFFFF007A),
            statusBarColor = Color(0xFF040714),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF040714), Color(0xFF0B132B), Color(0xFF02040A))
            ),
            cardBackground = Color(0xFF0F1A36).copy(alpha = 0.84f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF14244B).copy(alpha = 0.88f), Color(0xFF0D1730).copy(alpha = 0.80f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF00F0FF).copy(alpha = 0.85f), Color(0xFF818CF8).copy(alpha = 0.4f), Color(0xFFFF007A).copy(alpha = 0.25f))
            ),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF94A3B8),
            liveGlowColor = Color(0xFF00F0FF),
            previewColors = listOf(Color(0xFF040714), Color(0xFF00F0FF), Color(0xFF22C55E)),
            backgroundType = ThemeArtType.CYBER_STARS,
            backgroundDrawableRes = R.drawable.bg_theme_cyber_midnight,
            fontFamily = FontFamily.Monospace,
            headerTitleColor = Color(0xFF00F0FF),
            englishDateColor = Color(0xFFF8FAFC),
            bengaliDateColor = Color(0xFFFF007A),
            arabicDateColor = Color(0xFF818CF8),
            batchTitleColor = Color(0xFFF8FAFC),
            startTimeColor = Color(0xFF00F0FF),
            endTimeColor = Color(0xFFF472B6),
            callIconColor = Color(0xFF22C55E),
            locationTextColor = Color(0xFF7DD3FC),
            tabSelectedBg = Color(0xFF818CF8),
            tabSelectedTextColor = Color(0xFF02040A),
            tabUnselectedTextColor = Color(0xFF94A3B8)
        ),

        // 2. Royal Aurora (Serif Luxury)
        AppThemeConfig(
            id = 1,
            name = "Royal Aurora",
            subtitle = "Northern lights emerald, amber time & coral call",
            isDark = true,
            primary = Color(0xFF10B981),
            secondary = Color(0xFF06B6D4),
            accent = Color(0xFFFBBF24),
            statusBarColor = Color(0xFF021614),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF021614), Color(0xFF042B25), Color(0xFF010E0C))
            ),
            cardBackground = Color(0xFF09332C).copy(alpha = 0.84f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF0E453C).copy(alpha = 0.88f), Color(0xFF072722).copy(alpha = 0.80f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF10B981).copy(alpha = 0.85f), Color(0xFF06B6D4).copy(alpha = 0.4f), Color(0xFFFBBF24).copy(alpha = 0.25f))
            ),
            textPrimary = Color(0xFFECFDF5),
            textSecondary = Color(0xFF6EE7B7),
            liveGlowColor = Color(0xFF10B981),
            previewColors = listOf(Color(0xFF021614), Color(0xFF10B981), Color(0xFFFBBF24)),
            backgroundType = ThemeArtType.AURORA_WAVES,
            backgroundDrawableRes = R.drawable.bg_theme_royal_aurora,
            fontFamily = FontFamily.Serif,
            headerTitleColor = Color(0xFF10B981),
            englishDateColor = Color(0xFFECFDF5),
            bengaliDateColor = Color(0xFFFBBF24),
            arabicDateColor = Color(0xFF38BDF8),
            batchTitleColor = Color(0xFFECFDF5),
            startTimeColor = Color(0xFFFBBF24),
            endTimeColor = Color(0xFF38BDF8),
            callIconColor = Color(0xFFFB7185),
            locationTextColor = Color(0xFFA7F3D0),
            tabSelectedBg = Color(0xFF10B981),
            tabSelectedTextColor = Color(0xFF010E0C),
            tabUnselectedTextColor = Color(0xFF6EE7B7)
        ),

        // 3. Cosmic Nebula (Clean SansSerif)
        AppThemeConfig(
            id = 2,
            name = "Cosmic Nebula",
            subtitle = "Galaxy violet, sky time & mint call",
            isDark = true,
            primary = Color(0xFFC084FC),
            secondary = Color(0xFFF472B6),
            accent = Color(0xFF38BDF8),
            statusBarColor = Color(0xFF130422),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF130422), Color(0xFF28074B), Color(0xFF0B0115))
            ),
            cardBackground = Color(0xFF2B0E4C).copy(alpha = 0.84f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF3B1566).copy(alpha = 0.88f), Color(0xFF200938).copy(alpha = 0.80f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFE879F9).copy(alpha = 0.85f), Color(0xFF38BDF8).copy(alpha = 0.45f), Color(0xFF130422).copy(alpha = 0.1f))
            ),
            textPrimary = Color(0xFFFAF5FF),
            textSecondary = Color(0xFFD8B4FE),
            liveGlowColor = Color(0xFFE879F9),
            previewColors = listOf(Color(0xFF130422), Color(0xFFC084FC), Color(0xFF34D399)),
            backgroundType = ThemeArtType.COSMIC_NEBULA,
            backgroundDrawableRes = R.drawable.bg_theme_cosmic_nebula,
            fontFamily = FontFamily.SansSerif,
            headerTitleColor = Color(0xFFC084FC),
            englishDateColor = Color(0xFFFAF5FF),
            bengaliDateColor = Color(0xFFF472B6),
            arabicDateColor = Color(0xFF38BDF8),
            batchTitleColor = Color(0xFFFAF5FF),
            startTimeColor = Color(0xFF38BDF8),
            endTimeColor = Color(0xFFF472B6),
            callIconColor = Color(0xFF34D399),
            locationTextColor = Color(0xFFE9D5FF),
            tabSelectedBg = Color(0xFFF472B6),
            tabSelectedTextColor = Color(0xFF130422),
            tabUnselectedTextColor = Color(0xFFD8B4FE)
        ),

        // 4. Sunset Horizon (Serif Warm)
        AppThemeConfig(
            id = 3,
            name = "Sunset Horizon",
            subtitle = "Twilight crimson, sunlight time & cyan call",
            isDark = true,
            primary = Color(0xFFFB923C),
            secondary = Color(0xFFF43F5E),
            accent = Color(0xFFFDE047),
            statusBarColor = Color(0xFF22050B),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF22050B), Color(0xFF3E0816), Color(0xFF140206))
            ),
            cardBackground = Color(0xFF3B0C18).copy(alpha = 0.84f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF501222).copy(alpha = 0.88f), Color(0xFF2A0610).copy(alpha = 0.80f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFFB923C).copy(alpha = 0.85f), Color(0xFFF43F5E).copy(alpha = 0.45f), Color(0xFFFDE047).copy(alpha = 0.25f))
            ),
            textPrimary = Color(0xFFFFF1F2),
            textSecondary = Color(0xFFFDA4AF),
            liveGlowColor = Color(0xFFFB7185),
            previewColors = listOf(Color(0xFF22050B), Color(0xFFFB923C), Color(0xFFFDE047)),
            backgroundType = ThemeArtType.SUNSET_HORIZON,
            backgroundDrawableRes = R.drawable.bg_theme_sunset_horizon,
            fontFamily = FontFamily.Serif,
            headerTitleColor = Color(0xFFFB923C),
            englishDateColor = Color(0xFFFFF1F2),
            bengaliDateColor = Color(0xFFFDE047),
            arabicDateColor = Color(0xFF38BDF8),
            batchTitleColor = Color(0xFFFFF1F2),
            startTimeColor = Color(0xFFFDE047),
            endTimeColor = Color(0xFFFB7185),
            callIconColor = Color(0xFF2DD4BF),
            locationTextColor = Color(0xFFFECDD3),
            tabSelectedBg = Color(0xFFF43F5E),
            tabSelectedTextColor = Color(0xFFFFFFFF),
            tabUnselectedTextColor = Color(0xFFFDA4AF)
        ),

        // 5. Sapphire Ocean (Default Clean)
        AppThemeConfig(
            id = 4,
            name = "Sapphire Ocean",
            subtitle = "Deep ocean aqua, amber time & emerald call",
            isDark = true,
            primary = Color(0xFF38BDF8),
            secondary = Color(0xFF818CF8),
            accent = Color(0xFF34D399),
            statusBarColor = Color(0xFF021220),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF021220), Color(0xFF08223B), Color(0xFF010A12))
            ),
            cardBackground = Color(0xFF0B2B4A).copy(alpha = 0.84f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF103A63).copy(alpha = 0.88f), Color(0xFF071F36).copy(alpha = 0.80f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.85f), Color(0xFF34D399).copy(alpha = 0.45f), Color(0xFF021220).copy(alpha = 0.1f))
            ),
            textPrimary = Color(0xFFF0F9FF),
            textSecondary = Color(0xFF7DD3FC),
            liveGlowColor = Color(0xFF38BDF8),
            previewColors = listOf(Color(0xFF021220), Color(0xFF38BDF8), Color(0xFFFBBF24)),
            backgroundType = ThemeArtType.OCEAN_ABYSS,
            backgroundDrawableRes = R.drawable.bg_theme_sapphire_ocean,
            fontFamily = FontFamily.Default,
            headerTitleColor = Color(0xFF38BDF8),
            englishDateColor = Color(0xFFF0F9FF),
            bengaliDateColor = Color(0xFF34D399),
            arabicDateColor = Color(0xFF818CF8),
            batchTitleColor = Color(0xFFF0F9FF),
            startTimeColor = Color(0xFF38BDF8),
            endTimeColor = Color(0xFFFBBF24),
            callIconColor = Color(0xFF34D399),
            locationTextColor = Color(0xFFBAE6FD),
            tabSelectedBg = Color(0xFF38BDF8),
            tabSelectedTextColor = Color(0xFF021220),
            tabUnselectedTextColor = Color(0xFF7DD3FC)
        ),

        // 6. Obsidian Gold (Classic Serif)
        AppThemeConfig(
            id = 5,
            name = "Obsidian Gold",
            subtitle = "Carbon black, pure gold & emerald call",
            isDark = true,
            primary = Color(0xFFF59E0B),
            secondary = Color(0xFFFDE68A),
            accent = Color(0xFFEF4444),
            statusBarColor = Color(0xFF0C0A07),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF0C0A07), Color(0xFF19150E), Color(0xFF060503))
            ),
            cardBackground = Color(0xFF211D15).copy(alpha = 0.86f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF2E271B).copy(alpha = 0.90f), Color(0xFF17130D).copy(alpha = 0.82f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFF59E0B).copy(alpha = 0.85f), Color(0xFFFDE68A).copy(alpha = 0.45f), Color(0xFF0C0A07).copy(alpha = 0.1f))
            ),
            textPrimary = Color(0xFFFFFBEB),
            textSecondary = Color(0xFFD6D3D1),
            liveGlowColor = Color(0xFFFBBF24),
            previewColors = listOf(Color(0xFF0C0A07), Color(0xFFF59E0B), Color(0xFF10B981)),
            backgroundType = ThemeArtType.OBSIDIAN_GOLD,
            backgroundDrawableRes = R.drawable.bg_theme_obsidian_gold,
            fontFamily = FontFamily.Serif,
            headerTitleColor = Color(0xFFF59E0B),
            englishDateColor = Color(0xFFFFFBEB),
            bengaliDateColor = Color(0xFFFDE68A),
            arabicDateColor = Color(0xFFF87171),
            batchTitleColor = Color(0xFFFFFBEB),
            startTimeColor = Color(0xFFFBBF24),
            endTimeColor = Color(0xFFF87171),
            callIconColor = Color(0xFF10B981),
            locationTextColor = Color(0xFFE7E5E4),
            tabSelectedBg = Color(0xFFF59E0B),
            tabSelectedTextColor = Color(0xFF0C0A07),
            tabUnselectedTextColor = Color(0xFFD6D3D1)
        ),

        // 7. Cyberpunk Synthwave (Monospace Neon)
        AppThemeConfig(
            id = 6,
            name = "Cyberpunk Synthwave",
            subtitle = "Neon magenta, laser cyan & electric lime",
            isDark = true,
            primary = Color(0xFFFF0055),
            secondary = Color(0xFF00F0FF),
            accent = Color(0xFFB026FF),
            statusBarColor = Color(0xFF140108),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF140108), Color(0xFF260212), Color(0xFF0A0004))
            ),
            cardBackground = Color(0xFF300619).copy(alpha = 0.84f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF450A26).copy(alpha = 0.88f), Color(0xFF200310).copy(alpha = 0.80f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF0055).copy(alpha = 0.85f), Color(0xFF00F0FF).copy(alpha = 0.5f), Color(0xFFB026FF).copy(alpha = 0.3f))
            ),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFF9A8D4),
            liveGlowColor = Color(0xFFFF0055),
            previewColors = listOf(Color(0xFF140108), Color(0xFFFF0055), Color(0xFFA3E635)),
            backgroundType = ThemeArtType.CYBERPUNK_GRID,
            backgroundDrawableRes = R.drawable.bg_theme_cyberpunk_neon,
            fontFamily = FontFamily.Monospace,
            headerTitleColor = Color(0xFFFF0055),
            englishDateColor = Color(0xFFFFFFFF),
            bengaliDateColor = Color(0xFF00F0FF),
            arabicDateColor = Color(0xFFD8B4FE),
            batchTitleColor = Color(0xFFFFFFFF),
            startTimeColor = Color(0xFF00F0FF),
            endTimeColor = Color(0xFFFF0055),
            callIconColor = Color(0xFFA3E635),
            locationTextColor = Color(0xFFFBCFE8),
            tabSelectedBg = Color(0xFF00F0FF),
            tabSelectedTextColor = Color(0xFF140108),
            tabUnselectedTextColor = Color(0xFFF9A8D4)
        ),

        // 8. Titanium Prism (SansSerif Crisp)
        AppThemeConfig(
            id = 7,
            name = "Titanium Prism",
            subtitle = "Spectrum violet, amber time & rose call",
            isDark = true,
            primary = Color(0xFF38BDF8),
            secondary = Color(0xFFA855F7),
            accent = Color(0xFFFBBF24),
            statusBarColor = Color(0xFF070B18),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF070B18), Color(0xFF111936), Color(0xFF04060E))
            ),
            cardBackground = Color(0xFF141F42).copy(alpha = 0.84f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF1C2C5E).copy(alpha = 0.88f), Color(0xFF0F1733).copy(alpha = 0.80f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.85f), Color(0xFFA855F7).copy(alpha = 0.6f), Color(0xFFFBBF24).copy(alpha = 0.4f))
            ),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFBAE6FD),
            liveGlowColor = Color(0xFF38BDF8),
            previewColors = listOf(Color(0xFF070B18), Color(0xFFA855F7), Color(0xFFFB7185)),
            backgroundType = ThemeArtType.TITANIUM_MATRIX,
            backgroundDrawableRes = R.drawable.bg_theme_titanium_minimal,
            fontFamily = FontFamily.SansSerif,
            headerTitleColor = Color(0xFF38BDF8),
            englishDateColor = Color(0xFFF8FAFC),
            bengaliDateColor = Color(0xFFFBBF24),
            arabicDateColor = Color(0xFFC084FC),
            batchTitleColor = Color(0xFFF8FAFC),
            startTimeColor = Color(0xFFFBBF24),
            endTimeColor = Color(0xFFC084FC),
            callIconColor = Color(0xFFFB7185),
            locationTextColor = Color(0xFFE0F2FE),
            tabSelectedBg = Color(0xFFA855F7),
            tabSelectedTextColor = Color(0xFFFFFFFF),
            tabUnselectedTextColor = Color(0xFFBAE6FD)
        ),

        // 9. Mystic Emerald (Cursive / Artistic)
        AppThemeConfig(
            id = 8,
            name = "Mystic Emerald",
            subtitle = "Forest mint, golden firefly & sky call",
            isDark = true,
            primary = Color(0xFF34D399),
            secondary = Color(0xFFA7F3D0),
            accent = Color(0xFFF59E0B),
            statusBarColor = Color(0xFF04140E),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFF04140E), Color(0xFF0B2E20), Color(0xFF020B08))
            ),
            cardBackground = Color(0xFF0F3628).copy(alpha = 0.84f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF164B38).copy(alpha = 0.88f), Color(0xFF0A261C).copy(alpha = 0.80f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF34D399).copy(alpha = 0.85f), Color(0xFFF59E0B).copy(alpha = 0.45f), Color(0xFF04140E).copy(alpha = 0.1f))
            ),
            textPrimary = Color(0xFFF0FDF4),
            textSecondary = Color(0xFF86EFAC),
            liveGlowColor = Color(0xFF34D399),
            previewColors = listOf(Color(0xFF04140E), Color(0xFF34D399), Color(0xFF38BDF8)),
            backgroundType = ThemeArtType.EMERALD_VELVET,
            backgroundDrawableRes = R.drawable.bg_theme_emerald_velvet,
            fontFamily = FontFamily.Cursive,
            headerTitleColor = Color(0xFF34D399),
            englishDateColor = Color(0xFFF0FDF4),
            bengaliDateColor = Color(0xFFF59E0B),
            arabicDateColor = Color(0xFFA7F3D0),
            batchTitleColor = Color(0xFFF0FDF4),
            startTimeColor = Color(0xFFF59E0B),
            endTimeColor = Color(0xFF6EE7B7),
            callIconColor = Color(0xFF38BDF8),
            locationTextColor = Color(0xFFBBF7D0),
            tabSelectedBg = Color(0xFFF59E0B),
            tabSelectedTextColor = Color(0xFF04140E),
            tabUnselectedTextColor = Color(0xFF86EFAC)
        ),

        // 10. Crystal Frost Light (Clean Daylight)
        AppThemeConfig(
            id = 9,
            name = "Crystal Frost Light",
            subtitle = "Daylight glass, royal blue & emerald call",
            isDark = false,
            primary = Color(0xFF1D4ED8),
            secondary = Color(0xFF0284C7),
            accent = Color(0xFFD97706),
            statusBarColor = Color(0xFFEFF6FF),
            backgroundBrush = Brush.verticalGradient(
                listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE), Color(0xFFF8FAFC))
            ),
            cardBackground = Color(0xFFFFFFFF).copy(alpha = 0.92f),
            cardGradientBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9).copy(alpha = 0.94f)),
                start = Offset(0f, 0f), end = Offset(600f, 600f)
            ),
            cardBorderBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF93C5FD).copy(alpha = 0.9f), Color(0xFF3B82F6).copy(alpha = 0.5f), Color(0xFFDBEAFE).copy(alpha = 0.2f))
            ),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF475569),
            liveGlowColor = Color(0xFF2563EB),
            previewColors = listOf(Color(0xFFEFF6FF), Color(0xFF1D4ED8), Color(0xFF059669)),
            backgroundType = ThemeArtType.FROST_LIGHT,
            backgroundDrawableRes = R.drawable.bg_theme_frost_light,
            fontFamily = FontFamily.SansSerif,
            headerTitleColor = Color(0xFF1D4ED8),
            englishDateColor = Color(0xFF0F172A),
            bengaliDateColor = Color(0xFFD97706),
            arabicDateColor = Color(0xFF0284C7),
            batchTitleColor = Color(0xFF0F172A),
            startTimeColor = Color(0xFF1D4ED8),
            endTimeColor = Color(0xFFDC2626),
            callIconColor = Color(0xFF059669),
            locationTextColor = Color(0xFF475569),
            tabSelectedBg = Color(0xFF1D4ED8),
            tabSelectedTextColor = Color(0xFFFFFFFF),
            tabUnselectedTextColor = Color(0xFF475569)
        )
    )

    fun getSavedThemeId(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_THEME_ID, 0)
    }

    fun saveThemeId(context: Context, themeId: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_THEME_ID, themeId).apply()
    }

    fun getThemeConfig(id: Int): AppThemeConfig {
        return themes.find { it.id == id } ?: themes.first()
    }

    fun getCardThicknessForDay(context: Context, dayOfWeek: Int): CardThickness {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString("$KEY_DAY_THICKNESS_PREFIX$dayOfWeek", CardThickness.NORMAL.name)
        return CardThickness.entries.find { it.name == saved } ?: CardThickness.NORMAL
    }

    fun saveCardThicknessForDay(context: Context, dayOfWeek: Int, thickness: CardThickness) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("$KEY_DAY_THICKNESS_PREFIX$dayOfWeek", thickness.name).apply()
    }

    fun getCardStyleForDay(context: Context, dayOfWeek: Int): CardStyleType {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString("$KEY_DAY_STYLE_PREFIX$dayOfWeek", CardStyleType.GLASS.name)
        return CardStyleType.entries.find { it.name == saved } ?: CardStyleType.GLASS
    }

    fun saveCardStyleForDay(context: Context, dayOfWeek: Int, style: CardStyleType) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("$KEY_DAY_STYLE_PREFIX$dayOfWeek", style.name).apply()
    }

    fun applyCardSettingsToAllDays(context: Context, thickness: CardThickness, style: CardStyleType) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        allDays.forEach { day ->
            editor.putString("$KEY_DAY_THICKNESS_PREFIX$day", thickness.name)
            editor.putString("$KEY_DAY_STYLE_PREFIX$day", style.name)
        }
        editor.apply()
    }
}
