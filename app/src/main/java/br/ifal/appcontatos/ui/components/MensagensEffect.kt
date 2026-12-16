package br.ifal.appcontatos.ui.components

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

@Composable
fun MensagensEffect(
    errorMsg: String?,
    infoMsg: String?,
    onMensagemExibida: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(errorMsg, infoMsg) {
        val msg = errorMsg ?: infoMsg
        if (msg != null) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onMensagemExibida()
        }
    }
}
