package com.platform.generated.bridge

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class WhatsAppMessageRequest(
    val messaging_product: String = "whatsapp",
    val to: String,
    val type: String = "text",
    val text: WhatsAppTextBody
)

data class WhatsAppTextBody(
    val body: String
)

data class WhatsAppMessageResponse(
    val messaging_product: String?,
    val contacts: List<WhatsAppContact>?,
    val messages: List<WhatsAppMessageId>?
)

data class WhatsAppContact(
    val input: String?,
    val wa_id: String?
)

data class WhatsAppMessageId(
    val id: String?
)

interface WhatsAppApiService {

    @POST("{phoneNumberId}/messages")
    suspend fun sendMessage(
        @Path("phoneNumberId") phoneNumberId: String,
        @Header("Authorization") authorization: String,
        @Body request: WhatsAppMessageRequest
    ): Response<WhatsAppMessageResponse>

    @GET("{phoneNumberId}")
    suspend fun getAccountInfo(
        @Path("phoneNumberId") phoneNumberId: String,
        @Header("Authorization") authorization: String
    ): Response<Map<String, Any>>
}