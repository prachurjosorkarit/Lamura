const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const ADMIN_UID = "admin_uid_3";
const ADMIN_EMAIL = "prachurjosorkarporosh@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast(offsetMs = 2000) {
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated user denied on all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("posts").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("profiles").where("visibility", "==", "PUBLIC").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("chats").where("memberUids", "array-contains", ALICE_UID).get());
});

test("PublicProfile: create, update, shadow/verified escalation blocked, query alignment", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "alice_light",
      displayName: "Alice",
      bio: "Sharing light on Lumora",
      accountType: "CREATOR",
      visibility: "PUBLIC",
      privateAccount: false,
      verified: false,
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      onlineStatus: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject self-verification escalation
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      verified: true,
      updatedAt: nowPast(1000),
    })
  );

  // Reject ghost field
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: nowPast(1000),
    })
  );

  // Owner bio + active note update succeeds
  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).update({
      bio: "Creator & photographer",
      activeNoteText: "Golden hour vibes",
      activeNoteMusic: "Aurora Skies",
      activeNoteAudience: "FOLLOWERS",
      updatedAt: nowPast(1000),
    })
  );

  // Bob can query PUBLIC profiles and increment followersCount by 1
  await assertSucceeds(bob.collection("profiles").where("visibility", "==", "PUBLIC").get());
  await assertFails(bob.collection("profiles").get()); // unfiltered rejected
  await assertSucceeds(
    bob.collection("profiles").doc(ALICE_UID).update({
      followersCount: 1,
      updatedAt: nowPast(1000),
    })
  );
  // Bob cannot hijack bio
  await assertFails(
    bob.collection("profiles").doc(ALICE_UID).update({
      bio: "Hacked",
      updatedAt: nowPast(1000),
    })
  );
});

test("PrivateUserSettings & user subcollections enforce strict owner isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      activityStatusEnabled: true,
      readReceiptsEnabled: true,
      hideLikeCountsDefault: false,
      dataSaverEnabled: false,
      highQualityUploads: true,
      captionsEnabled: true,
      twoFactorEnabled: false,
      dailyLimitMinutes: 60,
      hiddenWords: ["spam"],
      closeFriendIds: [BOB_UID],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // PII strictly blocked for Bob
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ email: "x@y.com" }));

  // Collections & Drafts
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("collections").doc("col_1").set({
      userId: ALICE_UID,
      name: "Inspiration",
      postIds: ["post_1"],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("collections").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("collections").get());

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("drafts").doc("draft_1").set({
      userId: ALICE_UID,
      postType: "REEL",
      caption: "Upcoming reel draft",
      filterName: "Clarendon",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("drafts").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("drafts").get());

  // Bob can send a notification to Alice with actorId == BOB_UID, but cannot read Alice's notifications
  await assertSucceeds(
    bob.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      recipientId: ALICE_UID,
      actorId: BOB_UID,
      actorUsername: "bob_dev",
      type: "LIKE",
      message: "liked your post",
      targetPostId: "post_1",
      read: false,
      createdAt: ts,
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({
      read: true,
    })
  );
});

