const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-ps-messenger";
const ALICE_UID = "alice_messenger_1";
const BOB_UID = "bob_messenger_2";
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any Messenger collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").get());
  await assertFails(unauth.collection("chats").get());
  await assertFails(unauth.collection("calls").get());
  await assertFails(unauth.collection("stories").get());
});

test("Users can manage own profile, active status, and 24h Note, but not overwrite others", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice Rahman",
      username: "alicer",
      activeStatus: true,
      noteText: "Chai time!",
      noteEmoji: "☕",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bob.collection("users").doc(ALICE_UID).update({
      noteText: "Hacked",
      updatedAt: now,
    })
  );
});

test("Chats & Messages: members sync wallpaper, typing, vanish mode, voice notes, polls; outsiders denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 3000);
  const later = new Date(Date.now() - 1000);

  await assertSucceeds(
    alice.collection("chats").doc("chat_ab").set({
      isGroup: false,
      memberUids: [ALICE_UID, BOB_UID],
      lastMessage: "Hey!",
      themeName: "Messenger Blue",
      quickReactionEmoji: "👍",
      customWallpaperData: "",
      wallpaperBlur: 6,
      wallpaperDim: 36,
      bubbleStyle: "ROUNDED",
      typingUids: [],
      vanishMode: false,
      streakDays: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bob.collection("chats").doc("chat_ab").update({
      customWallpaperData: "data:image/jpeg;base64,AAAA",
      wallpaperBlur: 10,
      wallpaperDim: 40,
      bubbleStyle: "GLASS",
      typingUids: [BOB_UID],
      vanishMode: true,
      updatedAt: later,
    })
  );

  await assertSucceeds(
    alice.collection("chats").doc("chat_ab").collection("messages").doc("msg_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      senderUid: ALICE_UID,
      senderName: "Alice",
      text: "Voice note",
      mediaType: "VOICE",
      voiceDurationSec: 5,
      reactions: {},
      starredByUids: [],
      pollVotes: {},
      vanish: false,
      unsent: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bob.collection("chats").doc("chat_ab").collection("messages").doc("msg_1").update({
      reactions: { [BOB_UID]: "❤️" },
      starredByUids: [BOB_UID],
      updatedAt: later,
    })
  );

  // Outsider Charlie cannot read or list Alice & Bob's chat/messages
  await assertFails(charlie.collection("chats").doc("chat_ab").get());
  await assertFails(charlie.collection("chats").get());
  await assertFails(charlie.collection("chats").doc("chat_ab").collection("messages").doc("msg_1").get());
});

test("Audio & Video Calls: participants can initiate, answer, and end calls; outsiders denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlie = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const later = new Date(Date.now() - 500);

  await assertSucceeds(
    alice.collection("calls").doc("call_1").set({
      callerUid: ALICE_UID,
      callerName: "Alice",
      calleeUid: BOB_UID,
      calleeName: "Bob",
      participantUids: [ALICE_UID, BOB_UID],
      chatId: "chat_ab",
      callType: "VIDEO",
      status: "RINGING",
      durationSec: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob answers and ends the call
  await assertSucceeds(
    bob.collection("calls").doc("call_1").update({
      status: "ACTIVE",
      updatedAt: later,
    })
  );
  await assertSucceeds(
    bob.collection("calls").doc("call_1").update({
      status: "ENDED",
      durationSec: 42,
      updatedAt: later,
    })
  );

  // Outsider Charlie cannot read or hijack the call
  await assertFails(charlie.collection("calls").doc("call_1").get());
  await assertFails(charlie.collection("calls").doc("call_1").update({ status: "ENDED", updatedAt: later }));
});
