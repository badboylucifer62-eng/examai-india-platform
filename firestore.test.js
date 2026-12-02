const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "admin_user_99";
const ADMIN_EMAIL = "badboylucifer62@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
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

test("Unauthenticated users are denied across user and catalog collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("exams").where("published", "==", true).get());
  await assertFails(unauthDb.collection("study_materials").where("published", "==", true).get());
  await assertFails(unauthDb.collection("mock_tests").where("published", "==", true).get());
  await assertFails(unauthDb.collection("questions").where("published", "==", true).get());
  await assertFails(unauthDb.collection("current_affairs").where("published", "==", true).get());
  await assertFails(unauthDb.collection("notifications").where("published", "==", true).get());
});

test("UserProfile: owner can create student profile, update allowed fields, but cannot escalate role or read other user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  const created = pastDate(10000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Aspirant",
      email: "alice@example.com",
      targetExam: "UPSC Civil Services",
      dailyTargetHours: 6,
      streakDays: 1,
      totalLessonsCompleted: 0,
      totalTestsTaken: 0,
      averageAccuracy: 0.0,
      role: "student",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update on targetExam & dailyTargetHours succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetExam: "SSC CGL",
      dailyTargetHours: 8,
      updatedAt: pastDate(1000),
    })
  );

  // Role escalation rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: pastDate(1000),
    })
  );

  // Shadow field rejected on create
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      targetExam: "Banking Exams",
      dailyTargetHours: 4,
      streakDays: 0,
      totalLessonsCompleted: 0,
      totalTestsTaken: 0,
      averageAccuracy: 0,
      role: "admin", // forbidden self-assigned admin
      createdAt: created,
      updatedAt: created,
    })
  );

  // Bob cannot read Alice's profile or list users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
});

test("User subcollections: testAttempts, bookmarks, studyTasks, lessonProgress enforce owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(2000);

  // TestAttempt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").doc("att_1").set({
      userId: ALICE_UID,
      testId: "test_upsc_gs1",
      testTitle: "UPSC Prelims GS Mock 1",
      examCategory: "UPSC Civil Services",
      score: 14.67,
      maxScore: 20.0,
      correctCount: 8,
      wrongCount: 2,
      unansweredCount: 0,
      accuracyPercent: 80.0,
      timeTakenSeconds: 540,
      weakSubject: "Indian Economy",
      createdAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("testAttempts").get());

  // Bookmark
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      userId: ALICE_UID,
      questionId: "q_polity_1",
      subject: "Indian Polity",
      examName: "UPSC Civil Services",
      questionText: "Which Article deals with Right to Constitutional Remedies?",
      options: ["Article 14", "Article 19", "Article 21", "Article 32"],
      correctIndex: 3,
      explanation: "Article 32 empowers citizens to move the Supreme Court for enforcement of Fundamental Rights.",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  // StudyTask
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyTasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Revise Fundamental Rights",
      subject: "Indian Polity",
      examName: "UPSC Civil Services",
      dayOfWeek: "Mon",
      durationMinutes: 90,
      completed: false,
      priority: "High",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyTasks").doc("task_1").update({
      completed: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("studyTasks").doc("task_1").update({
      completed: true,
      updatedAt: pastDate(500),
    })
  );

  // LessonProgress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("les_polity_1").set({
      userId: ALICE_UID,
      subject: "Indian Polity",
      chapterTitle: "Preamble & Salient Features",
      completed: true,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get());
});

