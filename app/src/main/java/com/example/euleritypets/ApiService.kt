package com.example.euleritypets

import retrofit2.http.GET

interface ApiService {

    @GET("pets")
    suspend fun getPets(): List<Pet>
}