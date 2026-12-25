const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001"; // CHO Admin of aam_morjadi
const BOB_UID = "bob_uid_002";     // ANM Staff of aam_morjadi
const EVE_UID = "eve_uid_003";     // Outsider / Other centre admin
const CENTRE_ID = "aam_morjadi";
const OTHER_CENTRE_ID = "aam_other";
const JOIN_CODE = "MRJ482";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

function validSharedRecordPayload(
  centreId,
  recordId,
  updatedByUid,
  updatedByName,
  updatedByRole,
  verified = false,
  timestamp = pastTime()
) {
  return {
    centreId,
    recordId,
    name: "Laxmiben Vasava",
    payloadJson: JSON.stringify({ id: recordId, name: "Laxmiben Vasava", village: "Morjadi" }),
    clientUpdatedAt: Date.now() - 2000,
    updatedByUid,
    updatedByName,
    updatedByRole,
    isVerified: verified,
    lastUpdatedBy: updatedByName,
    lastUpdatedByRole: updatedByRole,
    lastUpdatedAt: timestamp,
    verifiedByAdmin: verified,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validActivityLogPayload(centreId, logId, recordId, actorUid, actorName, actorRole, summary) {
  return {
    centreId,
    logId,
    recordId,
    motherName: "Laxmiben Vasava",
    actionSummary: summary,
    actorUid,
    actorName,
    actorRole,
    clientTimestamp: Date.now() - 1000,
    createdAt: pastTime(1000),
  };
}

async function seedMorjadiCentreWithAdminAndAnm() {
  const ts = pastTime(5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("centres").doc(CENTRE_ID).set({
      centreId: CENTRE_ID,
      centreName: "AAM Morjadi",
      joinCode: JOIN_CODE,
      adminUid: ALICE_UID,
      isActive: true,
      createdAt: ts,
    });
    await db.collection("join_codes").doc(JOIN_CODE).set({
      code: JOIN_CODE,
      centreId: CENTRE_ID,
      centreName: "AAM Morjadi",
      adminUid: ALICE_UID,
      isActive: true,
      createdAt: ts,
    });
    await db.collection("users").doc(ALICE_UID).set({
      name: "CHO Gaurang",
      email: "cho@example.com",
      role: "admin",
      centreId: CENTRE_ID,
      isActive: true,
      createdAt: ts,
    });
    await db.collection("users").doc(BOB_UID).set({
      name: "ANM Meena",
      email: "anm@example.com",
      role: "anm",
      centreId: CENTRE_ID,
      isActive: true,
      joinCode: JOIN_CODE,
      createdAt: ts,
    });
    await db.collection("users").doc(EVE_UID).set({
      name: "Other CHO",
      email: "other@example.com",
      role: "admin",
      centreId: OTHER_CENTRE_ID,
      isActive: true,
      createdAt: ts,
    });
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("CHO creates centre, join code, and admin profile atomically", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastTime(3000);
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("centres").doc(CENTRE_ID), {
    centreId: CENTRE_ID,
    centreName: "AAM Morjadi",
    joinCode: JOIN_CODE,
    adminUid: ALICE_UID,
    isActive: true,
    createdAt: ts,
  });
  batch.set(aliceDb.collection("join_codes").doc(JOIN_CODE), {
    code: JOIN_CODE,
    centreId: CENTRE_ID,
    centreName: "AAM Morjadi",
    adminUid: ALICE_UID,
    isActive: true,
    createdAt: ts,
  });
  batch.set(aliceDb.collection("users").doc(ALICE_UID), {
    name: "CHO Gaurang",
    email: "cho@example.com",
    role: "admin",
    centreId: CENTRE_ID,
    isActive: true,
    createdAt: ts,
  });
  await assertSucceeds(batch.commit());
  await assertSucceeds(aliceDb.collection("centres").doc(CENTRE_ID).get());
  await assertFails(aliceDb.collection("join_codes").get());
});

test("Shared ANC records enforce audit metadata and reset verification on ANM edit", async () => {
  await seedMorjadiCentreWithAdminAndAnm();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();

  const aliceRec = aliceDb.collection("centres").doc(CENTRE_ID).collection("anc_records").doc("REC001");
  const bobRec = bobDb.collection("centres").doc(CENTRE_ID).collection("anc_records").doc("REC001");

  // ANM creates record with verifiedByAdmin: false
  await assertSucceeds(
    bobRec.set(validSharedRecordPayload(CENTRE_ID, "REC001", BOB_UID, "ANM Meena", "anm", false))
  );
  // ANM cannot spoof verifiedByAdmin: true
  await assertFails(
    bobDb
      .collection("centres")
      .doc(CENTRE_ID)
      .collection("anc_records")
      .doc("REC002")
      .set(validSharedRecordPayload(CENTRE_ID, "REC002", BOB_UID, "ANM Meena", "anm", true))
  );
  // ANM cannot spoof lastUpdatedByRole: "admin"
  await assertFails(
    bobDb
      .collection("centres")
      .doc(CENTRE_ID)
      .collection("anc_records")
      .doc("REC003")
      .set(validSharedRecordPayload(CENTRE_ID, "REC003", BOB_UID, "ANM Meena", "admin", false))
  );

  // CHO Admin verifies record
  await assertSucceeds(
    aliceRec.update({
      isVerified: true,
      verifiedByAdmin: true,
      updatedByUid: ALICE_UID,
      updatedByName: "CHO Gaurang",
      updatedByRole: "admin",
      lastUpdatedBy: "CHO Gaurang",
      lastUpdatedByRole: "admin",
      lastUpdatedAt: pastTime(1200),
      updatedAt: pastTime(1200),
    })
  );

  // ANM tries to edit while keeping verifiedByAdmin: true -> DENIED
  await assertFails(
    bobRec.update({
      name: "Laxmiben V. (Td-1)",
      updatedByUid: BOB_UID,
      updatedByName: "ANM Meena",
      updatedByRole: "anm",
      lastUpdatedBy: "ANM Meena",
      lastUpdatedByRole: "anm",
      lastUpdatedAt: pastTime(900),
      updatedAt: pastTime(900),
    })
  );

  // ANM edits and resets verifiedByAdmin: false -> SUCCEEDS
  await assertSucceeds(
    bobRec.update({
      name: "Laxmiben V. (Td-1)",
      isVerified: false,
      verifiedByAdmin: false,
      updatedByUid: BOB_UID,
      updatedByName: "ANM Meena",
      updatedByRole: "anm",
      lastUpdatedBy: "ANM Meena",
      lastUpdatedByRole: "anm",
      lastUpdatedAt: pastTime(800),
      updatedAt: pastTime(800),
    })
  );

  // Outsider denied
  await assertFails(eveDb.collection("centres").doc(CENTRE_ID).collection("anc_records").doc("REC001").get());
  // ANM cannot delete; CHO can delete
  await assertFails(bobRec.delete());
  await assertSucceeds(aliceRec.delete());
});

test("Append-only activity_logs allow active member create/read and block tamper/delete/cross-centre", async () => {
  await seedMorjadiCentreWithAdminAndAnm();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();

  const bobLog = bobDb.collection("centres").doc(CENTRE_ID).collection("activity_logs").doc("log_001");
  await assertSucceeds(
    bobLog.set(
      validActivityLogPayload(
        CENTRE_ID,
        "log_001",
        "REC001",
        BOB_UID,
        "ANM Meena",
        "anm",
        "ANM added Td-1 for Laxmiben Vasava"
      )
    )
  );

  // Cannot spoof another actorRole
  await assertFails(
    bobDb
      .collection("centres")
      .doc(CENTRE_ID)
      .collection("activity_logs")
      .doc("log_002")
      .set(
        validActivityLogPayload(
          CENTRE_ID,
          "log_002",
          "REC001",
          BOB_UID,
          "ANM Meena",
          "admin",
          "Spoofed admin log"
        )
      )
  );

  // Both CHO and ANM can read; outsider cannot
  await assertSucceeds(aliceDb.collection("centres").doc(CENTRE_ID).collection("activity_logs").get());
  await assertSucceeds(bobDb.collection("centres").doc(CENTRE_ID).collection("activity_logs").get());
  await assertFails(eveDb.collection("centres").doc(CENTRE_ID).collection("activity_logs").get());

  // Immutable: neither ANM nor CHO can update or delete logs
  await assertFails(bobLog.update({ actionSummary: "Tampered" }));
  await assertFails(aliceDb.collection("centres").doc(CENTRE_ID).collection("activity_logs").doc("log_001").delete());
});

test("Disabled ANM is blocked from records and activity_logs", async () => {
  await seedMorjadiCentreWithAdminAndAnm();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(BOB_UID).update({ isActive: false }));
  await assertFails(bobDb.collection("centres").doc(CENTRE_ID).collection("anc_records").get());
  await assertFails(
    bobDb
      .collection("centres")
      .doc(CENTRE_ID)
      .collection("activity_logs")
      .doc("log_blocked")
      .set(
        validActivityLogPayload(
          CENTRE_ID,
          "log_blocked",
          "REC001",
          BOB_UID,
          "ANM Meena",
          "anm",
          "Blocked write"
        )
      )
  );
});

test("Unmatched root collections remain locked by default-deny", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("secrets").doc("any").get());
});

