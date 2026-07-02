package com.profilediscovery.data.remote.api

import com.profilediscovery.data.remote.dto.RandomUserResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RandomUserApiService {

    /**
     * Fetches a page of randomly generated user profiles.
     * @param results number of profiles to fetch
     * @param seed a stable seed so "pages" stay consistent across requests
     *             (randomuser.me would otherwise return a fresh random set
     *             every call, which makes paging/searching feel broken).
     */
    @GET("api/")
    suspend fun fetchProfiles(
        @Query("results") results: Int = 20,
        @Query("seed") seed: String = "profilediscovery",
        @Query("page") page: Int = 1
    ): RandomUserResponse

    companion object {
        const val BASE_URL = "https://randomuser.me/"
    }
}
