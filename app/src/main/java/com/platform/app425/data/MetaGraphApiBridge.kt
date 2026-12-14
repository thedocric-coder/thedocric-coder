package com.platform.app425.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

private val Context.dataStore by preferencesDataStore(name = "nexus_whatsapp_prefs")

data class WhatsAppMessagePayload(
    val messaging_product: String = "whatsapp",
    val to: String,
    val type: String = "text",
    val text: TextPayload
)

data class TextPayload(
    val body: String
)

data class WhatsAppResponse(
    val messaging_product: String,
    val contacts: List<Contact>? = null,
    val messages: List<MessageIdResponse>? = null
)

data class Contact(
    val input: String,
    val wa_id: String
)

data class MessageIdResponse(
    val id: String
)

interface MetaWhatsAppApiService {
    @POST("{version}/{phone_number_id}/messages")
    suspend fun sendMessage(
        @Path("version") version: String = "v18.0",
        @Path("phone_number_id") phoneNumberId: String,
        @Header("Authorization") authorization: String,
        @Body payload: WhatsAppMessagePayload
    ): Response<WhatsAppResponse>
}

class MetaGraphApiBridge(private val context: Context) {

    private val phoneNumberIdKey = stringPreferencesKey("phone_number_id")
    private val accessTokenKey = stringPreferencesKey("access_token")

    val phoneNumberIdFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[phoneNumberIdKey] ?: "DEFAULT_PHONE_ID"
    }

    val accessTokenFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[accessTokenKey] ?: "DEFAULT_ACCESS_TOKEN"
    }

    suspend fun saveCredentials(phoneNumberId: String, accessToken: String) {
        context.dataStore.edit { preferences ->
            preferences[phoneNumberIdKey] = phoneNumberId
            preferences[accessTokenKey] = accessToken
        }
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://graph.facebook.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService: MetaWhatsAppApiService = retrofit.create(MetaWhatsAppApiService::class.java)

    suspend fun sendTextMessage(
        phoneNumberId: String,
        accessToken: String,
        recipientPhone: String,
        messageText: String
    ): Result<WhatsAppResponse> {
        return try {
            val payload = WhatsAppMessagePayload(
                to = recipientPhone,
                text = TextPayload(body = messageText)
            )
            val response = apiService.sendMessage(
                phoneNumberId = phoneNumberId,
                authorization = "Bearer $accessToken",
                payload = payload
            )
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Meta API Error: ${response.errorBody()?.string() ?: response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}