test("User profiles enforce owner isolation, block privilege escalation, and restrict isActive management to same-centre CHO for ANM accounts", async () => {
  await seedMorjadiCentreWithAdminAndAnm();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();

  // Owner can read own profile and update own name only
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).get());
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).update({ name: "ANM Meenaben" }));

  // ANM cannot read another user's profile or list profiles
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // ANM cannot self-escalate role, switch centreId, or alter isActive
  await assertFails(bobDb.collection("users").doc(BOB_UID).update({ role: "admin" }));
  await assertFails(bobDb.collection("users").doc(BOB_UID).update({ centreId: OTHER_CENTRE_ID }));
  await assertFails(bobDb.collection("users").doc(BOB_UID).update({ isActive: false }));

  // Outsider admin from another centre cannot read or disable Morjadi ANM
  await assertFails(eveDb.collection("users").doc(BOB_UID).get());
  await assertFails(eveDb.collection("users").doc(BOB_UID).update({ isActive: false }));

  // Same-centre CHO Admin can only change isActive on ANM accounts (not role/name, not self)
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ role: "admin" }));
  await assertFails(aliceDb.collection("users").doc(ALICE_UID).update({ isActive: false }));
  await assertSucceeds(aliceDb.collection("users").doc(BOB_UID).update({ isActive: false }));
  await assertSucceeds(aliceDb.collection("users").doc(BOB_UID).update({ isActive: true }));
});

