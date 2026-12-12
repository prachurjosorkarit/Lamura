const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_creator_1";
const BOB_UID = "bob_creator_2";
const CHARLIE_UID = "charlie_outsider_3";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("posts").get());
  await assertFails(unauth.collection("chats").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauth.collection("posts").doc("post_1").set({
      authorUid: ALICE_UID,
      authorName: "Alice",
      caption: "Unauthorized",
      mediaType: "CARD",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Users can create own profile and private collections/drafts/watchHistory, but not access other users' private subcollections", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice Dhaka",
      handle: "alicedhaka",
      bio: "Reels creator",
      moodNote: "Neon night",
      moodEmoji: "✨",
      highlights: ["Reels", "Music"],
      verified: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-verification escalation must fail
  await assertFails(
    bob.collection("users").doc(BOB_UID).set({
      uid: BOB_UID,
      displayName: "Bob",
      handle: "bob",
      verified: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice owns her collections, drafts, and watchHistory
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("collections").doc("col_fav").set({
      name: "Favorites",
      emoji: "⭐",
      postIds: ["post_1"],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("collections").get());
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("drafts").doc("draft_1").set({
      caption: "Draft clip",
      filterPreset: "CINEMA",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("watchHistory").doc("hist_post_1").set({
      postId: "post_1",
      caption: "Dhaka night",
      authorName: "Alice",
      watchedAt: now,
    })
  );

  // Bob cannot read or write Alice's private collections/drafts/watchHistory
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("collections").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("drafts").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("watchHistory").get());
});

test("Chat Studio: members can sync wallpaper, bubble style, vanish mode, polls, and stars; outsiders are denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 3000);
  const later = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("chats").doc("chat_ab").set({
      memberUids: [ALICE_UID, BOB_UID],
      lastMessage: "Hello",
      themeName: "BanglaTok Neon",
      customWallpaperData: "",
      wallpaperBlur: 6,
      wallpaperDim: 36,
      bubbleStyle: "ROUNDED",
      streakDays: 1,
      lastStreakDayKey: "2026-12-12",
      vanishMode: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can sync custom wallpaper + bubble style + vanish mode
  await assertSucceeds(
    bob.collection("chats").doc("chat_ab").update({
      customWallpaperData: "data:image/jpeg;base64,AAAA",
      wallpaperBlur: 12,
      wallpaperDim: 45,
      bubbleStyle: "GLASS",
      customBubbleStartHex: "#7C3AED",
      customBubbleEndHex: "#2563EB",
      vanishMode: true,
      updatedAt: later,
    })
  );

  // Alice creates a poll message and Bob votes & stars it
  await assertSucceeds(
    alice.collection("chats").doc("chat_ab").collection("messages").doc("poll_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      senderUid: ALICE_UID,
      senderName: "Alice",
      text: "📊 Tonight?",
      mediaType: "POLL",
      pollQuestion: "Tonight?",
      pollOptions: ["Chai", "Coffee"],
      pollVotes: {},
      starredByUids: [],
      vanish: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bob.collection("chats").doc("chat_ab").collection("messages").doc("poll_1").update({
      pollVotes: { [BOB_UID]: 0 },
      starredByUids: [BOB_UID],
      updatedAt: later,
    })
  );

  // Outsider Charlie cannot read or list Alice & Bob's chat
  await assertFails(charlie.collection("chats").doc("chat_ab").get());
  await assertFails(charlie.collection("chats").get());
  await assertFails(charlie.collection("chats").doc("chat_ab").collection("messages").doc("poll_1").get());
});
