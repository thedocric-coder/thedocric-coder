package com.platform.generated.bridge

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface WhatsAppBridge {

    @POST("{phoneNumberId}/messages")
    suspend fun sendMessage(
        @Path("phoneNumberId") phoneNumberId: String,
        @Header("Authorization") authorization: String,
        @Body messagePayload: WhatsAppMessagePayload
    ): Response<WhatsAppSendResponse>
}

data class WhatsAppMessagePayload(
    val messaging_product: String = "whatsapp",
    val to: String,
    val type: String = "text",
    val text: WhatsAppTextContent
)

data class WhatsAppTextContent(
    val body: String
)

data class WhatsAppSendResponse(
    val messaging_product: String,
    val contacts: List<WhatsAppContact>?,
    val messages: List<WhatsAppMessageId>?
)

data class WhatsAppContact(
    val input: String,
    val wa_id: String
)

data class WhatsAppMessageId(
    val id: String
)