test("Shared ANC proof photos sync securely between ANM and CHO Admin", async () => {
  await seedMorjadiCentreWithAdminAndAnm();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();

  const ts = pastTime(1500);
  const sampleBase64 = "A".repeat(128);
  const bobProofPayload = {
    centreId: CENTRE_ID,
    proofId: "prf_001",
    ancId: "A144085013N",
    visitTag: "Hb Lab Report",
    caption: "Hb 9.2 report",
    extractedAiSummary: "",
    capturedTimestamp: Date.now() - 1500,
    imageBase64: sampleBase64,
    mimeType: "image/jpeg",
    uploadedByUid: BOB_UID,
    uploadedByName: "ANM Meena",
    uploadedByRole: "anm",
    createdAt: ts,
    updatedAt: ts,
  };

  // ANM uploads proof -> SUCCEEDS, Admin reads -> SUCCEEDS, Outsider blocked -> FAILS
  const bobProofRef = bobDb.collection("centres").doc(CENTRE_ID).collection("anc_proofs").doc("prf_001");
  const aliceProofRef = aliceDb.collection("centres").doc(CENTRE_ID).collection("anc_proofs").doc("prf_001");
  await assertSucceeds(bobProofRef.set(bobProofPayload));
  await assertSucceeds(aliceProofRef.get());
  await assertFails(eveDb.collection("centres").doc(CENTRE_ID).collection("anc_proofs").doc("prf_001").get());

  // ANM cannot spoof uploadedByRole: "admin"
  await assertFails(
    bobDb.collection("centres").doc(CENTRE_ID).collection("anc_proofs").doc("prf_spoof").set({
      ...bobProofPayload,
      proofId: "prf_spoof",
      uploadedByRole: "admin",
    })
  );

  // Admin can update caption/AI summary metadata, cannot replace imageBase64
  await assertSucceeds(
    aliceProofRef.update({
      caption: "Hb 9.2 Verified",
      extractedAiSummary: "Hemoglobin 9.2 g/dL",
      updatedAt: pastTime(500),
    })
  );
  await assertFails(
    aliceProofRef.update({
      imageBase64: "B".repeat(128),
      updatedAt: pastTime(400),
    })
  );

  // Admin uploads own proof -> ANM CANNOT delete Admin's proof
  const aliceOwnProof = aliceDb.collection("centres").doc(CENTRE_ID).collection("anc_proofs").doc("prf_admin_01");
  await assertSucceeds(
    aliceOwnProof.set({
      ...bobProofPayload,
      proofId: "prf_admin_01",
      uploadedByUid: ALICE_UID,
      uploadedByName: "CHO Gaurang",
      uploadedByRole: "admin",
    })
  );
  await assertFails(bobDb.collection("centres").doc(CENTRE_ID).collection("anc_proofs").doc("prf_admin_01").delete());

  // Admin can delete ANM's proof -> SUCCEEDS
  await assertSucceeds(aliceProofRef.delete());

  // Disabled ANM cannot upload or read proofs
  await assertSucceeds(aliceDb.collection("users").doc(BOB_UID).update({ isActive: false }));
  await assertFails(bobDb.collection("centres").doc(CENTRE_ID).collection("anc_proofs").get());
  await assertFails(bobProofRef.set({ ...bobProofPayload, proofId: "prf_blocked" }));
});

