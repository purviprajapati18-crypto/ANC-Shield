package com.gp.ancshield.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gp.ancshield.domain.AamCentre
import com.gp.ancshield.domain.DEFAULT_CENTRE_NAME
import com.gp.ancshield.domain.JoinCodeUtils
import com.gp.ancshield.domain.UserProfile
import com.gp.ancshield.ui.theme.*

private enum class OnboardingMode { CREATE_ADMIN, JOIN_ANM }

@Composable
fun RoleOnboardingScreen(
    initialName: String,
    email: String,
    isBusy: Boolean,
    errorMessage: String?,
    createdCentre: AamCentre?,
    onCreateCentreAsAdmin: (name: String, centreName: String, phcName: String) -> Unit,
    onJoinCentreAsAnm: (name: String, joinCode: String) -> Unit,
    onContinueAfterCreate: () -> Unit,
    onClearError: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(OnboardingMode.CREATE_ADMIN) }
    var displayName by remember(initialName, email) {
        mutableStateOf(
            initialName.ifBlank { email.substringBefore("@").ifBlank { "" } }
        )
    }
    var centreName by remember { mutableStateOf("") }
    var phcName by remember { mutableStateOf("") }
    var joinCodeInput by remember { mutableStateOf("") }
    var copiedFeedback by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Icon & Branding
            Surface(
                shape = CircleShape,
                color = Teal700.copy(alpha = 0.14f),
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = "AAM Team Setup",
                        tint = Teal700,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "AAM Team Setup",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = email.ifBlank { "Signed in account" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "CHO (Admin) અને ANM (Field) વચ્ચે લાઈવ રજિસ્ટર શેર કરવા માટે તમારો રોલ પસંદ કરો.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            if (createdCentre != null) {
                // Success card showing newly generated Centre Join Code
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Emerald50,
                    border = BorderStroke(1.5.dp, Emerald600.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Centre created",
                            tint = Emerald700,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "${createdCentre.displayLocation} તૈયાર છે!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Teal900,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "તમારા ANM સ્ટાફને જોડવા માટે આ 6-અક્ષરનો Join Code શેર કરો:",
                            style = MaterialTheme.typography.bodySmall,
                            color = Emerald700,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.5.dp, Teal700.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = createdCentre.formattedJoinCode,
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = Teal900,
                                letterSpacing = 3.sp,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("AAM Join Code", createdCentre.formattedJoinCode))
                                    copiedFeedback = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_copy_code_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (copiedFeedback) "Copied!" else "Copy",
                                    maxLines = 1,
                                    softWrap = false,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val shareText = "ANC Shield • ${createdCentre.centreName}\nANM Join Code: ${createdCentre.formattedJoinCode}\nએપમાં Login કરીને 'Join Existing AAM (ANM Staff)' માં આ કોડ નાખો."
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Join Code"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("onboarding_share_code_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share", maxLines = 1, softWrap = false, fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = onContinueAfterCreate,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Teal700,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("onboarding_continue_btn")
                        ) {
                            Text("રજિસ્ટર ખોલો (Continue)", fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            } else {
                // Role Selection Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoleChoiceCard(
                        selected = mode == OnboardingMode.CREATE_ADMIN,
                        title = "Create New AAM",
                        subtitle = "CHO • Admin",
                        icon = Icons.Default.AdminPanelSettings,
                        onClick = {
                            mode = OnboardingMode.CREATE_ADMIN
                            onClearError()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_choice_admin_card")
                    )
                    RoleChoiceCard(
                        selected = mode == OnboardingMode.JOIN_ANM,
                        title = "Join Existing AAM",
                        subtitle = "ANM • Field",
                        icon = Icons.Default.GroupAdd,
                        onClick = {
                            mode = OnboardingMode.JOIN_ANM
                            onClearError()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_choice_anm_card")
                    )
                }

                // Input Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = {
                                Text(
                                    if (mode == OnboardingMode.CREATE_ADMIN) "CHO Name (તમારું નામ)"
                                    else "ANM Name (તમારું નામ)"
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )

                        if (mode == OnboardingMode.CREATE_ADMIN) {
                            OutlinedTextField(
                                value = centreName,
                                onValueChange = {
                                    centreName = it
                                    onClearError()
                                },
                                label = { Text("Ayushman Arogya Mandir (AAM) Name *") },
                                placeholder = { Text("e.g. AAM / Sub-Centre Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_centre_name_input")
                            )
                            OutlinedTextField(
                                value = phcName,
                                onValueChange = {
                                    phcName = it
                                    onClearError()
                                },
                                label = { Text("PHC / CHC Name (Optional)") },
                                placeholder = { Text("e.g. PHC Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_phc_name_input")
                            )
                            Text(
                                text = "તમારા સેન્ટર માટે એક 6-અક્ષરનો Join Code (દા.ત. AAM-482) બનશે જેનાથી ANM જોડાઈ શકશે.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            OutlinedTextField(
                                value = joinCodeInput,
                                onValueChange = { input ->
                                    joinCodeInput = input.uppercase().take(10)
                                    onClearError()
                                },
                                label = { Text("6-Character Centre Join Code") },
                                placeholder = { Text("AAM-482") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_join_code_input")
                            )
                            Text(
                                text = "તમારા CHO (Admin) પાસેથી મળેલો 6-અક્ષરનો Join Code નાખો. ANM તરીકે તમે નવી નોંધણી, ANC મુલાકાત અને પ્રૂફ ફોટો અપલોડ કરી શકશો.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Rose50,
                                border = BorderStroke(1.dp, Rose500.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Rose700,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (mode == OnboardingMode.CREATE_ADMIN) {
                                    onCreateCentreAsAdmin(displayName.trim(), centreName.trim(), phcName.trim())
                                } else {
                                    onJoinCentreAsAnm(displayName.trim(), JoinCodeUtils.normalize(joinCodeInput))
                                }
                            },
                            enabled = !isBusy && displayName.trim().isNotEmpty() &&
                                (
                                    (mode == OnboardingMode.CREATE_ADMIN && centreName.trim().length >= 2) ||
                                    (mode == OnboardingMode.JOIN_ANM && JoinCodeUtils.normalize(joinCodeInput).length >= 6)
                                ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mode == OnboardingMode.CREATE_ADMIN) Teal700 else Indigo600,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("onboarding_submit_btn")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(
                                text = if (mode == OnboardingMode.CREATE_ADMIN) "Create AAM & Generate Code"
                                else "Join AAM as ANM",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            TextButton(
                onClick = onSignOut,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("onboarding_sign_out_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sign Out / Switch Account", maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun RoleChoiceCard(
    selected: Boolean,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (subtitle.contains("Admin")) Teal700 else Indigo600
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.heightIn(min = 84.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (selected) accent else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun AccountDisabledScreen(
    profile: UserProfile,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, Rose500.copy(alpha = 0.4f)),
            modifier = Modifier.widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Rose50,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Account disabled",
                            tint = Rose700,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Text(
                    text = "એકાઉન્ટ નિષ્ક્રિય છે",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${profile.email} માટે ${profile.centreId} ની ઍક્સેસ CHO (Admin) દ્વારા બંધ કરવામાં આવી છે.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "ફરી ચાલુ કરવા માટે તમારા CHO નો સંપર્ક કરો.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Rose700,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("disabled_sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