test("Admin authorization: verified admin email works, unverified spoofed email fails, students cannot write catalog", async () => {
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const now = pastDate(3000);
  const examPayload = {
    title: "UPSC Civil Services (CSE)",
    category: "UPSC",
    conductingBody: "Union Public Service Commission",
    stages: "Prelims, Mains, Interview",
    negativeMarkingDesc: "1/3rd negative marking in Prelims",
    positiveMarks: 2.0,
    negativeMarks: 0.66,
    officialUrl: "https://upsc.gov.in",
    published: true,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Spoofed unverified admin email rejected
  await assertFails(
    spoofedAdminDb.collection("exams").doc("upsc_cse").set({
      ...examPayload,
      createdBy: "spoof_uid",
    })
  );

  // Student rejected from creating catalog items
  await assertFails(
    studentDb.collection("exams").doc("upsc_cse").set({
      ...examPayload,
      createdBy: ALICE_UID,
    })
  );

  // Verified admin succeeds
  await assertSucceeds(verifiedAdminDb.collection("exams").doc("upsc_cse").set(examPayload));

  // Student can query published exams with filter, but unfiltered query fails
  await assertSucceeds(studentDb.collection("exams").where("published", "==", true).get());
  await assertFails(studentDb.collection("exams").get());

  // Verified admin can also list users to view student performance
  await assertSucceeds(verifiedAdminDb.collection("users").get());
});

test("Admin catalog CRUD: study_materials, mock_tests, questions, current_affairs, notifications", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = pastDate(3000);

  await assertSucceeds(
    adminDb.collection("study_materials").doc("mat_1").set({
      subject: "Indian Polity",
      chapterTitle: "Constitutional Framework",
      summary: "Overview of the Constitution of India and its key schedules.",
      keyNotes: "Adopted on 26 Nov 1949; came into force on 26 Jan 1950.",
      exampleProblem: "Identify which schedule deals with allocation of Rajya Sabha seats.",
      practiceQuestion: "Which Schedule of the Indian Constitution lists official languages?",
      practiceOptions: ["Seventh", "Eighth", "Ninth", "Tenth"],
      practiceCorrectIndex: 1,
      practiceExplanation: "The Eighth Schedule lists 22 recognized languages.",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("mock_tests").doc("mt_1").set({
      title: "SSC CGL Tier-I Mini Mock",
      examName: "SSC CGL",
      category: "SSC",
      durationMinutes: 15,
      positiveMarks: 2.0,
      negativeMarks: 0.5,
      description: "Covers Quant, Reasoning, English, and General Awareness.",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("questions").doc("q_1").set({
      testId: "mt_1",
      subject: "Indian History",
      examName: "SSC CGL",
      questionText: "Who founded the Brahmo Samaj in 1828?",
      options: ["Swami Vivekananda", "Raja Ram Mohan Roy", "Dayananda Saraswati", "Jyotiba Phule"],
      correctIndex: 1,
      explanation: "Raja Ram Mohan Roy founded Brahmo Samaj in Calcutta in 1828.",
      year: 2023,
      pyq: true,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("current_affairs").doc("ca_1").set({
      title: "RBI Monetary Policy Framework Overview",
      category: "Economy & Banking",
      summary: "Review of India's flexible inflation targeting framework (4% +/- 2%).",
      keyPoints: "MPC meets bi-monthly; Repo rate is the key policy rate.",
      publishedDate: "2026-11-25",
      sourceName: "Reserve Bank of India (RBI)",
      sourceUrl: "https://www.rbi.org.in",
      quizQuestion: "What is the statutory inflation target band under RBI's flexible inflation targeting?",
      quizOptions: ["2% +/- 1%", "4% +/- 2%", "5% +/- 2%", "6% +/- 1%"],
      quizCorrectIndex: 1,
      quizExplanation: "The Government of India notified 4% CPI inflation with +/- 2% tolerance band.",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("notifications").doc("notif_1").set({
      title: "UPSC Official Examination Calendar Portal",
      organization: "Union Public Service Commission",
      examName: "UPSC Civil Services",
      category: "Exam Schedule",
      statusText: "Verify Official Schedule",
      applicationStart: "Check Official Portal",
      applicationEnd: "Check Official Portal",
      examDateText: "Refer upsc.gov.in",
      officialUrl: "https://upsc.gov.in/examinations/exam-calendar",
      published: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student queries with published == true succeed
  await assertSucceeds(studentDb.collection("study_materials").where("published", "==", true).get());
  await assertSucceeds(studentDb.collection("mock_tests").where("published", "==", true).get());
  await assertSucceeds(studentDb.collection("questions").where("published", "==", true).get());
  await assertSucceeds(studentDb.collection("current_affairs").where("published", "==", true).get());
  await assertSucceeds(studentDb.collection("notifications").where("published", "==", true).get());

  // Student write fails
  await assertFails(
    studentDb.collection("notifications").doc("notif_fake").set({
      title: "Fake Notice",
      organization: "Fake",
      examName: "SSC",
      category: "Recruitment",
      statusText: "Open",
      applicationStart: "Today",
      applicationEnd: "Tomorrow",
      examDateText: "Soon",
      officialUrl: "https://ssc.gov.in",
      published: true,
      createdBy: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("AI Tutor chats and messages: owner create, pin toggle, message append, delete, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(2000);

  const chatRef = aliceDb.collection("users").doc(ALICE_UID).collection("tutorChats").doc("chat_polity_1");
  await assertSucceeds(
    chatRef.set({
      userId: ALICE_UID,
      title: "Fundamental Rights & Article 32",
      previewText: "Explain Article 32 and writs.",
      pinned: false,
      language: "ENGLISH",
      targetExam: "UPSC Civil Services",
      messageCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Pinning chat to top succeeds for owner
  await assertSucceeds(
    chatRef.update({
      pinned: true,
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read or pin modification fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tutorChats").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tutorChats").doc("chat_polity_1").update({
      pinned: false,
      updatedAt: pastDate(500),
    })
  );

  // Owner appends message to subcollection
  const msgRef = chatRef.collection("messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      userId: ALICE_UID,
      chatId: "chat_polity_1",
      fromUser: false,
      text: "Article 32 empowers the Supreme Court to issue five writs.",
      language: "ENGLISH",
      thoughtSummary: "Checked Part III remedies.",
      responseTimeMs: 1240,
      mcqsJson: "",
      createdAt: pastDate(900),
    })
  );

  // Messages are immutable (update denied)
  await assertFails(msgRef.update({ text: "Tampered message" }));

  // Cross-user message read/write denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("tutorChats").doc("chat_polity_1").collection("messages").get()
  );

  // Mismatched chatId rejected
  await assertFails(
    chatRef.collection("messages").doc("msg_bad").set({
      userId: ALICE_UID,
      chatId: "other_chat",
      fromUser: true,
      text: "Invalid chatId",
      language: "ENGLISH",
      thoughtSummary: "",
      responseTimeMs: 0,
      mcqsJson: "",
      createdAt: pastDate(800),
    })
  );

  // Owner appends HINDI message to subcollection
  const hindiMsgRef = chatRef.collection("messages").doc("msg_hindi");
  await assertSucceeds(
    hindiMsgRef.set({
      userId: ALICE_UID,
      chatId: "chat_polity_1",
      fromUser: true,
      text: "अनुच्छेद 32 को भारतीय संविधान की आत्मा क्यों कहा जाता है?",
      language: "HINDI",
      thoughtSummary: "",
      responseTimeMs: 0,
      mcqsJson: "",
      createdAt: pastDate(700),
    })
  );

  // Owner can delete messages and chat
  await assertSucceeds(hindiMsgRef.delete());
  await assertSucceeds(msgRef.delete());
  await assertSucceeds(chatRef.delete());
});

