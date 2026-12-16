package br.ifal.appcontatos.data.api

import br.ifal.appcontatos.domain.Endereco
import retrofit2.http.GET
import retrofit2.http.Path

interface RemoteCepApiDataSource {
    @GET("api/cep/v1/{cep}")
    suspend fun buscarEndereco(@Path("cep") cep: String): Endereco
}
