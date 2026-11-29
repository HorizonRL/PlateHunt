// Security-rule tests for trips/invites. Run from the repo root:
//   firebase emulators:exec --only firestore --project demo-platehunt "node rules-test/test.mjs"
import { readFileSync } from 'node:fs';
import { assertFails, assertSucceeds, initializeTestEnvironment } from '@firebase/rules-unit-testing';
import {
  arrayRemove, arrayUnion, deleteDoc, deleteField, doc, getDoc, getDocs, collection,
  query, serverTimestamp, setDoc, updateDoc, where, writeBatch,
} from 'firebase/firestore';

const env = await initializeTestEnvironment({
  projectId: 'demo-platehunt',
  firestore: { rules: readFileSync(new URL('../firestore.rules', import.meta.url), 'utf8'), host: '127.0.0.1', port: 8080 },
});

const owner = env.authenticatedContext('alice').firestore();
const friend = env.authenticatedContext('bob').firestore();
const stranger = env.authenticatedContext('eve').firestore();
const anon = env.unauthenticatedContext().firestore();

let passed = 0;
async function check(name, p) {
  try { await p; passed++; console.log('  ✓', name); }
  catch (e) { console.error('  ✗', name, '\n   ', e.message); process.exitCode = 1; }
}

// Owner creates a trip + invite, exactly like TripRepository.createTrip
const batch = writeBatch(owner);
batch.set(doc(owner, 'trips/t1'), {
  name: 'Alps', ownerUid: 'alice', memberUids: ['alice'], memberNames: { alice: 'Alice' },
  locationCode: 'A', inviteCode: 'ABC234', createdAt: serverTimestamp(), plates: {},
});
batch.set(doc(owner, 'invites/ABC234'), { tripId: 't1', ownerUid: 'alice' });
await check('owner creates trip + invite', batchCommit(batch));

await check('owner adds a plate', updateDoc(doc(owner, 'trips/t1'), { 'plates.D': { by: 'alice', byName: 'Alice', at: serverTimestamp() } }));
await check('anon cannot read trip', assertFails(getDoc(doc(anon, 'trips/t1'))));
await check('stranger cannot read trip', assertFails(getDoc(doc(stranger, 'trips/t1'))));
await check('stranger cannot add plate', assertFails(updateDoc(doc(stranger, 'trips/t1'), { 'plates.F': { by: 'eve' } })));
await check('stranger cannot join with wrong code', assertFails(setDoc(doc(stranger, 'trips/t1'),
  { memberUids: arrayUnion('eve'), memberNames: { eve: 'Eve' }, joinCode: 'WRONG1' }, { merge: true })));
await check('stranger cannot add someone else', assertFails(setDoc(doc(stranger, 'trips/t1'),
  { memberUids: arrayUnion('eve', 'mallory'), memberNames: { eve: 'Eve' }, joinCode: 'ABC234' }, { merge: true })));
await check('anyone signed in can look up an invite', assertSucceeds(getDoc(doc(friend, 'invites/ABC234'))));
await check('cannot list invites', assertFails(getDocs(collection(friend, 'invites'))));

// Friend joins exactly like TripRepository.joinTrip
await check('friend joins with the code', assertSucceeds(setDoc(doc(friend, 'trips/t1'),
  { memberUids: arrayUnion('bob'), memberNames: { bob: 'Bob' }, joinCode: 'ABC234' }, { merge: true })));
await check('friend can read trip', assertSucceeds(getDoc(doc(friend, 'trips/t1'))));
await check('friend sees trip in their list query', assertSucceeds(getDocs(query(collection(friend, 'trips'), where('memberUids', 'array-contains', 'bob')))));
await check('friend adds a plate', assertSucceeds(updateDoc(doc(friend, 'trips/t1'), { 'plates.NL': { by: 'bob', byName: 'Bob', at: serverTimestamp() } })));
await check('friend removes a plate', assertSucceeds(updateDoc(doc(friend, 'trips/t1'), { 'plates.NL': deleteField() })));
await check('friend renames trip', assertSucceeds(updateDoc(doc(friend, 'trips/t1'), { name: 'Alps 2026', locationCode: 'CH' })));
await check('friend cannot steal ownership', assertFails(updateDoc(doc(friend, 'trips/t1'), { ownerUid: 'bob' })));
await check('friend cannot kick the owner', assertFails(updateDoc(doc(friend, 'trips/t1'), { memberUids: arrayRemove('alice') })));
await check('friend cannot delete the trip', assertFails(deleteDoc(doc(friend, 'trips/t1'))));
await check('a user cannot list trips they are not in', assertFails(getDocs(query(collection(stranger, 'trips'), where('memberUids', 'array-contains', 'bob')))));

// Friend leaves exactly like TripRepository.leaveTrip
await check('friend leaves', assertSucceeds(updateDoc(doc(friend, 'trips/t1'), { memberUids: arrayRemove('bob'), 'memberNames.bob': deleteField() })));
await check('friend no longer reads trip', assertFails(getDoc(doc(friend, 'trips/t1'))));

const del = writeBatch(owner);
del.delete(doc(owner, 'trips/t1'));
del.delete(doc(owner, 'invites/ABC234'));
await check('owner deletes trip + invite', assertSucceeds(del.commit()));

function batchCommit(b) { return assertSucceeds(b.commit()); }

await env.cleanup();
console.log(`\n${passed} checks passed${process.exitCode ? ', some FAILED' : ''}`);