test("APK update broadcast allows public read and restricts write to active CHO/Admin with HTTPS URL", async () => {
  await seedMorjadiCentreWithAdminAndAnm();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const payload = {
    versionName: "2.1.0",
    versionCode: 210,
    apkUrl: "https://github.com/example/anc-shield/releases/download/v2.1.0/anc-shield.apk",
    releaseNotes: "• Mamta Day Gujarati PDF export\n• Faster sync",
    isMandatory: false,
    publishedAt: pastTime(1000),
    publishedBy: "CHO Gaurang",
  };

  // Unauthenticated and ANM users cannot create/update
  await assertFails(unauthDb.collection("app_config").doc("anc_shield_latest").set(payload));
  await assertFails(bobDb.collection("app_config").doc("anc_shield_latest").set(payload));

  // Active CHO Admin cannot write insecure HTTP URL or javascript URI
  await assertFails(
    aliceDb.collection("app_config").doc("anc_shield_latest").set({
      ...payload,
      apkUrl: "http://example.com/anc-shield.apk",
    })
  );
  await assertFails(
    aliceDb.collection("app_config").doc("anc_shield_latest").set({
      ...payload,
      apkUrl: "javascript:alert(1)",
    })
  );

  // Active CHO Admin publishes valid HTTPS update
  await assertSucceeds(aliceDb.collection("app_config").doc("anc_shield_latest").set(payload));

  // Everyone (including unauthenticated and ANM) can read the update config
  await assertSucceeds(unauthDb.collection("app_config").doc("anc_shield_latest").get());
  await assertSucceeds(bobDb.collection("app_config").doc("anc_shield_latest").get());
  await assertSucceeds(aliceDb.collection("app_config").doc("anc_shield_latest").get());

  // Listing /app_config collection remains denied
  await assertFails(unauthDb.collection("app_config").get());

  // Update by Admin succeeds; delete is always denied
  await assertSucceeds(
    aliceDb.collection("app_config").doc("anc_shield_latest").update({
      versionName: "2.2.0",
      versionCode: 220,
      isMandatory: true,
      publishedAt: pastTime(500),
    })
  );
  await assertFails(aliceDb.collection("app_config").doc("anc_shield_latest").delete());
});



