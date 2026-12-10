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

// --- USER PROFILE TESTS ---

test("Unauthenticated user cannot read or write user profiles or chat messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      englishLevel: "A1",
      completedLessonIds: [],
      savedBookIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("chat_rooms").doc("study").collection("messages").get()
  );
});

test("User profile: owner create, partial updates, and strict PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Create own profile matching Kotlin payload (no @DocumentId id key, omit nulls)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "سارا رضایی",
      contactEmail: "sara@example.com",
      contactPhone: "09121234567",
      englishLevel: "B1",
      learningGoal: "آمادگی آزمون آیلتس",
      completedLessonIds: [],
      savedBookIds: [],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner can read own profile
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Cross-user PII isolation: Bob cannot read or list Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(aliceDb.collection("users").get());

  // Action 1: Update profile fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "سارا ر.",
      contactPhone: "09120001122",
      englishLevel: "B2",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Record completed lesson
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      completedLessonIds: ["vocab_1"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action 3: Update saved books
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      savedBookIds: ["english_grammar_in_use"],
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Shadow update / immutable field mutation / future timestamp must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Time",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

// --- SAVED WORDS SUBCOLLECTION TESTS ---

test("Saved words: owner can create, list, and delete; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Empty subcollection list succeeds for owner
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_words")
      .orderBy("createdAt", "desc")
      .get()
  );

  // Create saved word matching Kotlin payload
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_words")
      .doc("word_resilient")
      .set({
        userId: ALICE_UID,
        word: "resilient",
        phonetic: "/rɪˈzɪl.jənt/",
        persianMeaning: "تاب‌آور، مقاوم در برابر سختی‌ها",
        englishDefinition: "Able to withstand or recover quickly from difficult conditions.",
        partOfSpeech: "adjective",
        createdAt: now,
      })
  );

  // Reject extra @DocumentId `id` field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_words")
      .doc("word_bad")
      .set({
        id: "word_bad",
        userId: ALICE_UID,
        word: "bad",
        persianMeaning: "بد",
        partOfSpeech: "adjective",
        createdAt: now,
      })
  );

  // Cross-user access denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("saved_words").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_words")
      .doc("word_resilient")
      .delete()
  );

  // Owner can delete
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_words")
      .doc("word_resilient")
      .delete()
  );
});

// --- COMMUNITY CHAT ROOMS TESTS ---

test("Community chat: authenticated users can read & post in study/free rooms; delete owner-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice posts in 'study' room
  await assertSucceeds(
    aliceDb
      .collection("chat_rooms")
      .doc("study")
      .collection("messages")
      .doc("msg_1")
      .set({
        senderUid: ALICE_UID,
        senderName: "سارا",
        senderLevel: "B1",
        room: "study",
        topicTag: "گرامر",
        text: "تفاوت Present Perfect و Past Simple چیه؟",
        createdAt: now,
      })
  );

  // Bob lists 'study' room matching Kotlin query (orderBy createdAt desc limit 100)
  await assertSucceeds(
    bobDb
      .collection("chat_rooms")
      .doc("study")
      .collection("messages")
      .orderBy("createdAt", "desc")
      .limit(100)
      .get()
  );

  // Bob posts in 'free' room without optional topicTag
  await assertSucceeds(
    bobDb
      .collection("chat_rooms")
      .doc("free")
      .collection("messages")
      .doc("msg_2")
      .set({
        senderUid: BOB_UID,
        senderName: "امیر",
        senderLevel: "A2",
        room: "free",
        text: "Hello everyone! How is your English study going today?",
        createdAt: now,
      })
  );

  // Spoofing senderUid fails
  await assertFails(
    bobDb
      .collection("chat_rooms")
      .doc("study")
      .collection("messages")
      .doc("msg_spoof")
      .set({
        senderUid: ALICE_UID,
        senderName: "Bob spoofing Alice",
        senderLevel: "B2",
        room: "study",
        text: "Fake message",
        createdAt: now,
      })
  );

  // Invalid room fails
  await assertFails(
    aliceDb
      .collection("chat_rooms")
      .doc("secret_room")
      .collection("messages")
      .get()
  );

  // Updating an existing message fails (immutable)
  await assertFails(
    aliceDb
      .collection("chat_rooms")
      .doc("study")
      .collection("messages")
      .doc("msg_1")
      .update({ text: "Edited" })
  );

  // Bob cannot delete Alice's message; Alice can delete her own message
  await assertFails(
    bobDb
      .collection("chat_rooms")
      .doc("study")
      .collection("messages")
      .doc("msg_1")
      .delete()
  );
  await assertSucceeds(
    aliceDb
      .collection("chat_rooms")
      .doc("study")
      .collection("messages")
      .doc("msg_1")
      .delete()
  );
});
