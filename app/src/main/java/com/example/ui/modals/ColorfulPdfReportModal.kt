package com.gp.ancshield.ui.modals

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.data.VisitSlotInfo
import com.gp.ancshield.data.VisitSlotType
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.PdfHeaderConfig
import com.gp.ancshield.domain.PdfHeaderConfigStore
import com.gp.ancshield.domain.SavedPdfResult
import com.gp.ancshield.ui.theme.Amber100
import com.gp.ancshield.ui.theme.Amber50
import com.gp.ancshield.ui.theme.Amber600
import com.gp.ancshield.ui.theme.Amber700
import com.gp.ancshield.ui.theme.Amber800
import com.gp.ancshield.ui.theme.Blue100
import com.gp.ancshield.ui.theme.Blue50
import com.gp.ancshield.ui.theme.Blue700
import com.gp.ancshield.ui.theme.Emerald100
import com.gp.ancshield.ui.theme.Emerald50
import com.gp.ancshield.ui.theme.Emerald600
import com.gp.ancshield.ui.theme.Emerald700
import com.gp.ancshield.ui.theme.Indigo600
import com.gp.ancshield.ui.theme.JetBrainsMonoFontFamily
import com.gp.ancshield.ui.theme.Purple600
import com.gp.ancshield.ui.theme.Rose100
import com.gp.ancshield.ui.theme.Rose200
import com.gp.ancshield.ui.theme.Rose50
import com.gp.ancshield.ui.theme.Rose600
import com.gp.ancshield.ui.theme.Rose700
import com.gp.ancshield.ui.theme.Rose800
import com.gp.ancshield.ui.theme.Stone100
import com.gp.ancshield.ui.theme.Stone200
import com.gp.ancshield.ui.theme.Stone300
import com.gp.ancshield.ui.theme.Stone50
import com.gp.ancshield.ui.theme.Stone500
import com.gp.ancshield.ui.theme.Stone600
import com.gp.ancshield.ui.theme.Stone700
import com.gp.ancshield.ui.theme.Stone800
import com.gp.ancshield.ui.theme.Stone900
import com.gp.ancshield.ui.theme.Teal100
import com.gp.ancshield.ui.theme.Teal200
import com.gp.ancshield.ui.theme.Teal50
import com.gp.ancshield.ui.theme.Teal600
import com.gp.ancshield.ui.theme.Teal700
import com.gp.ancshield.ui.theme.Teal800
import com.gp.ancshield.ui.theme.Teal900
import com.gp.ancshield.ui.theme.Violet50
import com.gp.ancshield.ui.theme.Violet700
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Emerald800 = Color(0xFF065F46)
private val Indigo50 = Color(0xFFEEF2FF)
private val Indigo700 = Color(0xFF4338CA)

