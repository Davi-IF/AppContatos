package br.ifal.appcontatos.domain

data class Endereco(
    val cep: String = "",
    val state: String = "",        // UF
    val city: String = "",         // localidade
    val neighborhood: String = "", // bairro
    val street: String = ""        // logradouro
)
