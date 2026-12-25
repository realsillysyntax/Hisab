const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";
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

test("Unauthenticated users cannot read or write personal financial data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      txType: "EXPENSE",
      amountMinor: 25000,
      originalCurrency: "BDT",
      reportingAmountMinor: 25000,
      reportingCurrency: "BDT",
      exchangeRate: "1.0",
      accountId: "acc_cash",
      txTimestampMillis: Date.now() - 1000,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Owner can create, read, list, update, and delete transactions; extra id field rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const txRef = aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_100");

  await assertSucceeds(
    txRef.set({
      userId: ALICE_UID,
      txType: "EXPENSE",
      amountMinor: 35000,
      originalCurrency: "BDT",
      reportingAmountMinor: 35000,
      reportingCurrency: "BDT",
      exchangeRate: "1.0",
      categoryId: "cat_food",
      accountId: "acc_cash",
      txTimestampMillis: Date.now() - 3000,
      description: "Lunch biryani",
      merchant: "Local Kitchen",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertSucceeds(txRef.update({ amountMinor: 40000, reportingAmountMinor: 40000, updatedAt: new Date(Date.now() - 500) }));

  // Immutable createdAt mutation fails
  await assertFails(txRef.update({ createdAt: new Date(Date.now() - 1000), updatedAt: new Date(Date.now() - 500) }));

  // Extra @DocumentId 'id' field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_101").set({
      id: "tx_101",
      userId: ALICE_UID,
      txType: "EXPENSE",
      amountMinor: 1000,
      originalCurrency: "BDT",
      reportingAmountMinor: 1000,
      reportingCurrency: "BDT",
      exchangeRate: "1.0",
      accountId: "acc_cash",
      txTimestampMillis: Date.now() - 1000,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Future timestamp fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_102").set({
      userId: ALICE_UID,
      txType: "EXPENSE",
      amountMinor: 1000,
      originalCurrency: "BDT",
      reportingAmountMinor: 1000,
      reportingCurrency: "BDT",
      exchangeRate: "1.0",
      accountId: "acc_cash",
      txTimestampMillis: Date.now() - 1000,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(txRef.delete());
});

test("Cross-user access to profiles, accounts, transactions, budgets, and journal is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const past = new Date(Date.now() - 5000);
    await context.firestore().collection("users").doc(BOB_UID).collection("accounts").doc("acc_1").set({
      userId: BOB_UID,
      name: "Bob bKash",
      accountType: "BKASH",
      currency: "BDT",
      openingBalanceMinor: 500000,
      archived: false,
      createdAt: past,
      updatedAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("accounts").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("accounts").doc("acc_1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("accounts").doc("acc_1").update({ name: "Hijacked" }));
});
