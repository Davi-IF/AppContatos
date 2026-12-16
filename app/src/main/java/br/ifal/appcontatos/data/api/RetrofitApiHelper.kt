package br.ifal.appcontatos.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitApiHelper {

    private const val BASE_URL_BRASIL_API = "https://brasilapi.com.br/"
    private const val BASE_URL_CONTATOS_API = "https://jsonplaceholder.typicode.com/"

    private fun criarRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val cepApi: RemoteCepApiDataSource by lazy {
        criarRetrofit(BASE_URL_BRASIL_API).create(RemoteCepApiDataSource::class.java)
    }

    val contatoApi: RemoteContatoApiDataSource by lazy {
        criarRetrofit(BASE_URL_CONTATOS_API).create(RemoteContatoApiDataSource::class.java)
    }
}
