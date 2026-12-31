// A country as it appears on a licence plate: code is the international distinguishing sign
// (the letters in the EU blue band or the oval sticker). lat/lon are the capital's, used for distances.
// [code, name, ISO 3166 code (flag file), lat, lon, other names]
const EUROPE = [
  ['A', 'Austria', 'at', 48.2082, 16.3738, ['Österreich', 'Osterreich']],
  ['AL', 'Albania', 'al', 41.3275, 19.8187, ['Shqipëria']],
  ['AND', 'Andorra', 'ad', 42.5063, 1.5218],
  ['ARM', 'Armenia', 'am', 40.1792, 44.4991],
  ['AZ', 'Azerbaijan', 'az', 40.4093, 49.8671],
  ['B', 'Belgium', 'be', 50.8503, 4.3517, ['België', 'Belgique', 'Belgien']],
  ['BG', 'Bulgaria', 'bg', 42.6977, 23.3219],
  ['BIH', 'Bosnia and Herzegovina', 'ba', 43.8563, 18.4131, ['Bosnia', 'Herzegovina']],
  ['BY', 'Belarus', 'by', 53.9006, 27.559],
  ['CH', 'Switzerland', 'ch', 46.948, 7.4474, ['Schweiz', 'Suisse', 'Svizzera', 'Helvetia']],
  ['CY', 'Cyprus', 'cy', 35.1856, 33.3823],
  ['CZ', 'Czechia', 'cz', 50.0755, 14.4378, ['Czech Republic', 'Česko', 'Tschechien']],
  ['D', 'Germany', 'de', 52.52, 13.405, ['Deutschland', 'Allemagne']],
  ['DK', 'Denmark', 'dk', 55.6761, 12.5683, ['Danmark', 'Dänemark']],
  ['E', 'Spain', 'es', 40.4168, -3.7038, ['España', 'Espana', 'Spanien', 'Espagne']],
  ['EST', 'Estonia', 'ee', 59.437, 24.7536, ['Eesti']],
  ['F', 'France', 'fr', 48.8566, 2.3522, ['Frankreich', 'Francia']],
  ['FIN', 'Finland', 'fi', 60.1699, 24.9384, ['Suomi', 'Finnland']],
  ['FL', 'Liechtenstein', 'li', 47.141, 9.5209],
  ['FO', 'Faroe Islands', 'fo', 62.0079, -6.79, ['Føroyar', 'Faroes']],
  ['GBA', 'Alderney', 'gg', 49.7144, -2.1987],
  ['GBG', 'Guernsey', 'gg', 49.4542, -2.5361],
  ['GBJ', 'Jersey', 'je', 49.1858, -2.11],
  ['GBM', 'Isle of Man', 'im', 54.15, -4.4775, ['Mann']],
  ['GBZ', 'Gibraltar', 'gi', 36.1408, -5.3536],
  ['GE', 'Georgia', 'ge', 41.7151, 44.8271, ['Sakartvelo']],
  ['GR', 'Greece', 'gr', 37.9838, 23.7275, ['Hellas', 'Ellada', 'Griechenland']],
  ['H', 'Hungary', 'hu', 47.4979, 19.0402, ['Magyarország', 'Ungarn']],
  ['HR', 'Croatia', 'hr', 45.815, 15.9819, ['Hrvatska', 'Kroatien']],
  ['I', 'Italy', 'it', 41.9028, 12.4964, ['Italia', 'Italien']],
  ['IRL', 'Ireland', 'ie', 53.3498, -6.2603, ['Éire', 'Eire']],
  ['IS', 'Iceland', 'is', 64.1466, -21.9426, ['Ísland']],
  ['L', 'Luxembourg', 'lu', 49.6116, 6.1319, ['Luxemburg', 'Lëtzebuerg']],
  ['LT', 'Lithuania', 'lt', 54.6872, 25.2797, ['Lietuva', 'Litauen']],
  ['LV', 'Latvia', 'lv', 56.9496, 24.1052, ['Latvija', 'Lettland']],
  ['M', 'Malta', 'mt', 35.8989, 14.5146],
  ['MC', 'Monaco', 'mc', 43.7384, 7.4246],
  ['MD', 'Moldova', 'md', 47.0105, 28.8638],
  ['MNE', 'Montenegro', 'me', 42.4304, 19.2594, ['Crna Gora']],
  ['N', 'Norway', 'no', 59.9139, 10.7522, ['Norge', 'Norwegen']],
  ['NL', 'Netherlands', 'nl', 52.3676, 4.9041, ['Holland', 'Nederland', 'Niederlande']],
  ['NMK', 'North Macedonia', 'mk', 41.9981, 21.4254, ['MK', 'Macedonia']],
  ['P', 'Portugal', 'pt', 38.7223, -9.1393],
  ['PL', 'Poland', 'pl', 52.2297, 21.0122, ['Polska', 'Polen']],
  ['RKS', 'Kosovo', 'xk', 42.6629, 21.1655, ['KS', 'Kosova']],
  ['RO', 'Romania', 'ro', 44.4268, 26.1025, ['România', 'Rumänien']],
  ['RSM', 'San Marino', 'sm', 43.9424, 12.4578],
  ['RUS', 'Russia', 'ru', 55.7558, 37.6173, ['Rossiya']],
  ['S', 'Sweden', 'se', 59.3293, 18.0686, ['Sverige', 'Schweden']],
  ['SK', 'Slovakia', 'sk', 48.1486, 17.1077, ['Slovensko', 'Slowakei']],
  ['SLO', 'Slovenia', 'si', 46.0569, 14.5058, ['Slovenija', 'Slowenien']],
  ['SRB', 'Serbia', 'rs', 44.7866, 20.4489, ['Srbija', 'Serbien']],
  ['TR', 'Türkiye', 'tr', 39.9334, 32.8597, ['Turkey', 'Turkiye', 'Türkei']],
  ['UA', 'Ukraine', 'ua', 50.4501, 30.5234, ['Ukraina']],
  ['UK', 'United Kingdom', 'gb', 51.5074, -0.1278, ['GB', 'Great Britain', 'England', 'Scotland', 'Wales', 'Britain']],
  ['V', 'Vatican City', 'va', 41.9029, 12.4534, ['Holy See', 'Vatican']],
];

