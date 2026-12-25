package com.gp.ancshield.ui.modals

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.data.ChatMessage
import com.gp.ancshield.data.ChatPersona
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Indigo600
import com.gp.ancshield.ui.theme.JetBrainsMonoFamily
import com.gp.ancshield.ui.theme.NotoGujaratiFontFamily
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.Purple600
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone800
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800

@Composable
fun ClearVillageDataConfirmDialog(
    currentCount: Int,
    onDismiss: () -> Unit,
    onConfirmClear: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Rose100, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Rose50)
                            .border(1.dp, Rose100, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = Rose600,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "ગામનો ડેટા સાફ કરો (Reset / Clear All Village Data)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Stone900
                        )
                        Text(
                            text = "Field Deployment Preparation • Room Database Reset",
                            fontSize = 11.sp,
                            color = Stone500
                        )
                    }
                }

                HorizontalDivider(color = Stone200)

                Text(
                    text = "શું આપ ખરેખર હાલના તમામ $currentCount સગર્ભા બહેનોના રેકોર્ડ્સ અને સેમ્પલ CSV ડેટા ડિવાઇસમાંથી સાફ કરવા માંગો છો?\n\n• આ વિકલ્પ ફિલ્ડ ડિપ્લોયમેન્ટ પહેલાં સેમ્પલ ડેટા દૂર કરવા માટે છે.\n• ડેટા સાફ કર્યા પછી આપ નવી સગર્ભા નોંધણી અથવા તમારા પેટાકેન્દ્રની Google Sheet/CSV ઈમ્પોર્ટ કરી શકશો.",
                    fontSize = 12.5.sp,
                    color = Stone700,
                    lineHeight = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("રદ કરો (Cancel)")
                    }
                    Button(
                        onClick = onConfirmClear,
                        colors = ButtonDefaults.buttonColors(containerColor = Rose600),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("confirm_clear_village_data_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("હા, તમામ ડેટા સાફ કરો", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun GeminiChatbotModal(
    personas: List<ChatPersona>,
    selectedPersona: ChatPersona,
    selectedModel: String,
    messages: List<ChatMessage>,
    isGenerating: Boolean,
    onSelectPersona: (ChatPersona) -> Unit,
    onSelectModel: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onQueryLiveRegister: () -> Unit = {},
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var inputPrompt by remember { mutableStateOf("") }
    var showSystemInstruction by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    // Automatically scroll to the latest message or streaming chunk
    LaunchedEffect(messages.size, messages.lastOrNull()?.content) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header with Role Selector & Model Selector
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Indigo600, Purple600, Teal700)))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                Column {
                                    Text(
                                        "TeCHO+ ક્લિનિકલ સહાયક",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.5.sp,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                    Text(
                                        "100% Offline Knowledge Base • ${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("Ayushman Arogya Mandir")}",
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        maxLines = 1
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = onClearHistory,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .testTag("clear_gemini_history_btn")
                                ) {
                                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Chat", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .testTag("close_gemini_modal_btn")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // Persona (Role) Switcher Pills + Offline Status Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left: Persona Role Pills (Horizontally scrollable)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                personas.forEach { persona ->
                                    val active = persona.id == selectedPersona.id
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) Color.White else Color.White.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .clickable { onSelectPersona(persona) }
                                            .testTag("persona_chip_${persona.id}")
                                    ) {
                                        Text(
                                            text = persona.titleGu,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (active) Indigo600 else Color.White,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Right Edge: Offline Ready Indicator + Role Details Toggle
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = Color.Black.copy(alpha = 0.28f),
                                modifier = Modifier
                                    .border(
                                        1.dp,
                                        Color(0xFFBBF7D0).copy(alpha = 0.6f),
                                        RoundedCornerShape(99.dp)
                                    )
                                    .clip(RoundedCornerShape(99.dp))
                                    .clickable { showSystemInstruction = !showSystemInstruction }
                                    .testTag("toggle_system_instruction_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.OfflinePin,
                                        contentDescription = "Offline Ready",
                                        tint = Color(0xFFBBF7D0),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Offline",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFBBF7D0),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        if (showSystemInstruction) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.32f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "Active Role: ${selectedPersona.title} (${selectedPersona.description})",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = Color(0xFFFEF08A)
                                    )
                                    Text(
                                        text = "System Instruction: ${selectedPersona.systemInstruction}",
                                        fontSize = 10.5.sp,
                                        lineHeight = 14.sp,
                                        color = Color.White.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Prompts Bar + Live Local Register Query Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Stone100)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Dedicated Live Register Data Query Button
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Teal700,
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .clickable(enabled = !isGenerating) { onQueryLiveRegister() }
                            .testTag("query_live_register_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = "Query Live Register Data",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "લાઈવ રજીસ્ટર ડેટા",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    selectedPersona.quickPrompts.forEach { (shortLabel, fullQuestion) ->
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color.White,
                            modifier = Modifier
                                .border(1.dp, Teal600.copy(alpha = 0.35f), RoundedCornerShape(99.dp))
                                .clip(RoundedCornerShape(99.dp))
                                .clickable(enabled = !isGenerating) { onSendMessage(fullQuestion) }
                        ) {
                            Text(
                                text = shortLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Teal800,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Scrollable Multi-Turn Conversation Thread
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("gemini_chat_thread"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isUser = msg.role == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 18.dp,
                                    topEnd = 18.dp,
                                    bottomStart = if (isUser) 18.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 18.dp
                                ),
                                color = when {
                                    isUser -> Teal700
                                    msg.isError -> Rose50
                                    else -> Color.White
                                },
                                shadowElevation = if (isUser) 1.dp else 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth(if (isUser) 0.86f else 0.96f)
                                    .then(
                                        when {
                                            msg.isError -> Modifier.border(1.dp, Rose600, RoundedCornerShape(18.dp))
                                            !isUser -> Modifier.border(1.dp, Stone200, RoundedCornerShape(18.dp))
                                            else -> Modifier
                                        }
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (!isUser) {
                                        var isMsgModelPillExpanded by remember(msg.id) { mutableStateOf(false) }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            Brush.linearGradient(
                                                                listOf(Teal600, Indigo600)
                                                            )
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Default.AutoAwesome,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                                Text(
                                                    text = "TeCHO+ Offline KB",
                                                    fontFamily = PlusJakartaFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 12.sp,
                                                    color = Teal800
                                                )
                                                Text(
                                                    text = "• ${msg.timestamp}",
                                                    fontFamily = PlusJakartaFontFamily,
                                                    fontSize = 10.sp,
                                                    color = Stone500
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(99.dp),
                                                color = Emerald50,
                                                modifier = Modifier
                                                    .border(
                                                        1.dp,
                                                        Teal600.copy(alpha = 0.25f),
                                                        RoundedCornerShape(99.dp)
                                                    )
                                            ) {
                                                Text(
                                                    text = msg.modelUsed.ifBlank { "Offline KB" },
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Teal700,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        HorizontalDivider(color = Stone100)
                                    }

                                    ProfessionalFormattedContent(
                                        rawText = msg.content,
                                        isUserBubble = isUser,
                                        isErrorBubble = msg.isError
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isUser) {
                                            Text(
                                                text = msg.timestamp,
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 10.sp,
                                                color = Color.White.copy(alpha = 0.78f)
                                            )
                                        } else {
                                            Text(
                                                text = "${com.gp.ancshield.domain.AamProfileContext.displayShortCentreName("Ayushman Arogya Mandir")} • Clinical Assistant",
                                                fontFamily = PlusJakartaFontFamily,
                                                fontSize = 10.sp,
                                                color = Stone500
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Stone100,
                                                    modifier = Modifier.clickable {
                                                        InbuiltReportGenerator.copyToClipboard(context, "AI Reply", msg.content)
                                                    }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.ContentCopy,
                                                            contentDescription = null,
                                                            tint = Teal700,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                        Text(
                                                            text = "Copy",
                                                            fontFamily = PlusJakartaFontFamily,
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Teal700
                                                        )
                                                    }
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Stone100,
                                                    modifier = Modifier.clickable {
                                                        InbuiltReportGenerator.shareText(context, "TeCHO+ AI Guidance", msg.content)
                                                    }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Share,
                                                            contentDescription = null,
                                                            tint = Indigo600,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                        Text(
                                                            text = "Share",
                                                            fontFamily = PlusJakartaFontFamily,
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Indigo600
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isGenerating) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Amber50
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Teal600
                                    )
                                    Text(
                                        "ઓફલાઇન ક્લિનિકલ પ્રોટોકોલ શોધી રહ્યું છે...",
                                        fontFamily = NotoGujaratiFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Amber800
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Stone200)

                // Input Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Stone50)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputPrompt,
                        onValueChange = { inputPrompt = it },
                        placeholder = {
                            Text(
                                "ANC, ગંભીર એનિમિયા, TD રસી કે મમતા દિવસ વિશે પૂછો...",
                                fontFamily = NotoGujaratiFontFamily,
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("gemini_chat_input")
                    )
                    Button(
                        onClick = {
                            if (inputPrompt.isNotBlank()) {
                                onSendMessage(inputPrompt)
                                inputPrompt = ""
                            }
                        },
                        enabled = !isGenerating && inputPrompt.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal600),
                        modifier = Modifier.testTag("gemini_chat_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
        }
    }
}

/**
 * Renders Gemini AI chat responses and Monthly Clinical Review reports with clean,
 * real-Gemini-style typography — converting Markdown (`#`, `##`, `###`, `***`, `**`, `*`, `` ` ``)
 * into styled headings, bold/italic spans, structured bullet lists, and clinical callout cards
 * with zero raw syntax symbols.
 */
@Composable
fun ProfessionalFormattedContent(
    rawText: String,
    isUserBubble: Boolean = false,
    isErrorBubble: Boolean = false
) {
    if (isUserBubble) {
        Text(
            text = parseInlineRichText(rawText.trim(), isUserBubble = true, isErrorBubble = false),
            fontFamily = NotoGujaratiFontFamily,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            color = Color.White
        )
        return
    }

    val lines = remember(rawText) { rawText.replace("\r\n", "\n").lines() }
    val headingRegex = remember { Regex("^#{1,6}\\s*(.+)$") }
    val numberedSectionRegex = remember {
        Regex("^([0-9૧૨૩૪૫૬૭૮૯]+)\\.\\s*(📊|🚨|🗓️|💉|📝|📋|🏥|✅|⚠️|🔍|💡|📌|🎯|🩺).*")
    }
    val bulletRegex = remember { Regex("^\\s*(?:[•\\-\\*]|\\d+[\\)\\.]|[૧૨૩૪૫૬૭૮૯]+[\\)\\.])\\s+(.+)$") }
    val numberedBulletPrefixRegex = remember { Regex("^\\s*([0-9૧૨૩૪૫૬૭૮૯]+[\\)\\.])\\s+(.+)$") }
    val horizontalRuleRegex = remember { Regex("^\\s*[-=_*]{3,}\\s*$") }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        var idx = 0
        while (idx < lines.size) {
            val rawLine = lines[idx].trim()
            idx++

            if (rawLine.isEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                continue
            }

            if (horizontalRuleRegex.matches(rawLine)) {
                HorizontalDivider(
                    color = Stone200,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                continue
            }

            // 1. Markdown Heading (#, ##, ###) or Major Clinical Section Header
            val headingMatch = headingRegex.find(rawLine)
            val isMajorSectionHeader = headingMatch != null ||
                numberedSectionRegex.matches(rawLine) ||
                rawLine.startsWith("📋") ||
                rawLine.startsWith("🏥")

            if (isMajorSectionHeader) {
                val cleanHeadingText = (headingMatch?.groupValues?.get(1) ?: rawLine)
                    .replace("***", "")
                    .replace("**", "")
                    .replace("__", "")
                    .trim()

                val isMainBanner = rawLine.startsWith("# ") ||
                    rawLine.startsWith("📋") ||
                    rawLine.startsWith("🏥")

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isMainBanner) Emerald50 else Stone50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isMainBanner) Teal700 else Indigo600)
                        )
                        Text(
                            text = parseInlineRichText(cleanHeadingText, isUserBubble = false, isErrorBubble = isErrorBubble),
                            fontFamily = NotoGujaratiFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isMainBanner) 14.sp else 13.5.sp,
                            lineHeight = 20.sp,
                            color = if (isMainBanner) Teal800 else Stone900
                        )
                    }
                }
                continue
            }

            // 2. Critical / High-Risk Clinical Alert Line
            val isCriticalAlert = rawLine.contains("🚨") ||
                rawLine.contains("⚠️") ||
                rawLine.contains("[CRITICAL]", ignoreCase = true) ||
                rawLine.contains("HIGH RISK", ignoreCase = true)

            if (isCriticalAlert && !bulletRegex.matches(rawLine)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Rose50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Rose600.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = parseInlineRichText(rawLine, isUserBubble = false, isErrorBubble = true),
                        fontFamily = NotoGujaratiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Rose700,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                    )
                }
                continue
            }

            // 3. Numbered or Bullet List Item (•, -, *, 1., ૧))
            val numberedMatch = numberedBulletPrefixRegex.find(rawLine)
            val bulletMatch = bulletRegex.find(rawLine)

            if (numberedMatch != null) {
                val badge = numberedMatch.groupValues[1]
                val itemBody = numberedMatch.groupValues[2]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, top = 1.dp, bottom = 1.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Emerald50,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = badge,
                            fontFamily = NotoGujaratiFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = Teal800,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = parseInlineRichText(itemBody, isUserBubble = false, isErrorBubble = isErrorBubble),
                        fontFamily = NotoGujaratiFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = if (isErrorBubble) Rose700 else Stone800,
                        modifier = Modifier.weight(1f)
                    )
                }
                continue
            } else if (bulletMatch != null) {
                val itemBody = bulletMatch.groupValues[1]
                val isHighRiskBullet = itemBody.contains("Hb", ignoreCase = true) ||
                    itemBody.contains("🚨") ||
                    itemBody.contains("⚠️") ||
                    itemBody.contains("High-Risk", ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, top = 1.dp, bottom = 1.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isHighRiskBullet) Rose600 else Teal600)
                    )
                    Text(
                        text = parseInlineRichText(itemBody, isUserBubble = false, isErrorBubble = isErrorBubble),
                        fontFamily = NotoGujaratiFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = if (isErrorBubble) Rose700 else Stone800,
                        modifier = Modifier.weight(1f)
                    )
                }
                continue
            }

            // 4. Standard Paragraph Line
            Text(
                text = parseInlineRichText(rawLine, isUserBubble = false, isErrorBubble = isErrorBubble),
                fontFamily = NotoGujaratiFontFamily,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = if (isErrorBubble) Rose700 else Stone800
            )
        }
    }
}

