package com.platform.generated.engine

import android.content.Context
import android.util.Log
import com.platform.generated.bridge.WhatsAppApiService
import com.platform.generated.data.AutomationDatabase
import com.platform.generated.data.DeviceEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AtendimentoEngine(
    private val context: Context,
    private val whatsAppApiService: WhatsAppApiService
) {
    private val database = AutomationDatabase.getDatabase(context)
    private val deviceDao = database.deviceDao()
    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _engineStatus = MutableStateFlow("Engine Idle")
    val engineStatus: StateFlow<String> = _engineStatus.asStateFlow()

    fun processIncomingDevice(device: DeviceEntity) {
        engineScope.launch {
            try {
                _engineStatus.value = "Processando dispositivo: ${device.name}"
                Log.d("AtendimentoEngine", "Analisando dispositivo Bluetooth: ${device.address} - RSSI: ${device.rssi}")

                // Regra de triagem baseada no RSSI ou nome do dispositivo
                val mensagemAutomatizada = when {
                    device.rssi > -65 -> {
                        "Olá! Notamos que seu dispositivo Bluetooth (${device.name}) está muito próximo do nosso Hub de Automação. Deseja iniciar o parelho?"
                    }
                    device.rssi in -85..-66 -> {
                        "Olá! Detectamos o sinal de seu equipamento (${device.name}) em nossa área de cobertura intermediária. Como podemos ajudar?"
                    }
                    else -> {
                        "Olá! Sinal fraco detectado para o dispositivo ${device.name}. Aproxime-se para melhor conexão."
                    }
                }

                // Envia a mensagem através do WhatsApp Bridge Service (Simulado ou Real)
                // Usamos um número padrão ou extraído para fins de demonstração da engine local
                val numeroDestinoExemplo = "+5511999999999"
                
                whatsAppApiService.sendMessage(numeroDestinoExemplo, mensagemAutomatizada)
                
                // Atualiza estado local no banco se necessário
                val updatedDevice = device.copy(lastSeen = System.currentTimeMillis())
                deviceDao.insertDevice(updatedDevice)

                _engineStatus.value = "Atendimento automatizado disparado para ${device.name}"
            } catch (e: Exception) {
                Log.e("AtendimentoEngine", "Erro ao processar motor de atendimento", e)
                _engineStatus.value = "Erro no motor: ${e.localizedMessage}"
            }
        }
    }

    fun resetEngine() {
        _engineStatus.value = "Engine Resetada"
    }
}