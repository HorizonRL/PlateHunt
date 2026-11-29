package com.platehunt.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CountriesTest {
  private fun first(q: String) = Countries.search(q).first().code

  @Test fun exactCodeWins() {
    assertEquals("D", first("D"))
    assertEquals("NL", first("nl"))
    assertEquals("CH", first("ch"))
    assertEquals("I", first("i"))
  }

  @Test fun legacyCodesMapToCurrentOnes() {
    assertEquals("UK", first("GB"))
    assertEquals("NMK", first("MK"))
  }

  @Test fun searchesByNameAndAliasesIgnoringAccents() {
    assertEquals("D", first("germ"))
    assertEquals("D", first("deutsch"))
    assertEquals("NL", first("Holland"))
    assertEquals("A", first("osterreich"))
    assertEquals("CH", first("schweiz"))
    assertEquals("BIH", first("herzeg"))
  }

  @Test fun codesAreUnique() {
    assertEquals(Countries.all.size, Countries.all.map { it.code }.toSet().size)
  }

  @Test fun distanceIsSensible() {
    val berlin = Countries.byCode("D")!!
    val paris = Countries.byCode("F")!!
    val km = Countries.distanceKm(berlin, paris)
    assertTrue("Berlin-Paris was $km", km in 860..900)
    assertEquals(0, Countries.distanceKm(paris, paris))
  }

  @Test fun flagEmoji() {
    assertEquals("🇩🇪", Countries.byCode("D")!!.flag)
  }
}

class StatsTest {
  private fun trip(name: String, vararg codes: String, loc: String? = null) = Trip(
    id = name, name = name, ownerUid = "u", members = emptyList(), locationCode = loc, inviteCode = "X",
    createdAt = 0, plates = codes.associateWith { PlateFind(it, "u", "U", 0) },
  )

  @Test fun summary() {
    val trips = listOf(trip("Alps", "D", "A", "CH", "I", loc = "CH"), trip("France", "F", "D"), trip("Empty"))
    val s = Stats.summarize(trips)
    assertEquals(5, s.uniqueCountries)
    assertEquals(3, s.totalTrips)
    assertEquals("Alps", s.bestTripName)
    assertEquals(4, s.bestTripCount)
    assertEquals(2.0, s.averagePerTrip, 0.001)
    assertEquals("D", s.farthest!!.first.code)
  }

  @Test fun emptySummary() {
    val s = Stats.summarize(emptyList())
    assertEquals(0, s.uniqueCountries)
    assertEquals(null, s.bestTripName)
    assertEquals(0.0, s.averagePerTrip, 0.0)
  }

  @Test fun newForUser() {
    val trips = listOf(trip("A", "D"), trip("B", "F"))
    assertFalse(Stats.isNewForUser("D", trips))
    assertTrue(Stats.isNewForUser("PL", trips))
  }
}
