package com.cart3r.hackac.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface HackAcApi {

    @GET("api/pages")
    suspend fun pages(
        @Header("Authorization") token: String
    ): PagesResponse

    @POST("api/deploy")
    suspend fun deploy(
        @Header("Authorization") token: String,
        @Body request: DeployRequest
    ): DeployResponse

    @DELETE("api/pages/{id}")
    suspend fun delete(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): DeleteResponse
}
