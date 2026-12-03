package edu.stevens.cs597.seatfinder

import android.content.Context
import android.content.SharedPreferences

object FavoriteSeats {

    private const val PREFS_NAME = "favorite_seats"
    private const val KEY_SAVED = "saved_keys"

    private val savedKeys = linkedSetOf<String>()   // keeps the order seats were added
    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        val stored = p.getString(KEY_SAVED, "") ?: ""
        stored.split(",").filter { it.isNotBlank() }.forEach { savedKeys.add(it) }
    }

    private fun save() {
        prefs?.edit()?.putString(KEY_SAVED, savedKeys.joinToString(","))?.apply()
    }

    private fun key(floorId: String, seatId: String) = "$floorId-$seatId"

    fun isFavorite(floorId: String, seatId: String): Boolean =
        key(floorId, seatId) in savedKeys

    fun toggle(floorId: String, seatId: String): Boolean {
        val k = key(floorId, seatId)
        val nowSaved = if (savedKeys.remove(k)) {
            false
        } else {
            savedKeys.add(k)
            true
        }
        save()
        return nowSaved
    }

    fun remove(floorId: String, seatId: String) {
        if (savedKeys.remove(key(floorId, seatId))) save()
    }

    fun clear() {
        savedKeys.clear()
        save()
    }

    fun all(): List<Pair<Floor, Seat>> {
        val floors = GlobalSeatMap.buildings.flatMap { it.floors }
        return savedKeys.mapNotNull { k ->
            floors.firstNotNullOfOrNull { floor ->
                floor.seats.find { seat -> key(floor.id, seat.id) == k }?.let { seat -> floor to seat }
            }
        }
    }
}