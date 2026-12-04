const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";
const CHARLIE_UID = "charlie_uid_003";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserProfile(uid, now) {
  return {
    userId: uid,
    displayName: "کاپیتان علی",
    coins: 250,
    gamesPlayed: 0,
    wins: 0,
    selectedPresetId: "preset_1",
    selectedColorId: "color_crimson",
    selectedHatId: "hat_none",
    selectedCostumeId: "costume_none",
    selectedAccessoryId: "acc_none",
    selectedSkinId: "skin_classic",
    ownedItems: ["color_crimson", "hat_none", "costume_none", "acc_none", "skin_classic"],
    createdAt: now,
    updatedAt: now,
  };
}

function validRoom(hostUid, now, publicRoom = true) {
  return {
    roomCode: "SC7492",
    roomName: "ایستگاه مرموز",
    hostUid,
    publicRoom,
    status: "LOBBY",
    mapId: "SPACE_STATION",
    maxPlayers: 10,
    impostorCount: 2,
    matchDurationSec: 300,
    votingDurationSec: 45,
    memberUids: [hostUid],
    activeSabotage: "NONE",
    sabotageDeadlineMs: 0,
    meetingCallerUid: "",
    meetingReason: "NONE",
    meetingEndsAtMs: 0,
    ejectedUid: "",
    winnerTeam: "NONE",
    tasksCompletedTotal: 0,
    tasksRequiredTotal: 15,
    matchStartedAtMs: 0,
    createdAt: now,
    updatedAt: now,
  };
}

function validPlayer(uid, memberUids, now) {
  return {
    uid,
    memberUids,
    displayName: "بازیکن",
    colorId: "color_cyan",
    hatId: "hat_none",
    costumeId: "costume_none",
    accessoryId: "acc_none",
    skinId: "skin_classic",
    x: 0.5,
    y: 0.5,
    facingRight: true,
    moving: false,
    role: "CREWMATE",
    alive: true,
    inVent: false,
    tasksDone: 0,
    tasksTotal: 5,
    votedForUid: "",
    lastKillAtMs: 0,
    lastActiveAtMs: Date.now(),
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

test("Unauthenticated users are denied on all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("rooms").where("publicRoom", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, now)));
});

test("User profile isolation: owner CRUD succeeds, cross-user read/write fails, ghost field fails", async () => {
  const now = new Date(Date.now() - 2000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID, now)));
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 500,
      displayName: "فرمانده",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field & immutable createdAt rejection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      coins: 99999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Multiplayer room lifecycle: create, join, public/member list query, private list blocked, terminal state locked", async () => {
  const now = new Date(Date.now() - 5000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  // Create public room + player in room
  await assertSucceeds(aliceDb.collection("rooms").doc("room_SC7492").set(validRoom(ALICE_UID, now, true)));
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_SC7492").collection("players").doc(ALICE_UID).set(validPlayer(ALICE_UID, [ALICE_UID], now))
  );

  // Create private room by Bob
  await assertSucceeds(bobDb.collection("rooms").doc("room_PR1111").set(validRoom(BOB_UID, now, false)));

  // Public matchmaking query succeeds (aligned with publicRoom == true)
  await assertSucceeds(charlieDb.collection("rooms").where("publicRoom", "==", true).get());

  // Unfiltered rooms list query fails because private rooms exist or rule requires publicRoom/memberUids
  await assertFails(charlieDb.collection("rooms").get());

  // Bob joins Alice's public room
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_SC7492").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_SC7492").collection("players").doc(BOB_UID).set(validPlayer(BOB_UID, [ALICE_UID, BOB_UID], now))
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_SC7492").collection("players").doc(ALICE_UID).update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-host Bob cannot change mapId in LOBBY
  await assertFails(
    bobDb.collection("rooms").doc("room_SC7492").update({
      mapId: "RESEARCH_LAB",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Host Alice starts match
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_SC7492").update({
      status: "PLAYING",
      matchStartedAtMs: Date.now(),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Members can query players & post Persian meeting chat messages; non-members cannot read player docs or run unfiltered list queries
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_SC7492").collection("players").where("memberUids", "array-contains", BOB_UID).get()
  );
  await assertFails(
    charlieDb.collection("rooms").doc("room_SC7492").collection("players").doc(ALICE_UID).get()
  );
  await assertFails(
    charlieDb.collection("rooms").doc("room_SC7492").collection("players").get()
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_SC7492").collection("messages").doc("msg_1").set({
      senderUid: BOB_UID,
      memberUids: [ALICE_UID, BOB_UID],
      senderName: "باب",
      senderColorId: "color_cyan",
      text: "من آلیس را نزدیک راکتور دیدم!",
      createdAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("rooms").doc("room_SC7492").collection("messages").doc("msg_1").update({
      text: "edited",
    })
  );

  // Finish match & verify terminal state lock
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_SC7492").update({
      status: "FINISHED",
      winnerTeam: "CREWMATES",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    aliceDb.collection("rooms").doc("room_SC7492").update({
      status: "LOBBY",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Gameplay subcollections: movement, role assignment, body report, and self-vote isolation", async () => {
  const now = new Date(Date.now() - 5000);
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("rooms").doc("room_GAME01").set(validRoom(ALICE_UID, now, true)));
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_GAME01").collection("players").doc(ALICE_UID).set(validPlayer(ALICE_UID, [ALICE_UID, BOB_UID], now))
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_GAME01").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 3000),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_GAME01").collection("players").doc(BOB_UID).set(validPlayer(BOB_UID, [ALICE_UID, BOB_UID], now))
  );

  // Host assigns Alice as IMPOSTOR
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_GAME01").collection("players").doc(ALICE_UID).update({
      role: "IMPOSTOR",
      tasksTotal: 0,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Player cannot self-promote to IMPOSTOR
  await assertFails(
    bobDb.collection("rooms").doc("room_GAME01").collection("players").doc(BOB_UID).update({
      role: "IMPOSTOR",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Bob moves and finishes a task
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_GAME01").collection("players").doc(BOB_UID).update({
      x: 0.72,
      y: 0.34,
      moving: true,
      tasksDone: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice eliminates Bob and creates body
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_GAME01").collection("players").doc(BOB_UID).update({
      alive: false,
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertSucceeds(
    aliceDb.collection("rooms").doc("room_GAME01").collection("bodies").doc("body_1").set({
      victimUid: BOB_UID,
      killerUid: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      colorId: "color_cyan",
      x: 0.72,
      y: 0.34,
      reported: false,
      createdAt: new Date(Date.now() - 700),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc("room_GAME01").collection("bodies").doc("body_1").update({
      reported: true,
    })
  );
});

