package com.eliezer.presencacoral.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eliezer.presencacoral.R
import com.eliezer.presencacoral.auth.LoginUiState
import com.eliezer.presencacoral.auth.LoginViewModel
import com.eliezer.presencacoral.ui.theme.PresencaCoralTheme

@Composable
fun LoginScreen(viewModel: LoginViewModel = viewModel()) {
    val estado by viewModel.estado.collectAsState()
    LoginConteudo(
        estado = estado,
        aoMudarEmail = viewModel::aoMudarEmail,
        aoMudarSenha = viewModel::aoMudarSenha,
        aoEntrar = viewModel::entrar,
        aoEsquecerSenha = viewModel::esqueciSenha
    )
}

@Composable
private fun LoginConteudo(
    estado: LoginUiState,
    aoMudarEmail: (String) -> Unit,
    aoMudarSenha: (String) -> Unit,
    aoEntrar: () -> Unit,
    aoEsquecerSenha: () -> Unit
) {
    var mostrarSenha by rememberSaveable { mutableStateOf(false) }
    val cores = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo_coral),
                contentDescription = "Símbolo do Coral",
                modifier = Modifier.size(120.dp)
            )
            Text(
                "Coral",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = cores.primary
            )
            Text(
                "Acesso do regente e dos bolsistas",
                style = MaterialTheme.typography.bodyMedium,
                color = cores.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = estado.email,
                onValueChange = aoMudarEmail,
                label = { Text("E-mail") },
                singleLine = true,
                enabled = !estado.carregando,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.senha,
                onValueChange = aoMudarSenha,
                label = { Text("Senha") },
                singleLine = true,
                enabled = !estado.carregando,
                visualTransformation = if (mostrarSenha) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { mostrarSenha = !mostrarSenha }) {
                        Text(if (mostrarSenha) "Ocultar" else "Mostrar")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { aoEntrar() }),
                modifier = Modifier.fillMaxWidth()
            )

            estado.erro?.let {
                Text(it, color = cores.error, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
            estado.aviso?.let {
                Text(it, color = cores.primary, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }

            Button(
                onClick = aoEntrar,
                enabled = !estado.carregando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (estado.carregando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = cores.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Entrar", style = MaterialTheme.typography.titleMedium)
                }
            }

            TextButton(onClick = aoEsquecerSenha, enabled = !estado.carregando) {
                Text("Esqueci minha senha")
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFBF6EA)
@Composable
private fun LoginPreview() {
    PresencaCoralTheme(darkTheme = false) {
        LoginConteudo(
            estado = LoginUiState(email = "regente@coral.com"),
            aoMudarEmail = {}, aoMudarSenha = {}, aoEntrar = {}, aoEsquecerSenha = {}
        )
    }
}