test("Posts, Likes, Comments: create, query alignment, engagement updates, future timestamp denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  // Reject future timestamp
  await assertFails(
    alice.collection("posts").doc("post_future").set({
      authorId: ALICE_UID,
      authorUsername: "alice_light",
      postType: "PHOTO",
      mediaUrls: ["https://example.com/1.jpg"],
      caption: "Future",
      visibility: "PUBLIC",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      savesCount: 0,
      viewsCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid create (no "id" field!)
  await assertSucceeds(
    alice.collection("posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorUsername: "alice_light",
      authorDisplayName: "Alice",
      authorVerified: false,
      postType: "CAROUSEL",
      mediaUrls: ["https://example.com/1.jpg", "https://example.com/2.jpg"],
      caption: "Aurora nights #lumora",
      hashtags: ["lumora"],
      taggedUsers: ["bob_dev"],
      visibility: "PUBLIC",
      hideLikeCount: false,
      commentsDisabled: false,
      pinned: false,
      paidPartnership: false,
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      savesCount: 0,
      viewsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Query alignment
  await assertSucceeds(bob.collection("posts").where("visibility", "==", "PUBLIC").get());
  await assertSucceeds(alice.collection("posts").where("authorId", "==", ALICE_UID).get());
  await assertFails(bob.collection("posts").get());

  // Bob likes post & updates likesCount, cannot edit caption
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("likes").doc(BOB_UID).set({
      postId: "post_1",
      userId: BOB_UID,
      username: "bob_dev",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_1").update({
      likesCount: 1,
      updatedAt: nowPast(1000),
    })
  );
  await assertFails(
    bob.collection("posts").doc("post_1").update({
      caption: "Tampered",
      updatedAt: nowPast(1000),
    })
  );

  // Bob comments on post
  await assertSucceeds(
    bob.collection("posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorUsername: "bob_dev",
      text: "Amazing light!",
      pinned: false,
      likesCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("posts").doc("post_1").collection("comments").where("postId", "==", "post_1").get()
  );
});

test("Stories, Highlights, Follows, Chats, Channels, Communities", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  // Story + sticker vote
  await assertSucceeds(
    alice.collection("stories").doc("story_1").set({
      authorId: ALICE_UID,
      authorUsername: "alice_light",
      mediaType: "TEXT",
      textOverlay: "Sunset or Sunrise?",
      backgroundStyle: "AURORA",
      audience: "PUBLIC",
      stickerType: "POLL",
      stickerPrompt: "Pick one",
      stickerOptionA: "Sunset",
      stickerOptionB: "Sunrise",
      stickerVotesA: 0,
      stickerVotesB: 0,
      archived: false,
      viewsCount: 0,
      likesCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bob.collection("stories").where("audience", "==", "PUBLIC").get());
  await assertSucceeds(
    bob.collection("stories").doc("story_1").update({
      stickerVotesA: 1,
      viewsCount: 1,
      updatedAt: nowPast(1000),
    })
  );

  // Highlight
  await assertSucceeds(
    alice.collection("highlights").doc("hl_1").set({
      authorId: ALICE_UID,
      title: "Travels",
      storyIds: ["story_1"],
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bob.collection("highlights").where("visibility", "==", "PUBLIC").get());

  // Follow
  await assertSucceeds(
    bob.collection("follows").doc(`${BOB_UID}_${ALICE_UID}`).set({
      followerId: BOB_UID,
      followerUsername: "bob_dev",
      targetId: ALICE_UID,
      targetUsername: "alice_light",
      status: "REQUESTED",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("follows").doc(`${BOB_UID}_${ALICE_UID}`).update({
      status: "FOLLOWING",
      updatedAt: nowPast(1000),
    })
  );

  // Chat & Messages (membership isolated)
  await assertSucceeds(
    alice.collection("chats").doc("chat_ab").set({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: ["alice_light", "bob_dev"],
      title: "bob_dev",
      groupChat: false,
      folder: "PRIMARY",
      themeName: "Aurora",
      vanishMode: false,
      activeCallType: "NONE",
      lastMessageText: "Hey!",
      lastMessageSenderId: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("chats").doc("chat_ab").collection("messages").doc("m_1").set({
      chatId: "chat_ab",
      memberUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderUsername: "alice_light",
      text: "Hey Bob!",
      messageType: "TEXT",
      edited: false,
      unsent: false,
      vanish: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("chats").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertSucceeds(
    bob.collection("chats").doc("chat_ab").collection("messages").where("memberUids", "array-contains", BOB_UID).get()
  );

  // Third user cannot access Alice+Bob chat
  const intruder = testEnv.authenticatedContext("charlie_uid").firestore();
  await assertFails(intruder.collection("chats").doc("chat_ab").get());
  await assertFails(
    intruder.collection("chats").doc("chat_ab").collection("messages").doc("m_1").get()
  );

  // Broadcast Channel & Community
  await assertSucceeds(
    alice.collection("channels").doc("ch_1").set({
      creatorId: ALICE_UID,
      creatorUsername: "alice_light",
      name: "Aurora Creators",
      description: "Behind the scenes",
      membersCount: 1,
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("communities").doc("comm_1").set({
      creatorId: ALICE_UID,
      creatorUsername: "alice_light",
      name: "Night Photography",
      description: "Astrophotography & neon cityscapes",
      category: "Photography",
      itemType: "EVENT",
      eventDateLabel: "Fri 8:00 PM",
      eventLocation: "Virtual Live Room",
      membersCount: 1,
      goingCount: 1,
      interestedCount: 0,
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Admin security: email spoofing blocked, verified admin allowed", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedAdmin = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const realAdmin = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const ts = nowPast(5000);

  await assertSucceeds(
    alice.collection("reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      targetType: "POST",
      targetId: "post_1",
      reason: "Spam content",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Spoofed email (email_verified: false) MUST fail
  await assertFails(spoofedAdmin.collection("reports").doc("rep_1").get());
  await assertFails(
    spoofedAdmin.collection("announcements").doc("ann_1").set({
      authorId: "spoof_uid",
      title: "Fake",
      body: "Spoof",
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Verified admin succeeds & terminal state lock works
  await assertSucceeds(realAdmin.collection("reports").doc("rep_1").get());
  await assertSucceeds(
    realAdmin.collection("reports").doc("rep_1").update({
      status: "RESOLVED",
      adminNote: "Reviewed and actioned",
      updatedAt: nowPast(1000),
    })
  );
  // Terminal state lock: once RESOLVED, cannot be updated again
  await assertFails(
    realAdmin.collection("reports").doc("rep_1").update({
      status: "DISMISSED",
      updatedAt: nowPast(500),
    })
  );
  await assertSucceeds(
    realAdmin.collection("announcements").doc("ann_1").set({
      authorId: ADMIN_UID,
      title: "Welcome to Lumora",
      body: "Share Your Light. Connect Everyone.",
      visibility: "PUBLIC",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-admin CANNOT promote themselves to admin
  await assertFails(
    alice.collection("adminsByEmail").doc("alice@example.com").set({
      email: "alice@example.com",
      addedByUid: ALICE_UID,
      note: "Self promotion",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Verified admin CAN add a new admin by email, and that new admin gains privileges
  await assertSucceeds(
    realAdmin.collection("adminsByEmail").doc("co_admin@lumora.social").set({
      email: "co_admin@lumora.social",
      addedByUid: ADMIN_UID,
      note: "Trusted moderator",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const promotedAdmin = testEnv
    .authenticatedContext("co_admin_uid", { email: "co_admin@lumora.social", email_verified: true })
    .firestore();
  await assertSucceeds(promotedAdmin.collection("reports").doc("rep_1").get());
  await assertSucceeds(promotedAdmin.collection("adminsByEmail").doc("co_admin@lumora.social").get());
});

test("VideoAssets cloud video storage: owner upload, signed-in stream, spoof/non-owner delete blocked", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(3000);

  // Unauthenticated access denied
  await assertFails(unauth.collection("videoAssets").doc("vid_1").get());

  // Owner Alice can upload video metadata + chunk
  await assertSucceeds(
    alice.collection("videoAssets").doc("vid_1").set({
      ownerId: ALICE_UID,
      mimeType: "video/mp4",
      sizeBytes: 102400,
      chunkCount: 1,
      createdAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("videoAssets").doc("vid_1").collection("chunks").doc("0000").set({
      ownerId: ALICE_UID,
      chunkIndex: 0,
      data: "AAAAIGZ0eXBpc29t",
    })
  );

  // Another signed-in user Bob can stream/read the video chunks
  await assertSucceeds(bob.collection("videoAssets").doc("vid_1").get());
  await assertSucceeds(bob.collection("videoAssets").doc("vid_1").collection("chunks").doc("0000").get());

  // Non-owner Bob CANNOT delete Alice's video or spoof ownerId
  await assertFails(bob.collection("videoAssets").doc("vid_1").delete());
  await assertFails(
    bob.collection("videoAssets").doc("vid_spoof").set({
      ownerId: ALICE_UID,
      mimeType: "video/mp4",
      sizeBytes: 1024,
      chunkCount: 1,
      createdAt: ts,
    })
  );
});

test("Regression: non-existent chat/follow get(), mixed-case admin email, idempotent like, zero-clamp followersCount", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const mixedCaseAdmin = testEnv
    .authenticatedContext("mixed_admin_uid", {
      email: "PrachurjoSorkarPorosh@gmail.com",
      email_verified: true,
    })
    .firestore();
  const ts = nowPast(5000);

  // 1. Checking non-existent 1-on-1 chat & follow docs before create must NOT throw PERMISSION_DENIED
  await assertSucceeds(alice.collection("chats").doc(`${ALICE_UID}_${BOB_UID}`).get());
  await assertSucceeds(alice.collection("follows").doc(`${ALICE_UID}_${BOB_UID}`).get());

  // 2. Mixed-case verified admin email must pass isAdmin() and adminsByEmail get()
  await assertSucceeds(mixedCaseAdmin.collection("reports").get());
  await assertSucceeds(
    mixedCaseAdmin.collection("adminsByEmail").doc("prachurjosorkarporosh@gmail.com").get()
  );

  // 3. Profile with empty activeNoteAudience and 0->0 followersCount clamp must succeed
  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "alice_light",
      displayName: "Alice",
      accountType: "PERSONAL",
      visibility: "PUBLIC",
      privateAccount: false,
      verified: false,
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      activeNoteAudience: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("profiles").doc(ALICE_UID).update({
      followersCount: 0,
      updatedAt: nowPast(1000),
    })
  );

  // 4. Re-writing own post like doc must succeed for owner and fail for another user
  await assertSucceeds(
    alice.collection("posts").doc("post_like_test").set({
      authorId: ALICE_UID,
      authorUsername: "alice_light",
      postType: "PHOTO",
      mediaUrls: ["https://example.com/p.jpg"],
      caption: "Hello",
      visibility: "PUBLIC",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      savesCount: 0,
      viewsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_like_test").collection("likes").doc(BOB_UID).set({
      postId: "post_like_test",
      userId: BOB_UID,
      username: "bob_dev",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_like_test").collection("likes").doc(BOB_UID).set({
      postId: "post_like_test",
      userId: BOB_UID,
      username: "bob_dev",
      createdAt: nowPast(1000),
    })
  );
  await assertFails(
    alice.collection("posts").doc("post_like_test").collection("likes").doc(BOB_UID).set({
      postId: "post_like_test",
      userId: BOB_UID,
      username: "spoofed",
      createdAt: nowPast(1000),
    })
  );
});

test("Pulse multi-emoji post reactions and Waves chat typing/pin/mute/folder/edit", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const intruder = testEnv.authenticatedContext("charlie_uid").firestore();
  const ts = nowPast(5000);

  // Create a public post
  await assertSucceeds(
    alice.collection("posts").doc("post_react_1").set({
      authorId: ALICE_UID,
      authorUsername: "alice_light",
      postType: "QUOTE",
      mediaUrls: [],
      caption: "Liquid Glass Pulse #lumora",
      visibility: "PUBLIC",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      savesCount: 0,
      viewsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob reacts with 🔥 then switches to 😂
  await assertSucceeds(
    bob.collection("posts").doc("post_react_1").collection("likes").doc(BOB_UID).set({
      postId: "post_react_1",
      userId: BOB_UID,
      username: "bob_dev",
      reactionEmoji: "🔥",
      createdAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("post_react_1").collection("likes").doc(BOB_UID).set({
      postId: "post_react_1",
      userId: BOB_UID,
      username: "bob_dev",
      reactionEmoji: "😂",
      createdAt: nowPast(1000),
    })
  );

  // Reject oversized reactionEmoji (>16 chars)
  await assertFails(
    bob.collection("posts").doc("post_react_1").collection("likes").doc(BOB_UID).set({
      postId: "post_react_1",
      userId: BOB_UID,
      username: "bob_dev",
      reactionEmoji: "12345678901234567890",
      createdAt: nowPast(1000),
    })
  );

  // Create Waves chat & test typingUids, pinnedByUids, mutedByUids, folder, and message edit
  await assertSucceeds(
    alice.collection("chats").doc("chat_waves_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: ["alice_light", "bob_dev"],
      title: "bob_dev",
      groupChat: false,
      folder: "PRIMARY",
      themeName: "Aurora",
      vanishMode: false,
      activeCallType: "NONE",
      lastMessageText: "",
      lastMessageSenderId: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bob.collection("chats").doc("chat_waves_1").update({
      typingUids: [BOB_UID],
      pinnedByUids: [BOB_UID],
      mutedByUids: [BOB_UID],
      folder: "GENERAL",
      updatedAt: nowPast(1000),
    })
  );

  // Non-member cannot mutate chat
  await assertFails(
    intruder.collection("chats").doc("chat_waves_1").update({
      folder: "REQUESTS",
      updatedAt: nowPast(1000),
    })
  );

  // Sender can create and inline-edit a message; non-sender cannot edit text
  await assertSucceeds(
    alice.collection("chats").doc("chat_waves_1").collection("messages").doc("msg_edit_1").set({
      chatId: "chat_waves_1",
      memberUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderUsername: "alice_light",
      text: "Initial wave",
      messageType: "TEXT",
      edited: false,
      unsent: false,
      vanish: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("chats").doc("chat_waves_1").collection("messages").doc("msg_edit_1").update({
      text: "Updated wave",
      edited: true,
      updatedAt: nowPast(1000),
    })
  );
  await assertFails(
    bob.collection("chats").doc("chat_waves_1").collection("messages").doc("msg_edit_1").update({
      text: "Hijacked",
      edited: true,
      updatedAt: nowPast(500),
    })
  );
});

test("Messenger upgrade: quickEmoji, nicknames, seenByUids, lastMessageId, forwarded, real VOICE audio, toggleable reactions", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const intruder = testEnv.authenticatedContext("charlie_uid").firestore();
  const ts = nowPast(5000);

  // Create Messenger chat with new customization + receipt fields
  await assertSucceeds(
    alice.collection("chats").doc("chat_msg_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: ["alice_light", "bob_dev"],
      title: "bob_dev",
      groupChat: false,
      folder: "PRIMARY",
      themeName: "Messenger",
      quickEmoji: "👍",
      nicknames: {},
      seenByUids: [ALICE_UID],
      lastMessageId: "",
      vanishMode: false,
      pinnedByUids: [],
      mutedByUids: [],
      lastMessageText: "Started a Lumora conversation",
      lastMessageSenderId: ALICE_UID,
      typingUids: [],
      activeCallType: "NONE",
      activeCallHostId: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Real VOICE message with AAC data URI + forwarded flag
  await assertSucceeds(
    alice.collection("chats").doc("chat_msg_1").collection("messages").doc("msg_voice_1").set({
      chatId: "chat_msg_1",
      memberUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderUsername: "alice_light",
      text: "Voice message",
      messageType: "VOICE",
      mediaData: "data:audio/mp4;base64,AAAAIGZ0eXBNNEEg",
      voiceDurationSec: 6,
      sharedPostId: "",
      replyToPreview: "",
      reactionEmoji: "",
      edited: false,
      unsent: false,
      forwarded: false,
      vanish: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Forwarded text message
  await assertSucceeds(
    alice.collection("chats").doc("chat_msg_1").collection("messages").doc("msg_fwd_1").set({
      chatId: "chat_msg_1",
      memberUids: [ALICE_UID, BOB_UID],
      senderId: ALICE_UID,
      senderUsername: "alice_light",
      text: "Check this out!",
      messageType: "TEXT",
      mediaData: "",
      voiceDurationSec: 0,
      sharedPostId: "",
      replyToPreview: "",
      reactionEmoji: "",
      edited: false,
      unsent: false,
      forwarded: true,
      vanish: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Parent chat lastMessageId + seenByUids reset on send
  await assertSucceeds(
    alice.collection("chats").doc("chat_msg_1").update({
      lastMessageText: "Check this out!",
      lastMessageSenderId: ALICE_UID,
      lastMessageId: "msg_fwd_1",
      seenByUids: [ALICE_UID],
      updatedAt: nowPast(1500),
    })
  );

  // Bob marks seen without touching updatedAt, sets quickEmoji & custom nicknames
  await assertSucceeds(
    bob.collection("chats").doc("chat_msg_1").update({
      seenByUids: [ALICE_UID, BOB_UID],
    })
  );
  await assertSucceeds(
    bob.collection("chats").doc("chat_msg_1").update({
      quickEmoji: "🔥",
      nicknames: { [ALICE_UID]: "Ali", [BOB_UID]: "Bobby" },
    })
  );

  // Toggleable message reaction (set then clear to "")
  await assertSucceeds(
    bob.collection("chats").doc("chat_msg_1").collection("messages").doc("msg_fwd_1").update({
      reactionEmoji: "😂",
      updatedAt: nowPast(1000),
    })
  );
  await assertSucceeds(
    bob.collection("chats").doc("chat_msg_1").collection("messages").doc("msg_fwd_1").update({
      reactionEmoji: "",
      updatedAt: nowPast(500),
    })
  );

  // Reject oversized quickEmoji (>16 chars)
  await assertFails(
    bob.collection("chats").doc("chat_msg_1").update({
      quickEmoji: "12345678901234567890",
    })
  );

  // Non-member cannot update nicknames, quickEmoji, or seenByUids
  await assertFails(
    intruder.collection("chats").doc("chat_msg_1").update({
      seenByUids: ["charlie_uid"],
    })
  );
  await assertFails(
    intruder.collection("chats").doc("chat_msg_1").update({
      nicknames: { [ALICE_UID]: "Hacked" },
    })
  );
});

test("Profile Cover Studio: owner updates, bounds validation, and visitor +1 profileViewsCount", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  // Create Alice's base profile (legacy shape without profileViewsCount)
  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "alice_studio",
      displayName: "Alice Studio",
      pronouns: "",
      bio: "Liquid glass designer",
      category: "Creator",
      websiteUrl: "https://lumora.social",
      avatarData: "",
      accountType: "CREATOR",
      visibility: "PUBLIC",
      privateAccount: false,
      verified: false,
      followersCount: 0,
      followingCount: 0,
      postsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Visitor Bob increments profileViewsCount from missing -> 1 without touching updatedAt
  await assertSucceeds(
    bob.collection("profiles").doc(ALICE_UID).update({
      profileViewsCount: 1,
    })
  );

  // Visitor Bob increments profileViewsCount from 1 -> 2
  await assertSucceeds(
    bob.collection("profiles").doc(ALICE_UID).update({
      profileViewsCount: 2,
    })
  );

  // Visitor Bob CANNOT jump profileViewsCount by +50 or tamper with bio/cover
  await assertFails(
    bob.collection("profiles").doc(ALICE_UID).update({
      profileViewsCount: 52,
    })
  );
  await assertFails(
    bob.collection("profiles").doc(ALICE_UID).update({
      profileViewsCount: 3,
      bio: "Hacked bio",
    })
  );

  // Owner Alice updates Cover Studio, Anthem, Mood, and Extra Links
  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).update({
      coverPhotoData: "data:image/jpeg;base64,/9j/4AAQSkZJRg==",
      coverPreset: "COSMIC_NEBULA",
      coverBlurLevel: 12,
      coverScrimAlpha: 45,
      profileTheme: "Sunset",
      avatarFrame: "LiquidPrism",
      musicAnthemTitle: "Midnight Aurora",
      musicAnthemArtist: "Lumora Studio",
      moodEmoji: "✨",
      moodLabel: "Creating",
      extraLinks: ["https://github.com/lumora", "https://youtube.com/@lumora"],
      updatedAt: nowPast(2000),
    })
  );

  // Owner Alice clears Anthem & Mood cleanly
  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).update({
      musicAnthemTitle: "",
      musicAnthemArtist: "",
      moodEmoji: "",
      moodLabel: "",
      updatedAt: nowPast(1000),
    })
  );

  // Reject out-of-bounds blur (>20), scrim (>80), >5 extraLinks, and self-verified
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      coverBlurLevel: 25,
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      coverScrimAlpha: 95,
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      extraLinks: ["a", "b", "c", "d", "e", "f"],
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      verified: true,
      updatedAt: nowPast(500),
    })
  );
});

test("v2.0 Social Upgrades: Polls, Reposts, Live Call Signaling, Platform Config, Suspension & Admin Boost Studio", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const intruder = testEnv.authenticatedContext("charlie_uid").firestore();
  const realAdmin = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const ts = nowPast(5000);

  // Setup Alice profile
  await assertSucceeds(
    alice.collection("profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      username: "alice_v2",
      displayName: "Alice V2",
      bio: "Creator",
      accountType: "CREATOR",
      visibility: "PUBLIC",
      privateAccount: false,
      verified: false,
      suspended: false,
      suspendedReason: "",
      followersCount: 10,
      followingCount: 5,
      postsCount: 0,
      repostsCount: 0,
      profileViewsCount: 20,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // 1. Live Poll Post creation & Bob voting
  await assertSucceeds(
    alice.collection("posts").doc("poll_1").set({
      authorId: ALICE_UID,
      authorUsername: "alice_v2",
      postType: "POLL",
      mediaUrls: [],
      caption: "Favorite Lumora feature?",
      pollQuestion: "Favorite Lumora feature?",
      pollOptions: ["Liquid Glass", "Video Calls", "Reels"],
      pollVoteCounts: [0, 0, 0],
      pollVoterIds: [],
      visibility: "PUBLIC",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      savesCount: 0,
      viewsCount: 0,
      repostsCount: 0,
      featuredSpotlight: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("poll_1").update({
      pollVoteCounts: [1, 0, 0],
      pollVoterIds: [BOB_UID],
      updatedAt: nowPast(2000),
    })
  );

  // 2. Repost creation & repostsCount increment
  await assertSucceeds(
    bob.collection("posts").doc("repost_1").set({
      authorId: BOB_UID,
      authorUsername: "bob_dev",
      postType: "REPOST",
      repostOfPostId: "poll_1",
      repostAuthorUsername: "alice_v2",
      mediaUrls: [],
      caption: "Great poll!",
      visibility: "PUBLIC",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      savesCount: 0,
      viewsCount: 0,
      repostsCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    bob.collection("posts").doc("poll_1").update({
      repostsCount: 1,
      updatedAt: nowPast(1500),
    })
  );

  // 3. Live Audio/Video Call Signaling on chats + CALL_EVENT
  await assertSucceeds(
    alice.collection("chats").doc("chat_call_1").set({
      memberUids: [ALICE_UID, BOB_UID],
      memberNames: ["alice_v2", "bob_dev"],
      title: "bob_dev",
      groupChat: false,
      folder: "PRIMARY",
      themeName: "Messenger",
      vanishMode: false,
      activeCallType: "NONE",
      activeCallHostId: "",
      activeCallStatus: "IDLE",
      activeCallId: "",
      activeCallStartedAt: 0,
      lastMessageText: "",
      lastMessageSenderId: "",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("chats").doc("chat_call_1").update({
      activeCallType: "VIDEO",
      activeCallHostId: ALICE_UID,
      activeCallStatus: "RINGING",
      activeCallId: "call_123",
      activeCallStartedAt: Date.now() - 1000,
      updatedAt: nowPast(1000),
    })
  );
  await assertSucceeds(
    bob.collection("chats").doc("chat_call_1").update({
      activeCallStatus: "CONNECTED",
      updatedAt: nowPast(500),
    })
  );
  // Intruder cannot hijack call signaling
  await assertFails(
    intruder.collection("chats").doc("chat_call_1").update({
      activeCallStatus: "IDLE",
    })
  );

  // 4. Platform Config (Broadcast Banner & Kill Switches)
  await assertFails(
    alice.collection("platform_config").doc("global").set({
      broadcastBannerEnabled: true,
      broadcastBannerText: "Hacked banner",
      broadcastBannerLevel: "ALERT",
      postingEnabled: true,
      signupsEnabled: true,
      maintenanceMessage: "",
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    realAdmin.collection("platform_config").doc("global").set({
      broadcastBannerEnabled: true,
      broadcastBannerText: "Lumora v2.0 is live!",
      broadcastBannerLevel: "PROMO",
      postingEnabled: true,
      signupsEnabled: true,
      maintenanceMessage: "",
      updatedAt: ts,
    })
  );
  await assertSucceeds(alice.collection("platform_config").doc("global").get());

  // 5. Admin Boost Studio & Suspension vs Non-Admin Block
  // Non-admin Bob CANNOT boost Alice's followers by +10000
  await assertFails(
    bob.collection("profiles").doc(ALICE_UID).update({
      followersCount: 10010,
      updatedAt: nowPast(500),
    })
  );
  // Admin CAN boost Alice's followers, profile views, verify, and suspend
  await assertSucceeds(
    realAdmin.collection("profiles").doc(ALICE_UID).update({
      followersCount: 10010,
      profileViewsCount: 50020,
      verified: true,
      suspended: true,
      suspendedReason: "Review pending",
      updatedAt: nowPast(400),
    })
  );
  // Suspended user CANNOT self-unsuspend
  await assertFails(
    alice.collection("profiles").doc(ALICE_UID).update({
      suspended: false,
      updatedAt: nowPast(300),
    })
  );

  // Non-admin CANNOT boost post likes by +10000 or set featuredSpotlight
  await assertFails(
    bob.collection("posts").doc("poll_1").update({
      likesCount: 10000,
      featuredSpotlight: true,
      updatedAt: nowPast(300),
    })
  );
  // Admin CAN boost post likes/views/reposts and spotlight feature
  await assertSucceeds(
    realAdmin.collection("posts").doc("poll_1").update({
      likesCount: 10000,
      viewsCount: 250000,
      repostsCount: 500,
      featuredSpotlight: true,
      updatedAt: nowPast(200),
    })
  );

  // 6. v2.3 Auto & Manual App Release Update fields in platform_config
  await assertSucceeds(
    realAdmin.collection("platform_config").doc("global").set({
      broadcastBannerEnabled: false,
      broadcastBannerText: "",
      broadcastBannerLevel: "INFO",
      postingEnabled: true,
      signupsEnabled: true,
      maintenanceMessage: "",
      latestVersionCode: 6,
      latestVersionName: "2.4",
      updateNotes: "Faster video playback & new Messenger themes",
      updateDownloadUrl: "https://github.com/prachurjo/banglatok/releases/latest",
      forceUpdate: false,
      updatedAt: nowPast(150),
    })
  );
  // Reject negative latestVersionCode
  await assertFails(
    realAdmin.collection("platform_config").doc("global").update({
      latestVersionCode: -5,
      updatedAt: nowPast(100),
    })
  );
  // Non-admin cannot push fake update URL
  await assertFails(
    alice.collection("platform_config").doc("global").update({
      updateDownloadUrl: "https://evil.example/apk",
      updatedAt: nowPast(100),
    })
  );
});