// Beyond Europe: rarer finds that still turn up on European roads.
const BEYOND = [
  ['CDN', 'Canada', 'ca', 45.4215, -75.6972],
  ['DZ', 'Algeria', 'dz', 36.7538, 3.0588],
  ['ET', 'Egypt', 'eg', 30.0444, 31.2357],
  ['HKJ', 'Jordan', 'jo', 31.9454, 35.9284],
  ['IL', 'Israel', 'il', 31.7683, 35.2137],
  ['IR', 'Iran', 'ir', 35.6892, 51.389],
  ['IRQ', 'Iraq', 'iq', 33.3152, 44.3661],
  ['KZ', 'Kazakhstan', 'kz', 51.1694, 71.4491],
  ['MA', 'Morocco', 'ma', 34.0209, -6.8416, ['Maroc']],
  ['RL', 'Lebanon', 'lb', 33.8938, 35.5018],
  ['SYR', 'Syria', 'sy', 33.5138, 36.2765],
  ['TN', 'Tunisia', 'tn', 36.8065, 10.1815],
  ['UAE', 'United Arab Emirates', 'ae', 24.4539, 54.3773, ['Emirates', 'Dubai']],
  ['USA', 'United States', 'us', 38.9072, -77.0369, ['America', 'US']],
  ['UZ', 'Uzbekistan', 'uz', 41.2995, 69.2401],
];

const toCountry = (inEurope) => ([code, name, iso, lat, lon, aliases = []]) => ({ code, name, iso, lat, lon, aliases, inEurope });
const byText = (a, b) => (a < b ? -1 : a > b ? 1 : 0);

export const all = [...EUROPE.map(toCountry(true)), ...BEYOND.map(toCountry(false))].sort((a, b) => byText(a.name, b.name));
export const europe = all.filter((c) => c.inEurope);

const codes = new Map(all.map((c) => [c.code, c]));
export const byCode = (code) => (code && codes.get(code.toUpperCase())) || null;

const norm = (s) => s.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().trim();

/**
 * Autocomplete over plate codes and country names. Ranking: exact code, exact alias code (GB→UK),
 * code prefix, exact name, name prefix, word prefix, contains.
 */
export function search(query, limit = 8) {
  const q = norm(query);
  if (!q) return [];
  const score = (c) => {
    const code = c.code.toLowerCase();
    const names = [c.name, ...c.aliases].map(norm);
    if (code === q) return 0;
    if (names.some((n) => n === q && n.length <= 3)) return 1;
    if (code.startsWith(q)) return 2;
    if (names.includes(q)) return 3;
    if (names.some((n) => n.startsWith(q))) return 4;
    if (names.some((n) => n.split(/[ -]/).some((w) => w.startsWith(q)))) return 5;
    if (q.length >= 3 && names.some((n) => n.includes(q))) return 6;
    return -1;
  };
  return all.map((c) => [score(c), c]).filter(([s]) => s >= 0)
    .sort(([s1, a], [s2, b]) => s1 - s2 || a.code.length - b.code.length || byText(a.name, b.name))
    .slice(0, limit).map(([, c]) => c);
}

/** Great-circle distance in km between two countries' capitals. */
export function distanceKm(a, b) {
  const rad = (d) => (d * Math.PI) / 180;
  const h = Math.sin(rad(b.lat - a.lat) / 2) ** 2
    + Math.cos(rad(a.lat)) * Math.cos(rad(b.lat)) * Math.sin(rad(b.lon - a.lon) / 2) ** 2;
  return Math.round(2 * 6371 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h)));
}
