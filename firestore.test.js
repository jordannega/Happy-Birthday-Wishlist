const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function makeBirthdayPayload(uid, overrides = {}) {
  const ts = pastTimestamp(10000);
  return {
    userId: uid,
    name: "Maya Lin",
    relationship: "FRIEND",
    month: 5,
    day: 14,
    notes: "Loves matcha cake and ceramics",
    accentTheme: "CORAL",
    favorite: true,
    alarmEnabled: true,
    alarmDaysBefore: [0, 1, 7],
    alarmHour: 9,
    alarmMinute: 0,
    alarmSoundEnabled: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("birthdays").get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("birthdays")
      .doc("bday_1")
      .set(makeBirthdayPayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("gifts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("checklists").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("drafts").get());
});

test("Owner can create, update, list, and delete birthdays (with & without optional birthYear)", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const birthdaysCol = aliceDb.collection("users").doc(ALICE_UID).collection("birthdays");

  // Create without birthYear (mirrors Kotlin omitting null)
  await assertSucceeds(birthdaysCol.doc("bday_1").set(makeBirthdayPayload(ALICE_UID)));

  // Create with valid birthYear
  await assertSucceeds(
    birthdaysCol.doc("bday_2").set(makeBirthdayPayload(ALICE_UID, { birthYear: 1995, name: "Noah" }))
  );

  // List matches repository query
  await assertSucceeds(birthdaysCol.get());

  // Partial update toggling favorite
  await assertSucceeds(
    birthdaysCol.doc("bday_1").update({
      favorite: false,
      updatedAt: pastTimestamp(1000),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    birthdaysCol.doc("bday_1").update({
      isAdmin: true,
      updatedAt: pastTimestamp(1000),
    })
  );

  // Reject @DocumentId 'id' inside body
  await assertFails(
    birthdaysCol.doc("bday_3").set(makeBirthdayPayload(ALICE_UID, { id: "bday_3" }))
  );

  // Reject invalid future timestamp
  await assertFails(
    birthdaysCol
      .doc("bday_4")
      .set(makeBirthdayPayload(ALICE_UID, { updatedAt: new Date(Date.now() + 60000) }))
  );

  // Reject immutable createdAt mutation
  await assertFails(
    birthdaysCol.doc("bday_1").update({
      createdAt: pastTimestamp(500),
      updatedAt: pastTimestamp(500),
    })
  );

  // Delete allowed for owner
  await assertSucceeds(birthdaysCol.doc("bday_2").delete());
});

test("Cross-user access is denied on all Wishbook collections", async () => {
  const ts = pastTimestamp(10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).collection("birthdays").doc("bob_bday").set(makeBirthdayPayload(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("gifts").doc("bob_gift").set({
      userId: BOB_UID,
      birthdayId: "bob_bday",
      personName: "Maya",
      title: "Teapot",
      category: "GIFT",
      price: 45.0,
      storeOrLink: "Local pottery",
      status: "IDEA",
      notes: "",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("birthdays").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("birthdays").doc("bob_bday").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("gifts").doc("bob_gift").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("birthdays").doc("bob_bday").update({
      favorite: false,
      updatedAt: pastTimestamp(1000),
    })
  );
});

test("Gifts, checklists, and drafts enforce parent birthday existence & valid schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const root = aliceDb.collection("users").doc(ALICE_UID);
  const ts = pastTimestamp(10000);

  // Cannot create orphan gift without parent birthday
  await assertFails(
    root.collection("gifts").doc("gift_orphan").set({
      userId: ALICE_UID,
      birthdayId: "missing_bday",
      personName: "Ghost",
      title: "Invisible mug",
      category: "GIFT",
      price: 12.5,
      storeOrLink: "",
      status: "IDEA",
      notes: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Create parent birthday first
  await assertSucceeds(root.collection("birthdays").doc("bday_1").set(makeBirthdayPayload(ALICE_UID)));

  // Valid gift create & status update
  await assertSucceeds(
    root.collection("gifts").doc("gift_1").set({
      userId: ALICE_UID,
      birthdayId: "bday_1",
      personName: "Maya Lin",
      title: "Ceramic matcha bowl",
      category: "GIFT",
      price: 54.0,
      storeOrLink: "https://example.com",
      status: "IDEA",
      notes: "Sage green glaze",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    root.collection("gifts").doc("gift_1").update({
      status: "WRAPPED",
      updatedAt: pastTimestamp(1000),
    })
  );

  // Reject negative price
  await assertFails(
    root.collection("gifts").doc("gift_1").update({
      price: -10.0,
      updatedAt: pastTimestamp(1000),
    })
  );

  // Valid checklist create & toggle
  await assertSucceeds(
    root.collection("checklists").doc("chk_1").set({
      userId: ALICE_UID,
      birthdayId: "bday_1",
      personName: "Maya Lin",
      title: "Order strawberry cake",
      group: "SHOPPING",
      completed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    root.collection("checklists").doc("chk_1").update({
      completed: true,
      updatedAt: pastTimestamp(1000),
    })
  );

  // Valid message draft create & mark sent
  await assertSucceeds(
    root.collection("drafts").doc("drf_1").set({
      userId: ALICE_UID,
      birthdayId: "bday_1",
      personName: "Maya Lin",
      title: "Birthday Card",
      tone: "HEARTFELT",
      body: "Happy birthday, Maya! Wishing you the brightest year ahead.",
      sent: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    root.collection("drafts").doc("drf_1").update({
      sent: true,
      updatedAt: pastTimestamp(1000),
    })
  );

  // List queries match repository
  await assertSucceeds(root.collection("gifts").get());
  await assertSucceeds(root.collection("checklists").get());
  await assertSucceeds(root.collection("drafts").get());
});
