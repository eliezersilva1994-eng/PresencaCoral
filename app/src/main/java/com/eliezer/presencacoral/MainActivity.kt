package com.eliezer.presencacoral

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.eliezer.presencacoral.auth.AuthRepository
import com.eliezer.presencacoral.ui.home.HomeScreen
import com.eliezer.presencacoral.ui.login.LoginScreen
import com.eliezer.presencacoral.ui.theme.PresencaCoralTheme

class MainActivity : ComponentActivity() {

    private val auth = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PresencaCoralTheme {
                var usuario by remember { mutableStateOf(auth.usuarioAtual) }

                // Troca de tela sozinha quando alguém entra ou sai.
                DisposableEffect(Unit) {
                    val parar = auth.observar { usuario = it }
                    onDispose { parar() }
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { espaco ->
                    Box(Modifier.padding(espaco)) {
                        val atual = usuario
                        if (atual == null) {
                            LoginScreen()
                        } else {
                            HomeScreen(email = atual.email.orEmpty(), aoSair = { auth.sair() })
                        }
                    }
                }
            }
        }
    }
}
