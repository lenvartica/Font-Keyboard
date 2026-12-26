package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KeyboardLanguage
import com.example.data.KeyboardSettings
import com.example.ime.KeySoundRole
import com.example.ime.KeyboardSoundEngine
import com.example.ime.KeyboardSoundPack
import com.example.ui.components.GlassStudioCard
import com.example.ui.components.StudioTopBar
import com.example.ui.components.UnicodeCompatibilityBanner
import com.example.util.SystemKeyboardHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun LanguageSettingsScreen(
    settings: KeyboardSettings,
    onToggleLanguageEnabled: (KeyboardLanguage) -> Unit,
    onSetActiveLanguage: (KeyboardLanguage) -> Unit,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            StudioTopBar(
                title = "Language Settings",
                subtitle = "Layouts & quick keyboard switching",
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassStudioCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Globe / Language Key", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap 🌐 on the bottom row to cycle enabled layouts; long-press to switch system keyboards.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.showLanguageKey,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(showLanguageKey = checked) }
                            },
                        )
                    }
                }

                Text("Keyboard Languages & Layouts", style = MaterialTheme.typography.titleMedium)

                KeyboardLanguage.entries.forEach { lang ->
                    val enabled = lang.code in settings.enabledLanguages
                    val isActive = settings.activeLanguageCode == lang.code
                    GlassStudioCard(
                        accentBorder = isActive,
                        onClick = { onSetActiveLanguage(lang) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                RadioButton(
                                    selected = isActive,
                                    onClick = { onSetActiveLanguage(lang) },
                                )
                                Column {
                                    Text(lang.displayName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        if (isActive) "Active primary layout" else "Tap to set primary",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Checkbox(
                                checked = enabled,
                                onCheckedChange = { onToggleLanguageEnabled(lang) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GeneralSettingsScreen(
    settings: KeyboardSettings,
    onUpdateSettings: ((KeyboardSettings) -> KeyboardSettings) -> Unit,
    onClearClipboard: () -> Unit,
    onOpenSetup: () -> Unit,
    onRerunOnboarding: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val soundEngine = remember { KeyboardSoundEngine(context.applicationContext) }

    LaunchedEffect(Unit) {
        KeyboardSoundPack.entries
            .filter { it != KeyboardSoundPack.SILENT }
            .forEach { soundEngine.preparePack(it) }
    }
    DisposableEffect(Unit) {
        onDispose { soundEngine.release() }
    }

    val activeSoundPack = KeyboardSoundPack.fromId(settings.soundPackId)

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "General Settings",
                subtitle = "Sounds, fun FX, typing & privacy",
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassStudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.Filled.VolumeUp,
                            contentDescription = "Sound feedback",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text("Tactile & Sound Feedback", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingSwitchRow(
                        title = "Haptic Key Vibration",
                        subtitle = "Crisp short tick on key press",
                        checked = settings.hapticEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(hapticEnabled = v) } },
                    )

                    if (settings.hapticEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Vibration Strength", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1 to "Light", 2 to "Medium", 3 to "Strong").forEach { (level, label) ->
                                FilterChip(
                                    selected = settings.hapticStrength == level,
                                    onClick = { onUpdateSettings { it.copy(hapticStrength = level) } },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("haptic_strength_$level"),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = "Keypress Sound Effects",
                        subtitle = "Custom synthesized warm typing sounds",
                        checked = settings.soundEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(soundEnabled = v) } },
                    )

                    if (settings.soundEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Sound Pack", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeyboardSoundPack.entries
                                .filter { it != KeyboardSoundPack.SILENT }
                                .forEach { pack ->
                                    val selected = activeSoundPack == pack
                                    Surface(
                                        onClick = {
                                            onUpdateSettings { it.copy(soundPackId = pack.id) }
                                            soundEngine.preparePack(pack)
                                            soundEngine.play(pack, KeySoundRole.REGULAR, settings.soundVolume)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        },
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                            },
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("sound_pack_${pack.id}"),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = pack.label,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = if (selected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    },
                                                )
                                                Text(
                                                    text = pack.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(
                                                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                                                contentDescription = if (selected) "Selected ${pack.label}" else "Preview ${pack.label}",
                                                tint = if (selected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                            )
                                        }
                                    }
                                }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Sound Volume", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${(settings.soundVolume * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = settings.soundVolume.coerceIn(0.05f, 1f),
                            onValueChange = { v -> onUpdateSettings { it.copy(soundVolume = v) } },
                            valueRange = 0.05f..1f,
                            modifier = Modifier.testTag("sound_volume_slider"),
                        )
                        OutlinedButton(
                            onClick = {
                                val pack = KeyboardSoundPack.fromId(settings.soundPackId)
                                val vol = settings.soundVolume
                                scope.launch {
                                    soundEngine.preparePack(pack)
                                    soundEngine.play(pack, KeySoundRole.REGULAR, vol)
                                    delay(110L)
                                    soundEngine.play(pack, KeySoundRole.REGULAR, vol)
                                    delay(110L)
                                    soundEngine.play(pack, KeySoundRole.SPACE, vol)
                                    delay(130L)
                                    soundEngine.play(pack, KeySoundRole.ENTER, vol)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_sound_button"),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Test sound")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test ${activeSoundPack.label}")
                        }
                    }
                }

                GlassStudioCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = "Fun typing effects",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text("Fun & Smooth Typing", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingSwitchRow(
                        title = "Key Preview Pop-Up",
                        subtitle = "Show a floating keycap bubble above tapped keys",
                        checked = settings.keyPopupPreview,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(keyPopupPreview = v) } },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Sparkle Tap Effects",
                        subtitle = "Burst playful sparkles on Enter, Emoji & Text Art",
                        checked = settings.funEffectsEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(funEffectsEnabled = v) } },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Keycap Bounce Animation",
                        subtitle = "Springy micro-bounce feel on every tap",
                        checked = settings.keyBounceEnabled,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(keyBounceEnabled = v) } },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Swipe Spacebar to Move Cursor",
                        subtitle = "Slide left or right across Space to glide the cursor",
                        checked = settings.swipeSpaceCursor,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(swipeSpaceCursor = v) } },
                    )
                }

                GlassStudioCard {
                    Text("Smart Typing", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingSwitchRow(
                        title = "Auto-Capitalize Sentences",
                        subtitle = "Automatically enable Shift after periods",
                        checked = settings.autoCapitalize,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(autoCapitalize = v) } },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Double-Space Period",
                        subtitle = "Tap Space twice quickly to insert \". \"",
                        checked = settings.doubleSpacePeriod,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(doubleSpacePeriod = v) } },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Long-Press Delay", style = MaterialTheme.typography.bodyMedium)
                        Text("${settings.longPressDelayMs} ms", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = settings.longPressDelayMs.toFloat(),
                        onValueChange = { v -> onUpdateSettings { it.copy(longPressDelayMs = v.roundToInt()) } },
                        valueRange = 220f..600f,
                    )
                }

                GlassStudioCard(accentBorder = true) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Privacy", tint = MaterialTheme.colorScheme.primary)
                        Text("Privacy & Security", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Password Field Protection",
                        subtitle = "Automatically switch to standard safe mode on password fields",
                        checked = settings.skipPasswordFields,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(skipPasswordFields = v) } },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onClearClipboard,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Clear Local Clipboard History")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onOpenSetup, modifier = Modifier.weight(1f)) {
                        Text("Keyboard Setup")
                    }
                    OutlinedButton(onClick = onRerunOnboarding, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = "Re-run onboarding")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Guided Tour")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun AboutScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            StudioTopBar(
                title = "About ALL FONTS KEYS",
                subtitle = "Decan Konnect",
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
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_brand_emblem),
                    contentDescription = "ALL FONTS KEYS Crest",
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Crop,
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ALL FONTS KEYS", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Every Font. Every Symbol. Every Creation.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                }

                GlassStudioCard(accentBorder = true, modifier = Modifier.fillMaxWidth()) {
                    Text("Developer Credit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("ALL FONTS KEYS", style = MaterialTheme.typography.titleLarge)
                    Text("Made by Decan Konnect", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Led by Lenny Muriuki",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { SystemKeyboardHelper.openUrl(context, "https://decankonnect.co.ke") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("about_website_button"),
                    ) {
                        Icon(Icons.Filled.OpenInBrowser, contentDescription = "Visit Decan Konnect")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("https://decankonnect.co.ke")
                    }
                }

                GlassStudioCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Keyboard Privacy Commitment", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "ALL FONTS KEYS operates 100% locally on your device. It requires no internet permission, never transmits keystrokes or clipboard history to external servers, never logs passwords, and contains zero ads or tracking SDKs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                UnicodeCompatibilityBanner()
            }
        }
    }
}
