package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class FreeDictWordDto(
    val word: String? = null,
    val phonetic: String? = null,
    val phonetics: List<FreeDictPhoneticDto>? = null,
    val meanings: List<FreeDictMeaningDto>? = null
)

@JsonClass(generateAdapter = true)
data class FreeDictPhoneticDto(
    val text: String? = null,
    val audio: String? = null
)

@JsonClass(generateAdapter = true)
data class FreeDictMeaningDto(
    val partOfSpeech: String? = null,
    val definitions: List<FreeDictDefinitionDto>? = null,
    val synonyms: List<String>? = null,
    val antonyms: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class FreeDictDefinitionDto(
    val definition: String? = null,
    val example: String? = null,
    val synonyms: List<String>? = null,
    val antonyms: List<String>? = null
)

interface FreeDictionaryApiService {
    @GET("api/v2/entries/en/{word}")
    suspend fun lookupWord(@Path("word") word: String): Response<List<FreeDictWordDto>>
}

object DictionaryNetworkClient {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: FreeDictionaryApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.dictionaryapi.dev/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FreeDictionaryApiService::class.java)
    }
}
