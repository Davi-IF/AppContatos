package br.ifal.appcontatos.ui.contatos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import br.ifal.appcontatos.ui.components.ContatoCard
import br.ifal.appcontatos.ui.components.MensagensEffect
import br.ifal.appcontatos.ui.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContatosListScreen(
    navController: NavController,
    viewModel: ContatosViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    MensagensEffect(
        errorMsg = uiState.errorMsg,
        infoMsg = uiState.infoMsg,
        onMensagemExibida = { viewModel.onMensagemExibida() }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agenda de Contatos", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(
                        onClick = { viewModel.sincronizar() },
                        enabled = !uiState.isLoading
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Sincronizar com a API")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                viewModel.limparFormulario()
                navController.navigate(Routes.CADASTRO)
            }) {
                Icon(Icons.Default.Add, contentDescription = "Novo contato")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.textoBusca,
                onValueChange = { viewModel.onBuscaChange(it) },
                label = { Text("Pesquisar por nome...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Pesquisar") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                "Contatos (${uiState.contatos.size})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            when {
                uiState.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                uiState.contatos.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { Text("Nenhum contato encontrado") }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.contatos, key = { it.id }) { contato ->
                        ContatoCard(
                            contato = contato,
                            onClick = { navController.navigate(Routes.detalhe(contato.id)) },
                            onDeletar = { viewModel.deletarContato(contato) }
                        )
                    }
                }
            }
        }
    }
}
