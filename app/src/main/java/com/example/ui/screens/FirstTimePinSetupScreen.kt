package com.gp.ancshield.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.R
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Emerald100
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.JetBrainsMonoFontFamily
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone600
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal100
import com.gp.ancshield.ui.theme.Teal200
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800
import com.gp.ancshield.ui.theme.Teal900
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private enum class FirstTimeStep {
    ENTER_DEFAULT_PIN,
    SET_NEW_PIN,
    CONFIRM_NEW_PIN
}

/**
 * Mandatory one-time setup flow on a fresh install:
 *  1) Login with initial default PIN `1234` (one-time bootstrap only).
 *  2) Compulsory change to a new 4-digit PIN (cannot be skipped and cannot reuse `1234`).
 *  3) Immediately advances to compulsory Gmail (Google) Sign-In (`AuthScreen`).
 */
@Composable
fun FirstTimePinSetupScreen(
    onSetupCompleted: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var step by remember { mutableStateOf(FirstTimeStep.ENTER_DEFAULT_PIN) }
    var enteredPin by remember { mutableStateOf("") }
    var newPinDraft by remember { mutableStateOf("") }
    var showDigits by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var isSuccessFlash by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorTrigger by remember { mutableIntStateOf(0) }
    val shakeOffset = remember { Animatable(0f) }

    // Block back-button skipping during compulsory first-time setup
    BackHandler(enabled = true) {}

    LaunchedEffect(errorTrigger) {
        if (errorTrigger > 0) {
            for (target in listOf(-18f, 18f, -12f, 12f, -6f, 6f, 0f)) {
                shakeOffset.animateTo(target, animationSpec = tween(40))
            }
        }
    }

    fun submitPin(candidate: String) {
        if (isProcessing) return
        isProcessing = true
        scope.launch {
            when (step) {
                FirstTimeStep.ENTER_DEFAULT_PIN -> {
                    val ok = PinSecurityManager.verifyFirstTimeBootstrapPin(context, candidate)
                    if (ok) {
                        errorMessage = null
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        delay(120L)
                        enteredPin = ""
                        step = FirstTimeStep.SET_NEW_PIN
                        isProcessing = false
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        errorMessage = "ખોટો PIN! પ્રથમ લોગિન માટે ડિફોલ્ટ PIN 1234 દાખલ કરો."
                        errorTrigger++
                        delay(160L)
                        enteredPin = ""
                        isProcessing = false
                    }
                }

                FirstTimeStep.SET_NEW_PIN -> {
                    if (PinSecurityManager.isDefaultBootstrapPin(candidate)) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        errorMessage = "ડિફોલ્ટ PIN 1234 ફરીથી રાખી શકાતો નથી! નવો PIN પસંદ કરો."
                        errorTrigger++
                        delay(160L)
                        enteredPin = ""
                        isProcessing = false
                    } else {
                        errorMessage = null
                        newPinDraft = candidate
                        enteredPin = ""
                        step = FirstTimeStep.CONFIRM_NEW_PIN
                        isProcessing = false
                    }
                }

                FirstTimeStep.CONFIRM_NEW_PIN -> {
                    if (candidate != newPinDraft) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        errorMessage = "બંને PIN સરખા નથી! ફરીથી નવો PIN સેટ કરો."
                        errorTrigger++
                        delay(160L)
                        newPinDraft = ""
                        enteredPin = ""
                        step = FirstTimeStep.SET_NEW_PIN
                        isProcessing = false
                    } else {
                        val saved = withContext(Dispatchers.Default) {
                            PinSecurityManager.storePendingOnboardingPin(context, candidate)
                        }
                        if (saved) {
                            errorMessage = null
                            isSuccessFlash = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            delay(240L)
                            isProcessing = false
                            onSetupCompleted()
                        } else {
                            errorMessage = "નવો PIN સેવ કરવામાં ભૂલ થઈ. ફરી પ્રયાસ કરો."
                            errorTrigger++
                            newPinDraft = ""
                            enteredPin = ""
                            step = FirstTimeStep.SET_NEW_PIN
                            isProcessing = false
                        }
                    }
                }
            }
        }
    }

    fun onDigit(d: String) {
        if (isProcessing || isSuccessFlash || enteredPin.length >= 4) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorMessage = null
        val updated = (enteredPin + d.take(1)).take(4)
        enteredPin = updated
        if (updated.length == 4) {
            submitPin(updated)
        }
    }

    fun onBackspace() {
        if (isProcessing || isSuccessFlash) return
        if (enteredPin.isNotEmpty()) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            enteredPin = enteredPin.dropLast(1)
            errorMessage = null
        }
    }

    val stepBadge = when (step) {
        FirstTimeStep.ENTER_DEFAULT_PIN -> "Step 1/3 • First Login"
        FirstTimeStep.SET_NEW_PIN -> "Step 2/3 • Compulsory PIN Change"
        FirstTimeStep.CONFIRM_NEW_PIN -> "Step 2/3 • Confirm New PIN"
    }
    val promptTitle = when (step) {
        FirstTimeStep.ENTER_DEFAULT_PIN -> "પ્રથમ લોગિન PIN દાખલ કરો"
        FirstTimeStep.SET_NEW_PIN -> "નવો 4-અંકનો PIN સેટ કરો (ફરજિયાત)"
        FirstTimeStep.CONFIRM_NEW_PIN -> "નવો PIN ફરીથી દાખલ કરી કન્ફર્મ કરો"
    }
    val promptSub = when (step) {
        FirstTimeStep.ENTER_DEFAULT_PIN -> "પ્રથમ વખત લોગિન કરવા માટે ડિફોલ્ટ PIN 1234 દાખલ કરો."
        FirstTimeStep.SET_NEW_PIN -> "સુરક્ષા માટે PIN બદલવો ફરજિયાત છે (1234 સિવાયનો PIN). આગળ Gmail સાઇન ઇન ફરજિયાત રહેશે."
        FirstTimeStep.CONFIRM_NEW_PIN -> "પછીના લોગિન માટે Gmail (Google) સાઇન ઇન ફરજિયાત રહેશે."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FA))
            .testTag("first_time_pin_setup_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Branded Emerald-Teal Clinical Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF042F2E),
                            Color(0xFF064E3B),
                            Color(0xFF0F172A)
                        )
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(64.dp)
                            .border(2.dp, Teal200.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.anc_shield_app_icon),
                            contentDescription = "ANC Shield Emblem",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Emerald600)
                            .border(2.dp, Color(0xFF042F2E), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = "ANC Shield",
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = Color.White
                )
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.border(1.dp, Teal200.copy(alpha = 0.4f), RoundedCornerShape(99.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (step == FirstTimeStep.ENTER_DEFAULT_PIN) Icons.Default.Lock else Icons.Default.LockReset,
                            contentDescription = null,
                            tint = Teal100,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stepBadge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 400.dp)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Prompt & PIN indicator card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Stone200, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = promptTitle,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = Stone900,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = promptSub,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = Stone600,
                        textAlign = TextAlign.Center
                    )

                    if (step != FirstTimeStep.ENTER_DEFAULT_PIN) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Amber50,
                            modifier = Modifier.border(1.dp, Amber100, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = "ફરજિયાત: PIN બદલ્યા વગર આગળ વધી શકાતું નથી",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Amber800,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // 4-dot PIN display
                    Row(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { idx ->
                            val filled = idx < enteredPin.length
                            val dotColor = when {
                                isSuccessFlash -> Emerald600
                                errorMessage != null -> Rose600
                                filled -> Teal700
                                else -> Stone200
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isSuccessFlash -> Emerald50
                                            errorMessage != null -> Rose50
                                            filled -> Teal50
                                            else -> Stone100
                                        }
                                    )
                                    .border(
                                        width = if (filled || isSuccessFlash || errorMessage != null) 2.dp else 1.dp,
                                        color = dotColor,
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (filled) {
                                    if (showDigits) {
                                        Text(
                                            text = enteredPin[idx].toString(),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 19.sp,
                                            color = Teal900
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                    }
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Stone100)
                                .clickable { showDigits = !showDigits },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (showDigits) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (showDigits) "Hide PIN" else "Show PIN",
                                tint = Stone700,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = errorMessage != null, enter = fadeIn(), exit = fadeOut()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Rose50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Rose100, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = Rose700,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isSuccessFlash, enter = fadeIn(), exit = fadeOut()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Emerald50,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Emerald100, RoundedCornerShape(8.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald700, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "નવો PIN સેવ થયો! હવે Gmail સાઇન ઇન ખુલી રહ્યું છે...",
                                    color = Emerald700,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Compact Numeric Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("", "0", "DEL")
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { key ->
                            when (key) {
                                "" -> Spacer(modifier = Modifier.weight(1f).height(56.dp))
                                "DEL" -> Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Stone100,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .border(1.dp, Stone200, RoundedCornerShape(16.dp))
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onBackspace() }
                                        .testTag("first_pin_key_backspace")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Backspace",
                                            tint = Stone700,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                else -> Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .border(1.dp, Stone200, RoundedCornerShape(16.dp))
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onDigit(key) }
                                        .testTag("first_pin_key_$key")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 22.sp,
                                            color = Teal800
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Step 3/3: Next login requires your verified Gmail (Google) account",
                fontSize = 10.5.sp,
                color = Stone500,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    }
}
