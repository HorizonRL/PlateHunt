package com.platehunt.app.data

import java.text.Normalizer
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class Region { EUROPE, BEYOND }

/**
 * A country as it appears on a licence plate: [code] is the international distinguishing sign
 * (the letters in the oval sticker or the EU blue band, e.g. "D" for Germany).
 * [lat]/[lon] are the capital's coordinates, used for distances.
 */
data class Country(
  val code: String,
  val name: String,
  val iso2: String,
  val lat: Double,
  val lon: Double,
  val region: Region = Region.EUROPE,
  val aliases: List<String> = emptyList(),
) {
  /** Flag emoji built from the ISO 3166 alpha-2 code. */
  val flag: String
    get() = iso2.uppercase().map { Character.toChars(0x1F1E6 + (it - 'A')).concatToString() }.joinToString("")
}

object Countries {
  val all: List<Country> = listOf(
    Country("A", "Austria", "AT", 48.2082, 16.3738, aliases = listOf("Österreich", "Osterreich")),
    Country("AL", "Albania", "AL", 41.3275, 19.8187, aliases = listOf("Shqipëria")),
    Country("AND", "Andorra", "AD", 42.5063, 1.5218),
    Country("ARM", "Armenia", "AM", 40.1792, 44.4991),
    Country("AZ", "Azerbaijan", "AZ", 40.4093, 49.8671),
    Country("B", "Belgium", "BE", 50.8503, 4.3517, aliases = listOf("België", "Belgique", "Belgien")),
    Country("BG", "Bulgaria", "BG", 42.6977, 23.3219),
    Country("BIH", "Bosnia and Herzegovina", "BA", 43.8563, 18.4131, aliases = listOf("Bosnia", "Herzegovina")),
    Country("BY", "Belarus", "BY", 53.9006, 27.5590),
    Country("CH", "Switzerland", "CH", 46.9480, 7.4474, aliases = listOf("Schweiz", "Suisse", "Svizzera", "Helvetia")),
    Country("CY", "Cyprus", "CY", 35.1856, 33.3823),
    Country("CZ", "Czechia", "CZ", 50.0755, 14.4378, aliases = listOf("Czech Republic", "Česko", "Tschechien")),
    Country("D", "Germany", "DE", 52.5200, 13.4050, aliases = listOf("Deutschland", "Allemagne")),
    Country("DK", "Denmark", "DK", 55.6761, 12.5683, aliases = listOf("Danmark", "Dänemark")),
    Country("E", "Spain", "ES", 40.4168, -3.7038, aliases = listOf("España", "Espana", "Spanien", "Espagne")),
    Country("EST", "Estonia", "EE", 59.4370, 24.7536, aliases = listOf("Eesti")),
    Country("F", "France", "FR", 48.8566, 2.3522, aliases = listOf("Frankreich", "Francia")),
    Country("FIN", "Finland", "FI", 60.1699, 24.9384, aliases = listOf("Suomi", "Finnland")),
    Country("FL", "Liechtenstein", "LI", 47.1410, 9.5209),
    Country("FO", "Faroe Islands", "FO", 62.0079, -6.7900, aliases = listOf("Føroyar", "Faroes")),
    Country("GBA", "Alderney", "GG", 49.7144, -2.1987),
    Country("GBG", "Guernsey", "GG", 49.4542, -2.5361),
    Country("GBJ", "Jersey", "JE", 49.1858, -2.1100),
    Country("GBM", "Isle of Man", "IM", 54.1500, -4.4775, aliases = listOf("Mann")),
    Country("GBZ", "Gibraltar", "GI", 36.1408, -5.3536),
    Country("GE", "Georgia", "GE", 41.7151, 44.8271, aliases = listOf("Sakartvelo")),
    Country("GR", "Greece", "GR", 37.9838, 23.7275, aliases = listOf("Hellas", "Ellada", "Griechenland")),
    Country("H", "Hungary", "HU", 47.4979, 19.0402, aliases = listOf("Magyarország", "Ungarn")),
    Country("HR", "Croatia", "HR", 45.8150, 15.9819, aliases = listOf("Hrvatska", "Kroatien")),
    Country("I", "Italy", "IT", 41.9028, 12.4964, aliases = listOf("Italia", "Italien")),
    Country("IRL", "Ireland", "IE", 53.3498, -6.2603, aliases = listOf("Éire", "Eire")),
    Country("IS", "Iceland", "IS", 64.1466, -21.9426, aliases = listOf("Ísland")),
    Country("L", "Luxembourg", "LU", 49.6116, 6.1319, aliases = listOf("Luxemburg", "Lëtzebuerg")),
    Country("LT", "Lithuania", "LT", 54.6872, 25.2797, aliases = listOf("Lietuva", "Litauen")),
    Country("LV", "Latvia", "LV", 56.9496, 24.1052, aliases = listOf("Latvija", "Lettland")),
    Country("M", "Malta", "MT", 35.8989, 14.5146),
    Country("MC", "Monaco", "MC", 43.7384, 7.4246),
    Country("MD", "Moldova", "MD", 47.0105, 28.8638),
    Country("MNE", "Montenegro", "ME", 42.4304, 19.2594, aliases = listOf("Crna Gora")),
    Country("N", "Norway", "NO", 59.9139, 10.7522, aliases = listOf("Norge", "Norwegen")),
    Country("NL", "Netherlands", "NL", 52.3676, 4.9041, aliases = listOf("Holland", "Nederland", "Niederlande")),
    Country("NMK", "North Macedonia", "MK", 41.9981, 21.4254, aliases = listOf("MK", "Macedonia")),
    Country("P", "Portugal", "PT", 38.7223, -9.1393),
    Country("PL", "Poland", "PL", 52.2297, 21.0122, aliases = listOf("Polska", "Polen")),
    Country("RKS", "Kosovo", "XK", 42.6629, 21.1655, aliases = listOf("KS", "Kosova")),
    Country("RO", "Romania", "RO", 44.4268, 26.1025, aliases = listOf("România", "Rumänien")),
    Country("RSM", "San Marino", "SM", 43.9424, 12.4578),
    Country("RUS", "Russia", "RU", 55.7558, 37.6173, aliases = listOf("Rossiya")),
    Country("S", "Sweden", "SE", 59.3293, 18.0686, aliases = listOf("Sverige", "Schweden")),
    Country("SK", "Slovakia", "SK", 48.1486, 17.1077, aliases = listOf("Slovensko", "Slowakei")),
    Country("SLO", "Slovenia", "SI", 46.0569, 14.5058, aliases = listOf("Slovenija", "Slowenien")),
    Country("SRB", "Serbia", "RS", 44.7866, 20.4489, aliases = listOf("Srbija", "Serbien")),
    Country("TR", "Türkiye", "TR", 39.9334, 32.8597, aliases = listOf("Turkey", "Turkiye", "Türkei")),
    Country("UA", "Ukraine", "UA", 50.4501, 30.5234, aliases = listOf("Ukraina")),
    Country("UK", "United Kingdom", "GB", 51.5074, -0.1278, aliases = listOf("GB", "Great Britain", "England", "Scotland", "Wales", "Britain")),
    Country("V", "Vatican City", "VA", 41.9029, 12.4534, aliases = listOf("Holy See", "Vatican")),

    // Beyond Europe: rarer finds that still turn up on European roads.
    Country("CDN", "Canada", "CA", 45.4215, -75.6972, Region.BEYOND),
    Country("DZ", "Algeria", "DZ", 36.7538, 3.0588, Region.BEYOND),
    Country("ET", "Egypt", "EG", 30.0444, 31.2357, Region.BEYOND),
    Country("HKJ", "Jordan", "JO", 31.9454, 35.9284, Region.BEYOND),
    Country("IL", "Israel", "IL", 31.7683, 35.2137, Region.BEYOND),
    Country("IR", "Iran", "IR", 35.6892, 51.3890, Region.BEYOND),
    Country("IRQ", "Iraq", "IQ", 33.3152, 44.3661, Region.BEYOND),
    Country("KZ", "Kazakhstan", "KZ", 51.1694, 71.4491, Region.BEYOND),
    Country("MA", "Morocco", "MA", 34.0209, -6.8416, Region.BEYOND, listOf("Maroc")),
    Country("RL", "Lebanon", "LB", 33.8938, 35.5018, Region.BEYOND),
    Country("SYR", "Syria", "SY", 33.5138, 36.2765, Region.BEYOND),
    Country("TN", "Tunisia", "TN", 36.8065, 10.1815, Region.BEYOND),
    Country("UAE", "United Arab Emirates", "AE", 24.4539, 54.3773, Region.BEYOND, listOf("Emirates", "Dubai")),
    Country("USA", "United States", "US", 38.9072, -77.0369, Region.BEYOND, listOf("America", "US")),
    Country("UZ", "Uzbekistan", "UZ", 41.2995, 69.2401, Region.BEYOND),
  ).sortedBy { it.name }

