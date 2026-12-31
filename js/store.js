// Google sign-in and trips in Firestore.
//  trips/{tripId}   name, ownerUid, memberUids[], memberNames{uid:name}, locationCode, inviteCode,
//                   createdAt, plates{CODE:{by, byName, at}}
//  invites/{CODE}   tripId  (lets a friend find the trip from the shared code)
import { initializeApp } from 'https://www.gstatic.com/firebasejs/12.6.0/firebase-app.js';
import {
  GoogleAuthProvider, connectAuthEmulator, deleteUser, getAuth, onAuthStateChanged,
  reauthenticateWithPopup, signInWithPopup, signOut as authSignOut,
} from 'https://www.gstatic.com/firebasejs/12.6.0/firebase-auth.js';
import {
  FieldPath, arrayRemove, arrayUnion, collection, connectFirestoreEmulator, deleteField, doc, getDoc, getDocs,
  initializeFirestore, onSnapshot, persistentLocalCache, persistentMultipleTabManager, query, serverTimestamp,
  setDoc, updateDoc, where, writeBatch,
} from 'https://www.gstatic.com/firebasejs/12.6.0/firebase-firestore.js';
import { firebaseConfig } from './config.js';

// On 127.0.0.1 the app talks to the local Firebase emulators, never to real data (see README).
const local = location.hostname === '127.0.0.1';
const app = initializeApp(local ? { projectId: 'demo-platehunt', apiKey: 'demo', authDomain: 'localhost' } : firebaseConfig);
const auth = getAuth(app);
// Reads come from the local cache, and writes wait for the network, so the app works without signal.
const db = initializeFirestore(app, { localCache: persistentLocalCache({ tabManager: persistentMultipleTabManager() }) });
if (local) {
  connectAuthEmulator(auth, 'http://127.0.0.1:9099', { disableWarnings: true });
  connectFirestoreEmulator(db, '127.0.0.1', 8282);
}

const trips = collection(db, 'trips');
const invite = (code) => doc(db, 'invites', code);
const mine = (uid) => query(trips, where('memberUids', 'array-contains', uid));

const toUser = (u) => u && { uid: u.uid, email: u.email ?? '', name: u.displayName?.trim() || u.email?.split('@')[0] || 'Hunter' };

export const onUser = (fn) => onAuthStateChanged(auth, (u) => fn(toUser(u)));
export const signIn = () => signInWithPopup(auth, new GoogleAuthProvider().setCustomParameters({ prompt: 'select_account' }));
export const signOut = () => authSignOut(auth);

/** Asks the user to confirm with Google first, so nothing is deleted if the sign-in can't be erased. */
export async function deleteAccount() {
  const { uid } = auth.currentUser;
  await reauthenticateWithPopup(auth.currentUser, new GoogleAuthProvider());
  for (const d of (await getDocs(mine(uid))).docs) {
    const t = toTrip(d);
    await (t.ownerUid === uid ? deleteTrip(t) : leaveTrip(t.id, uid));
  }
  await deleteUser(auth.currentUser);
}

export function onTrips(uid, fn, onError) {
  return onSnapshot(mine(uid), (snap) => fn(snap.docs.map(toTrip).sort((a, b) => b.createdAt - a.createdAt)), onError);
}

/** Returns the id at once; saved resolves when the server has the trip, which can be later when offline. */
export function createTrip(user, name, locationCode) {
  const ref = doc(trips);
  const inviteCode = newInviteCode();
  const batch = writeBatch(db);
  batch.set(ref, {
    name, ownerUid: user.uid, memberUids: [user.uid], memberNames: { [user.uid]: user.name },
    locationCode, inviteCode, createdAt: serverTimestamp(), plates: {},
  });
  batch.set(invite(inviteCode), { tripId: ref.id, ownerUid: user.uid });
  return { id: ref.id, saved: batch.commit() };
}

export const updateTrip = (id, name, locationCode) => updateDoc(doc(trips, id), { name, locationCode });
export const addPlate = (id, user, code) =>
  updateDoc(doc(trips, id), new FieldPath('plates', code), { by: user.uid, byName: user.name, at: serverTimestamp() });
export const removePlate = (id, code) => updateDoc(doc(trips, id), new FieldPath('plates', code), deleteField());

export async function joinTrip(user, code) {
  const tripId = (await getDoc(invite(code))).data()?.tripId;
  if (!tripId) throw new Error(`No trip found for code ${code}`);
  // The rules accept this update only when joinCode matches the trip's secret invite code.
  await setDoc(doc(trips, tripId), {
    memberUids: arrayUnion(user.uid), memberNames: { [user.uid]: user.name }, joinCode: code,
  }, { merge: true });
  return tripId;
}

export const leaveTrip = (id, uid) =>
  updateDoc(doc(trips, id), 'memberUids', arrayRemove(uid), new FieldPath('memberNames', uid), deleteField());

export function deleteTrip(trip) {
  const batch = writeBatch(db);
  batch.delete(doc(trips, trip.id));
  batch.delete(invite(trip.inviteCode));
  return batch.commit();
}

function newInviteCode() {
  const alphabet = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'; // 32 letters, no 0/O/1/I confusion
  return [...crypto.getRandomValues(new Uint8Array(6))].map((n) => alphabet[n % 32]).join('');
}

function toTrip(d) {
  const t = d.data({ serverTimestamps: 'estimate' });
  return {
    id: d.id,
    name: t.name,
    ownerUid: t.ownerUid,
    members: t.memberUids.map((uid) => t.memberNames?.[uid] ?? 'Friend'),
    locationCode: t.locationCode ?? null,
    inviteCode: t.inviteCode,
    createdAt: t.createdAt?.toMillis() ?? 0,
    plates: Object.entries(t.plates ?? {})
      .map(([code, p]) => ({ code, by: p.by, byName: p.byName ?? '', at: p.at?.toMillis() ?? 0 })),
  };
}
