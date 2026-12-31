import { all, byCode, distanceKm, europe, search } from './countries.js';
import { isNewForUser, summarize } from './stats.js';
import * as store from './store.js';

const $ = (sel) => document.querySelector(sel);
const app = $('#app');
const dialog = $('#dialog');

const state = {
  user: undefined, // undefined while Firebase is starting, null when signed out
  trips: null, // null while the first snapshot is loading
  query: '',
  sort: 'recent',
  signingIn: false,
  signInError: '',
};

// ---------- small helpers ----------

const ESCAPES = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };
/** Names and trip data come from other people, so every value goes through esc() before it becomes HTML. */
const esc = (s) => String(s).replace(/[&<>"']/g, (c) => ESCAPES[c]);
const number = new Intl.NumberFormat();
const firstName = (name) => name.trim().split(' ')[0];
const countries = (n) => (n === 1 ? 'country' : 'countries');

const PATHS = {
  car: '<path d="M4 16v-4l2-6h12l2 6v4zM4 12h16M6 16v2M18 16v2"/>',
  chart: '<path d="M5 20v-8M12 20V4M19 20v-5"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  join: '<path d="M10 17l5-5-5-5M15 12H4M14 4h6v16h-6"/>',
  back: '<path d="M19 12H5M12 5l-7 7 7 7"/>',
  share: '<path d="M12 15V3M8 7l4-4 4 4M6 11H5v10h14V11h-1"/>',
  edit: '<path d="M4 20h4L19 9l-4-4L4 16z"/>',
  trash: '<path d="M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13"/>',
  leave: '<path d="M14 17l5-5-5-5M19 12H8M10 4H4v16h6"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="M20 20l-4-4"/>',
  close: '<path d="M6 6l12 12M18 6L6 18"/>',
};
const icon = (name) => `<svg class="icon" viewBox="0 0 24 24" aria-hidden="true">${PATHS[name]}</svg>`;
// Flag images, because Windows browsers don't draw flag emoji.
const flag = (c) => (c ? `<img class="flag" src="flags/${c.iso}.svg" alt="">` : '');
const plate = (code) => `<span class="plate"><b>${esc(code)}</b>${flag(byCode(code)) || '<i>?</i>'}</span>`;
const avatar = (name, cls = '') => `<span class="avatar ${cls}" title="${esc(name)}">${esc([...name.trim()][0]?.toUpperCase() ?? '?')}</span>`;

const relative = new Intl.RelativeTimeFormat(undefined, { numeric: 'auto' });
function ago(at) {
  const minutes = Math.floor((Date.now() - at) / 60000);
  if (minutes < 1) return 'just now';
  if (minutes < 60) return relative.format(-minutes, 'minute');
  if (minutes < 1440) return relative.format(-Math.floor(minutes / 60), 'hour');
  if (minutes < 10080) return relative.format(-Math.floor(minutes / 1440), 'day');
  return new Date(at).toLocaleDateString();
}

let toastTimer;
function toast(text) {
  $('#toast').textContent = text;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { $('#toast').textContent = ''; }, 4000);
}

const ERRORS = {
  'permission-denied': "You don't have access to that trip",
  unavailable: 'You seem to be offline. Try again when you have signal',
  'auth/popup-blocked': 'Your browser blocked the Google window. Allow pop-ups for this site',
  'auth/network-request-failed': 'You seem to be offline',
  'auth/user-mismatch': 'That is a different Google account',
};
const CANCELLED = ['auth/popup-closed-by-user', 'auth/cancelled-popup-request'];
const friendly = (e) => ERRORS[e.code] ?? e.message;
const showError = (e) => { if (!CANCELLED.includes(e.code)) toast(friendly(e)); };

// ---------- screens ----------

/** The address after # is the screen: "", summary, trip/ID or join/CODE. */
const route = () => location.hash.slice(1).split('/');
const openTrip = () => (route()[0] === 'trip' && state.trips?.find((t) => t.id === route()[1])) || null;

function render() {
  // Live updates redraw the screen, so put the cursor back where it was.
  const { id, selectionStart, selectionEnd } = document.activeElement;
  const trip = openTrip();
  if (state.user === undefined) app.innerHTML = '<p class="center" role="status">Loading…</p>';
  else if (!state.user) app.innerHTML = signInScreen();
  else if (trip) app.innerHTML = tripScreen(trip);
  else app.innerHTML = (route()[0] === 'summary' ? summaryScreen() : tripsScreen()) + tabs();
  const focused = id && app.querySelector(`#${id}`);
  if (focused) {
    focused.focus({ preventScroll: true });
    focused.setSelectionRange?.(selectionStart, selectionEnd);
  }
}

const signInScreen = () => `
  <div class="welcome">
    <div class="plates">${['D', 'F', 'I', 'CH', 'NL'].map(plate).join('')}</div>
    <h1>PlateHunt</h1>
    <p>Spot plates from other countries on the road.<br>Collect them all.</p>
    <button class="button primary" data-act="sign-in" ${state.signingIn ? 'disabled' : ''}>${state.signingIn ? 'Signing in…' : 'Continue with Google'}</button>
    ${state.signInError ? `<p class="danger" role="alert">Sign-in failed: ${esc(state.signInError)}</p>` : ''}
    <p class="muted">Your trips sync across devices and can be shared with friends.<br><a href="privacy.html">Privacy policy</a></p>
  </div>`;

function tabs() {
  const tab = (hash, name, label) =>
    `<a href="#${hash}" ${(route()[0] === 'summary') === (hash === 'summary') ? 'aria-current="page"' : ''}>${icon(name)}${label}</a>`;
  return `<nav class="tabs">${tab('', 'car', 'Trips')}${tab('summary', 'chart', 'Summary')}</nav>`;
}

const empty = (emoji, title, text) => `<div class="empty"><span aria-hidden="true">${emoji}</span><h2>${title}</h2><p class="muted">${text}</p></div>`;

const tripsScreen = () => `
  <header class="row">
    <div class="grow"><p class="label">Hey ${esc(firstName(state.user.name))} 👋</p><h1>Your trips</h1></div>
    <button data-act="profile" aria-label="Your account">${avatar(state.user.name, 'large')}</button>
  </header>
  <div class="tiles">
    <button class="button primary" data-act="new-trip">${icon('plus')}New trip</button>
    <button class="button" data-act="join">${icon('join')}Join with code</button>
  </div>
  ${!state.trips ? '<p class="center" role="status">Loading your trips…</p>'
    : state.trips.map(tripCard).join('')
      || empty('🚗', 'No trips yet', 'Start a trip before you hit the road, then log every foreign plate you spot.')}`;

function tripCard(t) {
  const home = byCode(t.locationCode);
  const flags = recentFirst(t.plates).map((p) => byCode(p.code)).filter(Boolean);
  return `
    <button class="card" data-act="open" data-id="${esc(t.id)}">
      <span class="row">
        <span class="grow"><h2>${esc(t.name)}</h2>
          <span class="muted">${[home && `${flag(home)} ${home.name}`, t.members.length > 1 && `${t.members.length} hunters`].filter(Boolean).join(' · ')}</span></span>
        <span class="end"><span class="count">${t.plates.length}</span><br><span class="muted">${countries(t.plates.length)}</span></span>
      </span>
      ${flags.length ? `<span class="flags">${flags.slice(0, 12).map(flag).join('')}${flags.length > 12 ? `<span class="muted">+${flags.length - 12}</span>` : ''}</span>` : ''}
    </button>`;
}

const recentFirst = (plates) => plates.toSorted((a, b) => b.at - a.at);

function tripScreen(t) {
  const home = byCode(t.locationCode);
  const owner = t.ownerUid === state.user.uid;
  const km = (p) => (home && byCode(p.code) ? distanceKm(home, byCode(p.code)) : null);
  const sorts = { recent: 'Recent', ...(home && { farthest: 'Farthest' }), name: 'A–Z' };
  const sort = sorts[state.sort] ? state.sort : 'recent';
  const plates = sort === 'farthest' ? t.plates.toSorted((a, b) => (km(b) ?? -1) - (km(a) ?? -1))
    : sort === 'name' ? t.plates.toSorted((a, b) => label(a.code).localeCompare(label(b.code)))
      : recentFirst(t.plates);
  const left = europe.filter((c) => !t.plates.some((p) => p.code === c.code)).length;
  return `
    <header class="row">
      <a class="icon-button" href="#" aria-label="Back to trips">${icon('back')}</a><span class="grow"></span>
      <button class="icon-button" data-act="share" aria-label="Share trip">${icon('share')}</button>
      <button class="icon-button" data-act="edit" aria-label="Edit trip">${icon('edit')}</button>
      <button class="icon-button" data-act="leave" aria-label="${owner ? 'Delete' : 'Leave'} trip">${icon(owner ? 'trash' : 'leave')}</button>
    </header>
    <h1>${esc(t.name)}</h1>
    <div class="row">
      <button class="chip" data-act="edit">📍 ${home ? `${flag(home)} ${home.name}` : 'Set trip country'}</button>
      <span class="avatars">${t.members.slice(0, 5).map((m) => avatar(m)).join('')}</span>
    </div>
    <section class="card">
      <p><span class="big">${t.plates.length}</span> <span class="muted">${countries(t.plates.length)} found</span></p>
      <p class="muted">${left} European ${countries(left)} still out there</p>
    </section>
    <form data-form="add">
      ${field({ id: 'query', value: state.query, placeholder: 'Spotted a plate? Type D, NL, Italy…', label: 'Plate code or country', search: true })}
    </form>
    <div class="suggestions" id="suggestions">${suggestions(state.query, t)}</div>
    ${plates.length ? `
      <div class="row"><p class="label grow">Collected</p><div class="sort">
        ${Object.entries(sorts).map(([k, v]) => `<button data-act="sort" data-sort="${k}" aria-pressed="${k === sort}">${v}</button>`).join('')}
      </div></div>
      ${plates.map((p) => `
        <article class="card row">
          ${plate(p.code)}
          <div class="grow"><p class="name">${esc(label(p.code))}</p>
            <p class="muted">by ${p.by === state.user.uid ? 'you' : esc(firstName(p.byName))} · ${ago(p.at)}</p></div>
          ${km(p) === null ? '' : `<div class="end"><p class="name">${number.format(km(p))}</p><p class="muted">km away</p></div>`}
          <button class="icon-button" data-act="remove" data-code="${esc(p.code)}" aria-label="Remove ${esc(label(p.code))}">${icon('close')}</button>
        </article>`).join('')}
      ${home ? '<p class="muted center">Distances are capital to capital.</p>' : ''}`
    : empty('🔭', 'Eyes on the road', "Type the letters on a plate's blue band, or the country name, to log it.")}`;
}

const label = (code) => byCode(code)?.name ?? code;

const field = ({ id, value = '', placeholder, label: text, search: isSearch, max = 40, extra = '' }) => `
  <label class="field">${isSearch ? icon('search') : ''}
    <input id="${id}" value="${esc(value)}" placeholder="${esc(placeholder)}" aria-label="${esc(text)}" maxlength="${max}" autocomplete="off" spellcheck="false" ${extra}></label>`;

function suggestions(query, trip) {
  if (!query.trim()) return '';
  const home = byCode(trip?.locationCode);
  return search(query).map((c) => `
    <button type="button" data-act="pick" data-code="${c.code}">${plate(c.code)}<span class="grow name">${c.name}</span>
      <span class="muted">${trip?.plates.some((p) => p.code === c.code) ? '✓ found' : home ? `${number.format(distanceKm(home, c))} km` : ''}</span></button>`).join('')
    || `<p class="muted">No country matches “${esc(query)}”</p>`;
}

function summaryScreen() {
  const trips = state.trips ?? [];
  const s = summarize(trips);
  const inEurope = europe.filter((c) => s.found.has(c.code));
  const missing = europe.filter((c) => !s.found.has(c.code));
  const beyond = all.filter((c) => !c.inEurope && s.found.has(c.code));
  const collection = (list, cls = '') => list.map((c) => `<li class="${cls}" title="${c.name}${cls ? ' (not found yet)' : ''}"><img class="flag" src="flags/${c.iso}.svg" alt="${c.name}${cls ? ', not found yet' : ''}"><span>${c.code}</span></li>`).join('');
  return `
    <header><p class="label">All trips</p><h1>Summary</h1></header>
    <section class="card"><p class="label">Unique countries</p><p class="big">${s.found.size}</p>
      <p class="muted">${inEurope.length} of ${europe.length} in Europe</p>
      <div class="bar"><div style="width:${(inEurope.length / europe.length) * 100}%"></div></div></section>
    <div class="tiles">
      <section class="card"><p class="label">Total trips</p><p class="mid">${trips.length}</p></section>
      <section class="card"><p class="label">Avg per trip</p><p class="mid">${s.average.toFixed(1)}</p></section>
    </div>
    <section class="card"><p class="label">Best trip 🏆</p>
      ${s.best ? `<div class="row"><h2 class="grow">${esc(s.best.name)}</h2><p class="end"><span class="count">${s.best.plates.length}</span><br><span class="muted">${countries(s.best.plates.length)}</span></p></div>`
    : '<p class="name">Log a plate to crown a winner</p>'}</section>
    ${s.farthest ? `<section class="card"><p class="label">Farthest traveller 🛣️</p>
      <div class="row"><h2 class="grow">${flag(s.farthest.country)} ${s.farthest.country.name}</h2><h2>${number.format(s.farthest.km)} km</h2></div></section>` : ''}
    <section class="card"><p class="label">Europe collection</p>
      <ul class="collection">${collection(inEurope)}${collection(missing, 'missing')}</ul>
      ${beyond.length ? `<br><p class="label">Beyond Europe</p><ul class="collection">${collection(beyond)}</ul>` : ''}</section>`;
}

// ---------- dialogs ----------

let onSubmit = null;
let picked = null; // the country chosen in the trip dialog

function openDialog(html, submit) {
  dialog.innerHTML = `<form method="dialog">${html}</form>`;
  onSubmit = submit ?? null;
  if (!dialog.open) dialog.showModal();
}
const actions = (confirm, { danger } = {}) => `<div class="actions">
  <button type="button" class="link" data-act="close">Cancel</button><button class="link ${danger ? 'danger' : ''}">${confirm}</button></div>`;

const confirmDialog = (title, text, confirm, submit) =>
  openDialog(`<h2>${esc(title)}</h2><p>${esc(text)}</p>${actions(confirm, { danger: true })}`, submit);

function tripDialog(title, confirm, trip, submit) {
  picked = byCode(trip?.locationCode);
  openDialog(`<h2>${title}</h2>
    ${field({ id: 'trip-name', value: trip?.name, placeholder: 'Trip name, e.g. Alps road trip', label: 'Trip name', max: 80, extra: 'required pattern=".*\\S.*"' })}
    <p class="label">Where are you travelling? (optional)</p>
    <div id="location"></div>${actions(confirm)}`, () => submit($('#trip-name').value.trim(), picked?.code ?? null));
  renderLocation();
}
function renderLocation() {
  $('#location').innerHTML = picked
    ? `<span class="chip">${flag(picked)} ${picked.name}</span> <button type="button" class="link" data-act="clear-location">Change</button>`
    : `${field({ id: 'location-query', placeholder: 'Country or plate code', label: 'Trip country', search: true })}
       <div class="suggestions" id="location-suggestions"></div>
       <p class="muted">Set it to see how far each plate travelled to meet you.</p>`;
}

function joinDialog(code = '') {
  openDialog(`<h2>Join a trip</h2><p class="muted">Ask your travel buddy for their 6-letter trip code.</p>
    ${field({ id: 'join-code', value: code, placeholder: 'ABC123', label: 'Trip code', max: 7, extra: 'required pattern="\\s*([A-Za-z0-9]\\s*){6}" title="6 letters or digits" autocapitalize="characters"' })}
    ${actions('Join')}`, async () => {
    try {
      const id = await store.joinTrip(state.user, $('#join-code').value.replace(/\s/g, '').toUpperCase());
      location.hash = `trip/${id}`;
      toast("You're in! Happy hunting 🚗");
    } catch (e) { showError(e); }
  });
}

const inviteLink = (trip) => `${location.origin}${location.pathname}#join/${trip.inviteCode}`;

const shareDialog = (trip) => openDialog(`<h2>Hunt together</h2>
  <p class="muted">Friends who join can see this trip and add plates too.</p>
  <p class="code">${esc(trip.inviteCode.slice(0, 3))} ${esc(trip.inviteCode.slice(3))}</p>
  <button type="button" class="button primary" data-act="send-invite">${navigator.share ? 'Share invite' : 'Copy invite link'}</button>
  <div class="actions"><button class="link">Done</button></div>`);

const profileDialog = () => openDialog(`
  <div class="row">${avatar(state.user.name, 'large')}<div class="grow"><h2>${esc(state.user.name)}</h2><p class="muted">${esc(state.user.email)}</p></div></div>
  <p class="label">Appearance</p>
  <div class="segments">${['auto', 'light', 'dark'].map((t) => `<button type="button" data-act="theme" data-theme="${t}" aria-pressed="${document.documentElement.dataset.theme === t}">${t[0].toUpperCase()}${t.slice(1)}</button>`).join('')}</div>
  <div><button type="button" class="link" data-act="sign-out">Sign out</button><br>
    <a class="link" href="privacy.html">Privacy policy</a><br>
    <button type="button" class="link danger" data-act="delete-account">Delete account</button></div>
  <div class="actions"><button class="link">Done</button></div>`);

// ---------- adding a plate ----------

function addPlate(country) {
  const trip = openTrip();
  state.query = '';
  if (trip.plates.some((p) => p.code === country.code)) {
    toast(`${country.name} is already in this trip`);
  } else {
    if (isNewForUser(country.code, state.trips)) celebrate(country, summarize(state.trips).found.size + 1);
    else toast(`${country.name} added`);
    // Shown right away and synced when online, so don't wait for the result.
    store.addPlate(trip.id, state.user, country.code).catch(showError);
  }
  render();
}

/** Full-screen "new country" moment, only when the country is new across all of the user's trips. */
function celebrate(country, total) {
  document.activeElement.blur();
  const el = document.createElement('button');
  el.className = 'celebration';
  el.innerHTML = `<canvas></canvas>${flag(country)}<strong>NEW COUNTRY!</strong><h1>${country.name}</h1>${plate(country.code)}
    <p>That's #${total} in your collection 🎉</p><small>Tap to keep hunting</small>`;
  const done = () => { el.remove(); clearTimeout(timer); };
  const timer = setTimeout(done, 3800);
  el.onclick = done;
  document.body.append(el);
  el.focus();
  navigator.vibrate?.([40, 120, 40]);
  if (!matchMedia('(prefers-reduced-motion: reduce)').matches) confetti(el.querySelector('canvas'));
}

function confetti(canvas) {
  const w = (canvas.width = innerWidth);
  const h = (canvas.height = innerHeight);
  const ctx = canvas.getContext('2d');
  const colors = ['#fc0', '#fc0', '#3b7bf6', '#039', '#fff', '#e5383b', '#2ba84a'];
  const pieces = Array.from({ length: 160 }, (_, i) => ({
    angle: Math.random() * Math.PI * 2, speed: 0.35 + Math.random() * 0.9, spin: (Math.random() - 0.5) * 12,
    color: colors[i % colors.length], w: 6 + Math.random() * 8, h: 4 + Math.random() * 6,
  }));
  const start = performance.now();
  requestAnimationFrame(function frame(now) {
    const p = Math.max(0, (now - start) / 2600);
    ctx.clearRect(0, 0, w, h);
    if (p >= 1 || !canvas.isConnected) return;
    ctx.globalAlpha = Math.min(1, 1.2 - p);
    for (const c of pieces) {
      const dist = Math.max(w, h) * 0.75 * c.speed * (1 - (1 - p) ** 2);
      ctx.setTransform(1, 0, 0, 1, w / 2 + Math.cos(c.angle) * dist, h * 0.42 + Math.sin(c.angle) * dist + h * 0.55 * p * p);
      ctx.rotate(c.spin * p);
      ctx.fillStyle = c.color;
      ctx.fillRect(0, 0, c.w, c.h);
    }
    ctx.setTransform(1, 0, 0, 1, 0, 0);
    requestAnimationFrame(frame);
  });
}

// ---------- actions ----------

const ACTIONS = {
  async 'sign-in'() {
    Object.assign(state, { signingIn: true, signInError: '' });
    render();
    try { await store.signIn(); } catch (e) { if (!CANCELLED.includes(e.code)) state.signInError = friendly(e); }
    state.signingIn = false;
    render();
  },
  open(el) { location.hash = `trip/${el.dataset.id}`; },
  profile: profileDialog,
  join: () => joinDialog(),
  close: () => dialog.close(),
  'new-trip': () => tripDialog('New trip', 'Start hunting', null, (name, code) => {
    const { id, saved } = store.createTrip(state.user, name, code);
    saved.catch(showError);
    location.hash = `trip/${id}`;
  }),
  edit() {
    const trip = openTrip();
    tripDialog('Edit trip', 'Save', trip, (name, code) => { store.updateTrip(trip.id, name, code).catch(showError); });
  },
  share: () => shareDialog(openTrip()),
  async 'send-invite'() {
    const trip = openTrip();
    const text = `Join my PlateHunt trip “${trip.name}” 🚗 Code: ${trip.inviteCode}`;
    try {
      if (navigator.share) await navigator.share({ text, url: inviteLink(trip) });
      else { await navigator.clipboard.writeText(`${text}\n${inviteLink(trip)}`); toast('Invite copied'); }
    } catch (e) { if (e.name !== 'AbortError') toast("Couldn't share. Give your friend the code instead"); }
  },
  leave() {
    const trip = openTrip();
    const owner = trip.ownerUid === state.user.uid;
    confirmDialog(
      `${owner ? 'Delete' : 'Leave'} “${trip.name}”?`,
      owner ? "This deletes the trip and its plates for everyone it's shared with. This can't be undone."
        : "You'll stop seeing this trip. You can rejoin with its code.",
      owner ? 'Delete' : 'Leave',
      () => {
        (owner ? store.deleteTrip(trip) : store.leaveTrip(trip.id, state.user.uid)).catch(showError);
        location.hash = '';
      },
    );
  },
  remove(el) {
    const { id } = openTrip();
    const { code } = el.dataset;
    confirmDialog(`Remove ${label(code)}?`, 'It will be removed from this trip for everyone.', 'Remove',
      () => { store.removePlate(id, code).catch(showError); });
  },
  sort(el) { state.sort = el.dataset.sort; render(); },
  pick(el) {
    const country = byCode(el.dataset.code);
    if (dialog.open) { picked = country; renderLocation(); } else addPlate(country);
  },
  'clear-location'() { picked = null; renderLocation(); $('#location-query').focus(); },
  theme(el) {
    document.documentElement.dataset.theme = el.dataset.theme;
    localStorage.setItem('theme', el.dataset.theme);
    profileDialog();
  },
  'sign-out'() { dialog.close(); store.signOut(); },
  'delete-account': () => confirmDialog('Delete your account?',
    "Your trips are deleted, you're removed from shared trips, and your sign-in is erased. This can't be undone. Google will ask you to confirm it's you.",
    'Delete', () => { store.deleteAccount().then(() => toast('Your account is deleted'), showError); }),
};

document.addEventListener('click', (e) => {
  const el = e.target.closest('[data-act]');
  if (el) ACTIONS[el.dataset.act](el);
});

document.addEventListener('input', ({ target }) => {
  if (target.id === 'query') {
    state.query = target.value;
    $('#suggestions').innerHTML = suggestions(state.query, openTrip());
  } else if (target.id === 'location-query') {
    $('#location-suggestions').innerHTML = suggestions(target.value);
  }
});

document.addEventListener('submit', (e) => {
  if (e.target.dataset.form === 'add') {
    e.preventDefault();
    const [match] = search(state.query);
    if (match) addPlate(match);
  } else if (e.target.closest('dialog')) {
    onSubmit?.();
  }
});

// Enter in the country box picks the first match instead of saving the trip.
dialog.addEventListener('keydown', (e) => {
  if (e.key !== 'Enter' || e.target.id !== 'location-query') return;
  e.preventDefault();
  $('#location-suggestions button')?.click();
});

function navigate() {
  state.query = '';
  if (dialog.open) dialog.close();
  render();
  scrollTo(0, 0);
  if (state.user && route()[0] === 'join') {
    const code = route()[1];
    history.replaceState(null, '', '#');
    joinDialog(code);
  }
}
addEventListener('hashchange', navigate);

let stopTrips = () => {};
store.onUser((user) => {
  stopTrips();
  Object.assign(state, { user, trips: null });
  stopTrips = user
    ? store.onTrips(user.uid, (trips) => { state.trips = trips; render(); }, (e) => { state.trips = []; render(); showError(e); })
    : () => {};
  navigate();
});

if (location.hostname !== '127.0.0.1') navigator.serviceWorker?.register('sw.js');
