package com.platehunt.app.data

data class User(val uid: String, val name: String, val email: String, val photoUrl: String?)

data class PlateFind(
  val code: String,
  val addedByUid: String,
  val addedByName: String,
  val addedAt: Long,
) {
  val country: Country? get() = Countries.byCode(code)
}

data class Member(val uid: String, val name: String)

/** A trip is a set of unique countries (keyed by plate code) found while travelling. */
data class Trip(
  val id: String,
  val name: String,
  val ownerUid: String,
  val members: List<Member>,
  val locationCode: String?,
  val inviteCode: String,
  val createdAt: Long,
  val plates: Map<String, PlateFind>,
) {
  val location: Country? get() = Countries.byCode(locationCode)
  val count: Int get() = plates.size
  fun platesRecentFirst(): List<PlateFind> = plates.values.sortedByDescending { it.addedAt }
}

data class Summary(
  val uniqueCountries: Int,
  val totalTrips: Int,
  val bestTripName: String?,
  val bestTripCount: Int,
  val averagePerTrip: Double,
  val foundCodes: Set<String>,
  val farthest: Pair<Country, Int>?,
)

object Stats {
  fun summarize(trips: List<Trip>): Summary {
    val found = trips.flatMap { it.plates.keys }.toSet()
    val best = trips.maxByOrNull { it.count }?.takeIf { it.count > 0 }
    val farthest = trips.flatMap { t ->
      val home = t.location ?: return@flatMap emptyList()
      t.plates.values.mapNotNull { p -> p.country?.let { it to Countries.distanceKm(home, it) } }
    }.maxByOrNull { it.second }
    return Summary(
      uniqueCountries = found.size,
      totalTrips = trips.size,
      bestTripName = best?.name,
      bestTripCount = best?.count ?: 0,
      averagePerTrip = if (trips.isEmpty()) 0.0 else trips.sumOf { it.count }.toDouble() / trips.size,
      foundCodes = found,
      farthest = farthest,
    )
  }

  /** True when [code] has never been found in any of the user's trips: time to celebrate. */
  fun isNewForUser(code: String, trips: List<Trip>): Boolean = trips.none { code in it.plates }
}
