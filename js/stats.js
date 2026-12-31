import { byCode, distanceKm } from './countries.js';

export function summarize(trips) {
  const found = new Set(trips.flatMap((t) => t.plates.map((p) => p.code)));
  const best = trips.reduce((b, t) => (t.plates.length > (b?.plates.length ?? 0) ? t : b), null);
  let farthest = null;
  for (const t of trips) {
    const home = byCode(t.locationCode);
    if (!home) continue;
    for (const p of t.plates) {
      const country = byCode(p.code);
      const km = country ? distanceKm(home, country) : -1;
      if (km > (farthest?.km ?? -1)) farthest = { country, km };
    }
  }
  return {
    found,
    best,
    farthest,
    average: trips.length ? trips.reduce((n, t) => n + t.plates.length, 0) / trips.length : 0,
  };
}

/** True when the code has never been found in any of the user's trips: time to celebrate. */
export const isNewForUser = (code, trips) => !trips.some((t) => t.plates.some((p) => p.code === code));
