package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardSettings
import com.example.domain.UnicodeFontEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("nav_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
        ),
    )
}

@Composable
fun GlassStudioCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    accentBorder: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val borderBrush = if (accentBorder) {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
            )
        )
    }

    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        tonalElevation = 4.dp,
        border = BorderStroke(1.dp, borderBrush),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun UnicodeCompatibilityBanner(
    modifier: Modifier = Modifier,
    customNote: String? = null,
) {
    GlassStudioCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Unicode compatibility info",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Real Unicode Characters",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = customNote
                        ?: "Styles transform text using genuine Unicode codepoints so they paste cleanly into chats, bios, and captions. Some older Android skins or apps may not render every rare symbol.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun LiveKeyboardPreviewCard(
    settings: KeyboardSettings,
    previewFontId: String = settings.activeFontId,
    modifier: Modifier = Modifier,
) {
    val bgBrush = Brush.verticalGradient(
        listOf(Color(settings.keyboardBgColor), Color(settings.keyboardBgGradientEnd))
    )
    val keyBg = Color(settings.keyBgColor).copy(alpha = settings.keyAlpha.coerceIn(0.25f, 1f))
    val specialBg = Color(settings.keySpecialBgColor).copy(alpha = settings.keyAlpha.coerceIn(0.25f, 1f))
    val pressedColor = Color(settings.keyPressedColor)
    val keyText = Color(settings.keyTextColor)
    val borderColor = Color(settings.keyBorderColor)
    val borderWidth = settings.keyBorderWidthDp.dp
    val radius = settings.keyCornerRadiusDp.dp
    val spacing = settings.keySpacingDp.coerceIn(1f, 10f).dp
    val lang = KeyboardLanguage.fromCode(settings.activeLanguageCode)
    val row1 = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P")
    val row2 = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
    val row3 = listOf("Z", "X", "C", "V", "B", "N", "M")
    val heightScale = (settings.keyboardHeightDp / 256f).coerceIn(0.8f, 1.25f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(horizontal = 6.dp, vertical = 8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            // Mode strip preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                listOf("ABC", "𝒜𝒶", "✦", "✨", "꧁꧂", "∑").forEachIndexed { idx, label ->
                    val active = idx == 1
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) pressedColor else specialBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = label,
                            color = if (active) Color.Black else keyText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            if (settings.showNumberRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    (1..9).plus(0).forEach { n ->
                        PreviewKeyCap(
                            label = n.toString(),
                            bg = keyBg,
                            textColor = keyText,
                            borderColor = borderColor,
                            borderWidth = borderWidth,
                            radius = radius,
                            fontSizeSp = (settings.keyFontSizeSp * 0.72f).coerceIn(10f, 16f),
                            heightDp = (26f * heightScale).toInt(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                row1.forEach { ch ->
                    val label = UnicodeFontEngine.transformChar(previewFontId, ch[0])
                    PreviewKeyCap(
                        label = label,
                        bg = keyBg,
                        textColor = keyText,
                        borderColor = borderColor,
                        borderWidth = borderWidth,
                        radius = radius,
                        fontSizeSp = (settings.keyFontSizeSp * 0.78f).coerceIn(10f, 18f),
                        heightDp = (32f * heightScale).toInt(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                row2.forEach { ch ->
                    val label = UnicodeFontEngine.transformChar(previewFontId, ch[0])
                    PreviewKeyCap(
                        label = label,
                        bg = keyBg,
                        textColor = keyText,
                        borderColor = borderColor,
                        borderWidth = borderWidth,
                        radius = radius,
                        fontSizeSp = (settings.keyFontSizeSp * 0.78f).coerceIn(10f, 18f),
                        heightDp = (32f * heightScale).toInt(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                PreviewKeyCap(
                    label = "⇧",
                    bg = specialBg,
                    textColor = keyText,
                    borderColor = borderColor,
                    borderWidth = borderWidth,
                    radius = radius,
                    fontSizeSp = 12f,
                    heightDp = (32f * heightScale).toInt(),
                    modifier = Modifier.weight(1.4f),
                )
                row3.forEach { ch ->
                    val label = UnicodeFontEngine.transformChar(previewFontId, ch[0])
                    PreviewKeyCap(
                        label = label,
                        bg = keyBg,
                        textColor = keyText,
                        borderColor = borderColor,
                        borderWidth = borderWidth,
                        radius = radius,
                        fontSizeSp = (settings.keyFontSizeSp * 0.78f).coerceIn(10f, 18f),
                        heightDp = (32f * heightScale).toInt(),
                        modifier = Modifier.weight(1f),
                    )
                }
                PreviewKeyCap(
                    label = "⌫",
                    bg = specialBg,
                    textColor = keyText,
                    borderColor = borderColor,
                    borderWidth = borderWidth,
                    radius = radius,
                    fontSizeSp = 12f,
                    heightDp = (32f * heightScale).toInt(),
                    modifier = Modifier.weight(1.4f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
            ) {
                PreviewKeyCap(
                    label = "?123",
                    bg = specialBg,
                    textColor = keyText,
                    borderColor = borderColor,
                    borderWidth = borderWidth,
                    radius = radius,
                    fontSizeSp = 10f,
                    heightDp = (32f * heightScale).toInt(),
                    modifier = Modifier.weight(1.4f),
                )
                PreviewKeyCap(
                    label = "ALL FONTS · ${lang.shortCode}",
                    bg = keyBg,
                    textColor = keyText,
                    borderColor = borderColor,
                    borderWidth = borderWidth,
                    radius = radius,
                    fontSizeSp = 10f,
                    heightDp = (32f * heightScale).toInt(),
                    modifier = Modifier.weight(4.5f),
                )
                PreviewKeyCap(
                    label = "↵",
                    bg = pressedColor,
                    textColor = Color.Black,
                    borderColor = borderColor,
                    borderWidth = borderWidth,
                    radius = radius,
                    fontSizeSp = 13f,
                    heightDp = (32f * heightScale).toInt(),
                    modifier = Modifier.weight(1.5f),
                )
            }
        }
    }
}

@Composable
private fun PreviewKeyCap(
    label: String,
    bg: Color,
    textColor: Color,
    borderColor: Color,
    borderWidth: androidx.compose.ui.unit.Dp,
    radius: androidx.compose.ui.unit.Dp,
    fontSizeSp: Float,
    heightDp: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(heightDp.dp)
            .clip(RoundedCornerShape(radius))
            .background(bg)
            .then(
                if (borderWidth > 0.dp) Modifier.border(borderWidth, borderColor, RoundedCornerShape(radius))
                else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = fontSizeSp.sp,
            maxLines = 1,
        )
    }
}
