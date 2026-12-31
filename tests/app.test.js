import assert from 'node:assert/strict';
import { existsSync, readFileSync } from 'node:fs';
import test from 'node:test';
import { all, byCode, distanceKm, search } from '../js/countries.js';
import { isNewForUser, summarize } from '../js/stats.js';

const first = (q) => search(q)[0]?.code;

test('exact code wins', () => {
  for (const code of ['D', 'NL', 'CH', 'I']) assert.equal(first(code.toLowerCase()), code);
});

test('legacy codes map to current ones', () => {
  assert.equal(first('GB'), 'UK');
  assert.equal(first('MK'), 'NMK');
});

test('searches by name and alias, ignoring accents', () => {
  const cases = { germ: 'D', deutsch: 'D', Holland: 'NL', osterreich: 'A', schweiz: 'CH', herzeg: 'BIH' };
  for (const [q, code] of Object.entries(cases)) assert.equal(first(q), code);
  assert.deepEqual(search('zzz'), []);
});

test('codes are unique and every country has a flag file', () => {
  assert.equal(new Set(all.map((c) => c.code)).size, all.length);
  for (const c of all) assert.ok(existsSync(new URL(`../flags/${c.iso}.svg`, import.meta.url)), c.name);
});

test('distance is sensible', () => {
  const km = distanceKm(byCode('D'), byCode('F'));
  assert.ok(km >= 860 && km <= 900, `Berlin-Paris was ${km}`);
  assert.equal(distanceKm(byCode('F'), byCode('F')), 0);
});

const trip = (name, codes, locationCode = null) => ({ name, locationCode, plates: codes.map((code) => ({ code })) });

test('summary', () => {
  const s = summarize([trip('Alps', ['D', 'A', 'CH', 'I'], 'CH'), trip('France', ['F', 'D']), trip('Empty', [])]);
  assert.equal(s.found.size, 5);
  assert.equal(s.best.name, 'Alps');
  assert.equal(s.average, 2);
  assert.equal(s.farthest.country.code, 'D');
});

test('empty summary', () => {
  assert.deepEqual(summarize([]), { found: new Set(), best: null, farthest: null, average: 0 });
});

test('new for user', () => {
  const trips = [trip('A', ['D']), trip('B', ['F'])];
  assert.equal(isNewForUser('D', trips), false);
  assert.equal(isNewForUser('PL', trips), true);
});

test('every flag is saved for offline use', () => {
  const sw = readFileSync(new URL('../sw.js', import.meta.url), 'utf8');
  const saved = sw.match(/FLAGS = '(.*)'/)[1].split(' ');
  assert.deepEqual(saved, [...new Set(all.map((c) => c.iso))].sort());
});

test('every icon in the manifest exists', () => {
  const { icons } = JSON.parse(readFileSync(new URL('../manifest.webmanifest', import.meta.url), 'utf8'));
  for (const i of icons) assert.ok(existsSync(new URL(`../${i.src}`, import.meta.url)), i.src);
});
