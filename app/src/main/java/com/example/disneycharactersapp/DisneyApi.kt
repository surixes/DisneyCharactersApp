package com.example.disneycharactersapp

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class DisneyCharacter(
    @SerializedName("_id")
    val id: Int,
    val name: String?,
    val films: List<String>?
)

data class CharacterPage(
    val info: PageInfo?,
    val data: List<DisneyCharacter>?
)

data class PageInfo(
    val totalPages: Int
)

interface DisneyApi {
    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int = 12
    ): CharacterPage
}

object DisneyService {
    val api: DisneyApi = Retrofit.Builder()
        .baseUrl("https://api.disneyapi.dev/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DisneyApi::class.java)
}
