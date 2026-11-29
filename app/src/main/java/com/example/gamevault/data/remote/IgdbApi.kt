package com.example.gamevault.data.remote

import com.example.gamevault.BuildConfig
import com.google.gson.annotations.SerializedName
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

//Reference: GenAI see prompt (06)

//Defines the calls our app can do
interface IgdbApiService {
    //"games" endpoint
    @POST("games")
    suspend fun queryGames(@Body query: RequestBody): List<IgdbGameDto>
}

//Defines the data we want to capture from the response
data class IgdbGameDto(
    val id: Int,
    val name: String? = null,
    val rating: Double? = null,
    @SerializedName("aggregated_rating") val aggregatedRating: Double? = null,
    //IGDB returns cover as a json object so we store it in a different class
    val cover: IgdbImageDto? = null,
    // Extra fields for details screen
    val summary: String? = null,
    @SerializedName("first_release_date") val firstReleaseDate: Long? = null,
    val artworks: List<IgdbImageDto>? = null,
    val screenshots: List<IgdbImageDto>? = null,
    val genres: List<IgdbGenreDto>? = null,
    @SerializedName("involved_companies") val involvedCompanies: List<IgdbInvolvedCompanyDto>? = null,
    @SerializedName("similar_games") val similarGames: List<Int>? = null
)
data class IgdbImageDto(
    val url: String? = null
)

data class IgdbGenreDto(
    val name: String? = null
)

data class IgdbInvolvedCompanyDto(
    val developer: Boolean? = null,
    val company: IgdbCompanyDto? = null
)

data class IgdbCompanyDto(
    val name: String? = null
)

//Helper which converts plain text query to OkHttp RequestBody
fun String.toApicalypseBody(): RequestBody =
    this.trimIndent().toRequestBody("text/plain".toMediaType())

object IgdbClient {
    private const val BASE_URL = "https://api.igdb.com/v4/"

    val api: IgdbApiService by lazy {
        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Client-ID", BuildConfig.IGDB_CLIENT_ID)
                .addHeader("Authorization", "Bearer ${BuildConfig.IGDB_ACCESS_TOKEN}")
                .addHeader("Accept", "application/json")
                .build()
            chain.proceed(request)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(IgdbApiService::class.java)
    }
}