/**
 * Parses inline Markdown tokens (`***bold italic***`, `**bold**`, `__bold__`, `*italic*`, `` `code` ``)
 * into clean `AnnotatedString` spans and strips any stray `***`, `**`, `#`, or backtick characters.
 */
fun parseInlineRichText(
    rawLine: String,
    isUserBubble: Boolean,
    isErrorBubble: Boolean
): AnnotatedString {
    // Clean any leading markdown header hashes that slipped into inline text
    val cleanedInput = rawLine
        .replace(Regex("^#{1,6}\\s+"), "")
        .replace("```", "")

    val tokenRegex = Regex("(\\*\\*\\*(.+?)\\*\\*\\*|\\*\\*(.+?)\\*\\*|__(.+?)__|\\*([^\\*]+?)\\*|`([^`]+?)`)")
    val highlightColor = when {
        isUserBubble -> Color.White
        isErrorBubble -> Rose700
        else -> Stone900
    }
    val codeColor = when {
        isUserBubble -> Color.White
        else -> Teal800
    }

    return buildAnnotatedString {
        var lastIndex = 0
        for (match in tokenRegex.findAll(cleanedInput)) {
            if (match.range.first > lastIndex) {
                val plainSegment = cleanedInput.substring(lastIndex, match.range.first)
                    .replace("***", "")
                    .replace("**", "")
                    .replace("__", "")
                append(plainSegment)
            }

            val boldItalicText = match.groupValues[2]
            val boldText = match.groupValues[3].ifEmpty { match.groupValues[4] }
            val italicText = match.groupValues[5]
            val inlineCodeText = match.groupValues[6]

            when {
                boldItalicText.isNotEmpty() -> {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            color = highlightColor
                        )
                    ) {
                        append(boldItalicText)
                    }
                }
                boldText.isNotEmpty() -> {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.ExtraBold,
                            color = highlightColor
                        )
                    ) {
                        append(boldText)
                    }
                }
                italicText.isNotEmpty() -> {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic,
                            color = highlightColor
                        )
                    ) {
                        append(italicText)
                    }
                }
                inlineCodeText.isNotEmpty() -> {
                    withStyle(
                        SpanStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            color = codeColor,
                            background = if (isUserBubble) Color.White.copy(alpha = 0.18f) else Emerald50
                        )
                    ) {
                        append(" $inlineCodeText ")
                    }
                }
            }
            lastIndex = match.range.last + 1
        }

        if (lastIndex < cleanedInput.length) {
            val remainder = cleanedInput.substring(lastIndex)
                .replace("***", "")
                .replace("**", "")
                .replace("__", "")
                .replace("`", "")
            append(remainder)
        }
    }
}
