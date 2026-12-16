package br.ifal.appcontatos.ui.navigation

object Routes {
    const val LISTA = "contatosListScreen"
    const val CADASTRO = "contatoFormScreen"
    const val DETALHE = "contatoDetailScreen"
    const val DETALHE_ARG_ID = "id"
    const val DETALHE_ROTA = "$DETALHE/{$DETALHE_ARG_ID}"

    fun detalhe(id: Int) = "$DETALHE/$id"
}
