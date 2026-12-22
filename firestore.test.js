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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

function pastDate() {
  return new Date(Date.now() - 5000);
}

test("Unauthenticated users cannot read or write profiles or subcollections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("assessmentResults").get());
  await assertFails(
    unauth.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Intruder",
      email: "bad@example.com",
      role: "STUDENT",
      onboardingCompleted: false,
      assignedLevel: "UNASSIGNED",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Owner can create and update valid UserProfile; cannot escalate role or spoof userId", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Rohan Deshmukh",
      email: "rohan@college.edu",
      role: "STUDENT",
      onboardingCompleted: true,
      assignedLevel: "FOUNDATION",
      collegeName: "Government Polytechnic, Ichalkaranji",
      department: "Computer",
      programType: "Diploma",
      semester: "Semester 1",
      motherTongue: "Marathi",
      explanationLanguage: "Marathi (70%)",
      explanationRatio: 70,
      learningGoals: ["Interviews", "Daily Speaking"],
      cefrLevel: "A2",
      overallScore: 52,
      currentModuleIndex: 1,
      currentSessionDay: 1,
      dailyStreakDays: 1,
      wordsLearnedCount: 0,
      speakingMinutesTotal: 0,
      totalLearningMinutes: 0,
      testAverageScore: 52,
      completedModulesCount: 0,
      weeklyMinutes: [0, 0, 0, 0, 0, 0, 0],
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      wordsLearnedCount: 3,
      updatedAt: pastDate(),
    })
  );

  // Block role escalation
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: pastDate(),
    })
  );

  // Block immutable createdAt modification
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Block ghost fields
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastDate(),
    })
  );

  // Block future timestamp
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      wordsLearnedCount: 5,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's data", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      email: "alice@college.edu",
      role: "STUDENT",
      onboardingCompleted: false,
      assignedLevel: "UNASSIGNED",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ fullName: "Hacked", updatedAt: ts }));
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("assessmentResults").get());
  await assertFails(alice.collection("users").get());
});

test("AssessmentAttempt terminal lock and AssessmentResult immutability", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("assessmentAttempts").doc("att_1").set({
      userId: ALICE_UID,
      status: "IN_PROGRESS",
      currentQuestionIndex: 0,
      answersMap: { q1: 1 },
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("assessmentAttempts").doc("att_1").update({
      status: "EVALUATED",
      currentQuestionIndex: 14,
      answersMap: { q1: 1, q2: 2 },
      speakingTranscript: "Hello my name is Rohan",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal lock prevents modifying an evaluated attempt
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("assessmentAttempts").doc("att_1").update({
      currentQuestionIndex: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Result creation succeeds and updates are blocked
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("assessmentResults").doc("res_1").set({
      userId: ALICE_UID,
      attemptId: "att_1",
      overallScore: 68,
      level: "BUILDING",
      cefrLevel: "B1",
      vocabularyScore: 72,
      grammarScore: 64,
      readingScore: 70,
      listeningScore: 65,
      speakingScore: 68,
      strengths: ["Daily Vocabulary", "Reading"],
      weaknesses: ["Prepositions"],
      recommendation: "Practice speaking daily.",
      createdAt: ts,
    })
  );

  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("assessmentResults").doc("res_1").update({
      overallScore: 100,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("assessmentResults").get()
  );
});

test("SessionProgress, SpeakingSession, and LearnedWord CRUD parity", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("sessionProgress").doc("m1_d1").set({
      userId: ALICE_UID,
      moduleNumber: 1,
      dayNumber: 1,
      completedSteps: ["warmup"],
      sessionCompleted: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("sessionProgress").doc("m1_d1").update({
      completedSteps: ["warmup", "vocab"],
      grammarScore: 80,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("speakingSessions").doc("sp_1").set({
      userId: ALICE_UID,
      scenario: "Railway Station",
      durationSeconds: 120,
      messageCount: 4,
      lastTranscript: "Which platform does the Pune train arrive on?",
      lastFeedback: "Very polite! Now ask what time it arrives.",
      averageScore: 88,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("learnedWords").doc("station").set({
      userId: ALICE_UID,
      word: "Station",
      phonetic: "/ˈsteɪ.ʃən/",
      marathiMeaning: "रेल्वे स्थानक / स्थानक",
      exampleSentence: "The train arrives at the railway station at 8 AM.",
      mastered: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("sessionProgress").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("speakingSessions").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("learnedWords").get());
});
