package br.ifal.appcontatos.data.api

import br.ifal.appcontatos.data.api.dto.ContatoRemoto
import retrofit2.http.GET

interface RemoteContatoApiDataSource {
    @GET("users")
    suspend fun listarTodos(): List<ContatoRemoto>
}
