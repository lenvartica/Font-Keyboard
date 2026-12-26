package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.KeyboardSettings
import com.example.data.KeyboardThemePreset
import com.example.data.KeyboardThemes
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.LiveKeyboardPreviewCard
import com.example.ui.components.StudioTopBar
import kotlin.math.roundToInt

@Composable
fun KeyboardThemesScreen(
    settings: KeyboardSettings,
    onApplyTheme: (KeyboardThemePreset) -> Unit,
    onOpenCustomization: () -> Unit,
    onBack: () -> Unit,
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Dark", "Light", "Gradient", "Transparent", "AMOLED", "Colorful", "Minimal")
    val presets = remember(selectedCategory) {
        if (selectedCategory == "All") KeyboardThemes.presets
        else KeyboardThemes.presets.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Keyboard Themes",
                subtitle = "Instant live sync with keyboard",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onOpenCustomization) {
                        Icon(Icons.Filled.Tune, contentDescription = "Customize details")
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    LiveKeyboardPreviewCard(settings = settings)
                }

                item {
                    OutlinedButton(
                        onClick = onOpenCustomization,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("themes_open_customizer"),
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Customize colors & layout")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Fine-Tune Colors, Height, Radius & Transparency")
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) },
                            )
                        }
                    }
                }

                items(presets, key = { it.id }) { preset ->
                    val isSelected = settings.themeId == preset.id
                    GlassStudioCard(
                        accentBorder = isSelected,
                        onClick = { onApplyTheme(preset) },
                        modifier = Modifier.testTag("theme_preset_${preset.id}"),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(preset.keyboardBgColor), Color(preset.keyboardBgGradientEnd))
                                            )
                                        )
                                        .border(1.dp, Color(preset.keyBorderColor), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.keyPressedColor)),
                                    )
                                }
                                Column {
                                    Text(preset.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        preset.category,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "Selected theme",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            } else {
                                Button(onClick = { onApplyTheme(preset) }) {
                                    Text("Apply")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardCustomizationScreen(
    settings: KeyboardSettings,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onBack: () -> Unit,
) {
    val swatchColors = listOf(
        0xFF0D0F14, 0xFF000000, 0xFF151922, 0xFF1E2430, 0xFF2B313C,
        0xFFFFFFFF, 0xFFECEFF4, 0xFF00E5C3, 0xFFFFB84D, 0xFFFF5C8A,
        0xFF38BDF8, 0xFF7C3AED, 0xFF10B981, 0xFF0F172A, 0xFF311D24,
    )

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Keyboard Customization",
                subtitle = "Live geometry, transparency & colors",
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LiveKeyboardPreviewCard(settings = settings)

                GlassStudioCard {
                    Text("Layout & Dimensions", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Show Top Number Row", style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.showNumberRow,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(showNumberRow = checked) }
                            },
                            modifier = Modifier.testTag("custom_number_row_switch"),
                        )
                    }

                    SliderRow(
                        label = "Keyboard Height",
                        valueText = "${settings.keyboardHeightDp} dp",
                        value = settings.keyboardHeightDp.toFloat(),
                        range = 200f..340f,
                        onValueChange = { v -> onUpdateSettings { it.copy(keyboardHeightDp = v.roundToInt()) } },
                    )
                    SliderRow(
                        label = "Key Corner Radius",
                        valueText = "${settings.keyCornerRadiusDp.roundToInt()} dp",
                        value = settings.keyCornerRadiusDp,
                        range = 0f..18f,
                        onValueChange = { v -> onUpdateSettings { it.copy(keyCornerRadiusDp = v) } },
                    )
                    SliderRow(
                        label = "Key Spacing",
                        valueText = "${settings.keySpacingDp.roundToInt()} dp",
                        value = settings.keySpacingDp,
                        range = 1f..9f,
                        onValueChange = { v -> onUpdateSettings { it.copy(keySpacingDp = v) } },
                    )
                    SliderRow(
                        label = "Key Font Size",
                        valueText = "${settings.keyFontSizeSp.roundToInt()} sp",
                        value = settings.keyFontSizeSp,
                        range = 13f..24f,
                        onValueChange = { v -> onUpdateSettings { it.copy(keyFontSizeSp = v) } },
                    )
                    SliderRow(
                        label = "Key Transparency",
                        valueText = "${(settings.keyAlpha * 100).roundToInt()}%",
                        value = settings.keyAlpha,
                        range = 0.35f..1f,
                        onValueChange = { v -> onUpdateSettings { it.copy(keyAlpha = v) } },
                    )
                    SliderRow(
                        label = "Key Border Thickness",
                        valueText = String.format("%.1f dp", settings.keyBorderWidthDp),
                        value = settings.keyBorderWidthDp,
                        range = 0f..2.5f,
                        onValueChange = { v -> onUpdateSettings { it.copy(keyBorderWidthDp = v) } },
                    )
                }

                GlassStudioCard {
                    Text("Custom Color Palette", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))

                    ColorSwatchPicker(
                        label = "Keyboard Background",
                        selectedColor = settings.keyboardBgColor,
                        options = swatchColors,
                        onPick = { c ->
                            onUpdateSettings { it.copy(themeId = "custom", keyboardBgColor = c, keyboardBgGradientEnd = c) }
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ColorSwatchPicker(
                        label = "Key Background",
                        selectedColor = settings.keyBgColor,
                        options = swatchColors,
                        onPick = { c -> onUpdateSettings { it.copy(themeId = "custom", keyBgColor = c) } },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ColorSwatchPicker(
                        label = "Key Text Color",
                        selectedColor = settings.keyTextColor,
                        options = swatchColors,
                        onPick = { c -> onUpdateSettings { it.copy(themeId = "custom", keyTextColor = c) } },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ColorSwatchPicker(
                        label = "Pressed & Accent Key Color",
                        selectedColor = settings.keyPressedColor,
                        options = swatchColors,
                        onPick = { c -> onUpdateSettings { it.copy(themeId = "custom", keyPressedColor = c) } },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ColorSwatchPicker(
                        label = "Key Border Color",
                        selectedColor = settings.keyBorderColor,
                        options = swatchColors,
                        onPick = { c -> onUpdateSettings { it.copy(themeId = "custom", keyBorderColor = c) } },
                    )
                }
            }
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}

@Composable
private fun ColorSwatchPicker(
    label: String,
    selectedColor: Long,
    options: List<Long>,
    onPick: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { hex ->
                val isSelected = hex == selectedColor
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = CircleShape,
                        )
                        .clickable { onPick(hex) },
                )
            }
        }
    }
}
