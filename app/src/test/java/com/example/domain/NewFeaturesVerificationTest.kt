package com.gp.ancshield.domain

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.gp.ancshield.data.AncProofEntity
import com.gp.ancshield.data.InitialRecordsData
import com.gp.ancshield.data.PregnantWomanRecord
import com.gp.ancshield.ui.components.VillageAshaFilterHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NewFeaturesVerificationTest {

    @Test
    fun `pdf header config defaults fallbacks and subtitle formatting`() {
        val defaultCfg = PdfHeaderConfig()
        assertEquals(PdfHeaderConfig.DEFAULT_SUB_CENTRE_NAME, defaultCfg.safeSubCentreName)
        assertEquals(PdfHeaderConfig.DEFAULT_CHO_NAME, defaultCfg.safeChoName)
        assertTrue(defaultCfg.subtitleLine().contains("Ayushman Arogya Mandir"))
        assertFalse(defaultCfg.subtitleLine().contains("Morjadi", ignoreCase = true))
        assertFalse(defaultCfg.subtitleLine().contains("ANM/FHW:"))

        val blankCfg = PdfHeaderConfig(subCentreName = "  ", choName = "", reportMonthYear = " ")
        assertEquals(PdfHeaderConfig.DEFAULT_SUB_CENTRE_NAME, blankCfg.safeSubCentreName)
        assertEquals(PdfHeaderConfig.DEFAULT_CHO_NAME, blankCfg.safeChoName)
        assertTrue(blankCfg.safeReportMonthYear.isNotBlank())

        val withAnm = PdfHeaderConfig(
            subCentreName = "Sub-Centre Morjadi • PHC Sagai",
            choName = "Gaurang Prajapati",
            anmName = "Rekhaben Patel",
            reportMonthYear = "December 2026",
            showAnmName = true
        )
        assertTrue(withAnm.subtitleLine().contains("ANM/FHW: Rekhaben Patel"))
        assertTrue(withAnm.subtitleLine().contains("December 2026"))

        val anmHidden = withAnm.copy(showAnmName = false)
        assertFalse(anmHidden.subtitleLine().contains("ANM/FHW:"))
    }

    @Test
    fun `pdf header month shift crosses year boundaries cleanly`() {
        assertEquals("January 2027", PdfHeaderConfig.shiftMonthYear("December 2026", 1))
        assertEquals("November 2026", PdfHeaderConfig.shiftMonthYear("December 2026", -1))
        assertEquals("December 2025", PdfHeaderConfig.shiftMonthYear("January 2026", -1))
    }

    @Test
    fun `pdf header config store persists edits in shared preferences`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val edited = PdfHeaderConfig(
            subCentreName = "Sub-Centre Ghanpipar • PHC Sagai",
            choName = "Dr. A. Mehta",
            anmName = "Sunitaben Vasava",
            showAnmName = false,
            showFilterTag = false,
            showPrintDateAndSignature = true
        )
        PdfHeaderConfigStore.save(context, edited)

        val reloaded = PdfHeaderConfigStore.load(context)
        assertEquals("Sub-Centre Ghanpipar • PHC Sagai", reloaded.subCentreName)
        assertEquals("Dr. A. Mehta", reloaded.choName)
        assertEquals("Sunitaben Vasava", reloaded.anmName)
        assertFalse(reloaded.showAnmName)
        assertFalse(reloaded.showFilterTag)
        assertTrue(reloaded.showPrintDateAndSignature)
    }

    @Test
    fun `proof storage manager downscales to max 1024px and deletes cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(AncProofStorageManager.SUPPORTED_PROOF_TAGS.contains("Hb Lab Report"))
        assertTrue(AncProofStorageManager.SUPPORTED_PROOF_TAGS.contains("USG Report"))
        assertTrue(AncProofStorageManager.SUPPORTED_PROOF_TAGS.contains("BP Reading"))
        assertTrue(AncProofStorageManager.SUPPORTED_PROOF_TAGS.contains("ANC Visit Proof"))
        assertTrue(AncProofStorageManager.SUPPORTED_PROOF_TAGS.contains("MCP Card"))

        assertEquals("Lab / USG Report", AncProofStorageManager.getProofCategoryGroup("Hb Lab Report"))
        assertEquals("Lab / USG Report", AncProofStorageManager.getProofCategoryGroup("BP Reading"))
        assertEquals("Mamta Card", AncProofStorageManager.getProofCategoryGroup("MCP Card"))

        val large = Bitmap.createBitmap(2400, 1800, Bitmap.Config.ARGB_8888)
        large.eraseColor(Color.rgb(15, 118, 110))
        val (savedFile, scaled) = AncProofStorageManager.saveBitmapToPermanentVault(
            context = context,
            ancId = "TEST_ANC_01",
            sourceBitmap = large
        )
        assertTrue(savedFile.exists())
        assertTrue(scaled.width <= 1024)
        assertTrue(scaled.height <= 1024)
        assertTrue(savedFile.absolutePath.contains("anc_proofs"))
        assertTrue(AncProofStorageManager.getFormattedFileSize(savedFile.absolutePath).isNotBlank())

        val entity = AncProofEntity(
            proofId = "proof_test_1",
            ancId = "TEST_ANC_01",
            filePath = savedFile.absolutePath,
            visitTag = "Hb Lab Report",
            caption = "Hb Lab Test",
            extractedAiSummary = "",
            capturedTimestamp = System.currentTimeMillis()
        )
        assertTrue(AncProofStorageManager.deleteProofFileFromVault(entity))
        assertFalse(File(savedFile.absolutePath).exists())
    }

    @Test
    fun `colorful report html renders editable header fields and honors toggles`() {
        val records = InitialRecordsData.getInitialMorjadiRecords()
            .map { TechoFormulas.calculateRecordDetails(it) }
        val fullHeader = PdfHeaderConfig(
            subCentreName = "Sub-Centre Morjadi • PHC Sagai",
            choName = "Gaurang Prajapati",
            anmName = "Rekhaben Patel",
            reportMonthYear = "December 2026",
            showAnmName = true,
            showFilterTag = true,
            showPrintDateAndSignature = true
        )
        val htmlFull = InbuiltReportGenerator.buildColorfulHtmlForPrint(
            title = "All Mothers (Morjadi)",
            records = records,
            headerConfig = fullHeader
        )
        assertTrue(htmlFull.contains("Sub-Centre Morjadi"))
        assertTrue(htmlFull.contains("Gaurang Prajapati"))
        assertTrue(htmlFull.contains("Rekhaben Patel"))
        assertTrue(htmlFull.contains("December 2026"))
        assertTrue(htmlFull.contains("All Mothers (Morjadi)"))
        assertTrue(htmlFull.contains("CHO Sign (Gaurang Prajapati)"))
        assertTrue(htmlFull.contains("ANM Sign (Rekhaben Patel)"))

        val minimalHeader = fullHeader.copy(
            showAnmName = false,
            showFilterTag = false,
            showPrintDateAndSignature = false
        )
        val htmlMin = InbuiltReportGenerator.buildColorfulHtmlForPrint(
            title = "All Mothers (Morjadi)",
            records = records,
            headerConfig = minimalHeader
        )
        assertFalse(htmlMin.contains("Rekhaben Patel"))
        assertFalse(htmlMin.contains("— All Mothers (Morjadi)"))
        assertFalse(htmlMin.contains("CHO Sign ("))
    }

    @Test
    fun `village and asha filter helper builds dynamic counts and filters accurately`() {
        val r1 = PregnantWomanRecord(
            id = "V1",
            name = "Mother One",
            age = 24,
            lmp = "01/05/2026",
            edd = "05/02/2027",
            mobile = "9876543211",
            sc = "Morjadi",
            notes = "Faliya: Ghanpipar, ASHA: Kavita"
        )
        val r2 = PregnantWomanRecord(
            id = "V2",
            name = "Mother Two",
            age = 26,
            lmp = "01/06/2026",
            edd = "08/03/2027",
            mobile = "9876543212",
            sc = "Morjadi",
            notes = "Faliya: NewFaliya; ASHA: Meena"
        )
        val r3 = PregnantWomanRecord(
            id = "V3",
            name = "Mother Three",
            age = 22,
            lmp = "01/07/2026",
            edd = "07/04/2027",
            mobile = "9876543213",
            sc = "Morjadi",
            notes = ""
        )
        val calc = listOf(r1, r2, r3).map { TechoFormulas.calculateRecordDetails(it) }

        val villageOpts = VillageAshaFilterHelper.buildVillageOptions(calc)
        assertEquals("All Villages", villageOpts.first().label)
        assertEquals(3, villageOpts.first().count)
        assertEquals(1, villageOpts.first { it.label == "Ghanpipar" }.count)
        assertEquals(1, villageOpts.first { it.label == "Morjadi" }.count)
        assertEquals(1, villageOpts.first { it.label == "NewFaliya" }.count)

        val ashaOpts = VillageAshaFilterHelper.buildAshaOptions(calc)
        assertEquals(2, ashaOpts.size)
        assertTrue(VillageAshaFilterHelper.matchesFilters(calc[0], "ghanpipar", "Kavita"))
        assertFalse(VillageAshaFilterHelper.matchesFilters(calc[0], "ghanpipar", "Meena"))
        assertNull(VillageAshaFilterHelper.extractAshaName(calc[2]))
    }

    @Test
    fun `offline sync queue json serializer preserves record fields`() {
        val record = PregnantWomanRecord(
            id = "ANC_99",
            name = "Test Mother",
            age = 25,
            lmp = "01/05/2026",
            edd = "05/02/2027",
            sc = "Morjadi",
            mobile = "9876543210",
            notes = "Faliya: Samarghat"
        )
        val json = OfflineSyncQueueManager.recordToJson(record)
        assertEquals("ANC_99", json.getString("id"))
        assertEquals("Test Mother", json.getString("name"))
        assertEquals("9876543210", json.getString("mobile"))
        assertEquals("Faliya: Samarghat", json.getString("notes"))
    }

    @Test
    fun `first time bootstrap pin 1234 works once then requires change and retires permanently`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("anc_shield_pin_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        // Step 1: Before setup completes, only 1234 passes bootstrap verification
        assertFalse(com.gp.ancshield.ui.screens.PinSecurityManager.isFirstTimePinChangeCompleted(context))
        assertFalse(com.gp.ancshield.ui.screens.PinSecurityManager.verifyFirstTimeBootstrapPin(context, "0000"))
        assertTrue(com.gp.ancshield.ui.screens.PinSecurityManager.verifyFirstTimeBootstrapPin(context, "1234"))

        // Step 2: Compulsory PIN change must reject reusing 1234
        assertFalse(com.gp.ancshield.ui.screens.PinSecurityManager.storePendingOnboardingPin(context, "1234"))
        assertFalse(com.gp.ancshield.ui.screens.PinSecurityManager.isFirstTimePinChangeCompleted(context))

        // Saving a valid custom PIN permanently retires 1234
        assertTrue(com.gp.ancshield.ui.screens.PinSecurityManager.storePendingOnboardingPin(context, "5829"))
        assertTrue(com.gp.ancshield.ui.screens.PinSecurityManager.isFirstTimePinChangeCompleted(context))
        assertFalse(com.gp.ancshield.ui.screens.PinSecurityManager.verifyFirstTimeBootstrapPin(context, "1234"))

        // Step 3: After mandatory Gmail sign-in, pending hashed PIN migrates to Firebase UID and queues sync
        assertTrue(com.gp.ancshield.ui.screens.PinSecurityManager.adoptPendingOnboardingPinForUser(context, "uid_gmail_1"))
        assertFalse(com.gp.ancshield.ui.screens.PinSecurityManager.adoptPendingOnboardingPinForUser(context, "uid_gmail_1"))
        assertTrue(com.gp.ancshield.ui.screens.PinSecurityManager.hasLocalPin(context, "uid_gmail_1"))
        assertTrue(com.gp.ancshield.ui.screens.PinSecurityManager.hasPendingCloudSync(context, "uid_gmail_1"))
        assertTrue(com.gp.ancshield.ui.screens.PinSecurityManager.verifyPin(context, "uid_gmail_1", "5829"))
        assertFalse(com.gp.ancshield.ui.screens.PinSecurityManager.verifyPin(context, "uid_gmail_1", "1234"))
    }

    @Test
    fun `pnc delivery manager encodes delivery details routes anc to pnc edits date and restores anc`() {
        val base = PregnantWomanRecord(
            id = "DEL_01",
            name = "Savita Ben",
            age = 24,
            lmp = "01/03/2026",
            edd = "06/12/2026",
            mobile = "9876543210",
            sc = "Morjadi",
            notes = "Faliya: Morjadi"
        )
        val otherAnc = PregnantWomanRecord(
            id = "ANC_02",
            name = "Meena Ben",
            age = 22,
            lmp = "01/06/2026",
            edd = "08/03/2027",
            mobile = "9876543211",
            sc = "Morjadi"
        )

        assertFalse(PncDeliveryManager.isDelivered(base))
        assertTrue(PncDeliveryManager.isValidDeliveryDate("15/12/2026"))
        assertFalse(PncDeliveryManager.isValidDeliveryDate("99/99/2026"))

        // Record delivery -> automatically leaves active ANC and enters PNC
        val delivered = PncDeliveryManager.applyDeliveryDetails(
            base,
            DeliveryDetails(
                isDelivered = true,
                deliveryDate = "15/12/2026",
                deliveryPlace = "CHC/FRU",
                deliveryType = "LSCS",
                outcome = "Live Birth",
                babyWeightKg = "2.9"
            )
        )
        assertTrue(PncDeliveryManager.isDelivered(delivered))
        assertEquals("Faliya: Morjadi", PncDeliveryManager.stripDeliveryTag(delivered.notes))

        val calcList = listOf(delivered, otherAnc).map { TechoFormulas.calculateRecordDetails(it) }
        val activeAnc = PncDeliveryManager.filterActiveAnc(calcList)
        val pncOnly = PncDeliveryManager.filterDeliveredPnc(calcList)
        assertEquals(listOf("ANC_02"), activeAnc.map { it.id })
        assertEquals(listOf("DEL_01"), pncOnly.map { it.id })

        // Edit delivery date and toggle PNC Day 1 & Day 3 checkpoints
        val editedDate = PncDeliveryManager.applyDeliveryDetails(
            delivered,
            PncDeliveryManager.extractDeliveryDetails(delivered).copy(deliveryDate = "16/12/2026")
        )
        val withDay1 = PncDeliveryManager.togglePncVisitCompleted(editedDate, 1)
        val withDay1And3 = PncDeliveryManager.togglePncVisitCompleted(withDay1, 3)
        val detailsAfter = PncDeliveryManager.extractDeliveryDetails(withDay1And3)
        assertEquals("16/12/2026", detailsAfter.deliveryDate)
        assertEquals("CHC/FRU", detailsAfter.deliveryPlace)
        assertEquals("LSCS", detailsAfter.deliveryType)
        assertEquals("2.9", detailsAfter.babyWeightKg)
        assertEquals(setOf(1, 3), detailsAfter.completedVisitDays)

        val today = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 18, 0, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        assertEquals(2, PncDeliveryManager.daysSinceDelivery("16/12/2026", today))
        val checkpoints = PncDeliveryManager.calculatePncCheckpoints(detailsAfter, today)
        assertEquals(7, checkpoints.size)
        assertTrue(checkpoints.first { it.dayNumber == 1 }.isCompleted)
        assertTrue(checkpoints.first { it.dayNumber == 3 }.isCompleted)
        assertTrue(checkpoints.first { it.dayNumber == 3 }.isDueToday.not())

        // Editing clinical notes preserves existing PNC delivery tag without exposing raw tag
        val cleanedNotes = PncDeliveryManager.stripDeliveryTag(withDay1And3.notes)
        assertEquals("Faliya: Morjadi", cleanedNotes)
        val notesEdited = PncDeliveryManager.applyDeliveryDetails(
            withDay1And3.copy(notes = "Faliya: Morjadi • Postnatal healthy"),
            PncDeliveryManager.extractDeliveryDetails(withDay1And3)
        )
        assertTrue(PncDeliveryManager.isDelivered(notesEdited))
        assertEquals("Faliya: Morjadi • Postnatal healthy", PncDeliveryManager.stripDeliveryTag(notesEdited.notes))
        assertEquals("16/12/2026", PncDeliveryManager.extractDeliveryDetails(notesEdited).deliveryDate)

        // Undo / Move back to ANC restores clean notes and active status
        val restored = PncDeliveryManager.clearDeliveryDetails(notesEdited)
        assertFalse(PncDeliveryManager.isDelivered(restored))
        assertEquals("Faliya: Morjadi • Postnatal healthy", restored.notes)
    }

    @Test
    fun `rbac join code generation normalization and centre id sanitization work accurately`() {
        val generated = JoinCodeUtils.generateJoinCode("MRJ")
        assertTrue(generated.matches(Regex("^MRJ-\\d{3}$")))
        val normalized = JoinCodeUtils.normalize(generated.lowercase())
        assertEquals(6, normalized.length)
        assertTrue(JoinCodeUtils.isValidNormalized(normalized))
        assertEquals(generated, JoinCodeUtils.formatForDisplay(normalized))

        assertEquals("aam_morjadi", JoinCodeUtils.sanitizeCentreId("AAM Morjadi"))
        assertEquals("aam_centre", JoinCodeUtils.sanitizeCentreId(""))
        assertEquals("aam_ghanpipar", JoinCodeUtils.sanitizeCentreId("Ghanpipar"))
        assertEquals("aam_morjadi_482", JoinCodeUtils.sanitizeCentreId("aam_morjadi", "482"))
        assertFalse(JoinCodeUtils.isValidNormalized("AB-1"))
    }

    @Test
    fun `rbac permissions matrix enforces CHO Admin vs ANM Field vs Disabled staff`() {
        val admin = UserProfile(
            uid = "u_admin",
            name = "CHO Gaurang",
            email = "cho@example.com",
            role = UserRole.ADMIN,
            centreId = DEFAULT_CENTRE_ID,
            isActive = true
        )
        val anm = UserProfile(
            uid = "u_anm",
            name = "ANM Meena",
            email = "anm@example.com",
            role = UserRole.ANM,
            centreId = DEFAULT_CENTRE_ID,
            isActive = true
        )
        val disabledAnm = anm.copy(isActive = false)

        val adminPerm = admin.permissions
        assertTrue(adminPerm.isAdmin)
        assertTrue(adminPerm.canAddOrEditAnc)
        assertTrue(adminPerm.canDeleteRecords)
        assertTrue(adminPerm.canClearAllData)
        assertTrue(adminPerm.canVerifyEntries)
        assertTrue(adminPerm.canManageTeam)
        assertEquals("CHO • Admin", adminPerm.roleBadgeLabel)

        val anmPerm = anm.permissions
        assertFalse(anmPerm.isAdmin)
        assertTrue(anmPerm.canAddOrEditAnc)
        assertTrue(anmPerm.canLogVisitsAndProofs)
        assertFalse(anmPerm.canDeleteRecords)
        assertFalse(anmPerm.canClearAllData)
        assertFalse(anmPerm.canVerifyEntries)
        assertFalse(anmPerm.canManageTeam)
        assertEquals("ANM • Field", anmPerm.roleBadgeLabel)

        val disabledPerm = disabledAnm.permissions
        assertFalse(disabledPerm.isActive)
        assertFalse(disabledPerm.canAddOrEditAnc)
        assertFalse(disabledPerm.canDeleteRecords)
        assertEquals("Disabled", disabledPerm.roleBadgeLabel)
    }

    @Test
    fun `offline sync queue json round trip preserves record fields for shared centre sync`() {
        val original = PregnantWomanRecord(
            id = "A_SHARED_01",
            name = "Laxmiben Vasava",
            age = 27,
            lmp = "10/04/2026",
            edd = "17/01/2027",
            sc = "Morjadi",
            phc = "sagai",
            mobile = "9876543210",
            hbLevel = 9.4,
            systolicBp = 118,
            diastolicBp = 76,
            td1 = "12/06/2026",
            notes = "Faliya: Morjadi"
        )
        val jsonStr = OfflineSyncQueueManager.recordToJson(original).toString()
        val parsed = OfflineSyncQueueManager.jsonToRecord(jsonStr)
        assertNotNull(parsed)
        assertEquals("A_SHARED_01", parsed!!.id)
        assertEquals("Laxmiben Vasava", parsed.name)
        assertEquals("9876543210", parsed.mobile)
        assertEquals(9.4, parsed.hbLevel!!, 0.01)
        assertEquals(118, parsed.systolicBp)
        assertEquals("12/06/2026", parsed.td1)
        assertEquals("shared_firestore", parsed.syncSource)
    }

    @Test
    fun `record audit info flags unverified anm edits for admin review only`() {
        val unverifiedAnm = RecordAuditInfo(
            recordId = "R1",
            lastUpdatedBy = "ANM Meena",
            lastUpdatedByRole = UserRole.ANM,
            verifiedByAdmin = false
        )
        val verifiedAnm = unverifiedAnm.copy(verifiedByAdmin = true)
        val unverifiedAdmin = RecordAuditInfo(
            recordId = "R2",
            lastUpdatedBy = "CHO Gaurang",
            lastUpdatedByRole = UserRole.ADMIN,
            verifiedByAdmin = false
        )
        val verifiedAdmin = unverifiedAdmin.copy(verifiedByAdmin = true)

        assertTrue(unverifiedAnm.needsAdminReview)
        assertFalse(verifiedAnm.needsAdminReview)
        assertFalse(unverifiedAdmin.needsAdminReview)
        assertFalse(verifiedAdmin.needsAdminReview)
    }

    @Test
    fun `describe mutation change produces clear activity feed summaries`() {
        val base = PregnantWomanRecord(
            id = "M10",
            name = "ચંદના સુનિલભાઈ વસાવા",
            age = 24,
            lmp = "01/05/2026",
            edd = "05/02/2027",
            mobile = "9876543210",
            sc = "Morjadi",
            td1 = "Not Given",
            techoDate2 = "Not Done",
            hbLevel = 10.2,
            systolicBp = 110,
            diastolicBp = 70
        )

        val td1Updated = base.copy(td1 = "20/12/2026")
        assertEquals(
            "ANM added Td-1 for ચંદના સુનિલભાઈ વસાવા",
            OfflineSyncQueueManager.describeMutationChange(base, td1Updated, SyncMutationAction.UPDATE, UserRole.ANM)
        )

        val hbBpUpdated = base.copy(hbLevel = 9.1, systolicBp = 142, diastolicBp = 92)
        val hbBpSummary = OfflineSyncQueueManager.describeMutationChange(base, hbBpUpdated, SyncMutationAction.UPDATE, UserRole.ANM)
        assertTrue(hbBpSummary.contains("Hb 9.1 g/dL"))
        assertTrue(hbBpSummary.contains("BP 142/92"))

        val anc2Updated = base.copy(techoDate2 = "20/12/2026")
        assertTrue(
            OfflineSyncQueueManager.describeMutationChange(base, anc2Updated, SyncMutationAction.UPDATE, UserRole.ADMIN)
                .contains("CHO added ANC-2 visit")
        )

        val delivered = PncDeliveryManager.applyDeliveryDetails(
            base,
            DeliveryDetails(isDelivered = true, deliveryDate = "20/12/2026")
        )
        assertTrue(
            OfflineSyncQueueManager.describeMutationChange(base, delivered, SyncMutationAction.UPDATE, UserRole.ANM)
                .contains("Delivery (PNC)")
        )

        assertEquals(
            "ANM registered ચંદના સુનિલભાઈ વસાવા",
            OfflineSyncQueueManager.describeMutationChange(null, base, SyncMutationAction.CREATE, UserRole.ANM)
        )
        assertEquals(
            "CHO deleted record for ચંદના સુનિલભાઈ વસાવા",
            OfflineSyncQueueManager.describeMutationChange(base, null, SyncMutationAction.DELETE, UserRole.ADMIN)
        )
    }

    @Test
    fun `google sheet merge never overwrites firestore-synced anm or admin edits`() {
        val staleSheetRecord = PregnantWomanRecord(
            id = "A144085013N",
            name = "હંસાબેન નિતેશ વસાવા",
            age = 26,
            lmp = "21/10/2026",
            edd = "29/07/2027",
            mobile = "9876543210",
            sc = "Morjadi",
            hivDone = "No",
            hbsAgDone = "No",
            sickleDone = "No",
            isPendingSync = false,
            localUpdatedAt = 0L,
            syncSource = "synced"
        )
        val anmSyncedEdit = staleSheetRecord.copy(
            hivDone = "Yes",
            hbsAgDone = "Yes",
            sickleDone = "Yes",
            isPendingSync = false,
            localUpdatedAt = 1_766_000_000_000L,
            syncSource = "shared_anm"
        )
        val merged = com.gp.ancshield.data.MaternalRepository.mergePreservingSharedAndPendingStatic(
            remoteOrBase = listOf(staleSheetRecord),
            protectedLocal = listOf(anmSyncedEdit)
        )
        assertEquals(1, merged.size)
        assertEquals("Yes", merged[0].hivDone)
        assertEquals("Yes", merged[0].hbsAgDone)
        assertEquals("Yes", merged[0].sickleDone)
        assertEquals("shared_anm", merged[0].syncSource)
    }

    @Test
    fun `shouldApplyRemoteSharedRecord applies newer server timestamp even under phone clock skew`() {
        val localWithFutureClock = PregnantWomanRecord(
            id = "A144085013N",
            name = "Test",
            lmp = "21/10/2026",
            edd = "29/07/2027",
            mobile = "9876543210",
            localUpdatedAt = 2_000_000_000_000L, // skew ahead
            syncSource = "shared_admin"
        )
        // Remote server timestamp is newer than lastAppliedServerTs -> MUST apply even though clientUpdatedAt < localUpdatedAt
        assertTrue(
            OfflineSyncQueueManager.shouldApplyRemoteSharedRecord(
                existingLocal = localWithFutureClock,
                remoteClientUpdatedAt = 1_700_000_000_000L,
                remoteServerUpdatedAt = 1_766_000_005_000L,
                lastAppliedServerTs = 1_766_000_000_000L
            )
        )
        // Placeholder mother row created when proof arrives before mother -> MUST always be replaced
        val placeholder = localWithFutureClock.copy(syncSource = "placeholder")
        assertTrue(
            OfflineSyncQueueManager.shouldApplyRemoteSharedRecord(
                existingLocal = placeholder,
                remoteClientUpdatedAt = 1_000L,
                remoteServerUpdatedAt = 1_000L,
                lastAppliedServerTs = 9_999L
            )
        )
        // Already applied server timestamp with older client timestamp -> skip
        assertFalse(
            OfflineSyncQueueManager.shouldApplyRemoteSharedRecord(
                existingLocal = localWithFutureClock,
                remoteClientUpdatedAt = 1_700_000_000_000L,
                remoteServerUpdatedAt = 1_766_000_000_000L,
                lastAppliedServerTs = 1_766_000_000_000L
            )
        )
    }

    @Test
    fun `proof photo base64 encode and deterministic decode round-trip stays within firestore limit`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bmp = Bitmap.createBitmap(1200, 900, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.rgb(15, 118, 110))
        val (savedFile, _) = AncProofStorageManager.saveBitmapToPermanentVault(
            context = context,
            ancId = "A144085013N",
            sourceBitmap = bmp
        )
        val b64 = AncProofStorageManager.encodeFileToSafeBase64(savedFile.absolutePath)
        assertNotNull(b64)
        assertTrue(b64!!.length in 32..700_000)

        val restoredFile = AncProofStorageManager.saveBase64ProofToVault(
            context = context,
            ancId = "A144085013N",
            proofId = "prf_roundtrip_1",
            base64Data = b64
        )
        assertNotNull(restoredFile)
        assertTrue(restoredFile!!.exists())
        assertTrue(restoredFile.name == "cloud_prf_roundtrip_1.jpg")
        assertTrue(restoredFile.length() > 0L)

        savedFile.delete()
        restoredFile.delete()
    }
}
