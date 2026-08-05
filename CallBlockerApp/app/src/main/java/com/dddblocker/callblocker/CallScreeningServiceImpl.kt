package com.dddblocker.callblocker

import android.provider.ContactsContract
import android.telecom.Call
import android.telecom.CallScreeningService

/**
 * Serviço de triagem de chamadas.
 * Regras (nesta ordem):
 *   1. Se o número está na agenda de contatos -> SEMPRE permite.
 *   2. Se não for possível identificar o DDD (número oculto/curto) -> permite
 *      (para não bloquear serviços de emergência ou números especiais).
 *   3. Se o DDD estiver na lista de permitidos (padrão: 79) -> permite.
 *   4. Caso contrário -> BLOQUEIA (rejeita a chamada e não notifica).
 */
class CallScreeningServiceImpl : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val rawNumber = callDetails.handle?.schemeSpecificPart

        val response = CallResponse.Builder()

        if (rawNumber.isNullOrBlank()) {
            // Número oculto / desconhecido -> deixa passar
            respondToCall(callDetails, response.build())
            return
        }

        if (isInContacts(rawNumber)) {
            respondToCall(callDetails, response.build())
            return
        }

        val ddd = extractDDD(rawNumber)
        val allowedDDDs = Prefs.getAllowedDDDs(applicationContext)

        val shouldBlock = ddd != null && ddd !in allowedDDDs

        if (shouldBlock) {
            Prefs.logBlockedCall(applicationContext, rawNumber, ddd)
            response
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSkipNotification(false) // troque para true se não quiser nem notificação
                .setSkipCallLog(false)
        }

        respondToCall(callDetails, response.build())
    }

    /** Extrai os dois dígitos do DDD de um número no formato brasileiro. */
    private fun extractDDD(rawNumber: String): String? {
        var digits = rawNumber.filter { it.isDigit() }

        // Remove código do país (55) quando presente
        if (digits.startsWith("55") && digits.length >= 12) {
            digits = digits.substring(2)
        }

        // Número nacional brasileiro válido: DDD (2) + número (8 ou 9 dígitos)
        return if (digits.length in 10..11) digits.substring(0, 2) else null
    }

    private fun isInContacts(rawNumber: String): Boolean {
        return try {
            val uri = android.net.Uri.withAppendedPath(
                ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                android.net.Uri.encode(rawNumber)
            )
            val cursor = applicationContext.contentResolver.query(
                uri,
                arrayOf(ContactsContract.PhoneLookup._ID),
                null, null, null
            )
            val found = cursor?.use { it.moveToFirst() } ?: false
            found
        } catch (e: SecurityException) {
            // Sem permissão de contatos -> não conseguimos checar, assume que não é contato
            false
        }
    }
}
