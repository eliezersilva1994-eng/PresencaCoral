package com.eliezer.presencacoral.compartilhar

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/** Abre o menu de compartilhar do Android (WhatsApp, e-mail, Drive...). */
object Compartilhar {

    fun texto(contexto: Context, texto: String) {
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
        }
        contexto.startActivity(Intent.createChooser(envio, "Compartilhar"))
    }

    fun arquivo(contexto: Context, arquivo: File, tipo: String) {
        val uri = FileProvider.getUriForFile(contexto, "${contexto.packageName}.arquivos", arquivo)
        val envio = Intent(Intent.ACTION_SEND).apply {
            type = tipo
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        contexto.startActivity(Intent.createChooser(envio, "Enviar relatório"))
    }
}
