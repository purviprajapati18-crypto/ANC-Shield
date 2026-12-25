package com.gp.ancshield.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.gp.ancshield.domain.PinSecurityRepository
import com.gp.ancshield.domain.reauthenticateWithGoogle
import com.gp.ancshield.ui.screens.PinSecurityManager
import com.gp.ancshield.ui.theme.Emerald100
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.Indigo600
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal100
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsPinModal(
    currentUserId: String,
    currentUserEmail: String?,
    hasExistingPin: Boolean,
    onDismiss: () -> Unit,
    onPinChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val pinRepository = remember(context) { PinSecurityRepository(context) }

    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var showChars by remember { mutableStateOf(false) }
    var reauthenticatedViaGoogle by remember { mutableStateOf(false) }
    var isVerifyingGoogle by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val needsOldPinCheck = hasExistingPin && !reauthenticatedViaGoogle

    fun filterPinDigits(incoming: String): String =
        incoming.filter(Char::isDigit).take(4)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Teal50)
                                .border(1.dp, Teal100, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, tint = Teal700)
                        }
                        Column {
                            Text(
                                text = "લોગિન PIN બદલો (Change PIN)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.5.sp,
                                color = Stone900
                            )
                            Text(
                                text = "Firebase Firestore + ડિવાઇસ પર સુરક્ષિત રીતે અપડેટ થશે",
                                fontSize = 11.sp,
                                color = Stone500
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider(color = Stone200)

                val visualTrans =
                    if (showChars) VisualTransformation.None else PasswordVisualTransformation()

                if (reauthenticatedViaGoogle) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Emerald50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Emerald100, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Emerald700,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Google ચકાસણી સફળ (${currentUserEmail ?: "Verified"}) • હવે નવો PIN સેટ કરો.",
                                color = Emerald700,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (needsOldPinCheck) {
                    OutlinedTextField(
                        value = currentPin,
                        onValueChange = {
                            currentPin = filterPinDigits(it)
                            errorMsg = null
                        },
                        label = { Text("હાલનો 4-અંકનો PIN (Current PIN)") },
                        singleLine = true,
                        visualTransformation = visualTrans,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        trailingIcon = {
                            IconButton(onClick = { showChars = !showChars }) {
                                Icon(
                                    imageVector = if (showChars) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle visibility"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("current_pin_input")
                    )
                }

                OutlinedTextField(
                    value = newPin,
                    onValueChange = {
                        newPin = filterPinDigits(it)
                        errorMsg = null
                    },
                    label = { Text("નવો 4-અંકનો PIN (New 4-Digit PIN)") },
                    singleLine = true,
                    visualTransformation = visualTrans,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    trailingIcon = {
                        if (!needsOldPinCheck) {
                            IconButton(onClick = { showChars = !showChars }) {
                                Icon(
                                    imageVector = if (showChars) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle visibility"
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_pin_input")
                )

                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = {
                        confirmPin = filterPinDigits(it)
                        errorMsg = null
                    },
                    label = { Text("નવો PIN ફરીથી લખો (Confirm New PIN)") },
                    singleLine = true,
                    visualTransformation = visualTrans,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("confirm_pin_input")
                )

                if (errorMsg != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Rose50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Rose100, RoundedCornerShape(10.dp))
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = Rose700,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (needsOldPinCheck) {
                    OutlinedButton(
                        onClick = {
                            errorMsg = null
                            isVerifyingGoogle = true
                            reauthenticateWithGoogle(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onSuccess = {
                                    isVerifyingGoogle = false
                                    reauthenticatedViaGoogle = true
                                    currentPin = ""
                                },
                                onError = { msg ->
                                    isVerifyingGoogle = false
                                    errorMsg = msg
                                },
                                onCancelled = {
                                    isVerifyingGoogle = false
                                }
                            )
                        },
                        enabled = !isVerifyingGoogle && !isSaving,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reauth_google_reset_pin_btn")
                    ) {
                        if (isVerifyingGoogle) {
                            CircularProgressIndicator(
                                color = Indigo600,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Google ચકાસાઈ રહ્યું છે...", fontSize = 12.sp, color = Indigo600)
                        } else {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Indigo600,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "હાલનો PIN ભૂલી ગયા? Google થી ચકાસો",
                                fontSize = 12.sp,
                                color = Indigo600,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("રદ કરો")
                    }
                    Button(
                        onClick = {
                            if (newPin.length != 4) {
                                errorMsg = "નવો PIN 4 અંકનો હોવો જરૂરી છે!"
                                return@Button
                            }
                            if (newPin != confirmPin) {
                                errorMsg = "નવો PIN અને કન્ફર્મ PIN સરખા નથી!"
                                return@Button
                            }
                            errorMsg = null
                            isSaving = true
                            scope.launch {
                                if (needsOldPinCheck) {
                                    val validOld = withContext(Dispatchers.Default) {
                                        PinSecurityManager.verifyPin(
                                            context = context,
                                            userId = currentUserId,
                                            candidate = currentPin
                                        )
                                    }
                                    if (!validOld) {
                                        isSaving = false
                                        errorMsg = "હાલનો PIN ખોટો છે! ફરી પ્રયાસ કરો અથવા Google થી ચકાસો."
                                        return@launch
                                    }
                                }

                                val res = PinSecurityManager.savePinEverywhere(
                                    context = context,
                                    repository = pinRepository,
                                    userId = currentUserId,
                                    newPin = newPin
                                )
                                isSaving = false
                                val syncedToCloud = res.getOrNull() == true
                                onPinChanged(
                                    if (syncedToCloud) {
                                        "નવો સુરક્ષા PIN Firebase અને ડિવાઇસ પર સેવ થયો!"
                                    } else {
                                        "નવો PIN લોકલી સેવ થયો (ઓફલાઇન). ઇન્ટરનેટ આવતા સિંક થશે."
                                    }
                                )
                            }
                        },
                        enabled = !isSaving && !isVerifyingGoogle,
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("save_new_pin_btn")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PIN સેવ કરો", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
