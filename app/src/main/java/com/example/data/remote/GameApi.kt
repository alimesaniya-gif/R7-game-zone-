package com.example.data.remote

import com.example.data.model.GDGame
import com.example.data.model.GithubResponse
import retrofit2.http.GET
import retrofit2.http.Url

interface GameApi {
    @GET
    suspend fun getGithubGames(@Url url: String): GithubResponse

    @GET
    suspend fun getGDGames(@Url url: String): List<GDGame>
}
