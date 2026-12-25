package com.gp.ancshield.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.AppDatabase
import com.gp.ancshield.data.CalculatedWomanData
import com.gp.ancshield.data.ChatMessage
import com.gp.ancshield.data.ChatPersona
import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.data.MHMetrics
import com.gp.ancshield.data.MainNavTab
import com.gp.ancshield.data.MaternalRepository
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.data.VaccineMetricsSummary
import com.gp.ancshield.data.WomanVaccineProfile
import com.gp.ancshield.domain.AncProofStorageManager
import com.gp.ancshield.domain.InbuiltReportGenerator
import com.gp.ancshield.domain.SavedPdfResult
import com.gp.ancshield.domain.TechoFormulas
import com.gp.ancshield.domain.VaccineAndCalculators
import com.gp.ancshield.config.AppConfig
import com.gp.ancshield.domain.AamCentre
import com.gp.ancshield.domain.ActivityLogEntry
import com.gp.ancshield.domain.AppUpdateConfig
import com.gp.ancshield.domain.AppUpdateHelper
import com.gp.ancshield.domain.AppUpdateRepository
import com.gp.ancshield.domain.OfflineClinicalAssistant
import com.gp.ancshield.domain.OfflineSyncQueueManager
import com.gp.ancshield.domain.PendingSyncMutation
import com.gp.ancshield.domain.ProofSyncManager
import com.gp.ancshield.domain.RbacProfileState
import com.gp.ancshield.domain.RbacRepository
import com.gp.ancshield.domain.RecordAuditInfo
import com.gp.ancshield.domain.ImportMode
import com.gp.ancshield.domain.ImportPreviewPlan
import com.gp.ancshield.domain.ImportProgressState
import com.gp.ancshield.domain.ImportSourceType
import com.gp.ancshield.domain.ImportSummaryResult
import com.gp.ancshield.domain.ImportWizardStep
import com.gp.ancshield.domain.PreviewRowStatus
import com.gp.ancshield.domain.SharedAncSnapshotDoc
import com.gp.ancshield.domain.SmartImportEngine
import com.gp.ancshield.domain.SmartImportUiState
import com.gp.ancshield.domain.SyncMutationAction
import com.gp.ancshield.domain.UserProfile
import com.gp.ancshield.domain.UserRole
import com.gp.ancshield.domain.ZipBackupSaveResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.yield
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "AncViewModel"

data class ToastNotice(
    val text: String,
    val isError: Boolean = false
)

data class PdfModalState(
    val title: String,
    val items: List<CalculatedWomanData>,
    val savedPdf: SavedPdfResult
)

class AncViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val repository: MaternalRepository = MaternalRepository(
        dao = database.pregnantWomanDao(),
        proofDao = database.ancProofDao(),
        appContext = application.applicationContext
    )
    private val syncQueueManager = OfflineSyncQueueManager(application.applicationContext)
    private val proofSyncManager = ProofSyncManager(application.applicationContext)
    private val rbacRepository = RbacRepository(application.applicationContext)
    private val appUpdateRepository = AppUpdateRepository(application.applicationContext)
    val pendingProofIds: StateFlow<Set<String>> = proofSyncManager.pendingProofIds
    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    @Volatile
    private var wasPreviouslyOffline = false

    // RBAC State (CHO Admin / ANM Field Staff)
    private val _rbacProfileState = MutableStateFlow<RbacProfileState>(RbacProfileState.Loading)
    val rbacProfileState: StateFlow<RbacProfileState> = _rbacProfileState.asStateFlow()

    private val _currentUserProfile = MutableStateFlow<UserProfile?>(null)
    val currentUserProfile: StateFlow<UserProfile?> = _currentUserProfile.asStateFlow()

    private val _currentCentre = MutableStateFlow<AamCentre?>(null)
    val currentCentre: StateFlow<AamCentre?> = _currentCentre.asStateFlow()

    private val _centreMembers = MutableStateFlow<List<UserProfile>>(emptyList())
    val centreMembers: StateFlow<List<UserProfile>> = _centreMembers.asStateFlow()

    private val _verifiedRecordIds = MutableStateFlow<Set<String>>(emptySet())
    val verifiedRecordIds: StateFlow<Set<String>> = _verifiedRecordIds.asStateFlow()

    private val _auditByRecordId = MutableStateFlow<Map<String, RecordAuditInfo>>(emptyMap())
    val auditByRecordId: StateFlow<Map<String, RecordAuditInfo>> = _auditByRecordId.asStateFlow()

    private val _needsReviewRecordIds = MutableStateFlow<Set<String>>(emptySet())
    val needsReviewRecordIds: StateFlow<Set<String>> = _needsReviewRecordIds.asStateFlow()

    private val _activityLogs = MutableStateFlow<List<ActivityLogEntry>>(emptyList())
    val activityLogs: StateFlow<List<ActivityLogEntry>> = _activityLogs.asStateFlow()

    private val _isLiveSyncActive = MutableStateFlow(false)
    val isLiveSyncActive: StateFlow<Boolean> = _isLiveSyncActive.asStateFlow()

    private val _isVerifyingBatch = MutableStateFlow(false)
    val isVerifyingBatch: StateFlow<Boolean> = _isVerifyingBatch.asStateFlow()

    private val _onboardingBusy = MutableStateFlow(false)
    val onboardingBusy: StateFlow<Boolean> = _onboardingBusy.asStateFlow()

    private val _onboardingError = MutableStateFlow<String?>(null)
    val onboardingError: StateFlow<String?> = _onboardingError.asStateFlow()

    private val _newlyCreatedCentre = MutableStateFlow<AamCentre?>(null)
    val newlyCreatedCentre: StateFlow<AamCentre?> = _newlyCreatedCentre.asStateFlow()

    private var rbacProfileJob: Job? = null
    private var rbacCentreJob: Job? = null
    private var rbacMembersJob: Job? = null
    private var rbacSharedRecordsJob: Job? = null
    private var rbacSharedProofsJob: Job? = null
    private var rbacActivityLogsJob: Job? = null
    private var activeCentreListenerId: String? = null
    private var activeProfileListenerUid: String? = null

    // In-App APK Update Broadcast State (`app_config/anc_shield_latest`)
    private val _latestRemoteUpdate = MutableStateFlow<AppUpdateConfig?>(null)
    val latestRemoteUpdate: StateFlow<AppUpdateConfig?> = _latestRemoteUpdate.asStateFlow()

    private val _showUpdateModal = MutableStateFlow(false)
    val showUpdateModal: StateFlow<Boolean> = _showUpdateModal.asStateFlow()

    private val _isCheckingForUpdate = MutableStateFlow(false)
    val isCheckingForUpdate: StateFlow<Boolean> = _isCheckingForUpdate.asStateFlow()

    // Configurable Hourly Pending-Entries Reminder State (default: 9:00 AM - 5:00 PM every 1 hr)
    private val _reminderConfig = MutableStateFlow(
        com.gp.ancshield.domain.PendingEntriesReminderScheduler.loadConfig(application.applicationContext)
    )
    val reminderConfig: StateFlow<com.gp.ancshield.domain.ReminderScheduleConfig> = _reminderConfig.asStateFlow()

    private val _isBroadcastingUpdate = MutableStateFlow(false)
    val isBroadcastingUpdate: StateFlow<Boolean> = _isBroadcastingUpdate.asStateFlow()

    private var appUpdateJob: Job? = null
    private var dismissedUpdateVersionCode: Int = 0

    val allProofs: StateFlow<List<AncProofEntity>> = database.ancProofDao()
        .observeAllProofs()
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val calculatedRecords: StateFlow<List<CalculatedWomanData>> = repository.allRecordsFlow
        .map { list -> list.map { TechoFormulas.calculateRecordDetails(it) } }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = if (MaternalRepository.isVillageDataCleared(application)) {
                emptyList()
            } else {
                InitialRecordsData.getInitialMorjadiRecords()
                    .map { TechoFormulas.calculateRecordDetails(it) }
            }
        )

    val activeAncRecords: StateFlow<List<CalculatedWomanData>> = calculatedRecords
        .map { com.gp.ancshield.domain.PncDeliveryManager.filterActiveAnc(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = com.gp.ancshield.domain.PncDeliveryManager.filterActiveAnc(calculatedRecords.value)
        )

    val pncRecords: StateFlow<List<CalculatedWomanData>> = calculatedRecords
        .map { com.gp.ancshield.domain.PncDeliveryManager.filterDeliveredPnc(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = com.gp.ancshield.domain.PncDeliveryManager.filterDeliveredPnc(calculatedRecords.value)
        )

    val mhMetrics: StateFlow<MHMetrics> = activeAncRecords
        .map { TechoFormulas.calculateMHMetrics(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TechoFormulas.calculateMHMetrics(activeAncRecords.value)
        )

    val vaccineProfiles: StateFlow<List<WomanVaccineProfile>> = activeAncRecords
        .map { list -> list.map { VaccineAndCalculators.calculateWomanVaccineSchedule(it) } }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = activeAncRecords.value.map {
                VaccineAndCalculators.calculateWomanVaccineSchedule(it)
            }
        )

    val vaccineMetrics: StateFlow<VaccineMetricsSummary> = activeAncRecords
        .map { VaccineAndCalculators.calculateVaccineMetrics(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VaccineAndCalculators.calculateVaccineMetrics(activeAncRecords.value)
        )

    private val _activeTab = MutableStateFlow(MainNavTab.REPORT)
    val activeTab: StateFlow<MainNavTab> = _activeTab.asStateFlow()

    private val _reportFilter = MutableStateFlow("all")
    val reportFilter: StateFlow<String> = _reportFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val uiPrefs = application.getSharedPreferences("anc_ui_prefs", Context.MODE_PRIVATE)
    private val _isTableView = MutableStateFlow(uiPrefs.getBoolean("register_is_table_view", false))
    val isTableView: StateFlow<Boolean> = _isTableView.asStateFlow()

    private val _selectedWomanId = MutableStateFlow<String?>(null)
    val selectedWomanId: StateFlow<String?> = _selectedWomanId.asStateFlow()

    private val _showNewMotherModal = MutableStateFlow(false)
    val showNewMotherModal: StateFlow<Boolean> = _showNewMotherModal.asStateFlow()

    private val _showImportModal = MutableStateFlow(false)
    val showImportModal: StateFlow<Boolean> = _showImportModal.asStateFlow()

    private val _smartImportState = MutableStateFlow(SmartImportUiState())
    val smartImportState: StateFlow<SmartImportUiState> = _smartImportState.asStateFlow()

    private var lastImportUndoSnapshot: List<PregnantWomanRecord>? = null

    private val _showMonthlySummaryModal = MutableStateFlow(false)
    val showMonthlySummaryModal: StateFlow<Boolean> = _showMonthlySummaryModal.asStateFlow()

    private val _showGeminiChatModal = MutableStateFlow(false)
    val showGeminiChatModal: StateFlow<Boolean> = _showGeminiChatModal.asStateFlow()

    private val _activePdfModal = MutableStateFlow<PdfModalState?>(null)
    val activePdfModal: StateFlow<PdfModalState?> = _activePdfModal.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _connectedSheetUrl = MutableStateFlow(repository.getActiveGoogleSheetUrl())
    val connectedSheetUrl: StateFlow<String> = _connectedSheetUrl.asStateFlow()

    private val _lastSyncTime = MutableStateFlow("Google Sheet Live • તૈયાર")
    val lastSyncTime: StateFlow<String> = _lastSyncTime.asStateFlow()

    val pendingQueueItems: StateFlow<List<PendingSyncMutation>> = syncQueueManager.mutations
    val isQueueDraining: StateFlow<Boolean> = syncQueueManager.isDraining
    val lastQueueSyncError: StateFlow<String?> = syncQueueManager.lastError

    val pendingRecordIds: StateFlow<Set<String>> = combine(
        syncQueueManager.pendingRecordIds,
        calculatedRecords
    ) { queueIds, recs ->
        val roomIds = recs.filter { it.isPendingSync }.mapTo(mutableSetOf()) { it.id }
        queueIds + roomIds
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = syncQueueManager.pendingRecordIds.value
    )

    val pendingSyncCount: StateFlow<Int> = combine(
        pendingRecordIds,
        repository.pendingSyncCountFlow
    ) { ids, roomCount ->
        maxOf(ids.size, roomCount)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = syncQueueManager.pendingCount.value
    )

    private val _simulateOfflineMode = MutableStateFlow(false)
    val simulateOfflineMode: StateFlow<Boolean> = _simulateOfflineMode.asStateFlow()

    private val _isNetworkAvailable = MutableStateFlow(true)
    val isNetworkAvailable: StateFlow<Boolean> = _isNetworkAvailable.asStateFlow()

    private val _toastNotice = MutableStateFlow<ToastNotice?>(null)
    val toastNotice: StateFlow<ToastNotice?> = _toastNotice.asStateFlow()

    // High-Risk ANC automated 30s login alert pop-up state
    private val _criticalSecondsLeft = MutableStateFlow(30)
    val criticalSecondsLeft: StateFlow<Int> = _criticalSecondsLeft.asStateFlow()

    private val _isAlertPinned = MutableStateFlow(false)
    val isAlertPinned: StateFlow<Boolean> = _isAlertPinned.asStateFlow()

    private val _isCriticalAlertDismissed = MutableStateFlow(false)
    val isCriticalAlertDismissed: StateFlow<Boolean> = _isCriticalAlertDismissed.asStateFlow()

    private var alertTimerJob: kotlinx.coroutines.Job? = null

    // Gemini AI Chat State with Role-Specific System Instructions
    val personas: List<ChatPersona> = listOf(
        ChatPersona(
            id = "clinical",
            title = "TeCHO+ Clinical Specialist",
            titleGu = "ક્લિનિકલ પ્રોટોકોલ સહાયક",
            description = "ANC તપાસ, હાઈ-રિસ્ક પ્રોટોકોલ, IFA/કેલ્શિયમ ડૉઝિંગ અને માર્ગદર્શિકા",
            defaultModel = "gemini-3.8-flash",
            systemInstruction = "You are the Senior Maternal Health Clinical Protocol Specialist for the Gujarat State Health Department (TeCHO+ Program, Ayushman Arogya Mandir). Provide structured, evidence-based ANC clinical guidance, anemia management (IFA, IV Iron Sucrose, Ganzoni formula), TD immunization rules, and lab screening protocols in clear Gujarati and English clinical terms.",
            quickPrompts = listOf(
                "ગંભીર એનિમિયા પ્રોટોકોલ" to "સગર્ભા બહેનમાં હિમોગ્લોબિન ૬.૪ gm% (ગંભીર એનિમિયા) હોય તો સબસેન્ટર અને CHC કક્ષાએ તાત્કાલિક કયા પગલાં લેવા જોઈએ?",
                "TD રસીકરણ નિયમો" to "TD રસીકરણ શેડ્યૂલ સમજાવો: TD-1 અને TD-2 વચ્ચે કેટલો સમય જોઈએ? જો છેલ્લી ડિલિવરી ૨ વર્ષ પહેલાં થઈ હોય તો કયો ડૉઝ આપવો?",
                "હાઈ-રિસ્ક સમીક્ષા" to "સબસેન્ટરના હાલના હાઈ-રિસ્ક અને ગંભીર એનિમિયા કેસોની પ્રાથમિકતા યાદી અને ફોલો-અપ પ્લાન આપો."
            )
        ),
        ChatPersona(
            id = "deep_hrp",
            title = "Deep HRP & Complex Case Reasoner",
            titleGu = "હાઈ-રિસ્ક ગહન વિશ્લેષણ (Argon)",
            description = "જટિલ હાઈ-રિસ્ક કેસ, Ganzoni ડૉઝ ગણતરી અને ઊંડાણપૂર્વક ક્લિનિકલ તર્ક",
            defaultModel = "gemini-4-argon",
            systemInstruction = "You are an Obstetric High-Risk Pregnancy (HRP) Specialist & Clinical Reasoner supporting Medical Officers and CHOs at an Ayushman Arogya Mandir (AAM). Perform step-by-step clinical reasoning for complex maternal cases (severe anemia <7 gm%, teenage/elderly gravida, bad obstetric history, sickle cell trait/disease, twin gestation, pre-eclampsia warnings, and trimester-specific referral plans). Respond thoroughly in Gujarati and English.",
            quickPrompts = listOf(
                "જટિલ HRP કેસ વિશ્લેષણ" to "સબસેન્ટરના તમામ હાઈ-રિસ્ક (HRP) અને ગંભીર એનિમિયા ધરાવતી સગર્ભા બહેનોનું જોખમ મુજબ વર્ગીકરણ અને CHC/FRU રેફરલ પ્લાન તૈયાર કરો.",
                "Ganzoni ડૉઝ ગણતરી" to "૪૫ કિલો વજન અને ૬.૫ gm% હિમોગ્લોબિન ધરાવતી સગર્ભા બહેન માટે Ganzoni ફોર્મ્યુલા મુજબ કુલ આયર્ન ખાધ (mg) અને IV Iron Sucrose ના ડૉઝની ગણતરી સમજાવો.",
                "સિકલ સેલ + એનિમિયા" to "સિકલ સેલ પોઝિટિવ અને મધ્યમ એનિમિયા ધરાવતી સગર્ભા બહેનની ANC સંભાળમાં કઈ વિશેષ કાળજી રાખવી જોઈએ?"
            )
        ),
        ChatPersona(
            id = "counselor",
            title = "Maternal Counselor & Gujarati Dialogue",
            titleGu = "માતૃ પરામર્શ & ગુજરાતી સંવાદ",
            description = "સરળ ગુજરાતીમાં કાઉન્સેલિંગ સ્ક્રિપ્ટ, આહાર ચાર્ટ, સરકારી યોજનાઓ",
            defaultModel = "gemini-3.8-flash",
            systemInstruction = "You are a warm, respectful Maternal & Child Health Counselor in Gujarat assisting CHO/ANM/ASHA workers with empathetic Gujarati counseling scripts, local village-friendly nutrition charts, birth preparedness counseling, and Namo Shree scheme guidance.",
            quickPrompts = listOf(
                "એનિમિયા માટે દેશી આહાર ચાર્ટ" to "ઓછું હિમોગ્લોબિન ધરાવતી સગર્ભા બહેન માટે ગામડામાં સરળતાથી મળી રહે તેવો પૌષ્ટિક આહાર ચાર્ટ સરળ ગુજરાતીમાં તૈયાર કરો.",
                "નમોશ્રી યોજના સમજાવો" to "નમોશ્રી યોજના (Namo Shree Scheme) ના લાભો, મળવાપાત્ર રકમ અને જરૂરી આધાર પુરાવા સગર્ભા માતાને સમજાવી શકાય તેવી સરળ ભાષામાં લખો.",
                "IFA ગોળીની ગેરમાન્યતા" to "ઘણી બહેનોને ડર હોય છે કે આયર્નની ગોળી ખાવાથી ઉલટી થાય. આ ગેરસમજ દૂર કરવા માટે આશા બહેન શું સમજાવટ કરે?"
            )
        ),
        ChatPersona(
            id = "fast_helper",
            title = "Fast Field Assistant (Lite)",
            titleGu = "ઝડપી ફિલ્ડ સહાયક (Fast)",
            description = "મમતા દિવસ ચેકલિસ્ટ, WhatsApp રીમાઇન્ડર, સત્તાવાર પત્ર ડ્રાફ્ટિંગ",
            defaultModel = "gemini-3.5-flash-lite",
            systemInstruction = "You are a fast, concise Field Health Assistant for an Ayushman Arogya Mandir (AAM) Sub-Centre. Deliver quick checklists, short WhatsApp/SMS reminder templates for pregnant mothers, official letter drafts, and rapid reference answers in Gujarati and English.",
            quickPrompts = listOf(
                "મમતા દિવસ ચેકલિસ્ટ" to "સબસેન્ટર ખાતે આયોજિત થનાર આગામી મમતા દિવસ (Mamta Diwas) માટે ANM અને CHO માટે સંપૂર્ણ ચેકલિસ્ટ તૈયાર કરો.",
                "WhatsApp મુલાકાત મેસેજ" to "જે સગર્ભા બહેનોની ANC મુલાકાત આ અઠવાડિયે બાકી છે તેમને મોકલવા માટે ટૂંકો અને પ્રેમાળ ગુજરાતી WhatsApp મેસેજ લખી આપો.",
                "THO ને રિપોર્ટિંગ પત્ર" to "તાલુકા હેલ્થ ઓફિસર (THO) શ્રી ને સબસેન્ટરમાં ગંભીર એનિમિયા કેસોના ફોલો-અપ અંગેનો સત્તાવાર પત્ર સરળ ભાષામાં ડ્રાફ્ટ કરી આપો."
            )
        )
    )

    private val _selectedPersona = MutableStateFlow(personas.first())
    val selectedPersona: StateFlow<ChatPersona> = _selectedPersona.asStateFlow()

    private val _selectedAiModel = MutableStateFlow("offline-kb")
    val selectedAiModel: StateFlow<String> = _selectedAiModel.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome-msg",
                role = "model",
                content = "**નમસ્તે! હું TeCHO+ ક્લિનિકલ સહાયક (100% Offline) છું.**\n\nઇન્ટરનેટ કે Firebase App Check વગર પણ હું તમારા **Ayushman Arogya Mandir (AAM)** માટે ગંભીર એનિમિયા (`<7 gm%`), મધ્યમ/હળવો એનિમિયા, **TD રસીકરણ નિયમો**, **HRP / PIH (BP ≥140/90)**, **GDM**, **ANC 1–4** અને **મમતા દિવસ** અંગે તરત જ માર્ગદર્શન આપું છું.\n\nનીચેના ઝડપી બટન દબાવો, **\"લાઈવ રજીસ્ટર\"** દ્વારા આંકડા જુઓ, અથવા તમારો પ્રશ્ન લખો!",
                timestamp = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
                modelUsed = "Offline KB"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    init {
        val online = refreshNetworkStatus()
        wasPreviouslyOffline = !online
        registerNetworkCallback()
        startAppUpdateListener()
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
            // Reconcile any Room records flagged pending sync into the persistent mutation queue
            syncQueueManager.reconcileRoomPendingRecords(repository.getPendingSyncRecordsSnapshot())
            if (online) {
                processPendingSyncQueueInternal(isAutoTriggered = true)
            }
            if (online && !MaternalRepository.isVillageDataCleared(getApplication())) {
                _isSyncing.value = true
                try {
                    val profile = _currentUserProfile.value
                    if (profile != null && profile.isActive) {
                        val remoteDocs = rbacRepository.fetchSharedAncRecordsOnce(profile.centreId)
                        applyRemoteSharedRecords(remoteDocs)
                    }
                    val res = repository.syncFromGoogleSheet(_connectedSheetUrl.value, isOnline = true)
                    val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                    if (!res.isOfflineBlocked) {
                        _lastSyncTime.value = "Live Sync: $nowStr (${res.recordsCount})"
                    }
                } catch (_: Exception) {
                    // Keep seeded/synced Room DB records on startup network error
                } finally {
                    _isSyncing.value = false
                }
            }
        }
    }

    private fun registerNetworkCallback() {
        val cm = connectivityManager ?: return
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                handleConnectivityChanged(cm)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                handleConnectivityChanged(cm)
            }

            override fun onLost(network: Network) {
                val deviceOnline = repository.isDeviceOnline(getApplication())
                val effective = deviceOnline && !_simulateOfflineMode.value
                _isNetworkAvailable.value = effective
                if (!effective) {
                    wasPreviouslyOffline = true
                }
            }
        }
        networkCallback = callback
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(request, callback)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to register NetworkCallback: ${e.message}")
        }
    }

    private fun handleConnectivityChanged(cm: ConnectivityManager) {
        val deviceOnline = repository.isDeviceOnline(getApplication())
        val effectiveOnline = deviceOnline && !_simulateOfflineMode.value
        _isNetworkAvailable.value = effectiveOnline
        if (effectiveOnline && (wasPreviouslyOffline || syncQueueManager.pendingCount.value > 0 || proofSyncManager.pendingProofIds.value.isNotEmpty())) {
            wasPreviouslyOffline = false
            processPendingSyncQueue(isAutoTriggered = true)
        } else if (!effectiveOnline) {
            wasPreviouslyOffline = true
        }
    }

    override fun onCleared() {
        super.onCleared()
        cancelRbacListeners()
        appUpdateJob?.cancel()
        appUpdateJob = null
        networkCallback?.let { cb ->
            try {
                connectivityManager?.unregisterNetworkCallback(cb)
            } catch (_: Exception) {
                // Already unregistered
            }
        }
        networkCallback = null
    }

    private fun cancelRbacListeners() {
        rbacProfileJob?.cancel()
        rbacProfileJob = null
        rbacCentreJob?.cancel()
        rbacCentreJob = null
        rbacMembersJob?.cancel()
        rbacMembersJob = null
        rbacSharedRecordsJob?.cancel()
        rbacSharedRecordsJob = null
        rbacSharedProofsJob?.cancel()
        rbacSharedProofsJob = null
        rbacActivityLogsJob?.cancel()
        rbacActivityLogsJob = null
        activeCentreListenerId = null
        activeProfileListenerUid = null
    }

    fun startRbacSession(uid: String) {
        if (activeProfileListenerUid == uid && rbacProfileJob?.isActive == true) return
        cancelRbacListeners()
        activeProfileListenerUid = uid

        // Immediately hydrate from local cache so offline field workers keep working seamlessly
        val cached = rbacRepository.getCachedProfile(uid)
        if (cached != null) {
            _currentUserProfile.value = cached
            if (cached.isActive) {
                syncQueueManager.setSharedCentreContext(cached.centreId, cached.name, cached.role)
                proofSyncManager.setSharedCentreContext(cached.centreId, cached.name, cached.role)
                _rbacProfileState.value = RbacProfileState.Ready(cached)
            } else {
                syncQueueManager.clearSharedCentreContext()
                proofSyncManager.clearSharedCentreContext()
                _rbacProfileState.value = RbacProfileState.Disabled(cached)
            }
        } else {
            _rbacProfileState.value = RbacProfileState.Loading
        }

        rbacProfileJob = viewModelScope.launch {
            try {
                rbacRepository.observeMyProfile(uid).collect { profile ->
                    if (profile == null) {
                        _currentUserProfile.value = null
                        syncQueueManager.clearSharedCentreContext()
                        proofSyncManager.clearSharedCentreContext()
                        stopCentreDataListeners()
                        if (_newlyCreatedCentre.value == null) {
                            _rbacProfileState.value = RbacProfileState.NeedsOnboarding
                        }
                    } else if (!profile.isActive) {
                        _currentUserProfile.value = profile
                        syncQueueManager.clearSharedCentreContext()
                        proofSyncManager.clearSharedCentreContext()
                        stopCentreDataListeners()
                        _rbacProfileState.value = RbacProfileState.Disabled(profile)
                    } else {
                        _currentUserProfile.value = profile
                        syncQueueManager.setSharedCentreContext(profile.centreId, profile.name, profile.role)
                        proofSyncManager.setSharedCentreContext(profile.centreId, profile.name, profile.role)
                        if (_newlyCreatedCentre.value == null) {
                            _rbacProfileState.value = RbacProfileState.Ready(profile)
                        }
                        startCentreDataListeners(profile)
                        if (refreshNetworkStatus() &&
                            (syncQueueManager.pendingCount.value > 0 || proofSyncManager.pendingProofIds.value.isNotEmpty())
                        ) {
                            processPendingSyncQueue(isAutoTriggered = true)
                        }
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "RBAC profile listener error: ${e.message}")
                val fallback = _currentUserProfile.value
                if (fallback != null && fallback.isActive) {
                    _rbacProfileState.value = RbacProfileState.Ready(fallback)
                } else if (fallback != null) {
                    _rbacProfileState.value = RbacProfileState.Disabled(fallback)
                } else {
                    _rbacProfileState.value = RbacProfileState.NeedsOnboarding
                }
            }
        }
    }

    private fun stopCentreDataListeners() {
        rbacCentreJob?.cancel()
        rbacCentreJob = null
        rbacMembersJob?.cancel()
        rbacMembersJob = null
        rbacSharedRecordsJob?.cancel()
        rbacSharedRecordsJob = null
        rbacSharedProofsJob?.cancel()
        rbacSharedProofsJob = null
        rbacActivityLogsJob?.cancel()
        rbacActivityLogsJob = null
        activeCentreListenerId = null
        _isLiveSyncActive.value = false
        _currentCentre.value = null
        _centreMembers.value = emptyList()
    }

    private fun startCentreDataListeners(profile: UserProfile) {
        val listenerKey = "${profile.centreId}_${profile.role.value}"
        if (activeCentreListenerId == listenerKey && rbacSharedRecordsJob?.isActive == true) return
        stopCentreDataListeners()
        activeCentreListenerId = listenerKey

        rbacCentreJob = viewModelScope.launch {
            try {
                rbacRepository.observeCentre(profile.centreId).collect { centre ->
                    _currentCentre.value = centre
                    if (centre != null) {
                        val choNameForHeader = if (profile.role == UserRole.ADMIN) profile.name else ""
                        com.gp.ancshield.domain.PdfHeaderConfigStore.syncFromCentre(
                            context = getApplication(),
                            centreName = centre.centreName,
                            phcName = centre.phcName,
                            choName = choNameForHeader
                        )
                    }
                }
            } catch (_: kotlinx.coroutines.CancellationException) {
                // Normal teardown
            } catch (e: Exception) {
                Log.w(TAG, "Centre listener error: ${e.message}")
            }
        }

        if (profile.role == UserRole.ADMIN) {
            rbacMembersJob = viewModelScope.launch {
                try {
                    rbacRepository.observeCentreMembers(profile.centreId).collect { members ->
                        _centreMembers.value = members
                    }
                } catch (_: kotlinx.coroutines.CancellationException) {
                    // Normal teardown
                } catch (e: Exception) {
                    Log.w(TAG, "Centre members listener error: ${e.message}")
                }
            }
        }

        rbacActivityLogsJob = viewModelScope.launch {
            try {
                rbacRepository.observeActivityLogs(profile.centreId).collect { logs ->
                    _activityLogs.value = logs
                }
            } catch (_: kotlinx.coroutines.CancellationException) {
                // Normal teardown
            } catch (e: Exception) {
                Log.w(TAG, "Activity logs listener error: ${e.message}")
            }
        }

        rbacSharedRecordsJob = viewModelScope.launch {
            var knownRemoteIds = emptySet<String>()
            try {
                rbacRepository.observeSharedAncRecords(profile.centreId).collect { remoteDocs ->
                    _isLiveSyncActive.value = true
                    applyRemoteSharedRecords(remoteDocs)
                    val currentRemoteIds = remoteDocs.mapTo(mutableSetOf()) { it.recordId }
                    if (knownRemoteIds.isNotEmpty()) {
                        val deletedRemotely = knownRemoteIds - currentRemoteIds
                        if (deletedRemotely.isNotEmpty()) {
                            val pendingIds = syncQueueManager.pendingRecordIds.value
                            withContext(Dispatchers.IO) {
                                val proofsByAncId = repository.getAllProofsSnapshot().groupBy { it.ancId }
                                for (delId in deletedRemotely) {
                                    if (delId in pendingIds) continue
                                    if (!proofsByAncId[delId].isNullOrEmpty()) continue
                                    repository.deletePatientLocally(delId)
                                    syncQueueManager.removeAppliedServerTimestamp(delId)
                                }
                            }
                        }
                    }
                    knownRemoteIds = currentRemoteIds
                }
            } catch (_: kotlinx.coroutines.CancellationException) {
                // Normal teardown
            } catch (e: Exception) {
                _isLiveSyncActive.value = false
                Log.w(TAG, "Shared ANC records listener error: ${e.message}")
            }
        }

        rbacSharedProofsJob = viewModelScope.launch {
            try {
                proofSyncManager.observeSharedProofs(profile.centreId).collect { event ->
                    val syncedRemoteIds = withContext(Dispatchers.IO) {
                        val localProofMap = repository.getAllProofsSnapshot().associateBy { it.proofId }
                        val pendingIds = proofSyncManager.pendingProofIds.value
                        val upsertedIds = mutableSetOf<String>()

                        for (doc in event.upserted) {
                            upsertedIds.add(doc.proofId)
                            if (doc.proofId in pendingIds) continue
                            val existing = localProofMap[doc.proofId]
                            val materialized = proofSyncManager.materializeRemoteProofLocally(doc, existing)
                                ?: continue
                            repository.saveProofRecord(materialized)
                        }

                        if (event.removedIds.isNotEmpty()) {
                            for (removedId in event.removedIds) {
                                if (removedId in pendingIds) continue
                                localProofMap[removedId]?.let { existingProof ->
                                    AncProofStorageManager.deleteProofFileFromVault(existingProof)
                                }
                                repository.deleteProofRecordById(removedId)
                            }
                        }

                        if (event.isFullSnapshot) {
                            // Auto-upload any pre-existing local-only proofs captured before cloud proof sync
                            proofSyncManager.reconcileUnsyncedLocalProofs(
                                localProofs = localProofMap.values.toList(),
                                syncedProofIds = upsertedIds
                            )
                        }
                        upsertedIds
                    }
                    if (event.isFullSnapshot && syncedRemoteIds.isNotEmpty() && refreshNetworkStatus()) {
                        val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                        Log.d(TAG, "Cloud proofs synced at $nowStr (${syncedRemoteIds.size} photos)")
                    }
                    if (event.isFullSnapshot && proofSyncManager.pendingProofIds.value.isNotEmpty() && refreshNetworkStatus()) {
                        proofSyncManager.processQueue(isNetworkOnline = { refreshNetworkStatus() })
                    }
                }
            } catch (_: kotlinx.coroutines.CancellationException) {
                // Normal teardown
            } catch (e: Exception) {
                Log.w(TAG, "Shared proofs listener error: ${e.message}")
            }
        }
    }

    private suspend fun applyRemoteSharedRecords(remoteDocs: List<SharedAncSnapshotDoc>) {
        val auditMap = remoteDocs.associate { it.recordId to it.toAuditInfo() }
        _auditByRecordId.value = auditMap
        val verifiedIds = auditMap.filterValues { it.verifiedByAdmin }.keys
        val needsReviewIds = auditMap.filterValues { it.needsAdminReview }.keys
        _verifiedRecordIds.value = verifiedIds
        _needsReviewRecordIds.value = needsReviewIds
        if (remoteDocs.isEmpty()) return

        val pendingIds = syncQueueManager.pendingRecordIds.value
        val appliedTimestamps = mutableMapOf<String, Long>()
        withContext(Dispatchers.IO) {
            val localMap = repository.getAllRecordsSnapshot().associateBy { it.id }
            for (doc in remoteDocs) {
                if (doc.recordId in pendingIds) continue
                val parsed = OfflineSyncQueueManager.jsonToRecord(doc.payloadJson) ?: continue
                val existing = localMap[parsed.id]
                val lastServerTs = syncQueueManager.getLastAppliedServerTs(doc.recordId)
                val shouldApply = OfflineSyncQueueManager.shouldApplyRemoteSharedRecord(
                    existingLocal = existing,
                    remoteClientUpdatedAt = doc.clientUpdatedAt,
                    remoteServerUpdatedAt = doc.lastUpdatedAtMillis,
                    lastAppliedServerTs = lastServerTs
                )
                if (shouldApply) {
                    repository.upsertRecord(
                        parsed.copy(
                            isPendingSync = false,
                            localUpdatedAt = maxOf(doc.clientUpdatedAt, doc.lastUpdatedAtMillis),
                            syncSource = "shared_${doc.lastUpdatedByRole.value}"
                        )
                    )
                    if (doc.lastUpdatedAtMillis > 0L) {
                        appliedTimestamps[doc.recordId] = doc.lastUpdatedAtMillis
                    }
                } else if (doc.lastUpdatedAtMillis > lastServerTs) {
                    appliedTimestamps[doc.recordId] = doc.lastUpdatedAtMillis
                }
            }
        }
        if (appliedTimestamps.isNotEmpty()) {
            syncQueueManager.recordAppliedServerTimestamps(appliedTimestamps)
        }
    }

    fun clearRbacSession() {
        cancelRbacListeners()
        rbacRepository.clearCachedProfile()
        syncQueueManager.clearSharedCentreContext()
        proofSyncManager.clearSharedCentreContext()
        _currentUserProfile.value = null
        _currentCentre.value = null
        com.gp.ancshield.domain.AamProfileContext.clear()
        _centreMembers.value = emptyList()
        _verifiedRecordIds.value = emptySet()
        _auditByRecordId.value = emptyMap()
        _needsReviewRecordIds.value = emptySet()
        _activityLogs.value = emptyList()
        _isLiveSyncActive.value = false
        _newlyCreatedCentre.value = null
        _onboardingError.value = null
        _rbacProfileState.value = RbacProfileState.Loading
    }

    fun createCentreAsAdmin(
        displayName: String,
        email: String,
        centreName: String,
        phcName: String = ""
    ) {
        viewModelScope.launch {
            _onboardingBusy.value = true
            _onboardingError.value = null
            val res = rbacRepository.createCentreAsAdmin(
                displayName = displayName,
                email = email,
                centreName = centreName,
                phcName = phcName
            )
            _onboardingBusy.value = false
            res.onSuccess { (profile, centre) ->
                _currentUserProfile.value = profile
                _currentCentre.value = centre
                _newlyCreatedCentre.value = centre
                com.gp.ancshield.domain.PdfHeaderConfigStore.syncFromCentre(
                    context = getApplication(),
                    centreName = centre.centreName,
                    phcName = centre.phcName,
                    choName = profile.name
                )
                syncQueueManager.setSharedCentreContext(profile.centreId, profile.name, profile.role)
                proofSyncManager.setSharedCentreContext(profile.centreId, profile.name, profile.role)
                startCentreDataListeners(profile)
                showToast("✓ ${centre.centreName} બની ગયું! Join Code: ${centre.formattedJoinCode}")
            }.onFailure { err ->
                _onboardingError.value = err.localizedMessage ?: "સેન્ટર બનાવવામાં મુશ્કેલી થઈ."
            }
        }
    }

    fun updateCentreProfile(
        centreName: String,
        phcName: String,
        onResult: (Result<Unit>) -> Unit = {}
    ) {
        val profile = _currentUserProfile.value
        val centre = _currentCentre.value
        if (profile == null || profile.role != UserRole.ADMIN || centre == null) {
            onResult(Result.failure(IllegalStateException("Only active CHO Admin can edit AAM profile.")))
            return
        }
        viewModelScope.launch {
            val res = rbacRepository.updateCentreProfile(
                centreId = centre.centreId,
                joinCode = centre.joinCode,
                centreName = centreName,
                phcName = phcName
            )
            res.onSuccess {
                val updated = centre.copy(
                    centreName = centreName.trim(),
                    phcName = phcName.trim()
                )
                _currentCentre.value = updated
                com.gp.ancshield.domain.PdfHeaderConfigStore.syncFromCentre(
                    context = getApplication(),
                    centreName = updated.centreName,
                    phcName = updated.phcName,
                    choName = profile.name
                )
                showToast("✓ AAM પ્રોફાઈલ અપડેટ થઈ: ${updated.displayLocation}")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "AAM પ્રોફાઈલ અપડેટ થઈ શકી નથી.", isError = true)
            }
            onResult(res)
        }
    }

    fun acknowledgeCreatedCentre() {
        _newlyCreatedCentre.value = null
        val profile = _currentUserProfile.value
        if (profile != null && profile.isActive) {
            _rbacProfileState.value = RbacProfileState.Ready(profile)
        }
    }

    fun joinCentreAsAnm(displayName: String, email: String, rawJoinCode: String) {
        viewModelScope.launch {
            _onboardingBusy.value = true
            _onboardingError.value = null
            val res = rbacRepository.joinCentreAsAnm(displayName, email, rawJoinCode)
            _onboardingBusy.value = false
            res.onSuccess { profile ->
                _currentUserProfile.value = profile
                syncQueueManager.setSharedCentreContext(profile.centreId, profile.name, profile.role)
                proofSyncManager.setSharedCentreContext(profile.centreId, profile.name, profile.role)
                _rbacProfileState.value = RbacProfileState.Ready(profile)
                startCentreDataListeners(profile)
                showToast("✓ ANM તરીકે ${profile.centreId} સાથે જોડાઈ ગયા!")
            }.onFailure { err ->
                _onboardingError.value = err.localizedMessage ?: "Join Code ચકાસવામાં નિષ્ફળ."
            }
        }
    }

    fun clearOnboardingError() {
        _onboardingError.value = null
    }

    private fun startAppUpdateListener() {
        appUpdateJob?.cancel()
        appUpdateJob = viewModelScope.launch {
            try {
                appUpdateRepository.observeLatestUpdate().collect { remote ->
                    _latestRemoteUpdate.value = remote
                    if (AppUpdateHelper.isNewerVersionAvailable(remote)) {
                        val isNewerThanDismissed = (remote?.versionCode ?: 0) > dismissedUpdateVersionCode
                        if (remote?.isMandatory == true || isNewerThanDismissed) {
                            _showUpdateModal.value = true
                        }
                    } else {
                        _showUpdateModal.value = false
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Silent app update listener stopped: ${e.message}")
            }
        }
    }

    fun checkForUpdatesManually() {
        if (_isCheckingForUpdate.value) return
        viewModelScope.launch {
            _isCheckingForUpdate.value = true
            val result = appUpdateRepository.fetchLatestUpdate()
            _isCheckingForUpdate.value = false
            result.onSuccess { remote ->
                _latestRemoteUpdate.value = remote
                if (AppUpdateHelper.isNewerVersionAvailable(remote)) {
                    dismissedUpdateVersionCode = 0
                    _showUpdateModal.value = true
                } else {
                    showToast("You are on the latest version (${AppConfig.DISPLAY_VERSION})")
                }
            }.onFailure {
                showToast("Unable to check for updates right now. Please check your internet.")
            }
        }
    }

    fun dismissUpdateModal() {
        val currentRemote = _latestRemoteUpdate.value
        if (currentRemote?.isMandatory == true) return
        if (currentRemote != null) {
            dismissedUpdateVersionCode = currentRemote.versionCode
        }
        _showUpdateModal.value = false
    }

    fun downloadAvailableUpdate() {
        val remote = _latestRemoteUpdate.value ?: return
        val opened = AppUpdateHelper.openApkDownloadUrl(getApplication(), remote.apkUrl)
        if (!opened) {
            showToast("Could not open the APK download link. Please check the URL.")
        }
    }

    fun broadcastApkUpdate(
        versionName: String,
        versionCode: Int,
        apkUrl: String,
        releaseNotes: String,
        isMandatory: Boolean,
        onResult: (Result<Unit>) -> Unit
    ) {
        val profile = _currentUserProfile.value
        if (profile == null || profile.role != UserRole.ADMIN || !profile.isActive) {
            val denied = Result.failure<Unit>(IllegalStateException("Only active CHO/Admin accounts can broadcast updates."))
            onResult(denied)
            return
        }
        viewModelScope.launch {
            _isBroadcastingUpdate.value = true
            val res = appUpdateRepository.broadcastUpdate(
                versionName = versionName,
                versionCode = versionCode,
                apkUrl = apkUrl,
                releaseNotes = releaseNotes,
                isMandatory = isMandatory,
                publishedBy = profile.name.ifBlank { profile.email }
            )
            _isBroadcastingUpdate.value = false
            res.onSuccess {
                showToast("Update notification sent to all ANC Shield users!")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to broadcast update.")
            }
            onResult(res)
        }
    }

    fun toggleTeamMemberActive(targetUid: String, active: Boolean) {
        val myProfile = _currentUserProfile.value
        if (myProfile?.role != UserRole.ADMIN || !myProfile.isActive) {
            showToast("માત્ર CHO (Admin) સ્ટાફ એકાઉન્ટ બદલી શકે છે.", isError = true)
            return
        }
        viewModelScope.launch {
            val res = rbacRepository.setMemberActiveStatus(targetUid, active)
            res.onSuccess {
                showToast(if (active) "✓ ANM એકાઉન્ટ સક્રિય કરાયું." else "ANM એકાઉન્ટ નિષ્ક્રિય કરાયું.")
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "અપડેટ નિષ્ફળ ગયું.", isError = true)
            }
        }
    }

    fun toggleRecordVerified(recordId: String, currentlyVerified: Boolean) {
        val myProfile = _currentUserProfile.value
        if (myProfile?.role != UserRole.ADMIN || !myProfile.isActive) {
            showToast("માત્ર CHO (Admin) એન્ટ્રી ચકાસી (verify) શકે છે.", isError = true)
            return
        }
        val next = !currentlyVerified
        val motherName = calculatedRecords.value.find { it.id == recordId }?.name ?: recordId
        viewModelScope.launch {
            val res = rbacRepository.setRecordVerified(
                centreId = myProfile.centreId,
                recordId = recordId,
                motherName = motherName,
                verified = next,
                adminName = myProfile.name
            )
            res.onSuccess {
                val updatedVerified = _verifiedRecordIds.value.toMutableSet()
                val updatedReview = _needsReviewRecordIds.value.toMutableSet()
                if (next) {
                    updatedVerified.add(recordId)
                    updatedReview.remove(recordId)
                } else {
                    updatedVerified.remove(recordId)
                }
                _verifiedRecordIds.value = updatedVerified
                _needsReviewRecordIds.value = updatedReview
                val updatedAudit = _auditByRecordId.value.toMutableMap()
                updatedAudit[recordId] = RecordAuditInfo(
                    recordId = recordId,
                    lastUpdatedBy = myProfile.name,
                    lastUpdatedByRole = UserRole.ADMIN,
                    lastUpdatedAtMillis = System.currentTimeMillis(),
                    verifiedByAdmin = next
                )
                _auditByRecordId.value = updatedAudit
                showToast(if (next) "✓ એન્ટ્રી CHO Verified થઈ!" else "Verification દૂર કરાયું.")
            }.onFailure { err ->
                showToast(
                    "Cloud verification નિષ્ફળ (પહેલા રેકોર્ડ sync કરો): ${err.localizedMessage}",
                    isError = true
                )
            }
        }
    }

    fun verifyAllRecordsBatch(recordIds: List<String>) {
        val myProfile = _currentUserProfile.value
        if (myProfile?.role != UserRole.ADMIN || !myProfile.isActive) {
            showToast("માત્ર CHO (Admin) એન્ટ્રીઓ ચકાસી (verify) શકે છે.", isError = true)
            return
        }
        val targets = recordIds.distinct().filter { it in _needsReviewRecordIds.value }
        if (targets.isEmpty() || _isVerifyingBatch.value) return

        viewModelScope.launch {
            _isVerifyingBatch.value = true
            var successCount = 0
            var failCount = 0
            val updatedVerified = _verifiedRecordIds.value.toMutableSet()
            val updatedReview = _needsReviewRecordIds.value.toMutableSet()
            val updatedAudit = _auditByRecordId.value.toMutableMap()
            val nowMs = System.currentTimeMillis()
            val nameMap = calculatedRecords.value.associate { it.id to it.name }

            for (recordId in targets) {
                val res = rbacRepository.setRecordVerified(
                    centreId = myProfile.centreId,
                    recordId = recordId,
                    motherName = nameMap[recordId] ?: recordId,
                    verified = true,
                    adminName = myProfile.name
                )
                if (res.isSuccess) {
                    successCount++
                    updatedVerified.add(recordId)
                    updatedReview.remove(recordId)
                    updatedAudit[recordId] = RecordAuditInfo(
                        recordId = recordId,
                        lastUpdatedBy = myProfile.name,
                        lastUpdatedByRole = UserRole.ADMIN,
                        lastUpdatedAtMillis = nowMs,
                        verifiedByAdmin = true
                    )
                } else {
                    failCount++
                }
            }

            _verifiedRecordIds.value = updatedVerified
            _needsReviewRecordIds.value = updatedReview
            _auditByRecordId.value = updatedAudit
            _isVerifyingBatch.value = false

            if (failCount == 0) {
                showToast("✓ $successCount એન્ટ્રીઓ એકસાથે CHO Verified થઈ!")
            } else {
                showToast(
                    "✓ $successCount Verified • $failCount નિષ્ફળ (પહેલા sync ચકાસો)",
                    isError = successCount == 0
                )
            }
        }
    }

    private fun recordLocalAuditOptimistic(recordId: String, timestamp: Long) {
        val profile = _currentUserProfile.value ?: return
        val isVerified = profile.role == UserRole.ADMIN
        val info = RecordAuditInfo(
            recordId = recordId,
            lastUpdatedBy = profile.name,
            lastUpdatedByRole = profile.role,
            lastUpdatedAtMillis = timestamp,
            verifiedByAdmin = isVerified
        )
        _auditByRecordId.value = _auditByRecordId.value + (recordId to info)
        val updatedVerified = _verifiedRecordIds.value.toMutableSet()
        val updatedReview = _needsReviewRecordIds.value.toMutableSet()
        if (isVerified) {
            updatedVerified.add(recordId)
            updatedReview.remove(recordId)
        } else {
            updatedVerified.remove(recordId)
            updatedReview.add(recordId)
        }
        _verifiedRecordIds.value = updatedVerified
        _needsReviewRecordIds.value = updatedReview
    }

    fun refreshNetworkStatus(): Boolean {
        val deviceOnline = repository.isDeviceOnline(getApplication())
        val effectiveOnline = deviceOnline && !_simulateOfflineMode.value
        _isNetworkAvailable.value = effectiveOnline
        if (!effectiveOnline) wasPreviouslyOffline = true
        return effectiveOnline
    }

    fun toggleOfflineMode(forceOffline: Boolean? = null) {
        val next = forceOffline ?: !_simulateOfflineMode.value
        _simulateOfflineMode.value = next
        val onlineNow = refreshNetworkStatus()
        if (next) {
            showToast("ઓફલાઇન મોડ સક્રિય: તમામ ફેરફારો લોકલ કતારમાં સુરક્ષિત રહેશે.")
        } else {
            val pending = pendingSyncCount.value
            if (onlineNow && pending > 0) {
                showToast("ઓનલાઇન મોડ સક્રિય: $pending બાકી ફેરફારો આપમેળે સિંક થઈ રહ્યા છે...")
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("ઓનલાઇન મોડ સક્રિય: તમામ રેકોર્ડ સિંક થયેલ છે.")
            }
        }
    }

    fun processPendingSyncQueue(isAutoTriggered: Boolean = false) {
        viewModelScope.launch {
            processPendingSyncQueueInternal(isAutoTriggered)
        }
    }

    private suspend fun processPendingSyncQueueInternal(isAutoTriggered: Boolean) {
        if (!refreshNetworkStatus()) {
            if (!isAutoTriggered) {
                val count = pendingSyncCount.value
                showToast("ઓફલાઇન: $count ફેરફારો કતારમાં સુરક્ષિત છે. નેટવર્ક આવે ત્યારે આપમેળે સિંક થશે.", isError = true)
            }
            return
        }
        // Reconcile any Room records marked pending before draining
        val roomPending = withContext(Dispatchers.IO) {
            repository.getPendingSyncRecordsSnapshot()
        }
        syncQueueManager.reconcileRoomPendingRecords(roomPending)
        if (syncQueueManager.pendingCount.value == 0 && proofSyncManager.pendingProofIds.value.isEmpty()) {
            if (!isAutoTriggered) {
                showToast("બધા રેકોર્ડ્સ અને પ્રૂફ ફોટા પહેલેથી જ સિંક થયેલા છે.")
            }
            return
        }

        val result = syncQueueManager.processQueue(
            isNetworkOnline = { refreshNetworkStatus() },
            onRecordSynced = { recordId, _ ->
                withContext(Dispatchers.IO) {
                    repository.markRecordSynced(recordId)
                }
            }
        )
        val proofResult = proofSyncManager.processQueue(isNetworkOnline = { refreshNetworkStatus() })
        val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val totalSynced = result.syncedCount + proofResult.syncedCount
        val totalFailed = result.failedCount + proofResult.failedCount
        val totalRemaining = result.remainingCount + proofResult.remainingCount
        when {
            totalSynced > 0 && totalFailed == 0 && totalRemaining == 0 -> {
                _lastSyncTime.value = "Synced: $nowStr"
                val proofSuffix = if (proofResult.syncedCount > 0) " • ${proofResult.syncedCount} પ્રૂફ ફોટા" else ""
                showToast("✓ ${result.syncedCount} ફેરફારો$proofSuffix Firestore સાથે સિંક થયા!")
            }
            totalSynced > 0 && totalRemaining > 0 -> {
                _lastSyncTime.value = "$totalRemaining pending"
                showToast("✓ $totalSynced સિંક થયા, $totalRemaining બાકી (${result.firstErrorMessage ?: proofResult.firstError ?: "ફરી પ્રયાસ કરો"})", isError = true)
            }
            totalFailed > 0 && !isAutoTriggered -> {
                showToast("સિંક નિષ્ફળ: ${result.firstErrorMessage ?: proofResult.firstError ?: "કૃપા કરીને ફરી પ્રયાસ કરો"}", isError = true)
            }
        }
    }

    fun triggerHighRiskLoginPopup() {
        _isCriticalAlertDismissed.value = false
        _isAlertPinned.value = false
        _criticalSecondsLeft.value = 30
        startCriticalAlertCountdown()
    }

    private fun startCriticalAlertCountdown() {
        alertTimerJob?.cancel()
        alertTimerJob = viewModelScope.launch {
            while (_criticalSecondsLeft.value > 0 && !_isCriticalAlertDismissed.value) {
                delay(1000L)
                if (!_isAlertPinned.value && !_isCriticalAlertDismissed.value) {
                    val next = _criticalSecondsLeft.value - 1
                    _criticalSecondsLeft.value = next
                    if (next <= 0) {
                        _isCriticalAlertDismissed.value = true
                    }
                }
            }
        }
    }

    fun toggleAlertPin() {
        _isAlertPinned.value = !_isAlertPinned.value
    }

    fun dismissCriticalAlert() {
        _isCriticalAlertDismissed.value = true
        alertTimerJob?.cancel()
    }

    fun expandCriticalAlert() {
        _isCriticalAlertDismissed.value = false
        _criticalSecondsLeft.value = 30
        _isAlertPinned.value = false
        startCriticalAlertCountdown()
    }


    fun setActiveTab(tab: MainNavTab) {
        _activeTab.value = tab
    }

    fun setReportFilter(filter: String) {
        _reportFilter.value = filter
    }

    fun navigateFromMhFilter(filter: String) {
        if (filter == "due" || filter == "missed" || filter == "upcoming_3days") {
            _activeTab.value = MainNavTab.DUE
        } else {
            _reportFilter.value = filter
            _activeTab.value = MainNavTab.REPORT
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTableView(isTable: Boolean) {
        _isTableView.value = isTable
        uiPrefs.edit().putBoolean("register_is_table_view", isTable).apply()
    }

    fun selectWoman(id: String?) {
        _selectedWomanId.value = id
    }

    fun setShowNewMotherModal(show: Boolean) {
        _showNewMotherModal.value = show
    }

    fun setShowImportModal(show: Boolean) {
        _showImportModal.value = show
    }

    fun setShowMonthlySummaryModal(show: Boolean) {
        _showMonthlySummaryModal.value = show
    }

    fun setShowGeminiChatModal(show: Boolean) {
        _showGeminiChatModal.value = show
    }

    fun dismissPdfModal() {
        _activePdfModal.value = null
    }

    fun showToast(message: String, isError: Boolean = false) {
        _toastNotice.value = ToastNotice(message, isError)
        viewModelScope.launch {
            delay(4000L)
            if (_toastNotice.value?.text == message) {
                _toastNotice.value = null
            }
        }
    }

    fun clearToast() {
        _toastNotice.value = null
    }

    fun triggerExportCsv(items: List<CalculatedWomanData>, label: String) {
        viewModelScope.launch {
            val appCtx = getApplication<Application>().applicationContext
            val (csv, fileName) = withContext(Dispatchers.IO) {
                val csvData = InitialRecordsData.exportRecordsToCsv(items)
                val savedFileName = InbuiltReportGenerator.saveCsvDirectlyToDevice(appCtx, label, csvData)
                csvData to savedFileName
            }
            InbuiltReportGenerator.copyToClipboard(appCtx, label, csv)
            showToast("✓ Excel શીટ (.csv) ડિવાઇસમાં સીધી સેવ થઈ: Downloads/$fileName")
        }
    }

    fun triggerExportPdf(items: List<CalculatedWomanData>, title: String) {
        viewModelScope.launch {
            val appCtx = getApplication<Application>().applicationContext
            val saved = withContext(Dispatchers.IO) {
                InbuiltReportGenerator.saveColorfulPdfDirectlyToDevice(
                    context = appCtx,
                    title = title,
                    slug = title,
                    records = items
                )
            }
            showToast("✓ કલરફુલ PDF ડિવાઇસમાં સીધી સેવ થઈ: ${saved.savedLocationDisplay}")
            _activePdfModal.value = PdfModalState(
                title = title,
                items = items,
                savedPdf = saved
            )
        }
    }

    fun quickRecordAncDate(womanId: String, ancNum: Int, dateStr: String = TechoFormulas.todayFormattedTecho()) {
        viewModelScope.launch {
            val online = refreshNetworkStatus()
            val existing = calculatedRecords.value.find { it.id == womanId }?.record ?: return@launch
            val nowTs = System.currentTimeMillis()
            val updated = withContext(Dispatchers.IO) {
                val u = when (ancNum) {
                    1 -> existing.copy(techoDate1 = dateStr, anc1Status = "Done", localUpdatedAt = nowTs)
                    2 -> existing.copy(techoDate2 = dateStr, anc2Status = "Done", localUpdatedAt = nowTs)
                    3 -> existing.copy(techoDate3 = dateStr, anc3Status = "Done", localUpdatedAt = nowTs)
                    4 -> existing.copy(techoDate4 = dateStr, anc4Status = "Done", localUpdatedAt = nowTs)
                    else -> existing.copy(localUpdatedAt = nowTs)
                }
                repository.savePatientLocally(u, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val summary = OfflineSyncQueueManager.describeMutationChange(existing, u, SyncMutationAction.UPDATE, role)
                syncQueueManager.enqueueMutation(u.id, SyncMutationAction.UPDATE, u, nowTs, summary)
                recordLocalAuditOptimistic(u.id, nowTs)
                u
            }
            if (online) {
                showToast("✓ ${updated.name} ની ANC-$ancNum તારીખ ($dateStr) સેવ થઈ • સિંક થઈ રહ્યું છે...")
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("ઓફલાઇન સેવ: ${updated.name} ની ANC-$ancNum તારીખ ($dateStr) Pending Sync કતારમાં ઉમેરાઈ!")
            }
        }
    }

    fun quickRecordVaccineDate(womanId: String, doseCode: String, dateStr: String = TechoFormulas.todayFormattedTecho()) {
        viewModelScope.launch {
            val online = refreshNetworkStatus()
            val existing = calculatedRecords.value.find { it.id == womanId }?.record ?: return@launch
            val nowTs = System.currentTimeMillis()
            val updated = withContext(Dispatchers.IO) {
                val u = if (doseCode == "td1") {
                    existing.copy(td1 = dateStr, localUpdatedAt = nowTs)
                } else {
                    existing.copy(td2 = dateStr, localUpdatedAt = nowTs)
                }
                repository.savePatientLocally(u, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val summary = OfflineSyncQueueManager.describeMutationChange(existing, u, SyncMutationAction.UPDATE, role)
                syncQueueManager.enqueueMutation(u.id, SyncMutationAction.UPDATE, u, nowTs, summary)
                recordLocalAuditOptimistic(u.id, nowTs)
                u
            }
            val label = if (doseCode == "td1") "Td-1" else "Td-2/Booster"
            if (online) {
                showToast("✓ ${updated.name} ની $label તારીખ ($dateStr) સેવ થઈ • સિંક થઈ રહ્યું છે...")
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("ઓફલાઇન સેવ: ${updated.name} ની $label તારીખ ($dateStr) Pending Sync કતારમાં ઉમેરાઈ!")
            }
        }
    }

    fun saveUpdatedMother(updated: PregnantWomanRecord) {
        viewModelScope.launch {
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val previousRecord = calculatedRecords.value.find { it.id == updated.id }?.record
            val existingDelivered = previousRecord
                ?.let { com.gp.ancshield.domain.PncDeliveryManager.extractDeliveryDetails(it) }
            val safeUpdated = if (
                existingDelivered != null &&
                existingDelivered.isDelivered &&
                !com.gp.ancshield.domain.PncDeliveryManager.isDelivered(updated)
            ) {
                com.gp.ancshield.domain.PncDeliveryManager.applyDeliveryDetails(updated, existingDelivered)
            } else {
                updated
            }
            val normalized = withContext(Dispatchers.IO) {
                val windows = TechoFormulas.calculateANCWindows(safeUpdated.lmp)
                val norm = safeUpdated.copy(
                    edd = safeUpdated.edd.ifBlank { windows.edd },
                    window1Start = safeUpdated.window1Start.ifBlank { windows.w1Start },
                    window1End = safeUpdated.window1End.ifBlank { windows.w1End },
                    window2Start = safeUpdated.window2Start.ifBlank { windows.w2Start },
                    window2End = safeUpdated.window2End.ifBlank { windows.w2End },
                    window3Start = safeUpdated.window3Start.ifBlank { windows.w3Start },
                    window3End = safeUpdated.window3End.ifBlank { windows.w3End },
                    window4Start = safeUpdated.window4Start.ifBlank { windows.w4Start },
                    window4End = safeUpdated.window4End.ifBlank { windows.w4End },
                    localUpdatedAt = nowTs
                )
                repository.savePatientLocally(norm, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val summary = OfflineSyncQueueManager.describeMutationChange(previousRecord, norm, SyncMutationAction.UPDATE, role)
                syncQueueManager.enqueueMutation(norm.id, SyncMutationAction.UPDATE, norm, nowTs, summary)
                recordLocalAuditOptimistic(norm.id, nowTs)
                norm
            }
            _selectedWomanId.value = null
            if (online) {
                showToast("✓ '${normalized.name}' ની માહિતી સેવ થઈ • Firestore માં સિંક થઈ રહ્યું છે...")
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("ઓફલાઇન સેવ: '${normalized.name}' Pending Sync કતારમાં સુરક્ષિત છે!")
            }
        }
    }

    /**
     * Persists a lightweight inline update (such as AAM Morjadi Sub-Village or PMMVY form status)
     * immediately to Room + OfflineSyncQueue + Firestore without closing the open detail modal.
     */
    fun saveMotherInlineWithoutClosing(
        updated: PregnantWomanRecord,
        toastMessage: String
    ) {
        viewModelScope.launch {
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val previousRecord = calculatedRecords.value.find { it.id == updated.id }?.record
            val existingDelivered = previousRecord
                ?.let { com.gp.ancshield.domain.PncDeliveryManager.extractDeliveryDetails(it) }
            val safeUpdated = if (
                existingDelivered != null &&
                existingDelivered.isDelivered &&
                !com.gp.ancshield.domain.PncDeliveryManager.isDelivered(updated)
            ) {
                com.gp.ancshield.domain.PncDeliveryManager.applyDeliveryDetails(updated, existingDelivered)
            } else {
                updated
            }
            val norm = safeUpdated.copy(localUpdatedAt = nowTs)
            withContext(Dispatchers.IO) {
                repository.savePatientLocally(norm, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val summary = OfflineSyncQueueManager.describeMutationChange(
                    previousRecord,
                    norm,
                    SyncMutationAction.UPDATE,
                    role
                )
                syncQueueManager.enqueueMutation(norm.id, SyncMutationAction.UPDATE, norm, nowTs, summary)
                recordLocalAuditOptimistic(norm.id, nowTs)
            }
            if (online) {
                showToast("✓ $toastMessage")
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("ઓફલાઇન સેવ: $toastMessage")
            }
        }
    }

    fun recordDeliveryAndMoveToPnc(
        womanId: String,
        details: com.gp.ancshield.domain.DeliveryDetails,
        baseRecordOverride: PregnantWomanRecord? = null
    ) {
        viewModelScope.launch {
            val targetRecord = baseRecordOverride
                ?: calculatedRecords.value.find { it.id == womanId }?.record
                ?: return@launch
            val wasAlreadyDelivered = com.gp.ancshield.domain.PncDeliveryManager.isDelivered(targetRecord)
            val updated = com.gp.ancshield.domain.PncDeliveryManager.applyDeliveryDetails(targetRecord, details)
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val withTs = updated.copy(localUpdatedAt = nowTs)
            withContext(Dispatchers.IO) {
                repository.savePatientLocally(withTs, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val actor = if (role == UserRole.ADMIN) "CHO" else "ANM"
                val summary = "$actor recorded delivery (${details.deliveryDate}) for ${withTs.name}"
                syncQueueManager.enqueueMutation(withTs.id, SyncMutationAction.UPDATE, withTs, nowTs, summary)
                recordLocalAuditOptimistic(withTs.id, nowTs)
            }
            _selectedWomanId.value = null
            val message = if (wasAlreadyDelivered) {
                "✓ '${withTs.name}' ની પ્રસૂતિ તારીખ (${details.deliveryDate}) અપડેટ થઈ!"
            } else {
                "✓ '${withTs.name}' ની પ્રસૂતિ નોંધાઈ • ANC માંથી દૂર કરી PNC વિભાગમાં ઉમેરાયું!"
            }
            if (online) {
                showToast(message)
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("$message (Pending Sync)")
            }
        }
    }

    fun togglePncVisitCheckpoint(womanId: String, dayNumber: Int) {
        viewModelScope.launch {
            val currentRecord = calculatedRecords.value.find { it.id == womanId }?.record ?: return@launch
            val updated = com.gp.ancshield.domain.PncDeliveryManager.togglePncVisitCompleted(currentRecord, dayNumber)
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val withTs = updated.copy(localUpdatedAt = nowTs)
            withContext(Dispatchers.IO) {
                repository.savePatientLocally(withTs, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val actor = if (role == UserRole.ADMIN) "CHO" else "ANM"
                syncQueueManager.enqueueMutation(
                    withTs.id,
                    SyncMutationAction.UPDATE,
                    withTs,
                    nowTs,
                    "$actor updated PNC Day-$dayNumber for ${withTs.name}"
                )
                recordLocalAuditOptimistic(withTs.id, nowTs)
            }
            if (online) {
                processPendingSyncQueue(isAutoTriggered = true)
            }
        }
    }

    fun toggleChildVaccine(womanId: String, vaccineCode: String) {
        viewModelScope.launch {
            val currentRecord = calculatedRecords.value.find { it.id == womanId }?.record ?: return@launch
            val updated = com.gp.ancshield.domain.PncDeliveryManager.toggleChildVaccine(currentRecord, vaccineCode)
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val withTs = updated.copy(localUpdatedAt = nowTs)
            withContext(Dispatchers.IO) {
                repository.savePatientLocally(withTs, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val actor = if (role == UserRole.ADMIN) "CHO" else "ANM"
                syncQueueManager.enqueueMutation(
                    withTs.id,
                    SyncMutationAction.UPDATE,
                    withTs,
                    nowTs,
                    "$actor updated child vaccine $vaccineCode for ${withTs.name}"
                )
                recordLocalAuditOptimistic(withTs.id, nowTs)
            }
            if (online) {
                processPendingSyncQueue(isAutoTriggered = true)
            }
        }
    }

    fun savePncVisitChecklist(
        womanId: String,
        visitRecord: com.gp.ancshield.domain.PncVisitChecklistRecord,
        pncDayNumber: Int?
    ) {
        viewModelScope.launch {
            val currentRecord = calculatedRecords.value.find { it.id == womanId }?.record ?: return@launch
            val updated = com.gp.ancshield.domain.PncVisitChecklistManager.upsertChecklistRecord(
                record = currentRecord,
                visitRecord = visitRecord,
                pncDayNumber = pncDayNumber
            )
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val withTs = updated.copy(localUpdatedAt = nowTs)
            withContext(Dispatchers.IO) {
                repository.savePatientLocally(withTs, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val actor = if (role == UserRole.ADMIN) "CHO" else "ANM"
                syncQueueManager.enqueueMutation(
                    withTs.id,
                    SyncMutationAction.UPDATE,
                    withTs,
                    nowTs,
                    "$actor saved ${visitRecord.visitKey} checklist for ${withTs.name}"
                )
                recordLocalAuditOptimistic(withTs.id, nowTs)
            }
            val label = com.gp.ancshield.domain.PncVisitChecklistManager.displayTitleForVisitKey(visitRecord.visitKey)
            if (online) {
                showToast("✓ $label સેવ થયું (${withTs.name})")
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("✓ $label ઓફલાઇન સેવ થયું (Pending Sync)")
            }
        }
    }

    fun clearPncVisitChecklist(
        womanId: String,
        visitKey: String,
        pncDayNumber: Int?
    ) {
        viewModelScope.launch {
            val currentRecord = calculatedRecords.value.find { it.id == womanId }?.record ?: return@launch
            val updated = com.gp.ancshield.domain.PncVisitChecklistManager.removeChecklistRecord(
                record = currentRecord,
                visitKey = visitKey,
                pncDayNumber = pncDayNumber
            )
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val withTs = updated.copy(localUpdatedAt = nowTs)
            withContext(Dispatchers.IO) {
                repository.savePatientLocally(withTs, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val actor = if (role == UserRole.ADMIN) "CHO" else "ANM"
                syncQueueManager.enqueueMutation(
                    withTs.id,
                    SyncMutationAction.UPDATE,
                    withTs,
                    nowTs,
                    "$actor cleared $visitKey checklist for ${withTs.name}"
                )
                recordLocalAuditOptimistic(withTs.id, nowTs)
            }
            showToast("વિઝિટ ($visitKey) બાકી (Pending) તરીકે ચિહ્નિત થઈ.")
            if (online) {
                processPendingSyncQueue(isAutoTriggered = true)
            }
        }
    }

    fun saveReminderSchedule(config: com.gp.ancshield.domain.ReminderScheduleConfig) {
        val saved = com.gp.ancshield.domain.PendingEntriesReminderScheduler.saveConfig(
            getApplication<Application>().applicationContext,
            config
        )
        _reminderConfig.value = saved
        val summary = com.gp.ancshield.domain.PendingEntriesReminderScheduler.formatScheduleSummary(saved)
        showToast(if (saved.enabled) "✓ રિમાઇન્ડર સેવ: $summary" else "રિમાઇન્ડર બંધ કરવામાં આવ્યા છે.")
    }

    fun triggerTestPendingReminderNow() {
        com.gp.ancshield.domain.PendingEntriesReminderScheduler.triggerTestNotificationNow(
            getApplication<Application>().applicationContext
        )
        showToast("ટેસ્ટ નોટિફિકેશન મોકલાઈ રહ્યું છે...")
    }

    fun movePncBackToAnc(womanId: String) {
        viewModelScope.launch {
            val currentRecord = calculatedRecords.value.find { it.id == womanId }?.record ?: return@launch
            val restored = com.gp.ancshield.domain.PncDeliveryManager.clearDeliveryDetails(currentRecord)
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val withTs = restored.copy(localUpdatedAt = nowTs)
            withContext(Dispatchers.IO) {
                repository.savePatientLocally(withTs, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val actor = if (role == UserRole.ADMIN) "CHO" else "ANM"
                syncQueueManager.enqueueMutation(
                    withTs.id,
                    SyncMutationAction.UPDATE,
                    withTs,
                    nowTs,
                    "$actor restored ${withTs.name} to ANC"
                )
                recordLocalAuditOptimistic(withTs.id, nowTs)
            }
            _selectedWomanId.value = null
            showToast("✓ '${withTs.name}' ફરીથી ANC વિભાગમાં ખસેડવામાં આવ્યું!")
            if (online) {
                processPendingSyncQueue(isAutoTriggered = true)
            }
        }
    }

    fun addNewMother(record: PregnantWomanRecord) {
        viewModelScope.launch {
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            val withTs = record.copy(localUpdatedAt = nowTs)
            withContext(Dispatchers.IO) {
                repository.savePatientLocally(withTs, isOffline = !online)
                val role = _currentUserProfile.value?.role ?: UserRole.ADMIN
                val summary = OfflineSyncQueueManager.describeMutationChange(null, withTs, SyncMutationAction.CREATE, role)
                syncQueueManager.enqueueMutation(withTs.id, SyncMutationAction.CREATE, withTs, nowTs, summary)
                recordLocalAuditOptimistic(withTs.id, nowTs)
            }
            _showNewMotherModal.value = false
            if (online) {
                showToast("✓ નવી સગર્ભા \"${withTs.name}\" (${withTs.id}) સેવ થઈ • સિંક થઈ રહ્યું છે...")
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("ઓફલાઇન સેવ: \"${withTs.name}\" Pending Sync કતારમાં સુરક્ષિત છે!")
            }
        }
    }

    fun deleteMotherRecord(womanId: String, womanName: String) {
        val profile = _currentUserProfile.value
        if (profile != null && profile.role != UserRole.ADMIN) {
            showToast("ANM રોલ માટે રેકોર્ડ ડિલીટ કરવાની પરવાનગી નથી.", isError = true)
            return
        }
        viewModelScope.launch {
            val online = refreshNetworkStatus()
            val nowTs = System.currentTimeMillis()
            withContext(Dispatchers.IO) {
                repository.deletePatientLocally(womanId)
                syncQueueManager.enqueueMutation(womanId, SyncMutationAction.DELETE, null, nowTs)
            }
            _selectedWomanId.value = null
            if (online) {
                showToast("'$womanName' રેકોર્ડ દૂર થયો • સિંક થઈ રહ્યું છે...")
                processPendingSyncQueue(isAutoTriggered = true)
            } else {
                showToast("ઓફલાઇન: '$womanName' દૂર કરવાની વિનંતી Pending Sync કતારમાં ઉમેરાઈ!")
            }
        }
    }

    fun syncFromGoogleSheet(sheetUrlOrId: String = _connectedSheetUrl.value) {
        viewModelScope.launch {
            val targetUrl = sheetUrlOrId.trim().ifBlank { InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL }
            _connectedSheetUrl.value = targetUrl
            val online = refreshNetworkStatus()
            _isSyncing.value = true
            try {
                var cloudRecordsPulled = 0
                var cloudProofsPulled = 0
                if (online) {
                    processPendingSyncQueueInternal(isAutoTriggered = true)
                    val profile = _currentUserProfile.value
                    if (profile != null && profile.isActive) {
                        try {
                            val remoteDocs = rbacRepository.fetchSharedAncRecordsOnce(profile.centreId)
                            applyRemoteSharedRecords(remoteDocs)
                            cloudRecordsPulled = remoteDocs.size
                        } catch (e: Exception) {
                            Log.w(TAG, "Manual sync cloud records pull warning: ${e.message}")
                        }
                        try {
                            val remoteProofs = proofSyncManager.fetchSharedProofsOnce(profile.centreId)
                            withContext(Dispatchers.IO) {
                                val localProofMap = repository.getAllProofsSnapshot().associateBy { it.proofId }
                                val pendingIds = proofSyncManager.pendingProofIds.value
                                for (doc in remoteProofs) {
                                    if (doc.proofId in pendingIds) continue
                                    val mat = proofSyncManager.materializeRemoteProofLocally(doc, localProofMap[doc.proofId])
                                        ?: continue
                                    repository.saveProofRecord(mat)
                                    cloudProofsPulled++
                                }
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "Manual sync cloud proofs pull warning: ${e.message}")
                        }
                    }
                }
                val res = withContext(Dispatchers.IO) {
                    repository.syncFromGoogleSheet(targetUrl, isOnline = online)
                }
                val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                if (res.isOfflineBlocked) {
                    _lastSyncTime.value = "ઓફલાઇન (Queue)"
                    showToast(res.messageGu, isError = true)
                } else {
                    _lastSyncTime.value = "Live: $nowStr (${res.recordsCount})"
                    val cloudNote = if (cloudRecordsPulled > 0 || cloudProofsPulled > 0) {
                        " • Cloud: $cloudRecordsPulled રેકોર્ડ, $cloudProofsPulled પ્રૂફ ફોટા"
                    } else ""
                    showToast("${res.messageGu}$cloudNote", isError = false)
                }
            } catch (e: Exception) {
                showToast("સિંક કરવામાં મુશ્કેલી: ${e.localizedMessage}", isError = true)
            } finally {
                _isSyncing.value = false
            }
        }
    }

    fun importRawCsv(rawText: String) {
        viewModelScope.launch {
            val parsed = withContext(Dispatchers.IO) {
                val records = InitialRecordsData.parseCsvOrTsvToRecords(rawText)
                if (records.isNotEmpty()) {
                    repository.replaceAllRecords(records)
                }
                records
            }
            if (parsed.isEmpty()) {
                showToast("માન્ય ડેટા મળ્યો નથી. કૃપા કરીને CSV/TSV ચકાસો.", isError = true)
                return@launch
            }
            _showImportModal.value = false
            showToast("${parsed.size} સગર્ભા બહેનોના રેકોર્ડ સફળતાપૂર્વક ઈમ્પોર્ટ થયા!")
        }
    }

    fun importCsvFromUri(uri: Uri) {
        viewModelScope.launch {
            val appCtx = getApplication<Application>().applicationContext
            val rawText = withContext(Dispatchers.IO) {
                try {
                    appCtx.contentResolver.openInputStream(uri)
                        ?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        .orEmpty()
                } catch (_: Exception) {
                    ""
                }
            }
            if (rawText.isNotBlank()) {
                startGuidedImportFromCsvText(
                    rawText = rawText,
                    sourceLabel = "Selected CSV File",
                    sourceType = ImportSourceType.CSV_FILE
                )
            } else {
                showToast("CSV ફાઈલ વાંચવામાં નિષ્ફળ. કૃપા કરીને માન્ય ફાઈલ પસંદ કરો.", isError = true)
            }
        }
    }

    /**
     * Step 1: Launch Import Mode Selection Dialog for CSV file or pasted CSV/TSV text.
     */
    fun startGuidedImportFromCsvText(
        rawText: String,
        sourceLabel: String,
        sourceType: ImportSourceType = ImportSourceType.CSV_FILE
    ) {
        if (rawText.isBlank()) {
            showToast("ખાલી CSV/TSV ડેટા. કૃપા કરીને માન્ય ફાઈલ અથવા હરોળો પસંદ કરો.", isError = true)
            return
        }
        _showImportModal.value = false
        _smartImportState.value = SmartImportUiState(
            step = ImportWizardStep.MODE_SELECT,
            sourceType = sourceType,
            sourceLabel = sourceLabel.ifBlank { sourceType.label },
            pendingRawText = rawText,
            pendingSheetUrl = "",
            selectedMode = ImportMode.MERGE,
            replaceConfirmed = false,
            backupCsvSavedLocation = null
        )
    }

    /**
     * Step 1: Launch Import Mode Selection Dialog for a Google Sheet link/ID.
     */
    fun startGuidedImportFromGoogleSheet(sheetUrlOrId: String) {
        val targetUrl = sheetUrlOrId.trim().ifBlank { _connectedSheetUrl.value.ifBlank { InitialRecordsData.DEFAULT_GOOGLE_SHEET_URL } }
        _showImportModal.value = false
        _smartImportState.value = SmartImportUiState(
            step = ImportWizardStep.MODE_SELECT,
            sourceType = ImportSourceType.GOOGLE_SHEET,
            sourceLabel = if (targetUrl.length > 52) "${targetUrl.take(49)}..." else targetUrl,
            pendingRawText = "",
            pendingSheetUrl = targetUrl,
            selectedMode = ImportMode.MERGE,
            replaceConfirmed = false,
            backupCsvSavedLocation = null
        )
    }

    fun selectImportMode(mode: ImportMode) {
        val isAdmin = _currentUserProfile.value?.role != UserRole.ANM
        if (mode == ImportMode.REPLACE && !isAdmin) {
            showToast("Only CHO (Admin) can replace all existing register data.", isError = true)
            return
        }
        _smartImportState.value = _smartImportState.value.copy(
            selectedMode = mode,
            replaceConfirmed = if (mode == ImportMode.MERGE) false else _smartImportState.value.replaceConfirmed
        )
    }

    fun toggleReplaceConfirm(checked: Boolean) {
        _smartImportState.value = _smartImportState.value.copy(replaceConfirmed = checked)
    }

    fun backToImportModeSelect() {
        _smartImportState.value = _smartImportState.value.copy(
            step = ImportWizardStep.MODE_SELECT,
            errorMessage = null
        )
    }

    fun dismissSmartImportWizard() {
        val wasSummary = _smartImportState.value.step == ImportWizardStep.SUMMARY
        _smartImportState.value = SmartImportUiState()
        if (wasSummary) {
            val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
            _lastSyncTime.value = "Updated: $nowStr (${activeAncRecords.value.size})"
        }
    }

    /**
     * 1-click safety backup CSV saved directly into Downloads before Replace import.
     */
    fun downloadPreImportBackupCsv() {
        if (_smartImportState.value.isBackingUpCsv) return
        viewModelScope.launch {
            _smartImportState.value = _smartImportState.value.copy(isBackingUpCsv = true)
            val appCtx = getApplication<Application>().applicationContext
            val savedPath = withContext(Dispatchers.IO) {
                try {
                    val snapshot = calculatedRecords.value
                    val csvData = InitialRecordsData.exportRecordsToCsv(snapshot)
                    val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                    val name = InbuiltReportGenerator.saveCsvDirectlyToDevice(
                        appCtx,
                        "ANC_Backup_Before_Import_$stamp",
                        csvData
                    )
                    "Downloads/$name"
                } catch (e: Exception) {
                    Log.w(TAG, "Backup CSV failed: ${e.message}")
                    null
                }
            }
            _smartImportState.value = _smartImportState.value.copy(
                isBackingUpCsv = false,
                backupCsvSavedLocation = savedPath
            )
            if (savedPath != null) {
                showToast("Backup CSV saved: $savedPath")
            } else {
                showToast("Failed to save backup CSV. Please try again.", isError = true)
            }
        }
    }

    /**
     * Step 2: Fetch (if Google Sheet) + parse incoming CSV/Sheet + build NEW / UPDATE / SKIPPED preview
     * WITHOUT writing anything to Room or Firestore yet.
     */
    fun proceedFromModeToPreview() {
        val current = _smartImportState.value
        val isAdmin = _currentUserProfile.value?.role != UserRole.ANM
        if (current.selectedMode == ImportMode.REPLACE) {
            if (!isAdmin) {
                showToast("Only CHO (Admin) can replace all existing register data.", isError = true)
                return
            }
            if (!current.replaceConfirmed) {
                showToast("Please tick the confirmation checkbox before proceeding.", isError = true)
                return
            }
        }

        viewModelScope.launch {
            _smartImportState.value = current.copy(
                step = ImportWizardStep.FETCHING_PREVIEW,
                fetchingMessage = if (current.sourceType == ImportSourceType.GOOGLE_SHEET) {
                    "Connecting to Google Sheet & fetching rows..."
                } else {
                    "Parsing file & matching existing ANC IDs..."
                },
                errorMessage = null
            )

            try {
                var rawText = current.pendingRawText
                var resolvedLabel = current.sourceLabel
                var isLiveFetch = true

                if (current.sourceType == ImportSourceType.GOOGLE_SHEET) {
                    val online = refreshNetworkStatus()
                    if (!online) {
                        _smartImportState.value = _smartImportState.value.copy(
                            step = ImportWizardStep.ERROR,
                            errorMessage = "No internet connection. Please connect to fetch the Google Sheet or upload a CSV file."
                        )
                        return@launch
                    }
                    val fetched = repository.fetchRawCsvFromGoogleSheet(current.pendingSheetUrl)
                    if (fetched != null) {
                        rawText = fetched.first
                        resolvedLabel = fetched.second
                        isLiveFetch = true
                    } else {
                        _smartImportState.value = _smartImportState.value.copy(
                            step = ImportWizardStep.ERROR,
                            errorMessage = "Could not download CSV from that Google Sheet link. Ensure the sheet is shared as 'Anyone with the link can view' and retry."
                        )
                        return@launch
                    }
                }

                val plan: ImportPreviewPlan = withContext(Dispatchers.Default) {
                    val candidates = SmartImportEngine.parseRawTextToCandidates(rawText)
                    val existing = repository.getAllRecordsSnapshot()
                    SmartImportEngine.buildPreviewPlan(
                        candidates = candidates,
                        existingRecords = existing,
                        mode = current.selectedMode,
                        sourceLabel = resolvedLabel,
                        sourceType = current.sourceType,
                        isLiveNetworkFetch = isLiveFetch
                    )
                }

                if (plan.totalRowsDetected == 0) {
                    _smartImportState.value = _smartImportState.value.copy(
                        step = ImportWizardStep.ERROR,
                        errorMessage = "No data rows were detected in this file or Google Sheet. Please verify the CSV format."
                    )
                    return@launch
                }

                _smartImportState.value = _smartImportState.value.copy(
                    step = ImportWizardStep.PREVIEW,
                    pendingRawText = rawText,
                    sourceLabel = resolvedLabel,
                    previewPlan = plan,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _smartImportState.value = _smartImportState.value.copy(
                    step = ImportWizardStep.ERROR,
                    errorMessage = "Preview failed: ${e.localizedMessage ?: "Unknown error"}"
                )
            }
        }
    }

    /**
     * Step 3 -> Step 4: Commits previewed rows in small 25-row batches with live 0%..100% progress,
     * preserves Undo snapshot, queues records for Firestore sync, and displays the final summary.
     */
    fun confirmGuidedImport() {
        val current = _smartImportState.value
        val plan = current.previewPlan ?: return
        val actionable = plan.actionableRows
        if (actionable.isEmpty()) {
            showToast("No valid rows available to import.", isError = true)
            return
        }

        val profile = _currentUserProfile.value
        val isAdmin = profile?.role != UserRole.ANM
        if (plan.mode == ImportMode.REPLACE && !isAdmin) {
            showToast("Only CHO (Admin) can replace all existing register data.", isError = true)
            return
        }

        viewModelScope.launch {
            val total = actionable.size
            var processed = 0
            var added = 0
            var updated = 0
            var errors = 0
            val nowTs = System.currentTimeMillis()
            val syncSourceLabel = if (profile?.role == UserRole.ADMIN) "shared_admin" else "local_edited"

            _smartImportState.value = current.copy(
                step = ImportWizardStep.PROGRESS,
                progress = ImportProgressState(
                    stepIndex = 0,
                    stepText = "Parsing file...",
                    percent = 0.05f,
                    processed = 0,
                    total = total,
                    added = 0,
                    updated = 0,
                    errors = 0
                )
            )
            delay(180)

            try {
                // Save undo snapshot of entire register before modifying a single row
                val preSnapshot = withContext(Dispatchers.IO) {
                    repository.getAllRecordsSnapshot()
                }
                lastImportUndoSnapshot = preSnapshot

                _smartImportState.value = _smartImportState.value.copy(
                    progress = ImportProgressState(
                        stepIndex = 1,
                        stepText = "Matching existing ANC IDs...",
                        percent = 0.15f,
                        processed = 0,
                        total = total
                    )
                )
                delay(180)

                val keptIds = mutableListOf<String>()
                val recordsForCloud = mutableListOf<Pair<PregnantWomanRecord, SyncMutationAction>>()
                val batches = actionable.chunked(25)

                for ((batchIdx, batch) in batches.withIndex()) {
                    val toUpsert = mutableListOf<PregnantWomanRecord>()
                    var batchAdded = 0
                    var batchUpdated = 0
                    var batchErrors = 0

                    for (row in batch) {
                        val baseRecord = row.finalRecord
                        if (baseRecord == null) {
                            batchErrors++
                            continue
                        }
                        try {
                            val stamped = baseRecord.copy(
                                isPendingSync = true,
                                localUpdatedAt = nowTs + processed,
                                syncSource = syncSourceLabel
                            )
                            toUpsert.add(stamped)
                            keptIds.add(stamped.id)
                            val action = if (row.status == PreviewRowStatus.NEW) {
                                batchAdded++
                                SyncMutationAction.CREATE
                            } else {
                                batchUpdated++
                                SyncMutationAction.UPDATE
                            }
                            recordsForCloud.add(stamped to action)
                        } catch (_: Exception) {
                            batchErrors++
                        }
                    }

                    withContext(Dispatchers.IO) {
                        repository.upsertBatch(toUpsert)
                    }

                    processed += batch.size
                    added += batchAdded
                    updated += batchUpdated
                    errors += batchErrors

                    // Map saving progress from 18% -> 82% smoothly across batches
                    val saveFraction = 0.18f + (0.64f * ((batchIdx + 1).toFloat() / batches.size.coerceAtLeast(1)))
                    _smartImportState.value = _smartImportState.value.copy(
                        progress = ImportProgressState(
                            stepIndex = 2,
                            stepText = "Saving to local database... ($processed / $total)",
                            percent = saveFraction.coerceIn(0f, 0.85f),
                            processed = processed,
                            total = total,
                            added = added,
                            updated = updated,
                            errors = errors
                        )
                    )
                    yield()
                    delay(80)
                }

                // In REPLACE mode, safely remove old records that do not have protected proof photos
                if (plan.mode == ImportMode.REPLACE && keptIds.isNotEmpty()) {
                    withContext(Dispatchers.IO) {
                        repository.deleteObsoleteWithoutProofs(keptIds)
                    }
                }

                if (plan.sourceType == ImportSourceType.GOOGLE_SHEET && current.pendingSheetUrl.isNotBlank()) {
                    _connectedSheetUrl.value = current.pendingSheetUrl
                    withContext(Dispatchers.IO) {
                        repository.saveActiveGoogleSheetUrl(current.pendingSheetUrl)
                    }
                }

                // Step 3: Enqueue & sync to Firebase
                _smartImportState.value = _smartImportState.value.copy(
                    progress = ImportProgressState(
                        stepIndex = 3,
                        stepText = "Syncing to Firebase...",
                        percent = 0.90f,
                        processed = total,
                        total = total,
                        added = added,
                        updated = updated,
                        errors = errors
                    )
                )

                val online = refreshNetworkStatus()
                val cloudStatus = withContext(Dispatchers.IO) {
                    var enqueuedCount = 0
                    for ((rec, action) in recordsForCloud) {
                        val desc = if (action == SyncMutationAction.CREATE) "Imported" else "Updated via import"
                        syncQueueManager.enqueueMutation(
                            recordId = rec.id,
                            action = action,
                            record = rec,
                            timestamp = rec.localUpdatedAt,
                            changeSummary = "$desc (${plan.sourceLabel})"
                        )
                        enqueuedCount++
                    }
                    enqueuedCount
                }

                val cloudText = if (online && profile != null && profile.isActive) {
                    processPendingSyncQueueInternal(isAutoTriggered = true)
                    "Synced $cloudStatus changes to Firebase"
                } else if (online) {
                    "Saved locally • Sign in to sync with Firebase"
                } else {
                    "Offline • $cloudStatus changes queued for auto-sync"
                }

                val finalTotalInDb = withContext(Dispatchers.IO) {
                    repository.getAllRecordsSnapshot().size
                }
                val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
                _lastSyncTime.value = "Imported: $nowStr ($finalTotalInDb)"

                _smartImportState.value = _smartImportState.value.copy(
                    step = ImportWizardStep.SUMMARY,
                    progress = ImportProgressState(
                        stepIndex = 3,
                        stepText = "Complete!",
                        percent = 1f,
                        processed = total,
                        total = total,
                        added = added,
                        updated = updated,
                        errors = errors
                    ),
                    summary = ImportSummaryResult(
                        mode = plan.mode,
                        sourceLabel = plan.sourceLabel,
                        added = added,
                        updated = updated,
                        skipped = plan.skippedCount,
                        errors = errors,
                        totalInRegister = finalTotalInDb,
                        cloudSyncStatusText = cloudText,
                        canUndo = lastImportUndoSnapshot != null
                    )
                )
            } catch (e: Exception) {
                _smartImportState.value = _smartImportState.value.copy(
                    step = ImportWizardStep.ERROR,
                    errorMessage = "Import failed: ${e.localizedMessage ?: "Unexpected error"}"
                )
            }
        }
    }

    /**
     * 1-click Undo Safety: Restores the exact pre-import Room snapshot captured before the import ran.
     */
    fun undoLastImport() {
        val snapshot = lastImportUndoSnapshot ?: return
        viewModelScope.launch {
            _smartImportState.value = _smartImportState.value.copy(isUndoing = true)
            withContext(Dispatchers.IO) {
                repository.restoreRecordsSnapshot(snapshot)
            }
            lastImportUndoSnapshot = null
            val restoredCount = snapshot.size
            val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
            _lastSyncTime.value = "Restored: $nowStr ($restoredCount)"
            _smartImportState.value = SmartImportUiState()
            showToast("Undo complete! Restored $restoredCount previous records.")
        }
    }

    fun resetToDefaultRecords() {
        viewModelScope.launch {
            val count = withContext(Dispatchers.IO) {
                repository.resetToMorjadiDefault()
            }
            _lastSyncTime.value = "ડિફોલ્ટ સેમ્પલ ($count)"
            _showImportModal.value = false
            showToast("મૂળ $count સેમ્પલ રેકોર્ડ્સ પુનઃસ્થાપિત થયા!")
        }
    }

    fun clearAllVillageData() {
        val profile = _currentUserProfile.value
        if (profile != null && profile.role != UserRole.ADMIN) {
            showToast("માત્ર CHO (Admin) ગામનો ડેટા સાફ કરી શકે છે.", isError = true)
            return
        }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.clearAllVillageData()
            }
            _selectedWomanId.value = null
            _showImportModal.value = false
            _lastSyncTime.value = "ડેટા સાફ (Field Ready)"
            showToast("🗑️ ગામનો તમામ સેમ્પલ ડેટા સાફ કરવામાં આવ્યો છે! (પ્રૂફ વોલ્ટ સુરક્ષિત છે)")
        }
    }

    fun saveProofFromUri(
        ancId: String,
        sourceUri: Uri,
        visitTag: String,
        caption: String,
        extractedAiSummary: String = "",
        onSaved: ((AncProofEntity, Bitmap) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val appCtx = getApplication<Application>().applicationContext
            val online = refreshNetworkStatus()
            val motherName = calculatedRecords.value.find { it.id == ancId }?.name.orEmpty().ifBlank { ancId }
            val savedPair = withContext(Dispatchers.IO) {
                val fileAndBitmap = AncProofStorageManager.saveImageUriToPermanentVault(appCtx, ancId, sourceUri)
                    ?: return@withContext null
                val (file, bitmap) = fileAndBitmap
                val proof = AncProofEntity(
                    proofId = "prf_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}",
                    ancId = ancId,
                    visitTag = visitTag,
                    filePath = file.absolutePath,
                    caption = caption.ifBlank { visitTag },
                    capturedTimestamp = System.currentTimeMillis(),
                    extractedAiSummary = extractedAiSummary
                )
                repository.saveProofRecord(proof)
                proofSyncManager.enqueueUpload(proof, motherName)
                proof to bitmap
            }
            if (savedPair != null) {
                onSaved?.invoke(savedPair.first, savedPair.second)
                if (online) {
                    showToast("✓ પ્રૂફ ફોટો સેવ થયો (${savedPair.first.visitTag}) • Cloud માં અપલોડ થઈ રહ્યો છે...")
                    viewModelScope.launch {
                        val res = proofSyncManager.processQueue(isNetworkOnline = { refreshNetworkStatus() })
                        if (res.syncedCount > 0) {
                            showToast("✓ પ્રૂફ ફોટો (${savedPair.first.visitTag}) Cloud માં સિંક થયો!")
                        } else if (res.failedCount > 0) {
                            showToast("પ્રૂફ લોકલ સેવ થયો, Cloud અપલોડ બાકી: ${res.firstError ?: "નેટવર્ક ચકાસો"}", isError = true)
                        }
                    }
                } else {
                    showToast("ઓફલાઇન: પ્રૂફ ફોટો સેવ થયો • ઓનલાઇન થતા Cloud માં સિંક થશે")
                }
            } else {
                showToast("ફોટો લોડ કરવામાં ક્ષતિ. કૃપા કરીને ફરી પ્રયાસ કરો.", isError = true)
            }
        }
    }

    fun saveProofFromBitmap(
        ancId: String,
        bitmap: Bitmap,
        visitTag: String,
        caption: String,
        extractedAiSummary: String = "",
        onSaved: ((AncProofEntity) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val appCtx = getApplication<Application>().applicationContext
            val online = refreshNetworkStatus()
            val motherName = calculatedRecords.value.find { it.id == ancId }?.name.orEmpty().ifBlank { ancId }
            val proof = withContext(Dispatchers.IO) {
                val (file, _) = AncProofStorageManager.saveBitmapToPermanentVault(appCtx, ancId, bitmap)
                val entity = AncProofEntity(
                    proofId = "prf_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}",
                    ancId = ancId,
                    visitTag = visitTag,
                    filePath = file.absolutePath,
                    caption = caption.ifBlank { visitTag },
                    capturedTimestamp = System.currentTimeMillis(),
                    extractedAiSummary = extractedAiSummary
                )
                repository.saveProofRecord(entity)
                proofSyncManager.enqueueUpload(entity, motherName)
                entity
            }
            onSaved?.invoke(proof)
            if (online) {
                showToast("✓ પ્રૂફ ફોટો સેવ થયો (${proof.visitTag}) • Cloud માં અપલોડ થઈ રહ્યો છે...")
                viewModelScope.launch {
                    val res = proofSyncManager.processQueue(isNetworkOnline = { refreshNetworkStatus() })
                    if (res.syncedCount > 0) {
                        showToast("✓ પ્રૂફ ફોટો (${proof.visitTag}) Cloud માં સિંક થયો!")
                    } else if (res.failedCount > 0) {
                        showToast("પ્રૂફ લોકલ સેવ થયો, Cloud અપલોડ બાકી: ${res.firstError ?: "નેટવર્ક ચકાસો"}", isError = true)
                    }
                }
            } else {
                showToast("ઓફલાઇન: પ્રૂફ ફોટો સેવ થયો • ઓનલાઇન થતા Cloud માં સિંક થશે")
            }
        }
    }

    fun updateProofAiSummaryAndCaption(proof: AncProofEntity, newCaption: String, aiSummary: String) {
        viewModelScope.launch {
            val updated = proof.copy(
                caption = newCaption.ifBlank { proof.caption },
                extractedAiSummary = aiSummary
            )
            withContext(Dispatchers.IO) {
                repository.saveProofRecord(updated)
                proofSyncManager.enqueueMetaUpdate(updated)
            }
            if (refreshNetworkStatus()) {
                proofSyncManager.processQueue(isNetworkOnline = { refreshNetworkStatus() })
            }
        }
    }

    fun deleteProofPermanently(proof: AncProofEntity) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                AncProofStorageManager.deleteProofFileFromVault(proof)
                repository.deleteProofRecordById(proof.proofId)
                proofSyncManager.enqueueDelete(proof)
            }
            if (refreshNetworkStatus()) {
                proofSyncManager.processQueue(isNetworkOnline = { refreshNetworkStatus() })
            }
            showToast("🗑️ પ્રૂફ દસ્તાવેજ (${proof.visitTag}) વોલ્ટ અને Cloud માંથી દૂર કરવામાં આવ્યો.")
        }
    }

    fun exportFullBackupZipWithProofs(onExported: ((ZipBackupSaveResult) -> Unit)? = null) {
        viewModelScope.launch {
            val appCtx = getApplication<Application>().applicationContext
            val result = withContext(Dispatchers.IO) {
                val allProofItems = repository.getAllProofsSnapshot()
                AncProofStorageManager.exportFullVaultBackupZip(
                    context = appCtx,
                    calculatedRecords = calculatedRecords.value,
                    allProofs = allProofItems
                )
            }
            onExported?.invoke(result)
            showToast("✓ સંપૂર્ણ બેકઅપ ZIP (${result.recordsCount} સગર્ભા + ${result.proofsCount} પ્રૂફ ફોટા) સેવ થયું: ${result.displayPath}")
        }
    }

    fun importFullBackupZipWithProofs(zipUri: Uri) {
        viewModelScope.launch {
            val appCtx = getApplication<Application>().applicationContext
            try {
                val res = withContext(Dispatchers.IO) {
                    val parsed = AncProofStorageManager.importFullVaultBackupZip(appCtx, zipUri)
                    if (parsed.records.isNotEmpty()) {
                        repository.replaceAllRecords(parsed.records)
                    }
                    if (parsed.proofs.isNotEmpty()) {
                        repository.saveAllProofRecords(parsed.proofs)
                        for (p in parsed.proofs) {
                            proofSyncManager.enqueueUpload(p, p.ancId)
                        }
                    }
                    parsed
                }
                if (res.records.isEmpty() && res.proofs.isEmpty()) {
                    showToast("ZIP બેકઅપમાં માન્ય ડેટા મળ્યો નથી. કૃપા કરીને ANC Shield Vault ZIP પસંદ કરો.", isError = true)
                } else {
                    _showImportModal.value = false
                    if (refreshNetworkStatus()) {
                        processPendingSyncQueue(isAutoTriggered = true)
                    }
                    showToast("✓ ZIP રિસ્ટોર પૂર્ણ: ${res.records.size} સગર્ભા રેકોર્ડ્સ અને ${res.proofs.size} પ્રૂફ ફોટા પુનઃસ્થાપિત થયા!")
                }
            } catch (e: Exception) {
                showToast("ZIP રિસ્ટોર કરવામાં ક્ષતિ: ${e.localizedMessage}", isError = true)
            }
        }
    }

    fun selectPersona(persona: ChatPersona) {
        _selectedPersona.value = persona
        _selectedAiModel.value = "offline-kb"
    }

    fun selectAiModel(modelName: String) {
        _selectedAiModel.value = modelName
    }

    fun clearChatHistory() {
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome-${System.currentTimeMillis()}",
                role = "model",
                content = "ચેટ હિસ્ટ્રી સાફ કરવામાં આવી છે. આપ **${_selectedPersona.value.titleGu}** (100% Offline KB) સાથે નવો પ્રશ્ન પૂછી શકો છો અથવા **\"લાઈવ રજીસ્ટર\"** બટન દબાવી શકો છો!",
                timestamp = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
                modelUsed = "Offline KB"
            )
        )
    }

    fun queryLiveRegisterSummary() {
        if (_isAiGenerating.value) return
        val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val userMsg = ChatMessage(
            id = "u-${System.currentTimeMillis()}",
            role = "user",
            content = "લાઈવ રજીસ્ટર ડેટા: HRP માતાઓ, ગંભીર એનિમિયા કેસો અને બાકી Td રસીકરણની તાજી સ્થિતિ બતાવો.",
            timestamp = nowStr,
            modelUsed = "Offline KB"
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isAiGenerating.value = true

        viewModelScope.launch {
            try {
                val report = withContext(Dispatchers.Default) {
                    OfflineClinicalAssistant.buildLiveRegisterReport(
                        records = calculatedRecords.value,
                        metrics = mhMetrics.value,
                        vaccineMetrics = vaccineMetrics.value,
                        vaccineProfiles = vaccineProfiles.value,
                        includeReferralPlan = true
                    )
                }
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = "m-${System.currentTimeMillis()}",
                    role = "model",
                    content = report,
                    timestamp = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
                    modelUsed = "Live Register DB"
                )
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun askGeminiAboutWoman(woman: CalculatedWomanData) {
        _showGeminiChatModal.value = true
        val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val userMsg = ChatMessage(
            id = "u-${System.currentTimeMillis()}",
            role = "user",
            content = "${woman.name} (${woman.id}, ${woman.gestationalAgeText}, EDD ${woman.edd}) માટે ક્લિનિકલ ફોલો-અપ માર્ગદર્શન આપો.",
            timestamp = nowStr,
            modelUsed = "Offline KB"
        )
        _chatMessages.value = _chatMessages.value + userMsg
        _isAiGenerating.value = true

        viewModelScope.launch {
            try {
                val appCtx = getApplication<Application>().applicationContext
                val vacProfile = vaccineProfiles.value.firstOrNull { it.record.id == woman.id }
                val briefing = withContext(Dispatchers.Default) {
                    OfflineClinicalAssistant.buildWomanSpecificBriefing(
                        context = appCtx,
                        woman = woman,
                        vaccineProfile = vacProfile
                    )
                }
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = "m-${System.currentTimeMillis()}",
                    role = "model",
                    content = briefing,
                    timestamp = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
                    modelUsed = "Offline KB"
                )
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun sendChatMessage(userPrompt: String) {
        val trimmed = userPrompt.trim()
        if (trimmed.isEmpty() || _isAiGenerating.value) return

        val activePersona = _selectedPersona.value
        val previousMessages = _chatMessages.value

        val nowStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
        val userMsg = ChatMessage(
            id = "u-${System.currentTimeMillis()}",
            role = "user",
            content = trimmed,
            timestamp = nowStr,
            modelUsed = "Offline KB"
        )
        _chatMessages.value = previousMessages + userMsg
        _isAiGenerating.value = true

        viewModelScope.launch {
            try {
                val appCtx = getApplication<Application>().applicationContext
                val replyText = withContext(Dispatchers.Default) {
                    OfflineClinicalAssistant.answer(
                        context = appCtx,
                        query = trimmed,
                        personaId = activePersona.id,
                        records = calculatedRecords.value,
                        metrics = mhMetrics.value,
                        vaccineMetrics = vaccineMetrics.value,
                        vaccineProfiles = vaccineProfiles.value
                    )
                }
                delay(80L)
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = "m-${System.currentTimeMillis()}",
                    role = "model",
                    content = replyText,
                    timestamp = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
                    modelUsed = "Offline KB"
                )
            } catch (e: Exception) {
                Log.w(TAG, "Offline clinical KB lookup error: ${e.message}")
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = "err-${System.currentTimeMillis()}",
                    role = "model",
                    content = "માફ કરશો, સ્થાનિક નોલેજ બેઝમાંથી જવાબ મેળવવામાં મુશ્કેલી થઈ. કૃપા કરીને ફરી પ્રયાસ કરો.",
                    timestamp = SimpleDateFormat("hh:mm a", Locale.US).format(Date()),
                    modelUsed = "Offline KB",
                    isError = true
                )
            } finally {
                _isAiGenerating.value = false
            }
        }
    }
}
