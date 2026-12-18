package com.example.triagem

import android.provider.ContactsContract
import android.net.Uri
import android.telecom.Call
import android.telecom.CallScreeningService

class ServicoTriagem : CallScreeningService() {

    override fun onScreenCall(detalhes: Call.Details) {
        val resposta = CallResponse.Builder()
        if (detalhes.callDirection == Call.Details.DIRECTION_INCOMING) {
            val numero = detalhes.handle?.schemeSpecificPart
            val bloqueioLigado = getSharedPreferences("triagem", MODE_PRIVATE)
                .getBoolean("bloqueioLigado", true)
            val liberar = !bloqueioLigado ||
                (!numero.isNullOrBlank() && (ehContato(numero) || atingiuLimite(numero)))
            if (!liberar) {
                resposta.setDisallowCall(true)
                resposta.setRejectCall(true)
                resposta.setSkipNotification(true)
            }
        }
        respondToCall(detalhes, resposta.build())
    }

    private fun ehContato(numero: String): Boolean {
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(numero)
        )
        return try {
            contentResolver.query(uri, arrayOf(ContactsContract.PhoneLookup._ID), null, null, null)
                ?.use { it.moveToFirst() } ?: false
        } catch (erro: SecurityException) {
            false
        }
    }

    private fun atingiuLimite(numero: String): Boolean {
        val preferencias = getSharedPreferences("triagem", MODE_PRIVATE)
        val limite = preferencias.getInt("limiteChamadas", 2)
        val janelaMilissegundos = preferencias.getInt("janelaMinutos", 10) * 60_000L
        val agora = System.currentTimeMillis()
        val chave = "historico_$numero"
        limparHistoricoAntigo(preferencias, agora, maxOf(janelaMilissegundos, 86_400_000L))
        val recentes = (preferencias.getString(chave, "") ?: "")
            .split(",")
            .mapNotNull { it.toLongOrNull() }
            .filter { agora - it <= janelaMilissegundos }
            .plus(agora)
        preferencias.edit().putString(chave, recentes.joinToString(",")).apply()
        return recentes.size >= limite
    }

    private fun limparHistoricoAntigo(
        preferencias: android.content.SharedPreferences,
        agora: Long,
        retencaoMilissegundos: Long
    ) {
        val editor = preferencias.edit()
        preferencias.all.forEach { (chave, valor) ->
            if (chave.startsWith("historico_")) {
                val ultimo = (valor as? String)
                    ?.split(",")
                    ?.mapNotNull { it.toLongOrNull() }
                    ?.maxOrNull()
                if (ultimo == null || agora - ultimo > retencaoMilissegundos) {
                    editor.remove(chave)
                }
            }
        }
        editor.apply()
    }
}