@Composable
fun ColorfulPdfReportModal(
    allRecords: List<CalculatedWomanData>,
    initialTitle: String,
    initialItems: List<CalculatedWomanData>,
    initialSavedPdf: SavedPdfResult?,
    onDismiss: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val compartments = remember(allRecords) {
        InbuiltReportGenerator.getCompartmentOptions(allRecords)
    }

    // Match initial compartment or create a custom selection
    var activeKey by remember(initialTitle) {
        val matched = compartments.find {
            it.key.equals(initialTitle, true) ||
                it.titleGu.contains(initialTitle, true) ||
                initialTitle.contains(it.shortTitleGu, true) ||
                initialTitle.contains(it.slug, true)
        }
        mutableStateOf(matched?.key ?: "custom")
    }

    var registerSearchQuery by remember { mutableStateOf("") }

    val currentTitle: String
    val currentSlug: String
    val currentDesc: String
    val compartmentItems: List<CalculatedWomanData>

    val matchedComp = compartments.find { it.key == activeKey }
    if (matchedComp != null) {
        currentTitle = matchedComp.titleGu
        currentSlug = matchedComp.slug
        currentDesc = matchedComp.descriptionGu
        compartmentItems = matchedComp.items
    } else {
        currentTitle = initialTitle
        currentSlug = initialTitle
        currentDesc = "પસંદ કરેલ ફિલ્ટર મુજબ સંપૂર્ણ માહિતી કલરફુલ રજીસ્ટર"
        compartmentItems = initialItems
    }

    val currentItems = remember(compartmentItems, registerSearchQuery) {
        val q = registerSearchQuery.trim().lowercase()
        if (q.isEmpty()) {
            compartmentItems
        } else {
            compartmentItems.filter { w ->
                w.name.lowercase().contains(q) ||
                    w.id.lowercase().contains(q) ||
                    w.mobile.contains(q)
            }
        }
    }

    var headerConfig by remember { mutableStateOf(PdfHeaderConfigStore.load(context)) }
    var isHeaderEditorExpanded by remember { mutableStateOf(false) }

    var latestSavedPdf by remember { mutableStateOf(initialSavedPdf) }
    var statusBannerText by remember {
        mutableStateOf(
            initialSavedPdf?.let {
                "ડિવાઇસમાં સીધી સેવ થઈ ગઈ: ${it.savedLocationDisplay} (${it.recordCount} રેકોર્ડ્સ)"
            } ?: ""
        )
    }

    fun updateHeaderConfig(next: PdfHeaderConfig) {
        headerConfig = next
        PdfHeaderConfigStore.save(context, next)
        latestSavedPdf = null
    }

    // Whenever user switches compartment tab inside the modal, automatically generate & save its Colourful PDF to device on Dispatchers.IO
    LaunchedEffect(activeKey) {
        if (activeKey != "custom" || latestSavedPdf == null) {
            val saved = withContext(Dispatchers.IO) {
                InbuiltReportGenerator.saveColorfulPdfDirectlyToDevice(
                    context = context,
                    title = currentTitle,
                    slug = currentSlug,
                    records = currentItems,
                    headerConfig = headerConfig
                )
            }
            latestSavedPdf = saved
            statusBannerText = "ડિવાઇસમાં સીધી સેવ થઈ ગઈ: ${saved.savedLocationDisplay} (${saved.recordCount} રેકોર્ડ્સ)"
        }
    }

    // Save As launcher for custom folder selection
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val ok = withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        InbuiltReportGenerator.writeColorfulPdfToOutputStream(
                            context = context,
                            outputStream = out,
                            title = currentTitle,
                            records = currentItems,
                            headerConfig = headerConfig
                        )
                    } ?: false
                }
                if (ok) {
                    statusBannerText = "પસંદ કરેલ ફોલ્ડરમાં કલરફુલ PDF સફળતાપૂર્વક સેવ થઈ ગઈ!"
                    onShowToast("કલરફુલ PDF પસંદ કરેલ ફોલ્ડરમાં સેવ થઈ ગઈ!")
                }
            }
        }
    }

    val totalCount = currentItems.size
    val hrpCount = currentItems.count { it.isHighRisk }
    val severeCount = currentItems.count { it.isCriticalHb }
    val modCount = currentItems.count { it.moderateHb.isNotBlank() && it.moderateHb != "-" && !it.isCriticalHb }
    val activeCount = currentItems.count { it.hasActiveVisitTime }
    val missedCount = currentItems.count { it.hasMissedVisit }
    val t1Count = currentItems.count { it.trimester == 1 }
    val t2Count = currentItems.count { it.trimester == 2 }
    val t3Count = currentItems.count { it.trimester == 3 }
    val namoPending = currentItems.count { !it.namoshreeApproved.equals("Yes", true) }
    val nowStr = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date()) }

    val sheetHorizontalScroll = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val modalMaxHeight = maxHeight * 0.85f
            val isWideModal = maxWidth >= 520.dp

            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 448.dp)
                    .heightIn(max = modalMaxHeight),
                shape = RoundedCornerShape(16.dp),
                color = Stone100,
                tonalElevation = 8.dp,
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. Compact Dark Teal Header (24.dp PDF icon, concise title, 32.dp close button)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Teal900, Teal800, Color(0xFF064E3B))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Rose600),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = "PDF Report",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "કલરફુલ PDF અહેવાલ",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.5.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$currentTitle • $totalCount રેકોર્ડ્સ",
                                    fontSize = 11.sp,
                                    color = Teal100,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f))
                                .testTag("close_colorful_pdf_modal")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Scrollable Body (Actions + Confirmation Banner + Controls + Preview Sheet)
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .background(Stone100),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 2. Primary Action Buttons (Cleanly stacked full-width on phone, row on wide screens)
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Stone200, RoundedCornerShape(12.dp))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isWideModal) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PdfActionButton(
                                                label = "ડિવાઇસમાં સીધી PDF સેવ (Downloads)",
                                                icon = Icons.Default.Download,
                                                bgColor = Rose600,
                                                fgColor = Color.White,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("direct_save_pdf_device_btn"),
                                                onClick = {
                                                    coroutineScope.launch {
                                                        val saved = withContext(Dispatchers.IO) {
                                                            InbuiltReportGenerator.saveColorfulPdfDirectlyToDevice(
                                                                context = context,
                                                                title = currentTitle,
                                                                slug = currentSlug,
                                                                records = currentItems,
                                                                headerConfig = headerConfig
                                                            )
                                                        }
                                                        latestSavedPdf = saved
                                                        statusBannerText = "સેવ થયું: ${saved.savedLocationDisplay}"
                                                        onShowToast("કલરફુલ PDF સીધી સેવ થઈ: ${saved.savedLocationDisplay}")
                                                    }
                                                }
                                            )
                                            PdfActionButton(
                                                label = "Save As (ફોલ્ડર પસંદ કરો)",
                                                icon = Icons.Default.FolderOpen,
                                                bgColor = Amber600,
                                                fgColor = Color.White,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("save_as_pdf_btn"),
                                                onClick = {
                                                    val defaultName = latestSavedPdf?.fileName ?: "ANC_${com.gp.ancshield.domain.AamProfileContext.fileSlug()}_${currentSlug}.pdf"
                                                    createPdfLauncher.launch(defaultName)
                                                }
                                            )
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PdfActionButton(
                                                label = "ડિવાઇસમાં સીધી PDF સેવ (Downloads)",
                                                icon = Icons.Default.Download,
                                                bgColor = Rose600,
                                                fgColor = Color.White,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("direct_save_pdf_device_btn"),
                                                onClick = {
                                                    coroutineScope.launch {
                                                        val saved = withContext(Dispatchers.IO) {
                                                            InbuiltReportGenerator.saveColorfulPdfDirectlyToDevice(
                                                                context = context,
                                                                title = currentTitle,
                                                                slug = currentSlug,
                                                                records = currentItems,
                                                                headerConfig = headerConfig
                                                            )
                                                        }
                                                        latestSavedPdf = saved
                                                        statusBannerText = "સેવ થયું: ${saved.savedLocationDisplay}"
                                                        onShowToast("કલરફુલ PDF સીધી સેવ થઈ: ${saved.savedLocationDisplay}")
                                                    }
                                                }
                                            )
                                            PdfActionButton(
                                                label = "Save As (ફોલ્ડર પસંદ કરો)",
                                                icon = Icons.Default.FolderOpen,
                                                bgColor = Amber600,
                                                fgColor = Color.White,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("save_as_pdf_btn"),
                                                onClick = {
                                                    val defaultName = latestSavedPdf?.fileName ?: "ANC_${com.gp.ancshield.domain.AamProfileContext.fileSlug()}_${currentSlug}.pdf"
                                                    createPdfLauncher.launch(defaultName)
                                                }
                                            )
                                        }
                                    }

                                    // Secondary 2x2 Action Grid (never clips off the right edge)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PdfActionButton(
                                            label = "PDF ખોલો",
                                            icon = Icons.Default.OpenInNew,
                                            bgColor = Teal50,
                                            fgColor = Teal900,
                                            borderColor = Teal200,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                coroutineScope.launch {
                                                    val saved = latestSavedPdf ?: withContext(Dispatchers.IO) {
                                                        InbuiltReportGenerator.saveColorfulPdfDirectlyToDevice(
                                                            context = context,
                                                            title = currentTitle,
                                                            slug = currentSlug,
                                                            records = currentItems,
                                                            headerConfig = headerConfig
                                                        )
                                                    }.also { latestSavedPdf = it }
                                                    InbuiltReportGenerator.openPdfInViewer(context, saved)
                                                }
                                            }
                                        )
                                        PdfActionButton(
                                            label = "પ્રિન્ટ A4",
                                            icon = Icons.Default.Print,
                                            bgColor = Indigo600,
                                            fgColor = Color.White,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                InbuiltReportGenerator.printColorfulPdf(
                                                    context = context,
                                                    title = currentTitle,
                                                    records = currentItems,
                                                    headerConfig = headerConfig
                                                )
                                            }
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PdfActionButton(
                                            label = "PDF શેર",
                                            icon = Icons.Default.Share,
                                            bgColor = Emerald600,
                                            fgColor = Color.White,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                coroutineScope.launch {
                                                    val saved = latestSavedPdf ?: withContext(Dispatchers.IO) {
                                                        InbuiltReportGenerator.saveColorfulPdfDirectlyToDevice(
                                                            context = context,
                                                            title = currentTitle,
                                                            slug = currentSlug,
                                                            records = currentItems,
                                                            headerConfig = headerConfig
                                                        )
                                                    }.also { latestSavedPdf = it }
                                                    InbuiltReportGenerator.sharePdfFile(context, saved, currentTitle)
                                                }
                                            }
                                        )
                                        PdfActionButton(
                                            label = "Excel (.csv)",
                                            icon = Icons.Default.TableView,
                                            bgColor = Teal600,
                                            fgColor = Color.White,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                coroutineScope.launch {
                                                    val csvFileName = withContext(Dispatchers.IO) {
                                                        val csv = InitialRecordsData.exportRecordsToCsv(currentItems)
                                                        InbuiltReportGenerator.saveCsvDirectlyToDevice(context, currentSlug, csv)
                                                    }
                                                    statusBannerText = "Excel (.csv) સેવ થયું: Downloads/$csvFileName"
                                                    onShowToast("Excel શીટ સીધી સેવ થઈ: Downloads/$csvFileName")
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Compact Saved File Path Confirmation Banner (wraps neatly without overflow)
                        if (statusBannerText.isNotBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Emerald50,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Emerald100, RoundedCornerShape(10.dp))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Saved",
                                            tint = Emerald700,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = statusBannerText,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            color = Emerald800,
                                            softWrap = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        latestSavedPdf?.let { saved ->
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color.White,
                                                modifier = Modifier
                                                    .border(1.dp, Teal200, RoundedCornerShape(6.dp))
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { InbuiltReportGenerator.openPdfInViewer(context, saved) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Text(
                                                        text = "ખોલો",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.5.sp,
                                                        color = Teal800,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Default.OpenInNew,
                                                        contentDescription = "Open PDF",
                                                        tint = Teal800,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 3B. Collapsible Editable Report Header Details Card (persisted locally)
                        item {
                            PdfHeaderDetailsEditorCard(
                                config = headerConfig,
                                expanded = isHeaderEditorExpanded,
                                onToggleExpand = { isHeaderEditorExpanded = !isHeaderEditorExpanded },
                                onConfigChange = ::updateHeaderConfig
                            )
                        }

                        // 4. Compartment Selector Bar (13 Compartments)
                        item {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Stone200, RoundedCornerShape(10.dp))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "સ્લોટ:",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = Stone600,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    compartments.forEach { comp ->
                                        val isSelected = comp.key == activeKey
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) Teal800 else Stone50,
                                            modifier = Modifier
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSelected) Teal800 else Stone300,
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { activeKey = comp.key }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = comp.shortTitleGu,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = if (isSelected) Color.White else Stone700,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(99.dp),
                                                    color = if (isSelected) Color(0xFFFACC15) else Stone200
                                                ) {
                                                    Text(
                                                        text = "${comp.count}",
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 9.sp,
                                                        color = Stone900,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 5. Patient Register Search Bar inside Modal
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = registerSearchQuery,
                                    onValueChange = { registerSearchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = "નામ અથવા ANC ID શોધો...",
                                            color = Stone500,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Search,
                                            contentDescription = "Search",
                                            tint = Teal700,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (registerSearchQuery.isNotEmpty()) {
                                            IconButton(
                                                onClick = { registerSearchQuery = "" },
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .testTag("pdf_register_search_clear_btn")
                                            ) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Clear",
                                                    tint = Rose600,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = Teal600,
                                        unfocusedBorderColor = Stone300
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("pdf_register_search_input")
                                )

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Teal50,
                                    modifier = Modifier.border(1.dp, Teal200, RoundedCornerShape(10.dp))
                                ) {
                                    Text(
                                        text = "${currentItems.size}/${compartmentItems.size}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = Teal800,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        // 6. Preview Paper Header & KPI Summary Cards
                        item {
                            Surface(
                                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, Stone200, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Clean Compact Gradient Report Preview Banner (no squished yellow side badge)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(Teal700, Teal800, Color(0xFF064E3B))
                                                )
                                            )
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.White,
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.PictureAsPdf,
                                                        contentDescription = null,
                                                        tint = Rose600,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "સગર્ભા બહેનોનો અહેવાલ (TeCHO+)",
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 13.sp,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = headerConfig.subtitleLine(),
                                                    fontSize = 9.5.sp,
                                                    color = Teal100,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (headerConfig.showFilterTag) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFFEF08A)
                                                ) {
                                                    Text(
                                                        text = "$currentTitle ($totalCount)",
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 9.5.sp,
                                                        color = Color(0xFF854D0E),
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.width(1.dp))
                                            }
                                            Text(
                                                text = if (headerConfig.showPrintDateAndSignature) nowStr else headerConfig.safeReportMonthYear,
                                                fontSize = 9.sp,
                                                color = Teal100,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }

                                        Text(
                                            text = currentDesc,
                                            fontSize = 9.5.sp,
                                            color = Color.White.copy(alpha = 0.88f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                // 7-Card Colourful KPI Summary Strip
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PdfKpiMiniCard("કુલ સગર્ભા (TOTAL)", "$totalCount", Teal50, Teal200, Teal800)
                                    PdfKpiMiniCard("હાઈ રિસ્ક (HRP)", "$hrpCount", Rose50, Rose200, Rose700)
                                    PdfKpiMiniCard("એનિમિયા (ગંભીર/મધ્યમ)", "$severeCount / $modCount", Rose50, Rose200, Rose800)
                                    PdfKpiMiniCard("હાલમાં ચાલુ (VISIT)", "$activeCount", Amber50, Amber100, Amber800)
                                    PdfKpiMiniCard("ચૂકી ગયેલ (MISSED)", "$missedCount", Rose50, Rose200, Rose700)
                                    PdfKpiMiniCard("ત્રિમાસિક (T1/T2/T3)", "$t1Count / $t2Count / $t3Count", Emerald50, Emerald100, Emerald700)
                                    PdfKpiMiniCard("નમોશ્રી બાકી", "$namoPending", Violet50, Color(0xFFE9D5FF), Violet700)
                                }

                                // 13-Column Table Header inside HorizontalScroll
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(Color(0xFF134E4A))
                                        .horizontalScroll(sheetHorizontalScroll)
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PdfHeaderCell("#", 38.dp)
                                    PdfHeaderCell("TeCHO ID", 105.dp)
                                    PdfHeaderCell("સગર્ભાનું નામ & ઉંમર", 165.dp)
                                    PdfHeaderCell("મોબાઈલ / પતિ મોબાઈલ", 115.dp)
                                    PdfHeaderCell("LMP / EDD / ગર્ભ ઉંમર", 130.dp)
                                    Box(
                                        modifier = Modifier
                                            .width(125.dp)
                                            .padding(horizontal = 2.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Rose600)
                                            .padding(vertical = 3.dp)
                                    ) {
                                        PdfHeaderCell("જોખમ (HRP & કારણો)", 121.dp)
                                    }
                                    PdfHeaderCell("ANC 1 (≤12w)", 125.dp)
                                    PdfHeaderCell("ANC 2 (14-26w)", 125.dp)
                                    PdfHeaderCell("ANC 3 (28-34w)", 125.dp)
                                    PdfHeaderCell("ANC 4 (36-40w)", 125.dp)
                                    PdfHeaderCell("TD-1 / TD-2 / Booster", 115.dp)
                                    PdfHeaderCell("Hb & લેબ સ્ક્રિનિંગ", 135.dp)
                                    PdfHeaderCell("નમોશ્રી & બાકી એક્શન", 125.dp)
                                }
                            }
                        }
                    }

                    if (currentItems.isEmpty()) {
                        item {
                            Surface(
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "આ કેટેગરીમાં કોઈ સગર્ભા બહેનનો રેકોર્ડ નથી.",
                                        fontWeight = FontWeight.Bold,
                                        color = Stone500
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(currentItems, key = { _, item -> item.id }) { idx, r ->
                            val rowBg = when {
                                r.isCriticalHb -> Color(0xFFFFE4E6)
                                r.isHighRisk -> Color(0xFFFFF1F2)
                                idx % 2 == 1 -> Stone50
                                else -> Color.White
                            }
                            Surface(
                                color = rowBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(sheetHorizontalScroll)
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // 1. #
                                        Text(
                                            text = "${idx + 1}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Stone600,
                                            modifier = Modifier.width(38.dp)
                                        )

                                        // 2. TeCHO ID
                                        Box(modifier = Modifier.width(105.dp).padding(end = 6.dp)) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (r.isHighRisk || r.isCriticalHb) Rose100 else Teal50,
                                                modifier = Modifier.border(
                                                    1.dp,
                                                    if (r.isHighRisk || r.isCriticalHb) Rose600 else Teal200,
                                                    RoundedCornerShape(6.dp)
                                                )
                                            ) {
                                                Text(
                                                    text = r.id,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 10.sp,
                                                    color = if (r.isHighRisk || r.isCriticalHb) Rose800 else Teal800,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        // 3. Name & Age
                                        Column(modifier = Modifier.width(165.dp).padding(end = 6.dp)) {
                                            Text(
                                                text = r.name,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp,
                                                color = if (r.isHighRisk || r.isCriticalHb) Rose800 else Stone900,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "ઉંમર: ${r.age} વર્ષ • SC: ${r.sc}",
                                                fontSize = 9.sp,
                                                color = if (r.age < 19 || r.age >= 35) Rose700 else Stone600,
                                                fontWeight = if (r.age < 19 || r.age >= 35) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }

                                        // 4. Mobile
                                        Column(modifier = Modifier.width(115.dp).padding(end = 6.dp)) {
                                            Text(
                                                text = r.mobile,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = Stone800
                                            )
                                            Text(
                                                text = "પતિ: ${r.husbandMobile}",
                                                fontSize = 9.sp,
                                                color = Stone500
                                            )
                                        }

                                        // 5. LMP / EDD / GA
                                        Column(modifier = Modifier.width(130.dp).padding(end = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("LMP: ${r.lmp}", fontSize = 9.sp, color = Stone700)
                                            Text("EDD: ${r.edd}", fontWeight = FontWeight.Bold, fontSize = 9.sp, color = Rose700)
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = when (r.trimester) {
                                                    1 -> Teal100
                                                    2 -> Blue100
                                                    else -> Indigo50
                                                }
                                            ) {
                                                Text(
                                                    text = "${r.gestationalAgeText} (T${r.trimester})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.sp,
                                                    color = when (r.trimester) {
                                                        1 -> Teal800
                                                        2 -> Blue700
                                                        else -> Indigo700
                                                    },
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }

                                        // 6. HRP Risk (Red Highlighted Column)
                                        Column(
                                            modifier = Modifier
                                                .width(125.dp)
                                                .padding(end = 6.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when {
                                                        r.isCriticalHb -> Color(0xFFFECDD3)
                                                        r.isHighRisk -> Color(0xFFFFE4E6)
                                                        else -> Color(0xFFFFF1F2).copy(alpha = 0.6f)
                                                    }
                                                )
                                                .border(
                                                    width = if (r.isHighRisk || r.isCriticalHb) 1.dp else 0.7.dp,
                                                    color = if (r.isHighRisk || r.isCriticalHb) Rose600 else Rose200,
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 5.dp, vertical = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            if (r.isCriticalHb) {
                                                Surface(shape = RoundedCornerShape(4.dp), color = Rose700) {
                                                    Text(
                                                        text = "CRITICAL Hb <7",
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 9.sp,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            } else if (r.isHighRisk) {
                                                Surface(shape = RoundedCornerShape(4.dp), color = Rose600) {
                                                    Text(
                                                        text = "HIGH RISK",
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 9.sp,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            } else {
                                                Surface(shape = RoundedCornerShape(4.dp), color = Emerald50) {
                                                    Text(
                                                        text = "સામાન્ય (Normal)",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.sp,
                                                        color = Emerald700,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            if (r.highRiskReasons.isNotEmpty()) {
                                                Text(
                                                    text = r.highRiskReasons.joinToString(", "),
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Rose800,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        // 7..10. ANC 1..4
                                        PdfAncSlotCell(r.anc1Slot, r.techoDate1, 125.dp)
                                        PdfAncSlotCell(r.anc2Slot, r.techoDate2, 125.dp)
                                        PdfAncSlotCell(r.anc3Slot, r.techoDate3, 125.dp)
                                        PdfAncSlotCell(r.anc4Slot, r.techoDate4, 125.dp)

                                        // 11. TD Vaccination
                                        Column(modifier = Modifier.width(115.dp).padding(end = 6.dp)) {
                                            Text("TD-1: ${r.td1}", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Stone800)
                                            Text("TD-2: ${r.td2}", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Stone800)
                                        }

                                        // 12. Hb & Lab
                                        Column(modifier = Modifier.width(135.dp).padding(end = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            val (hbBg, hbFg, hbText) = when {
                                                r.isCriticalHb -> Triple(Rose100, Rose800, "ગંભીર Hb (${r.severeHb})")
                                                r.moderateHb.isNotBlank() && r.moderateHb != "-" -> Triple(Amber100, Amber800, "મધ્યમ Hb (${r.moderateHb})")
                                                else -> Triple(Emerald100, Emerald800, "Hb ≥11 (સામાન્ય)")
                                            }
                                            Surface(shape = RoundedCornerShape(4.dp), color = hbBg) {
                                                Text(
                                                    text = hbText,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 8.5.sp,
                                                    color = hbFg,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                            Text(
                                                text = "Bg:${r.bgRhDone} HIV:${r.hivDone} HBs:${r.hbsAgDone} Sic:${r.sickleDone}",
                                                fontSize = 8.sp,
                                                color = Stone600
                                            )
                                        }

                                        // 13. Namo Shree & Pending
                                        Column(modifier = Modifier.width(125.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            val namoOk = r.namoshreeApproved.equals("Yes", true)
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = if (namoOk) Emerald100 else Violet50
                                            ) {
                                                Text(
                                                    text = if (namoOk) "નમોશ્રી મંજૂર" else "નમોશ્રી બાકી",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 8.5.sp,
                                                    color = if (namoOk) Emerald800 else Violet700,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                            Text(
                                                text = if (r.pendingActions.isEmpty()) "તમામ પૂર્ણ" else "${r.pendingActions.size} બાકી એક્શન",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (r.pendingActions.isEmpty()) Emerald700 else Rose700
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Stone200, thickness = 0.7.dp)
                                }
                            }
                        }
                    }

                    // Sheet Footer
                    item {
                        Surface(
                            shape = RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp),
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Stone200, RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "TeCHO+ પોર્ટલ સુસંગત ગણતરી • ${com.gp.ancshield.domain.AamProfileContext.displayLocationLine("Ayushman Arogya Mandir")}",
                                    fontSize = 9.5.sp,
                                    color = Stone500,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "© 2026 ANC Shield • ${com.gp.ancshield.domain.AamProfileContext.displaySignature()}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp,
                                    color = Teal800,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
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

@Composable
private fun PdfActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    bgColor: Color,
    fgColor: Color,
    borderColor: Color? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        modifier = modifier
            .then(
                if (borderColor != null) {
                    Modifier.border(1.dp, borderColor, RoundedCornerShape(10.dp))
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fgColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PdfKpiMiniCard(
    label: String,
    value: String,
    bgColor: Color,
    borderColor: Color,
    valueColor: Color
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        modifier = Modifier
            .width(126.dp)
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                color = Stone600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = valueColor
            )
        }
    }
}

@Composable
private fun PdfHeaderCell(title: String, width: Dp) {
    Text(
        text = title,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 9.5.sp,
        color = Color.White,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun PdfAncSlotCell(slotInfo: VisitSlotInfo, recDate: String, width: Dp) {
    val (bg, fg, label) = when (slotInfo.slot) {
        VisitSlotType.DONE -> Triple(Emerald100, Emerald800, "પૂર્ણ (Done)")
        VisitSlotType.VISIT_TIME -> Triple(Amber100, Amber800, "ચાલુ (Visit Time)")
        VisitSlotType.MISSED -> Triple(Rose100, Rose800, "ચૂકી ગયેલ")
        VisitSlotType.UPCOMING_3DAYS -> Triple(Blue100, Blue700, "૩ દિવસમાં")
        VisitSlotType.FUTURE -> Triple(Stone100, Stone600, "ભાવિ મુલાકાત")
    }
    Column(
        modifier = Modifier
            .width(width)
            .padding(end = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Surface(shape = RoundedCornerShape(4.dp), color = bg) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                color = fg,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
        if (slotInfo.slot == VisitSlotType.DONE && recDate.isNotBlank() && recDate != "Not Done") {
            Text(
                text = "નોંધ: $recDate",
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                color = Emerald700
            )
        } else {
            Text(
                text = "${slotInfo.windowStart} થી ${slotInfo.windowEnd}",
                fontSize = 8.sp,
                color = Stone500,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PdfHeaderDetailsEditorCard(
    config: PdfHeaderConfig,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onConfigChange: (PdfHeaderConfig) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Stone200, RoundedCornerShape(12.dp))
            .testTag("pdf_header_editor_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("pdf_header_editor_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Teal50),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "Edit Report Header",
                            tint = Teal700,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Report Header Details",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = Stone900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${config.safeSubCentreName} • ${config.safeReportMonthYear}",
                            fontSize = 10.sp,
                            color = Stone500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = Stone600,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = Stone200)

                    OutlinedTextField(
                        value = config.subCentreName,
                        onValueChange = { onConfigChange(config.copy(subCentreName = it)) },
                        label = { Text("Sub-Centre Name", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pdf_header_subcentre_input")
                    )

                    OutlinedTextField(
                        value = config.choName,
                        onValueChange = { onConfigChange(config.copy(choName = it)) },
                        label = { Text("CHO Name", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pdf_header_cho_input")
                    )

                    OutlinedTextField(
                        value = config.anmName,
                        onValueChange = { onConfigChange(config.copy(anmName = it)) },
                        label = { Text("ANM / FHW Name (Optional)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pdf_header_anm_input")
                    )

                    // Month & Year Picker row
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Stone50,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Stone200, RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    onConfigChange(
                                        config.copy(
                                            reportMonthYear = PdfHeaderConfig.shiftMonthYear(
                                                config.safeReportMonthYear,
                                                -1
                                            )
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("pdf_header_prev_month_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Previous Month",
                                    tint = Teal800
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Report Month & Year",
                                    fontSize = 9.5.sp,
                                    color = Stone500,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = config.safeReportMonthYear,
                                    fontSize = 13.sp,
                                    color = Stone900,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            IconButton(
                                onClick = {
                                    onConfigChange(
                                        config.copy(
                                            reportMonthYear = PdfHeaderConfig.shiftMonthYear(
                                                config.safeReportMonthYear,
                                                1
                                            )
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("pdf_header_next_month_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Next Month",
                                    tint = Teal800
                                )
                            }
                        }
                    }

                    // Toggle Switches
                    HeaderToggleRow(
                        label = "Show ANM Name",
                        checked = config.showAnmName,
                        onCheckedChange = { onConfigChange(config.copy(showAnmName = it)) },
                        testTag = "pdf_header_toggle_anm"
                    )
                    HeaderToggleRow(
                        label = "Show Filter/Village Tag",
                        checked = config.showFilterTag,
                        onCheckedChange = { onConfigChange(config.copy(showFilterTag = it)) },
                        testTag = "pdf_header_toggle_filter"
                    )
                    HeaderToggleRow(
                        label = "Show Print Date & Signature Block",
                        checked = config.showPrintDateAndSignature,
                        onCheckedChange = { onConfigChange(config.copy(showPrintDateAndSignature = it)) },
                        testTag = "pdf_header_toggle_signature"
                    )

                    Text(
                        text = "આ વિગતો ઓટો-સેવ થાય છે અને દરેક પેજના હેડરમાં દેખાશે.",
                        fontSize = 10.sp,
                        color = Stone500
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Stone700,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Teal600
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

