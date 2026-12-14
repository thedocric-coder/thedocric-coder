package com.platform.generated.bridge

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

data class WhatsAppMessageRequest(
    val recipientPhone: String,
    val messageText: String,
    val bluetoothDeviceContext: String? = null
)

data class WhatsAppMessageResponse(
    val success: Boolean,
    val messageId: String?,
    val error: String?
)

interface WhatsAppApiBridge {

    @POST("v15.0/{phone_number_id}/messages")
    suspend fun sendWhatsAppMessage(
        @Path("phone_number_id") phoneNumberId: String,
        @Body request: WhatsAppMessageRequest
    ): Response<WhatsAppMessageResponse>
}