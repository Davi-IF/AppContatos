package br.ifal.appcontatos.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import br.ifal.appcontatos.domain.Contato

@Dao
interface ContatoDao {

    @Insert
    suspend fun inserir(contato: Contato)

    @Insert
    suspend fun inserirTodos(contatos: List<Contato>)

    @Query("SELECT * FROM contatos ORDER BY nome ASC")
    suspend fun listarTodos(): List<Contato>

    @Query("SELECT * FROM contatos WHERE nome LIKE '%' || :filtro || '%' ORDER BY nome ASC")
    suspend fun buscarPorNome(filtro: String): List<Contato>

    @Delete
    suspend fun deletar(contato: Contato)
}
