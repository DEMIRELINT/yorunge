package com.demirelint.yorunge.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

fun interface SatNogsApi {
    @GET("api/tle/?format=json")
    suspend fun kayitlariGetir(): List<YorungeKaydi>

    companion object {
        fun olustur(): SatNogsApi = Retrofit.Builder()
            .baseUrl("https://db.satnogs.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SatNogsApi::class.java)
    }
}
