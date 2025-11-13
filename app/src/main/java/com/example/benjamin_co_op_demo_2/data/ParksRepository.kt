package com.example.benjamin_co_op_demo_2.data

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

// ParksRepository is responsible for talking to the Winnipeg Open Data API
class ParksRepository {
    suspend fun searchByName(query: String): Result<List<ParkAsset>> = withContext(Dispatchers.IO) {
        try {
            val q = query.trim()
            if (q.isEmpty()) return@withContext Result.success(emptyList())

            val base = "https://data.winnipeg.ca/resource/dk7c-zxyd.json"
            //  park_name and asset_class
            val select = "park_name,asset_class"

            val escaped = q.replace("'", "''")
            val where = "upper(park_name) like upper('%$escaped%')"

            val uri = Uri.parse(base).buildUpon()
                .appendQueryParameter("\$select", select)
                .appendQueryParameter("\$where", where)
                .appendQueryParameter("\$limit", "100")
                .appendQueryParameter("\$order", "upper(park_name)")
                .build()

            val url = URL(uri.toString())
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 10_000
            conn.readTimeout = 15_000

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = BufferedReader(InputStreamReader(stream)).use { it.readText() }
            conn.disconnect()

            if (code !in 200..299) {
                return@withContext Result.failure(IllegalStateException("HTTP $code: $body"))
            }

            val arr = JSONArray(body)
            val list = mutableListOf<ParkAsset>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    ParkAsset(
                        parkName = obj.optStringOrNull("park_name"),
                        assetClass = obj.optStringOrNull("asset_class")
                    )
                )
            }
            Result.success(list)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }
}

//return a string or null if the key is missing.
private fun JSONObject.optStringOrNull(key: String): String? =
    if (has(key) && !isNull(key)) optString(key) else null
