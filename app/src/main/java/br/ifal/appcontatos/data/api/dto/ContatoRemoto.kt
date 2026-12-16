package br.ifal.appcontatos.data.api.dto

import br.ifal.appcontatos.domain.Contato

data class ContatoRemoto(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: EnderecoRemoto? = null
)

data class EnderecoRemoto(
    val street: String = "",
    val city: String = ""
)

fun ContatoRemoto.toContato(): Contato = Contato(
    nome = name,
    telefone = phone,
    email = email,
    endereco = address
        ?.let { "${it.street} - ${it.city}" }
        ?: "Não informado"
)
