package com.cart3r.hackac.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object ApiFactory {

    fun create(baseUrl: String): HackAcApi {
        val normalizedUrl =
            if (baseUrl.endsWith("/")) baseUrl
            else "$baseUrl/"

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .addConverterFactory(
                MoshiConverterFactory.create(moshi)
            )
            .build()
            .create(HackAcApi::class.java)
    }
}