  private val byCode = all.associateBy { it.code }
  val europe: List<Country> = all.filter { it.region == Region.EUROPE }

  fun byCode(code: String?): Country? = code?.let { byCode[it.uppercase()] }

  private fun norm(s: String): String =
    Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").lowercase().trim()

  /**
   * Autocomplete over plate codes and country names. Ranking:
   * exact code, exact alias code (GB→UK), code prefix, name prefix, word prefix, contains.
   */
  fun search(query: String, limit: Int = 8): List<Country> {
    val q = norm(query)
    if (q.isEmpty()) return emptyList()
    fun score(c: Country): Int? {
      val code = c.code.lowercase()
      val names = (listOf(c.name) + c.aliases).map(::norm)
      return when {
        code == q -> 0
        names.any { it == q && it.length <= 3 } -> 1
        code.startsWith(q) -> 2
        names.any { it == q } -> 3
        names.any { it.startsWith(q) } -> 4
        names.any { n -> n.split(' ', '-').any { it.startsWith(q) } } -> 5
        q.length >= 3 && names.any { it.contains(q) } -> 6
        else -> null
      }
    }
    return all.mapNotNull { c -> score(c)?.let { it to c } }
      .sortedWith(compareBy({ it.first }, { it.second.code.length }, { it.second.name }))
      .take(limit)
      .map { it.second }
  }

  /** Great-circle distance in km between two countries' capitals. */
  fun distanceKm(a: Country, b: Country): Int {
    val r = 6371.0
    val dLat = Math.toRadians(b.lat - a.lat)
    val dLon = Math.toRadians(b.lon - a.lon)
    val h = sin(dLat / 2).let { it * it } +
      cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sin(dLon / 2).let { it * it }
    return (2 * r * atan2(sqrt(h), sqrt(1 - h))).roundToInt()
  }
}
