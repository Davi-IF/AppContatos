package br.ifal.appcontatos.data.repository

import br.ifal.appcontatos.data.api.RemoteCepApiDataSource
import br.ifal.appcontatos.data.api.RemoteContatoApiDataSource
import br.ifal.appcontatos.data.api.dto.toContato
import br.ifal.appcontatos.data.db.ContatoDao
import br.ifal.appcontatos.domain.Contato
import br.ifal.appcontatos.domain.Endereco


class ContatoRepository(
    private val localContatoDataSource: ContatoDao,
    private val remoteContatoDataSource: RemoteContatoApiDataSource,
    private val remoteCepDataSource: RemoteCepApiDataSource
) {

    // ---------- Local (Room) ----------
    suspend fun listarTodos(): List<Contato> = localContatoDataSource.listarTodos()

    suspend fun buscarPorNome(filtro: String): List<Contato> =
        localContatoDataSource.buscarPorNome(filtro)

    suspend fun inserir(contato: Contato) = localContatoDataSource.inserir(contato)

    suspend fun deletar(contato: Contato) = localContatoDataSource.deletar(contato)

    suspend fun sincronizar(): Int {
        val remotos = remoteContatoDataSource.listarTodos().map { it.toContato() }
        val emailsLocais = localContatoDataSource.listarTodos().map { it.email }.toSet()

        val novos = remotos.filter { it.email.isNotBlank() && it.email !in emailsLocais }
        if (novos.isNotEmpty()) {
            localContatoDataSource.inserirTodos(novos)
        }
        return novos.size
    }

    // ---------- Remoto (BrasilAPI) ----------
    suspend fun consultarCep(cep: String): Endereco =
        remoteCepDataSource.buscarEndereco(cep)
}
