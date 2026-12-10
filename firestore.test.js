const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, username = "alice_mpsc") {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    fullName: "Alice Patil",
    username,
    email: "alice@example.com",
    targetExam: "MPSC Combine",
    district: "Pune",
    bio: "Daily 20-mark test practice.",
    photoBase64: "dGVzdF9waG90b19iYXNlNjQ=",
    createdAt: now,
    updatedAt: now,
  };
}

function validAttemptPayload(paperId = 1, subjectId = 1) {
  const now = new Date(Date.now() - 2000);
  return {
    testPaperId: paperId,
    subjectId,
    testTitleMr: "मराठी व्याकरण — २० गुण चाचणी १",
    testTitleHi: "मराठी व्याकरण — 20 अंक टेस्ट 1",
    testTitleEn: "Marathi Grammar — 20 Marks Test 1",
    subjectNameMr: "मराठी व्याकरण",
    subjectNameHi: "मराठी व्याकरण",
    subjectNameEn: "Marathi Grammar",
    score: 17,
    totalMarks: 20,
    correctCount: 17,
    wrongCount: 2,
    skippedCount: 1,
    timeTakenSeconds: 420,
    selectedAnswersSerialized: "1:0,2:1",
    attemptedAtMillis: 1730000000000,
    createdAt: now,
    updatedAt: now,
  };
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

test("Unauthenticated users are denied all profile, username, and attempt reads/writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("usernames").doc("alice_mpsc").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validProfilePayload(ALICE_UID, ""))
  );
});

test("Owner can create blank-username profile, then atomically claim unique username and update profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Initial profile creation with empty username
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID, "")));

  // Atomic batch: reserve username + update profile
  const now = new Date(Date.now() - 1000);
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("usernames").doc("alice_mpsc"), {
    userId: ALICE_UID,
    createdAt: now,
    updatedAt: now,
  });
  batch.update(profileRef, {
    username: "alice_mpsc",
    fullName: "Alice Deshmukh",
    updatedAt: now,
  });
  await assertSucceeds(batch.commit());

  // Subsequent partial update without touching username succeeds (getAfter reads existing username claim)
  await assertSucceeds(
    profileRef.update({
      bio: "Updated study plan",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Rejects claiming a username without atomic /usernames document or stealing another user's username", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Direct profile write with unclaimed username must fail getAfter/existsAfter gate
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validProfilePayload(ALICE_UID, "unclaimed_handle"))
  );

  // Alice claims "topper_01"
  const now = new Date(Date.now() - 2000);
  const aliceBatch = aliceDb.batch();
  aliceBatch.set(aliceDb.collection("usernames").doc("topper_01"), {
    userId: ALICE_UID,
    createdAt: now,
    updatedAt: now,
  });
  aliceBatch.set(
    aliceDb.collection("users").doc(ALICE_UID),
    validProfilePayload(ALICE_UID, "topper_01")
  );
  await assertSucceeds(aliceBatch.commit());

  // Bob cannot overwrite, delete, or claim Alice's "topper_01"
  await assertFails(
    bobDb.collection("usernames").doc("topper_01").set({
      userId: BOB_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("usernames").doc("topper_01").delete());
  await assertFails(bobDb.collection("usernames").get());

  // Bob CAN check single-doc availability and claim a distinct handle
  await assertSucceeds(bobDb.collection("usernames").doc("topper_01").get());
  const bobBatch = bobDb.batch();
  bobBatch.set(bobDb.collection("usernames").doc("bob_mpsc"), {
    userId: BOB_UID,
    createdAt: now,
    updatedAt: now,
  });
  bobBatch.set(
    bobDb.collection("users").doc(BOB_UID),
    validProfilePayload(BOB_UID, "bob_mpsc")
  );
  await assertSucceeds(bobBatch.commit());
});

test("Rejects cross-user profile reads/writes, ghost fields, immutable mutation, future timestamps, and oversized photos", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validProfilePayload(ALICE_UID, ""))
  );

  // Cross-user PII isolation and no blanket list
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ bio: "Hacked", updatedAt: new Date(Date.now() - 500) })
  );

  // Shadow update with ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      ...validProfilePayload(ALICE_UID, ""),
      isAdmin: true,
    })
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Future tamper",
      updatedAt: new Date(Date.now() + 120000),
    })
  );

  // Oversized photoBase64 rejected (> 120000 chars)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      photoBase64: "A".repeat(120001),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid username pattern rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      username: "Bad Name!",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Student attempts subcollection supports owner create/list/orderBy and rejects cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attempts")
      .doc("att_1730000000000_1")
      .set(validAttemptPayload(1, 1))
  );

  // Replicate Kotlin repository query (subcollection scoped to uid + orderBy attemptedAtMillis)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attempts")
      .orderBy("attemptedAtMillis", "desc")
      .get()
  );

  // Bob cannot list or read Alice's attempts
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("attempts").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attempts")
      .doc("att_1730000000000_1")
      .set(validAttemptPayload(1, 1))
  );

  // Reject storing @DocumentId `id` key inside payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("attempts")
      .doc("att_1730000000000_2")
      .set({
        id: "att_1730000000000_2",
        ...validAttemptPayload(2, 2),
      })
  );
});
