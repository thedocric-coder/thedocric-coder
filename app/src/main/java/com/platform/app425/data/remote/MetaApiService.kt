package com.platform.app425.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class MetaMessageRequest(
    val messaging_product: String = "whatsapp",
    val to: String,
    val type: String = "text",
    val text: MetaTextContent
)

data class MetaTextContent(
    val body: String
)

data class MetaMessageResponse(
    val messaging_product: String,
    val contacts: List<MetaContact>?,
    val messages: List<MetaMessageId>?
)

data class MetaContact(
    val input: String,
    val wa_id: String
)

data class MetaMessageId(
    val id: String
)

interface MetaApiService {

    @POST("{phone_number_id}/messages")
    suspend fun sendMessage(
        @Header("Authorization") authorization: String,
        @Path("phone_number_id") phoneNumberId: String,
        @Body request: MetaMessageRequest
    ): Response<MetaMessageResponse>

    @GET("{phone_number_id}")
    suspend fun getAccountInfo(
        @Header("Authorization") authorization: String,
        @Path("phone_number_id") phoneNumberId: String,
        @Query("fields") fields: String = "name,verified_name,quality_rating"
    ): Response<Map<String, Any>>
}