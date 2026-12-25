package com.gp.ancshield

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.MainNavTab
import com.gp.ancshield.domain.DailyMorningWorkScheduler
import com.gp.ancshield.ui.modals.ClearVillageDataConfirmDialog
import com.gp.ancshield.ui.modals.ColorfulPdfReportModal
import com.gp.ancshield.ui.modals.GeminiChatbotModal
import com.gp.ancshield.ui.modals.ImportSheetModal
import com.gp.ancshield.domain.ImportSourceType
import com.gp.ancshield.domain.ImportWizardStep
import com.gp.ancshield.ui.modals.MonthlySummaryModal
import com.gp.ancshield.ui.modals.MotherDetailModal
import com.gp.ancshield.ui.modals.NewMotherModal
import com.gp.ancshield.ui.modals.SmartImportWizardModal
import com.gp.ancshield.ui.screens.AncBottomNavigationBar
import com.gp.ancshield.ui.screens.CareAndDueUnifiedScreen
import com.gp.ancshield.ui.screens.ChangePinModal
import com.gp.ancshield.ui.screens.CommandCenterScreen
import com.gp.ancshield.ui.screens.FormulasReferenceScreen
import com.gp.ancshield.ui.screens.MHConcurrentSectionScreen
import com.gp.ancshield.ui.screens.NavbarHeader
import com.gp.ancshield.ui.screens.PinLockScreen
import com.gp.ancshield.ui.screens.PregnantWomenReportScreen
import com.gp.ancshield.ui.theme.AncMorjadiTheme
import com.gp.ancshield.ui.theme.LightDynamicAppBackground
import com.gp.ancshield.ui.theme.MedicalTealPrimary
import com.gp.ancshield.ui.theme.PlusJakartaFontFamily
import com.gp.ancshield.ui.theme.StatusCriticalText
import com.gp.ancshield.ui.theme.StatusSafeText
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.CredentialManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.gp.ancshield.domain.AppUpdateHelper
import com.gp.ancshield.domain.PinSecurityRepository
import com.gp.ancshield.domain.RbacProfileState
import com.gp.ancshield.domain.UserRole
import com.gp.ancshield.domain.authStateFlow
import com.gp.ancshield.domain.signOutWithCleanup
import com.gp.ancshield.ui.modals.AdminTeamPanelModal
import com.gp.ancshield.ui.modals.AppUpdateModal
import com.gp.ancshield.ui.screens.AccountDisabledScreen
import com.gp.ancshield.ui.screens.AuthScreen
import com.gp.ancshield.ui.screens.FirstTimePinSetupScreen
import com.gp.ancshield.ui.screens.PinSecurityManager
import com.gp.ancshield.ui.screens.RoleOnboardingScreen
import com.gp.ancshield.viewmodel.AncViewModel
import com.gp.ancshield.viewmodel.configureAppCheck

