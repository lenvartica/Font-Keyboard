package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.components.GlassStudioCard
import com.example.util.ImeStatus
import com.example.util.SystemKeyboardHelper
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onboardingCompleted: Boolean,
    onFinishSplash: (goToOnboarding: Boolean) -> Unit,
) {
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        alpha.animateTo(1f, animationSpec = tween(450))
        delay(850)
        onFinishSplash(!onboardingCompleted)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
                        MaterialTheme.colorScheme.background,
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(32.dp)
                .scale(scale.value)
                .alpha(alpha.value),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_brand_emblem),
                contentDescription = "ALL FONTS KEYS brand emblem",
                modifier = Modifier
                    .size(124.dp)
                    .clip(RoundedCornerShape(28.dp)),
                contentScale = ContentScale.Crop,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "ALL FONTS KEYS",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Every Font. Every Symbol. Every Creation.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = "Made by Decan Konnect",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    imeStatus: ImeStatus,
    onRefreshImeStatus: () -> Unit,
    onCompleteOnboarding: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var currentStep by remember { mutableIntStateOf(0) }
    var testInput by remember { mutableStateOf("") }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                onRefreshImeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val totalSteps = 5

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Step ${currentStep + 1} of $totalSteps",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                TextButton(
                    onClick = onCompleteOnboarding,
                    modifier = Modifier.testTag("onboarding_skip_button"),
                ) {
                    Text("Skip to Studio")
                }
            }

            LinearProgressIndicator(
                progress = { (currentStep + 1f) / totalSteps },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedContent(
                targetState = currentStep,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "onboarding_step",
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (step) {
                        0 -> {
                            Image(
                                painter = painterResource(id = R.drawable.img_studio_hero),
                                contentDescription = "ALL FONTS KEYS typographic keyboard art",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(22.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Text(
                                text = "Welcome to ALL FONTS KEYS",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Every Font. Every Symbol. Every Creation. Type in 40+ real Unicode fonts, craft text art, insert thousands of symbols, and customize your keyboard — right inside any app.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            GlassStudioCard(accentBorder = true) {
                                Text(
                                    text = "Made by Decan Konnect",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Built for creators, writers, and everyday messaging with zero cloud tracking.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        1 -> {
                            Text(
                                text = "How the Keyboard Works",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Switch seamlessly between 7 built-in keyboard modes without ever leaving your chat or post:",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            listOf(
                                Icons.Filled.Keyboard to ("7 Modes in One Keyboard" to "Normal QWERTY, Fancy Fonts, 23 Symbol categories, Emojis, Text Art, Math & Numbers, and Decorative Frames."),
                                Icons.Filled.Palette to ("Live Theme & Resize Studio" to "Adjust key spacing, corner radius, height, transparency, and color palettes with instant sync."),
                                Icons.Filled.Lock to ("Private & Offline by Design" to "Passwords are never logged. Clipboard items and saved creations stay strictly on your device."),
                            ).forEach { (icon, copy) ->
                                GlassStudioCard {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = copy.first,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Column {
                                            Text(copy.first, style = MaterialTheme.typography.titleMedium)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                copy.second,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Text(
                                text = "Enable ALL FONTS KEYS",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Android requires you to manually turn on third-party keyboards in system settings for your security.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            GlassStudioCard(accentBorder = imeStatus.isEnabledInSystem) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (imeStatus.isEnabledInSystem) Icons.Filled.CheckCircle else Icons.Filled.Settings,
                                        contentDescription = "Enable status",
                                        tint = if (imeStatus.isEnabledInSystem) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    )
                                    Column {
                                        Text(
                                            text = if (imeStatus.isEnabledInSystem) "Keyboard Enabled!" else "Waiting for Activation",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = "Tap below to open Android Keyboard Settings and toggle on \"ALL FONTS KEYS Keyboard\".",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { SystemKeyboardHelper.openInputMethodSettings(context) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_open_ime_settings"),
                                ) {
                                    Text("Open Android Keyboard Settings")
                                }
                            }
                        }

                        3 -> {
                            Text(
                                text = "Select Active Keyboard",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Now choose ALL FONTS KEYS Keyboard from the system input method picker so it becomes your active keyboard.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            GlassStudioCard(accentBorder = imeStatus.isSelectedAsDefault) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (imeStatus.isSelectedAsDefault) Icons.Filled.CheckCircle else Icons.Filled.SwapHoriz,
                                        contentDescription = "Selection status",
                                        tint = if (imeStatus.isSelectedAsDefault) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    )
                                    Column {
                                        Text(
                                            text = if (imeStatus.isSelectedAsDefault) "Selected as Active Keyboard!" else "Select Input Method",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = "Pick \"ALL FONTS KEYS Keyboard\" from the Android popup list.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { SystemKeyboardHelper.showInputMethodPicker(context) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_show_picker"),
                                ) {
                                    Text("Choose ALL FONTS KEYS")
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = "Test Your New Keyboard",
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = "Tap the field below to bring up your keyboard, switch between ABC, 𝒜𝒶 Fancy Fonts, ✦ Symbols, and ✨ Emoji modes!",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = testInput,
                                onValueChange = { testInput = it },
                                label = { Text("Type here to test ALL FONTS KEYS") },
                                placeholder = { Text("Try typing in 𝓑𝓸𝓵𝓭 𝓢𝓬𝓻𝓲𝓹𝓽 or 𝔉𝔯𝔞𝔨𝔱𝔲𝔯...") },
                                minLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_test_input"),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { SystemKeyboardHelper.showInputMethodPicker(context) },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Switch Keyboard")
                                }
                                Button(
                                    onClick = onCompleteOnboarding,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("onboarding_finish_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                    ),
                                ) {
                                    Text("Enter Studio", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        modifier = Modifier.testTag("onboarding_prev_button"),
                    ) {
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                if (currentStep < totalSteps - 1) {
                    Button(
                        onClick = { currentStep++ },
                        modifier = Modifier.testTag("onboarding_next_button"),
                    ) {
                        Text("Continue")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Continue",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    Button(
                        onClick = onCompleteOnboarding,
                        modifier = Modifier.testTag("onboarding_done_button"),
                    ) {
                        Text("Finish Setup")
                    }
                }
            }
        }
    }
}
