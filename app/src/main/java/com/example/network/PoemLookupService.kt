package com.example.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GanjoorSearchPoemDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String = "",
    @Json(name = "fullTitle") val fullTitle: String = "",
    @Json(name = "plainText") val plainText: String = "",
    @Json(name = "fullUrl") val fullUrl: String = ""
)

@JsonClass(generateAdapter = true)
data class GanjoorVerseDto(
    @Json(name = "vOrder") val vOrder: Int = 0,
    @Json(name = "coupletIndex") val coupletIndex: Int = 0,
    @Json(name = "text") val text: String = ""
)

@JsonClass(generateAdapter = true)
data class GanjoorPoemDetailDto(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "title") val title: String = "",
    @Json(name = "fullTitle") val fullTitle: String = "",
    @Json(name = "plainText") val plainText: String = "",
    @Json(name = "verses") val verses: List<GanjoorVerseDto> = emptyList()
)

interface GanjoorApi {
    @GET("api/ganjoor/poem/search")
    suspend fun searchPoems(
        @Query("term") term: String,
        @Query("catId") catId: Int = 0,
        @Query("PageNumber") pageNumber: Int = 1,
        @Query("PageSize") pageSize: Int = 6
    ): List<GanjoorSearchPoemDto>

    @GET("api/ganjoor/poem/{id}")
    suspend fun getPoemById(
        @Path("id") poemId: Int
    ): GanjoorPoemDetailDto
}

data class OnlinePoemResult(
    val title: String,
    val fullTitle: String,
    val couplets: List<Pair<String, String>>,
    val plainText: String,
    val sourceUrl: String
)

class PoemLookupRepository {
    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val api: GanjoorApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.ganjoor.net/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GanjoorApi::class.java)
    }

    suspend fun searchAndFetchPoem(query: String): List<OnlinePoemResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim().take(80)
        if (trimmed.isEmpty()) return@withContext emptyList()
        try {
            val hits = api.searchPoems(term = trimmed).take(4)
            hits.map { hit ->
                val detail = if (hit.id > 0) {
                    runCatching { api.getPoemById(hit.id) }.getOrNull()
                } else null

                val verses = detail?.verses.orEmpty()
                val couplets = verses.chunked(2).mapNotNull { pair ->
                    when (pair.size) {
                        2 -> pair[0].text to pair[1].text
                        1 -> pair[0].text to ""
                        else -> null
                    }
                }
                OnlinePoemResult(
                    title = detail?.title?.ifBlank { hit.title } ?: hit.title,
                    fullTitle = detail?.fullTitle?.ifBlank { hit.fullTitle } ?: hit.fullTitle,
                    couplets = couplets,
                    plainText = detail?.plainText?.ifBlank { hit.plainText } ?: hit.plainText,
                    sourceUrl = if (hit.fullUrl.isNotBlank()) "https://ganjoor.net${hit.fullUrl}" else "https://ganjoor.net"
                )
            }
        } catch (e: CancellationException) {
            throw e
        }
    }
}
