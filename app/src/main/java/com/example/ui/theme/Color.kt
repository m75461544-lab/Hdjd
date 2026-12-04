package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class ParsibanThemeId(val titleFa: String, val subtitleFa: String, val isDark: Boolean) {
    DARK_BROWN("قهوه‌ای تیره (پیش‌فرض)", "گرم و اصیل برای مطالعه طولانی", true),
    PAPER_LIGHT("روشن کاغذی", "رنگ کاغذ کاهی کلاسیک برای روز", false),
    MINIMAL_SLATE("مینیمال مدرن", "خاکستری خنثی و تمیز", false),
    PERSIAN_CLASSIC("کلاسیک ایرانی", "لاجورد و فیروزه کاشی ایرانی", true),
    OCEANIC_DEEP("اقیانوسی آرام", "آبی ژرف برای تمرکز شبانه", true),
    EMERALD_GARDEN("زمردی باغ ایرانی", "سبز زمردی روشن و دلنشین", false),
    AMBER_SUNSET("کهربایی غروب", "ته‌رنگ مس و کهربای گرم", true),
    HIGH_CONTRAST_NIGHT("کنتراست بالا", "وضوح حداکثری برای مطالعه شب", true)
}

object ParsibanPalettes {
    // 1. Default: Dark Brown (قهوه‌ای تیره)
    val darkBrownBg = Color(0xFF1B120C)
    val darkBrownSurface = Color(0xFF261A12)
    val darkBrownSurfaceVar = Color(0xFF362419)
    val darkBrownPrimary = Color(0xFFE3B375)
    val darkBrownOnPrimary = Color(0xFF2D1908)
    val darkBrownPrimaryContainer = Color(0xFF56371F)
    val darkBrownSecondary = Color(0xFFD09866)
    val darkBrownTertiary = Color(0xFF7FB5A5)
    val darkBrownText = Color(0xFFF6ECDF)
    val darkBrownTextSub = Color(0xFFCBB8A6)
    val darkBrownOutline = Color(0xFF6B4E3B)
}
