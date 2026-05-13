package com.nammametro.sahaya.data

import android.content.Context
import org.json.JSONObject

class MetroRepository private constructor(context: Context) {
    val stations: List<Station>
    val connections: List<Connection>

    init {
        val jsonText = context.applicationContext.assets.open("metro_data.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonText)
        stations = parseStations(root)
        connections = parseConnections(root)
    }

    private fun parseStations(root: JSONObject): List<Station> {
        val stationArray = root.getJSONArray("stations")
        return List(stationArray.length()) { index ->
            val item = stationArray.getJSONObject(index)
            val exitsArray = item.getJSONArray("exits")
            val exits = List(exitsArray.length()) { exitIndex ->
                val exit = exitsArray.getJSONObject(exitIndex)
                ExitInfo(
                    gate = exit.getString("gate"),
                    destinationEn = exit.getString("destination_en"),
                    destinationKn = exit.getString("destination_kn")
                )
            }
            Station(
                id = item.getString("id"),
                nameEn = item.getString("name_en"),
                nameKn = item.getString("name_kn"),
                line = MetroLine.fromRaw(item.getString("line")),
                imageName = item.optString("image", "real_platform"),
                exits = exits
            )
        }
    }

    private fun parseConnections(root: JSONObject): List<Connection> {
        val connectionArray = root.getJSONArray("connections")
        return List(connectionArray.length()) { index ->
            val item = connectionArray.getJSONObject(index)
            Connection(
                from = item.getString("from"),
                to = item.getString("to"),
                minutes = item.getInt("minutes")
            )
        }
    }

    fun stationById(id: String): Station? = stations.firstOrNull { it.id == id }

    fun stationByDisplayName(displayName: String, languageCode: String): Station? {
        val normalized = displayName.trim()
        return stations.firstOrNull {
            it.displayName(languageCode).equals(normalized, ignoreCase = true) ||
                it.nameEn.equals(normalized, ignoreCase = true) ||
                it.nameKn == normalized
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: MetroRepository? = null

        fun getInstance(context: Context): MetroRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: MetroRepository(context).also { INSTANCE = it }
            }
        }
    }
}
