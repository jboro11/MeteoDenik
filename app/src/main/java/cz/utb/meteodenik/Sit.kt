package cz.utb.meteodenik

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@Serializable
data class OpenMeteoDto(
    val current: CurrentDto
)

@Serializable
data class CurrentDto(
    @SerialName("temperature_2m") val temperature2m: Double,
    @SerialName("relative_humidity_2m") val relativeHumidity2m: Int? = null,
    @SerialName("wind_speed_10m") val windSpeed10m: Double? = null,
    @SerialName("weather_code") val weatherCode: Int? = null,
    val time: String? = null
)

fun OpenMeteoDto.toDomain(): MeteoZaznam = MeteoZaznam(
    teplota = current.temperature2m,
    vlhkost = current.relativeHumidity2m,
    vitr = current.windSpeed10m,
    stav = StavPocasi.zKodu(current.weatherCode),
    casMereni = current.time
)

interface MeteoApi {
    @GET("v1/forecast")
    suspend fun predpoved(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code"
    ): OpenMeteoDto
}

object Sit {
    private val json = Json { ignoreUnknownKeys = true }

    private val klient: OkHttpClient by lazy {
        val logovani = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
            else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(logovani)
            .build()
    }

    val api: MeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(klient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MeteoApi::class.java)
    }
}
