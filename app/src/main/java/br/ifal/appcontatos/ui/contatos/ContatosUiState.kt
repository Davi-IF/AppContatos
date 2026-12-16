package br.ifal.appcontatos.ui.contatos

import br.ifal.appcontatos.domain.Contato

data class ContatosUiState(
    val contatos: List<Contato> = emptyList(),
    // formulário de cadastro
    val nome: String = "",
    val telefone: String = "",
    val email: String = "",
    val cep: String = "",
    val endereco: String = "",
    // lista
    val textoBusca: String = "",
    // estados
    val isLoading: Boolean = false,
    val isBuscandoCep: Boolean = false,
    val errorMsg: String? = null,
    val infoMsg: String? = null
)
