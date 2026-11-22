package vm.words.ua.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.em

/** Default line height relative to font size (fontSize * 1.1). */
private val DefaultLineHeight = 1.1.em

private fun TextStyle.withDefaultLineHeight() = copy(lineHeight = DefaultLineHeight)

val AppTypography: Typography = Typography().let {
    it.copy(
        displayLarge = it.displayLarge.withDefaultLineHeight(),
        displayMedium = it.displayMedium.withDefaultLineHeight(),
        displaySmall = it.displaySmall.withDefaultLineHeight(),
        headlineLarge = it.headlineLarge.withDefaultLineHeight(),
        headlineMedium = it.headlineMedium.withDefaultLineHeight(),
        headlineSmall = it.headlineSmall.withDefaultLineHeight(),
        titleLarge = it.titleLarge.withDefaultLineHeight(),
        titleMedium = it.titleMedium.withDefaultLineHeight(),
        titleSmall = it.titleSmall.withDefaultLineHeight(),
        bodyLarge = it.bodyLarge.withDefaultLineHeight(),
        bodyMedium = it.bodyMedium.withDefaultLineHeight(),
        bodySmall = it.bodySmall.withDefaultLineHeight(),
        labelLarge = it.labelLarge.withDefaultLineHeight(),
        labelMedium = it.labelMedium.withDefaultLineHeight(),
        labelSmall = it.labelSmall.withDefaultLineHeight(),
    )
}
