package com.platform.app425.services

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface MetaApiService {

    @POST("{version}/{phone_number_id}/messages")
    suspend fun sendMessage(
        @Header("Authorization") authorization: String,
        @Path("version") version: String = "v18.0",
        @Path("phone_number_id") phoneNumberId: String,
        @Body payload: Map<String, Any>
    ): Response<Map<String, Any>>
}