class MainActivity : ComponentActivity() {
    private var pendingOpenTabExtra by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        pendingOpenTabExtra = intent?.getStringExtra("open_tab")
        DailyMorningWorkScheduler.scheduleDaily830AmCheck(this)
        com.gp.ancshield.domain.PendingEntriesReminderScheduler.scheduleNextTick(this)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkMode by rememberSaveable { mutableStateOf(systemDark) }
            AncMorjadiTheme(darkTheme = isDarkMode) {
                val auth = remember { Firebase.auth }
                val appContext = LocalContext.current
                val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
                var hasCompletedFirstPinChange by remember {
                    mutableStateOf(PinSecurityManager.isFirstTimePinChangeCompleted(appContext))
                }
                var justCompletedFirstPinSetup by rememberSaveable { mutableStateOf(false) }
                val user = currentUser
                if (user == null) {
                    if (!hasCompletedFirstPinChange) {
                        FirstTimePinSetupScreen(
                            onSetupCompleted = {
                                hasCompletedFirstPinChange = true
                                justCompletedFirstPinSetup = true
                            }
                        )
                    } else {
                        AuthScreen(
                            statusBanner = if (justCompletedFirstPinSetup) {
                                "નવો PIN સેટ થઈ ગયો છે! હવે આગળ વધવા Gmail (Google) સાઇન ઇન ફરજિયાત છે."
                            } else {
                                null
                            },
                            onAuthSuccess = {}
                        )
                    }
                } else {
                    LaunchedEffect(user.uid) {
                        PinSecurityManager.markFirstTimePinChangeCompleted(appContext)
                        hasCompletedFirstPinChange = true
                    }
                    key(user.uid) {
                        val userScopedViewModel: AncViewModel = viewModel(key = user.uid)
                        AncMorjadiMainApp(
                            viewModel = userScopedViewModel,
                            currentUser = user,
                            autoUnlockAfterFirstSetup = justCompletedFirstPinSetup,
                            onFirstSetupConsumed = { justCompletedFirstPinSetup = false },
                            initialOpenTabExtra = pendingOpenTabExtra,
                            onOpenTabExtraConsumed = { pendingOpenTabExtra = null },
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = { isDarkMode = !isDarkMode }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
        intent.getStringExtra("open_tab")?.let { pendingOpenTabExtra = it }
    }
}

@Composable
fun AncMorjadiMainApp(
    viewModel: AncViewModel = viewModel(),
    currentUser: FirebaseUser,
    autoUnlockAfterFirstSetup: Boolean = false,
    onFirstSetupConsumed: () -> Unit = {},
    initialOpenTabExtra: String? = null,
    onOpenTabExtraConsumed: () -> Unit = {},
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Daily WorkManager check stays scheduled regardless; granted enables 8:30 AM system alert
    }

    val records by viewModel.activeAncRecords.collectAsStateWithLifecycle()
    val allRecords by viewModel.calculatedRecords.collectAsStateWithLifecycle()
    val pncRecords by viewModel.pncRecords.collectAsStateWithLifecycle()
    val allProofs by viewModel.allProofs.collectAsStateWithLifecycle()
    val mhMetrics by viewModel.mhMetrics.collectAsStateWithLifecycle()
    val vaccineProfiles by viewModel.vaccineProfiles.collectAsStateWithLifecycle()
    val vaccineMetrics by viewModel.vaccineMetrics.collectAsStateWithLifecycle()

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val reportFilter by viewModel.reportFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isTableView by viewModel.isTableView.collectAsStateWithLifecycle()

    val selectedWomanId by viewModel.selectedWomanId.collectAsStateWithLifecycle()
    val showNewMotherModal by viewModel.showNewMotherModal.collectAsStateWithLifecycle()
    val showImportModal by viewModel.showImportModal.collectAsStateWithLifecycle()
    val smartImportState by viewModel.smartImportState.collectAsStateWithLifecycle()
    val showMonthlySummaryModal by viewModel.showMonthlySummaryModal.collectAsStateWithLifecycle()
    val showGeminiChatModal by viewModel.showGeminiChatModal.collectAsStateWithLifecycle()

    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val connectedSheetUrl by viewModel.connectedSheetUrl.collectAsStateWithLifecycle()
    val lastSyncTime by viewModel.lastSyncTime.collectAsStateWithLifecycle()
    val pendingSyncCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()
    val pendingRecordIds by viewModel.pendingRecordIds.collectAsStateWithLifecycle()
    val isQueueDraining by viewModel.isQueueDraining.collectAsStateWithLifecycle()
    val lastQueueSyncError by viewModel.lastQueueSyncError.collectAsStateWithLifecycle()
    val isNetworkAvailable by viewModel.isNetworkAvailable.collectAsStateWithLifecycle()
    val toastNotice by viewModel.toastNotice.collectAsStateWithLifecycle()

    val criticalSecondsLeft by viewModel.criticalSecondsLeft.collectAsStateWithLifecycle()
    val isAlertPinned by viewModel.isAlertPinned.collectAsStateWithLifecycle()
    val isCriticalAlertDismissed by viewModel.isCriticalAlertDismissed.collectAsStateWithLifecycle()

    val selectedPersona by viewModel.selectedPersona.collectAsStateWithLifecycle()
    val selectedAiModel by viewModel.selectedAiModel.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isAiGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()

    val selectedWoman = allRecords.find { it.id == selectedWomanId }
    val activePdfModal by viewModel.activePdfModal.collectAsStateWithLifecycle()
    var isAppUnlocked by rememberSaveable(currentUser.uid) { mutableStateOf(false) }
    var showChangePinModal by remember { mutableStateOf(false) }
    var changePinHasExisting by remember { mutableStateOf(true) }
    var showClearVillageDataConfirm by remember { mutableStateOf(false) }
    var showAdminTeamPanel by remember { mutableStateOf(false) }
    var careAndDueSubModule by rememberSaveable { mutableStateOf("triage") }
    val pinRepository = remember(context) { PinSecurityRepository(context) }

    // RBAC State
    val rbacProfileState by viewModel.rbacProfileState.collectAsStateWithLifecycle()
    val currentUserProfile by viewModel.currentUserProfile.collectAsStateWithLifecycle()
    val currentCentre by viewModel.currentCentre.collectAsStateWithLifecycle()
    val centreMembers by viewModel.centreMembers.collectAsStateWithLifecycle()
    val verifiedRecordIds by viewModel.verifiedRecordIds.collectAsStateWithLifecycle()
    val auditByRecordId by viewModel.auditByRecordId.collectAsStateWithLifecycle()
    val needsReviewRecordIds by viewModel.needsReviewRecordIds.collectAsStateWithLifecycle()
    val activityLogs by viewModel.activityLogs.collectAsStateWithLifecycle()
    val onboardingBusy by viewModel.onboardingBusy.collectAsStateWithLifecycle()
    val onboardingError by viewModel.onboardingError.collectAsStateWithLifecycle()
    val newlyCreatedCentre by viewModel.newlyCreatedCentre.collectAsStateWithLifecycle()
    val isAdminRole = currentUserProfile?.role == UserRole.ADMIN
    val isVerifyingBatch by viewModel.isVerifyingBatch.collectAsStateWithLifecycle()
    val roleBadgeLabel = currentUserProfile?.role?.badgeLabel.orEmpty()
    val latestRemoteUpdate by viewModel.latestRemoteUpdate.collectAsStateWithLifecycle()
    val showUpdateModal by viewModel.showUpdateModal.collectAsStateWithLifecycle()
    val isCheckingForUpdate by viewModel.isCheckingForUpdate.collectAsStateWithLifecycle()
    val isBroadcastingUpdate by viewModel.isBroadcastingUpdate.collectAsStateWithLifecycle()
    val availableUpdateVersion = remember(latestRemoteUpdate) {
        if (AppUpdateHelper.isNewerVersionAvailable(latestRemoteUpdate)) latestRemoteUpdate?.versionName else null
    }
    var caseSheetPdfTargets by remember { mutableStateOf<List<CalculatedWomanData>?>(null) }
    val reminderConfig by viewModel.reminderConfig.collectAsStateWithLifecycle()
    var showReminderSettingsModal by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser.uid) {
        viewModel.startRbacSession(currentUser.uid)
        val adopted = PinSecurityManager.adoptPendingOnboardingPinForUser(context, currentUser.uid)
        if (adopted) {
            PinSecurityManager.flushPendingPinSyncIfNeeded(context, pinRepository, currentUser.uid)
        }
        if (adopted || autoUnlockAfterFirstSetup) {
            isAppUnlocked = true
            onFirstSetupConsumed()
            viewModel.triggerHighRiskLoginPopup()
            viewModel.showToast("નવો PIN અને Gmail લોગિન સફળતાપૂર્વક લિંક થઈ ગયા!")
        }
    }

    LaunchedEffect(isAppUnlocked, initialOpenTabExtra) {
        if (isAppUnlocked) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!hasPerm) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            when (initialOpenTabExtra) {
                "DUE_LIST" -> {
                    careAndDueSubModule = "triage"
                    viewModel.setActiveTab(MainNavTab.DUE)
                    onOpenTabExtraConsumed()
                }
                "PNC" -> {
                    careAndDueSubModule = "pnc"
                    viewModel.setActiveTab(MainNavTab.DUE)
                    onOpenTabExtraConsumed()
                }
            }
        }
    }

    // Back navigation handler for modals & non-default tabs
    BackHandler(
        enabled = showReminderSettingsModal ||
            showAdminTeamPanel ||
            smartImportState.step != ImportWizardStep.HIDDEN ||
            showClearVillageDataConfirm ||
            showChangePinModal ||
            activePdfModal != null ||
            selectedWoman != null ||
            showNewMotherModal ||
            showImportModal ||
            showMonthlySummaryModal ||
            showGeminiChatModal ||
            activeTab != MainNavTab.REPORT ||
            reportFilter != "all"
    ) {
        when {
            smartImportState.step == ImportWizardStep.PROGRESS -> Unit
            smartImportState.step != ImportWizardStep.HIDDEN -> viewModel.dismissSmartImportWizard()
            showReminderSettingsModal -> showReminderSettingsModal = false
            showAdminTeamPanel -> showAdminTeamPanel = false
            showClearVillageDataConfirm -> showClearVillageDataConfirm = false
            showChangePinModal -> showChangePinModal = false
            activePdfModal != null -> viewModel.dismissPdfModal()
            selectedWoman != null -> viewModel.selectWoman(null)
            showNewMotherModal -> viewModel.setShowNewMotherModal(false)
            showImportModal -> viewModel.setShowImportModal(false)
            showMonthlySummaryModal -> viewModel.setShowMonthlySummaryModal(false)
            showGeminiChatModal -> viewModel.setShowGeminiChatModal(false)
            activeTab != MainNavTab.REPORT -> viewModel.setActiveTab(MainNavTab.REPORT)
            reportFilter != "all" -> viewModel.setReportFilter("all")
        }
    }

    fun handleExportCsv(items: List<CalculatedWomanData>, label: String) {
        viewModel.triggerExportCsv(items, label)
    }

    fun handleExportPdf(items: List<CalculatedWomanData>, title: String) {
        viewModel.triggerExportPdf(items, title)
    }

    LightDynamicAppBackground(
        activeTab = activeTab,
        activeFilter = reportFilter,
        isDarkMode = isDarkMode
    ) {
        if (!isAppUnlocked) {
            PinLockScreen(
                currentUserId = currentUser.uid,
                currentUserEmail = currentUser.email,
                onUnlocked = {
                    isAppUnlocked = true
                    viewModel.triggerHighRiskLoginPopup()
                    viewModel.showToast("ANC Shield સફળતાપૂર્વક અનલોક થયું!")
                },
                onOpenChangePin = { hasExisting ->
                    changePinHasExisting = hasExisting
                    showChangePinModal = true
                },
                onSignOut = {
                    viewModel.clearRbacSession()
                    signOutWithCleanup(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { isAppUnlocked = false }
                    )
                }
            )
        } else if (rbacProfileState is RbacProfileState.Disabled) {
            val disabledProfile = (rbacProfileState as RbacProfileState.Disabled).profile
            AccountDisabledScreen(
                profile = disabledProfile,
                onSignOut = {
                    viewModel.clearRbacSession()
                    signOutWithCleanup(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { isAppUnlocked = false }
                    )
                }
            )
        } else if (rbacProfileState is RbacProfileState.NeedsOnboarding || newlyCreatedCentre != null) {
            RoleOnboardingScreen(
                initialName = currentUser.displayName.orEmpty(),
                email = currentUser.email.orEmpty(),
                isBusy = onboardingBusy,
                errorMessage = onboardingError,
                createdCentre = newlyCreatedCentre,
                onCreateCentreAsAdmin = { name, centreName, phcName ->
                    viewModel.createCentreAsAdmin(name, currentUser.email.orEmpty(), centreName, phcName)
                },
                onJoinCentreAsAnm = { name, code ->
                    viewModel.joinCentreAsAnm(name, currentUser.email.orEmpty(), code)
                },
                onContinueAfterCreate = { viewModel.acknowledgeCreatedCentre() },
                onClearError = { viewModel.clearOnboardingError() },
                onSignOut = {
                    viewModel.clearRbacSession()
                    signOutWithCleanup(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { isAppUnlocked = false }
                    )
                }
            )
        } else if (rbacProfileState is RbacProfileState.Loading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                containerColor = Color.Transparent,
                topBar = {
                    NavbarHeader(
                        activeTab = activeTab,
                        onSelectTab = { viewModel.setActiveTab(it) },
                        totalCount = mhMetrics.totalRegistered,
                        dueCount = mhMetrics.ancVisitTimeNow,
                        highRiskCount = mhMetrics.highRiskCount,
                        vaccineDue5DaysCount = vaccineMetrics.dueWithin5Days,
                        isSyncing = isSyncing,
                        lastSyncTime = lastSyncTime,
                        onAutoSync = { viewModel.syncFromGoogleSheet() },
                        onOpenNewMother = { viewModel.setShowNewMotherModal(true) },
                        onOpenImportModal = { viewModel.setShowImportModal(true) },
                        onOpenMonthlySummary = { viewModel.setShowMonthlySummaryModal(true) },
                        onOpenGeminiChat = { viewModel.setShowGeminiChatModal(true) },
                        onExportCsv = { handleExportCsv(records, "${com.gp.ancshield.domain.AamProfileContext.fileSlug()}_All_ANC") },
                        onExportPdf = { handleExportPdf(records, "તમામ સગર્ભા બહેનો (All Records)") },
                        onOpenChangePin = {
                            changePinHasExisting = PinSecurityManager.hasLocalPin(context, currentUser.uid)
                            showChangePinModal = true
                        },
                        onLockApp = {
                            isAppUnlocked = false
                            viewModel.showToast("એપ સુરક્ષિત રીતે લોક થઈ ગઈ છે.")
                        },
                        onRequestClearVillageData = {
                            if (isAdminRole) showClearVillageDataConfirm = true
                        },
                        pendingSyncCount = pendingSyncCount,
                        isQueueDraining = isQueueDraining,
                        lastQueueSyncError = lastQueueSyncError,
                        isNetworkAvailable = isNetworkAvailable,
                        onToggleOfflineMode = { viewModel.toggleOfflineMode() },
                        onSyncQueueNow = { viewModel.processPendingSyncQueue() },
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = onToggleDarkMode,
                        currentUserEmail = currentUser.email,
                        onSignOut = {
                            viewModel.clearRbacSession()
                            signOutWithCleanup(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = { isAppUnlocked = false }
                            )
                        },
                        roleBadgeLabel = roleBadgeLabel,
                        isAdminRole = isAdminRole,
                        onOpenTeamPanel = if (isAdminRole) ({ showAdminTeamPanel = true }) else null,
                        onCheckForUpdates = { viewModel.checkForUpdatesManually() },
                        isCheckingForUpdate = isCheckingForUpdate,
                        availableUpdateVersion = availableUpdateVersion,
                        reminderSummaryLabel = com.gp.ancshield.domain.PendingEntriesReminderScheduler.formatScheduleSummary(reminderConfig),
                        onOpenReminderSettings = { showReminderSettingsModal = true }
                    )
                },
                bottomBar = {
                    AncBottomNavigationBar(
                        activeTab = activeTab,
                        onSelectTab = { tab ->
                            if (tab == MainNavTab.VACCINE) {
                                careAndDueSubModule = "vaccines"
                            } else if (tab == MainNavTab.DUE && activeTab != MainNavTab.DUE && activeTab != MainNavTab.VACCINE) {
                                careAndDueSubModule = "triage"
                            }
                            viewModel.setActiveTab(tab)
                        },
                        dueCount = mhMetrics.ancVisitTimeNow,
                        vaccineDue5DaysCount = vaccineMetrics.dueWithin5Days
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        MainNavTab.COMMAND_CENTER -> {
                            CommandCenterScreen(
                                records = records,
                                mhMetrics = mhMetrics,
                                vaccineMetrics = vaccineMetrics,
                                criticalSecondsLeft = criticalSecondsLeft,
                                isAlertPinned = isAlertPinned,
                                isCriticalAlertDismissed = isCriticalAlertDismissed,
                                onToggleAlertPin = { viewModel.toggleAlertPin() },
                                onDismissCriticalAlert = { viewModel.dismissCriticalAlert() },
                                onExpandCriticalAlert = { viewModel.expandCriticalAlert() },
                                onNavigateToTab = { viewModel.setActiveTab(it) },
                                onNavigateToRegisterFilter = { filterKey ->
                                    viewModel.setReportFilter(filterKey)
                                    viewModel.setActiveTab(MainNavTab.REPORT)
                                },
                                onNavigateToCareSubModule = { sub ->
                                    careAndDueSubModule = sub
                                    viewModel.setActiveTab(MainNavTab.DUE)
                                },
                                onSelectWoman = { viewModel.selectWoman(it.id) },
                                onOpenNewMother = { viewModel.setShowNewMotherModal(true) },
                                onOpenGeminiChat = { viewModel.setShowGeminiChatModal(true) },
                                onOpenMonthlySummary = { viewModel.setShowMonthlySummaryModal(true) },
                                onExportAllPdf = {
                                    handleExportPdf(records, "Monthly_MH_Report_${com.gp.ancshield.domain.AamProfileContext.fileSlug()}")
                                },
                                connectedSheetUrl = connectedSheetUrl,
                                isSyncing = isSyncing,
                                lastSyncTime = lastSyncTime,
                                onSyncGoogleSheet = { viewModel.syncFromGoogleSheet(connectedSheetUrl) },
                                onOpenSheetSettings = { viewModel.setShowImportModal(true) }
                            )
                        }

                        MainNavTab.REPORT -> {
                            PregnantWomenReportScreen(
                                records = records,
                                searchQuery = searchQuery,
                                onSearchChange = { viewModel.setSearchQuery(it) },
                                activeFilter = reportFilter,
                                onFilterChange = { viewModel.setReportFilter(it) },
                                isTableView = isTableView,
                                onToggleViewMode = { viewModel.setTableView(it) },
                                criticalSecondsLeft = criticalSecondsLeft,
                                isAlertPinned = isAlertPinned,
                                isCriticalAlertDismissed = isCriticalAlertDismissed,
                                onToggleAlertPin = { viewModel.toggleAlertPin() },
                                onDismissCriticalAlert = { viewModel.dismissCriticalAlert() },
                                onExpandCriticalAlert = { viewModel.expandCriticalAlert() },
                                onSelectWoman = { viewModel.selectWoman(it.id) },
                                onQuickRecordAncDate = { id, ancNum -> viewModel.quickRecordAncDate(id, ancNum) },
                                onOpenMonthlySummary = { viewModel.setShowMonthlySummaryModal(true) },
                                onOpenImportModal = { viewModel.setShowImportModal(true) },
                                onExportFilteredCsv = { filtered ->
                                    handleExportCsv(filtered, "${com.gp.ancshield.domain.AamProfileContext.fileSlug()}_Filtered_${reportFilter}")
                                },
                                onExportFilteredCsvWithLabel = { filtered, label ->
                                    handleExportCsv(filtered, label)
                                },
                                onExportFilteredPdf = { filtered, label ->
                                    handleExportPdf(filtered, label)
                                },
                                onExportCaseSheetPdf = { selectedList ->
                                    if (selectedList.isNotEmpty()) {
                                        caseSheetPdfTargets = selectedList
                                    }
                                },
                                pendingSyncCount = pendingSyncCount,
                                pendingRecordIds = pendingRecordIds,
                                isNetworkAvailable = isNetworkAvailable,
                                isSyncing = isSyncing || isQueueDraining,
                                lastSyncTime = lastSyncTime,
                                onManualSync = { viewModel.syncFromGoogleSheet() },
                                onToggleOfflineMode = { viewModel.toggleOfflineMode() },
                                pncCount = pncRecords.size,
                                onOpenPncSection = {
                                    careAndDueSubModule = "pnc"
                                    viewModel.setActiveTab(MainNavTab.DUE)
                                },
                                isAdminRole = isAdminRole,
                                auditByRecordId = auditByRecordId,
                                needsReviewRecordIds = needsReviewRecordIds,
                                onMarkVerified = { id ->
                                    viewModel.toggleRecordVerified(id, currentlyVerified = false)
                                },
                                onVerifyAllFiltered = { ids ->
                                    viewModel.verifyAllRecordsBatch(ids)
                                },
                                isVerifyingBatch = isVerifyingBatch
                            )
                        }

                        MainNavTab.DUE, MainNavTab.VACCINE -> {
                            val resolvedSub = if (activeTab == MainNavTab.VACCINE) "vaccines" else careAndDueSubModule
                            CareAndDueUnifiedScreen(
                                activeSubModule = resolvedSub,
                                onSelectSubModule = { sub ->
                                    careAndDueSubModule = sub
                                    viewModel.setActiveTab(MainNavTab.DUE)
                                },
                                records = records,
                                pncRecords = pncRecords,
                                vaccineProfiles = vaccineProfiles,
                                vaccineMetrics = vaccineMetrics,
                                dueCount = mhMetrics.ancVisitTimeNow + mhMetrics.ancMissedCount,
                                vaccineDueCount = vaccineMetrics.dueWithin5Days + vaccineMetrics.overdue,
                                onSelectWoman = { viewModel.selectWoman(it.id) },
                                onQuickUpdateTechoDate = { id, ancNum -> viewModel.quickRecordAncDate(id, ancNum) },
                                onQuickRecordVaccineDate = { id, doseCode ->
                                    viewModel.quickRecordVaccineDate(id, doseCode)
                                },
                                onUpdateDelivery = { id, details ->
                                    viewModel.recordDeliveryAndMoveToPnc(id, details)
                                },
                                onTogglePncVisitDay = { id, day ->
                                    viewModel.togglePncVisitCheckpoint(id, day)
                                },
                                onToggleChildVaccine = { id, code ->
                                    viewModel.toggleChildVaccine(id, code)
                                },
                                onMoveBackToAnc = { id ->
                                    viewModel.movePncBackToAnc(id)
                                },
                                onExportCsv = { items, title -> handleExportCsv(items, title) },
                                onExportPdf = { items, title -> handleExportPdf(items, title) },
                                onExportCaseSheetPdf = { selectedList ->
                                    if (selectedList.isNotEmpty()) {
                                        caseSheetPdfTargets = selectedList
                                    }
                                },
                                pendingRecordIds = pendingRecordIds,
                                allProofs = allProofs,
                                currentStaffName = currentUserProfile?.name.orEmpty().ifBlank { currentUser.displayName.orEmpty() },
                                reminderConfig = reminderConfig,
                                onSavePncVisitChecklist = { id, rec, dayNum ->
                                    viewModel.savePncVisitChecklist(id, rec, dayNum)
                                },
                                onClearPncVisitChecklist = { id, visitKey, dayNum ->
                                    viewModel.clearPncVisitChecklist(id, visitKey, dayNum)
                                },
                                onAddProofFromUri = { id, uri, tag, caption ->
                                    viewModel.saveProofFromUri(id, uri, tag, caption)
                                },
                                onDeleteProofConfirmed = { proof ->
                                    viewModel.deleteProofPermanently(proof)
                                },
                                onOpenReminderSettings = { showReminderSettingsModal = true },
                                onShowToast = { msg, isErr -> viewModel.showToast(msg, isError = isErr) }
                            )
                        }

                        MainNavTab.MH -> {
                            MHConcurrentSectionScreen(
                                metrics = mhMetrics,
                                records = records,
                                onFilterClick = { filterKey -> viewModel.navigateFromMhFilter(filterKey) },
                                onSelectWoman = { viewModel.selectWoman(it.id) },
                                onOpenMonthlySummary = { viewModel.setShowMonthlySummaryModal(true) },
                                onExportCompartmentCsv = { items, title -> handleExportCsv(items, title) },
                                onExportCompartmentPdf = { items, title -> handleExportPdf(items, title) }
                            )
                        }

                        MainNavTab.FORMULAS -> {
                            FormulasReferenceScreen(
                                onShowToast = { msg -> viewModel.showToast(msg) }
                            )
                        }
                    }

                    // Compact Floating Action Button (નવી નોંધણી) anchored cleanly above the bottom navigation bar
                    Surface(
                        onClick = { viewModel.setShowNewMotherModal(true) },
                        color = MedicalTealPrimary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 14.dp, bottom = 14.dp)
                            .testTag("fab_new_mother_registration")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Registration",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "નવી નોંધણી",
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    // Floating Toast Banner
                    AnimatedVisibility(
                        visible = toastNotice != null,
                        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        toastNotice?.let { notice ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (notice.isError) StatusCriticalText else StatusSafeText,
                                shadowElevation = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (notice.isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = notice.text,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss Toast",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { viewModel.clearToast() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChangePinModal) {
        ChangePinModal(
            currentUserId = currentUser.uid,
            currentUserEmail = currentUser.email,
            hasExistingPin = changePinHasExisting,
            onDismiss = { showChangePinModal = false },
            onPinChanged = { msg ->
                showChangePinModal = false
                viewModel.showToast(msg)
            }
        )
    }

    // Colourful PDF Report Preview & Direct Save Modal
    activePdfModal?.let { req ->
        ColorfulPdfReportModal(
            allRecords = records,
            initialTitle = req.title,
            initialItems = req.items,
            initialSavedPdf = req.savedPdf,
            onDismiss = { viewModel.dismissPdfModal() },
            onShowToast = { msg -> viewModel.showToast(msg) }
        )
    }

    // Modals
    if (selectedWoman != null) {
        val proofsForWoman = remember(allProofs, selectedWoman.id) {
            allProofs.filter { it.ancId == selectedWoman.id }
        }
        MotherDetailModal(
            woman = selectedWoman,
            proofsForMother = proofsForWoman,
            onDismiss = { viewModel.selectWoman(null) },
            onSave = { updated -> viewModel.saveUpdatedMother(updated) },
            onSaveInline = { updated, message ->
                viewModel.saveMotherInlineWithoutClosing(updated, message)
            },
            onShareFullPdf = { mother ->
                caseSheetPdfTargets = listOf(mother)
            },
            onQuickRecordAnc = { ancNum -> viewModel.quickRecordAncDate(selectedWoman.id, ancNum) },
            onAskGemini = { woman ->
                viewModel.selectWoman(null)
                viewModel.askGeminiAboutWoman(woman)
            },
            onAddProofFromUri = { uri, tag, caption, aiSummary, onSaved ->
                viewModel.saveProofFromUri(
                    ancId = selectedWoman.id,
                    sourceUri = uri,
                    visitTag = tag,
                    caption = caption,
                    extractedAiSummary = aiSummary,
                    onSaved = onSaved
                )
            },
            onAddProofFromBitmap = { bmp, tag, caption, aiSummary ->
                viewModel.saveProofFromBitmap(
                    ancId = selectedWoman.id,
                    bitmap = bmp,
                    visitTag = tag,
                    caption = caption,
                    extractedAiSummary = aiSummary
                )
            },
            onUpdateProofAiSummary = { proof, caption, aiSummary ->
                viewModel.updateProofAiSummaryAndCaption(proof, caption, aiSummary)
            },
            onDeleteProofConfirmed = { proof ->
                viewModel.deleteProofPermanently(proof)
            },
            onRecordDelivery = { details, baseRec ->
                viewModel.recordDeliveryAndMoveToPnc(selectedWoman.id, details, baseRec)
            },
            onMoveBackToAnc = {
                viewModel.movePncBackToAnc(selectedWoman.id)
            },
            onShowToast = { msg, isErr ->
                viewModel.showToast(msg, isError = isErr)
            },
            isAdminRole = isAdminRole,
            isVerified = selectedWoman.id in verifiedRecordIds,
            needsAdminReview = selectedWoman.id in needsReviewRecordIds,
            onToggleVerify = if (isAdminRole) {
                { viewModel.toggleRecordVerified(selectedWoman.id, selectedWoman.id in verifiedRecordIds) }
            } else null,
            onDeleteRecord = if (isAdminRole) {
                { viewModel.deleteMotherRecord(selectedWoman.id, selectedWoman.name) }
            } else null
        )
    }

    if (showNewMotherModal) {
        NewMotherModal(
            existingCount = allRecords.size,
            onDismiss = { viewModel.setShowNewMotherModal(false) },
            onAddMother = { newRec -> viewModel.addNewMother(newRec) },
            onSaveProofToVault = { ancId, bmp, tag, caption, aiSummary ->
                viewModel.saveProofFromBitmap(
                    ancId = ancId,
                    bitmap = bmp,
                    visitTag = tag,
                    caption = caption,
                    extractedAiSummary = aiSummary
                )
            },
            onShowToast = { msg, isErr ->
                viewModel.showToast(msg, isError = isErr)
            }
        )
    }

    if (showClearVillageDataConfirm) {
        ClearVillageDataConfirmDialog(
            currentCount = records.size,
            onDismiss = { showClearVillageDataConfirm = false },
            onConfirmClear = {
                showClearVillageDataConfirm = false
                viewModel.clearAllVillageData()
            }
        )
    }

    if (showImportModal) {
        ImportSheetModal(
            isSyncing = isSyncing,
            totalProofsCount = allProofs.size,
            initialSheetUrl = connectedSheetUrl,
            onDismiss = { viewModel.setShowImportModal(false) },
            onSyncGoogleSheet = { url -> viewModel.startGuidedImportFromGoogleSheet(url) },
            onImportRawCsv = { raw ->
                viewModel.startGuidedImportFromCsvText(
                    rawText = raw,
                    sourceLabel = "Pasted CSV / TSV",
                    sourceType = ImportSourceType.RAW_CSV_TEXT
                )
            },
            onImportRawCsvWithLabel = { raw, fileName ->
                viewModel.startGuidedImportFromCsvText(
                    rawText = raw,
                    sourceLabel = fileName,
                    sourceType = ImportSourceType.CSV_FILE
                )
            },
            onExportFullBackupZip = {
                viewModel.exportFullBackupZipWithProofs { res ->
                    com.gp.ancshield.domain.AncProofStorageManager.shareBackupZipFile(context, res.zipFile)
                }
            },
            onImportFullBackupZip = { uri ->
                viewModel.importFullBackupZipWithProofs(uri)
            },
            onResetDefault = { viewModel.resetToDefaultRecords() },
            onClearAllVillageData = {
                viewModel.setShowImportModal(false)
                if (isAdminRole) showClearVillageDataConfirm = true
            },
            isAdminRole = isAdminRole
        )
    }

    if (smartImportState.step != ImportWizardStep.HIDDEN) {
        SmartImportWizardModal(
            state = smartImportState,
            existingRecordCount = records.size,
            isAdminRole = isAdminRole,
            onSelectMode = { mode -> viewModel.selectImportMode(mode) },
            onToggleReplaceConfirm = { checked -> viewModel.toggleReplaceConfirm(checked) },
            onDownloadBackupCsv = { viewModel.downloadPreImportBackupCsv() },
            onProceedToPreview = { viewModel.proceedFromModeToPreview() },
            onBackToMode = { viewModel.backToImportModeSelect() },
            onConfirmImport = { viewModel.confirmGuidedImport() },
            onUndoLastImport = { viewModel.undoLastImport() },
            onDismiss = { viewModel.dismissSmartImportWizard() }
        )
    }

    val activeProfileForPanel = currentUserProfile
    if (showAdminTeamPanel && isAdminRole && activeProfileForPanel != null) {
        AdminTeamPanelModal(
            currentUser = activeProfileForPanel,
            centre = currentCentre,
            members = centreMembers,
            activityLogs = activityLogs,
            needsReviewRecordIds = needsReviewRecordIds,
            onOpenMotherRecord = { id -> viewModel.selectWoman(id) },
            onToggleMemberActive = { targetUid, active ->
                viewModel.toggleTeamMemberActive(targetUid, active)
            },
            onUpdateCentreProfile = { centreName, phcName, cb ->
                viewModel.updateCentreProfile(centreName, phcName, cb)
            },
            latestBroadcastUpdate = latestRemoteUpdate,
            isBroadcastingUpdate = isBroadcastingUpdate,
            onBroadcastUpdate = { vName, vCode, url, notes, mandatory, cb ->
                viewModel.broadcastApkUpdate(vName, vCode, url, notes, mandatory, cb)
            },
            onDismiss = { showAdminTeamPanel = false }
        )
    }

    val pendingUpdate = latestRemoteUpdate
    if (isAppUnlocked && showUpdateModal && pendingUpdate != null && AppUpdateHelper.isNewerVersionAvailable(pendingUpdate)) {
        AppUpdateModal(
            update = pendingUpdate,
            onDownloadAndInstall = { viewModel.downloadAvailableUpdate() },
            onLater = { viewModel.dismissUpdateModal() }
        )
    }

    if (showMonthlySummaryModal) {
        MonthlySummaryModal(
            metrics = mhMetrics,
            records = records,
            onDismiss = { viewModel.setShowMonthlySummaryModal(false) },
            onShowToast = { msg -> viewModel.showToast(msg) }
        )
    }

    if (showGeminiChatModal) {
        GeminiChatbotModal(
            personas = viewModel.personas,
            selectedPersona = selectedPersona,
            selectedModel = selectedAiModel,
            messages = chatMessages,
            isGenerating = isAiGenerating,
            onSelectPersona = { viewModel.selectPersona(it) },
            onSelectModel = { viewModel.selectAiModel(it) },
            onSendMessage = { viewModel.sendChatMessage(it) },
            onQueryLiveRegister = { viewModel.queryLiveRegisterSummary() },
            onClearHistory = { viewModel.clearChatHistory() },
            onDismiss = { viewModel.setShowGeminiChatModal(false) }
        )
    }

    val activePdfTargets = caseSheetPdfTargets
    if (!activePdfTargets.isNullOrEmpty()) {
        com.gp.ancshield.ui.modals.AncCaseSheetPdfModal(
            selectedMothers = activePdfTargets,
            allProofs = allProofs,
            onDismiss = { caseSheetPdfTargets = null },
            onShowToast = { msg, isErr ->
                viewModel.showToast(msg, isError = isErr)
            }
        )
    }

    if (showReminderSettingsModal) {
        com.gp.ancshield.ui.modals.ReminderScheduleSettingsModal(
            initialConfig = reminderConfig,
            onDismiss = { showReminderSettingsModal = false },
            onSave = { updated ->
                viewModel.saveReminderSchedule(updated)
                showReminderSettingsModal = false
            },
            onSendTestAlert = {
                viewModel.triggerTestPendingReminderNow()
            }
        )
    }
}
