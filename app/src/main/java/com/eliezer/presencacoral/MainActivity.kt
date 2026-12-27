package com.eliezer.presencacoral

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.eliezer.presencacoral.auth.AuthRepository
import com.eliezer.presencacoral.ui.home.HomeScreen
import com.eliezer.presencacoral.ui.integrantes.IntegrantesScreen
import com.eliezer.presencacoral.ui.login.LoginScreen
import com.eliezer.presencacoral.ui.theme.PresencaCoralTheme

private enum class Tela { INICIO, INTEGRANTES }

class MainActivity : ComponentActivity() {

    private val auth = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PresencaCoralTheme {
                var usuario by remember { mutableStateOf(auth.usuarioAtual) }
                var tela by rememberSaveable { mutableStateOf(Tela.INICIO) }

                // Troca de tela sozinha quando alguém entra ou sai.
                DisposableEffect(Unit) {
                    val parar = auth.observar { usuario = it; if (it == null) tela = Tela.INICIO }
                    onDispose { parar() }
                }

                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val atual = usuario
                    when {
                        atual == null -> Box(Modifier.safeDrawingPadding()) { LoginScreen() }
                        tela == Tela.INTEGRANTES -> IntegrantesScreen(aoVoltar = { tela = Tela.INICIO })
                        else -> Box(Modifier.safeDrawingPadding()) {
                            HomeScreen(
                                email = atual.email.orEmpty(),
                                aoAbrirIntegrantes = { tela = Tela.INTEGRANTES },
                                aoSair = { auth.sair() }
                            )
                        }
                    }
                }
            }
        }
    }
}
