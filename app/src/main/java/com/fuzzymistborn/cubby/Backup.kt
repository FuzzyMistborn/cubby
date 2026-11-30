package com.fuzzymistborn.cubby

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Everything a parent can carry to another install. Never includes the PIN. */
data class Backup(
    val layout: Layout,
    val hidden: Set<String>,
    val layoutLocked: Boolean,
    val favoritesEnabled: Boolean,
    val hideNewApps: Boolean,
    val searchEnabled: Boolean = true,
    val tileColor: String = "WHITE",
    /** A [HomeBackground] name; the photo itself isn't backed up. */
    val background: String = "SYSTEM",
    /** Apps hidden while the tablet is off Wi-Fi. */
    val wifiOnly: Set<String> = emptySet(),
    val hideLabels: Boolean = false,
    /** An [IconSize] name. */
    val iconSize: String = "NORMAL",
    val haptics: Boolean = true,
) {
    fun toJson(): String = JSONObject()
        .put("app", "cubby")
        .put("version", VERSION)
        .put("layout", JSONObject(layout.toJson()))
        .put("hidden", JSONArray(hidden.sorted()))
        .put("layoutLocked", layoutLocked)
        .put("favoritesEnabled", favoritesEnabled)
        .put("hideNewApps", hideNewApps)
        .put("searchEnabled", searchEnabled)
        .put("tileColor", tileColor)
        .put("background", background)
        .put("wifiOnly", JSONArray(wifiOnly.sorted()))
        .put("hideLabels", hideLabels)
        .put("iconSize", iconSize)
        .put("haptics", haptics)
        .toString(2)

    companion object {
        const val VERSION = 1

        /** Null if [text] isn't a Cubby backup this version can read. */
        fun fromJson(text: String): Backup? = try {
            val o = JSONObject(text)
            if (o.optString("app") != "cubby" || o.getInt("version") > VERSION) {
                null
            } else {
                val h = o.getJSONArray("hidden")
                val w = o.optJSONArray("wifiOnly")
                Backup(
                    layout = Layout.fromJson(o.getJSONObject("layout").toString()) ?: return null,
                    hidden = List(h.length()) { h.getString(it) }.toSet(),
                    layoutLocked = o.optBoolean("layoutLocked", false),
                    favoritesEnabled = o.optBoolean("favoritesEnabled", false),
                    hideNewApps = o.optBoolean("hideNewApps", false),
                    searchEnabled = o.optBoolean("searchEnabled", true),
                    tileColor = o.optString("tileColor", "WHITE"),
                    background = o.optString("background", "SYSTEM"),
                    wifiOnly = if (w == null) emptySet() else List(w.length()) { w.getString(it) }.toSet(),
                    hideLabels = o.optBoolean("hideLabels", false),
                    iconSize = o.optString("iconSize", "NORMAL"),
                    haptics = o.optBoolean("haptics", true),
                )
            }
        } catch (e: JSONException) {
            null
        }
    }
}
