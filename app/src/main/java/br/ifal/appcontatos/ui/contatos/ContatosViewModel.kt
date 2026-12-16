package br.ifal.appcontatos.ui.contatos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifal.appcontatos.data.repository.ContatoRepository
import br.ifal.appcontatos.domain.Contato
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ContatosViewModel(
    private val contatoRepository: ContatoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContatosUiState())
    val uiState = _uiState.asStateFlow()

    private var buscaJob: Job? = null

    init {
        carregarContatos()
    }

    // ---------- Eventos do formulário ----------
    fun onNomeChange(valor: String) = _uiState.update { it.copy(nome = valor) }

    fun onTelefoneChange(valor: String) = _uiState.update { it.copy(telefone = valor) }

    fun onEmailChange(valor: String) = _uiState.update { it.copy(email = valor) }

    fun onCepChange(valor: String) {
        if (valor.length <= 8) {
            _uiState.update { it.copy(cep = valor.filter { c -> c.isDigit() }) }
        }
    }

    fun onEnderecoChange(valor: String) = _uiState.update { it.copy(endereco = valor) }

    fun limparFormulario() = _uiState.update {
        it.copy(nome = "", telefone = "", email = "", cep = "", endereco = "")
    }

    fun onMensagemExibida() = _uiState.update { it.copy(errorMsg = null, infoMsg = null) }

    // ---------- Lista / busca ----------
    fun onBuscaChange(texto: String) {
        _uiState.update { it.copy(textoBusca = texto) }
        buscaJob?.cancel() // evita que uma busca antiga sobrescreva a mais recente
        buscaJob = viewModelScope.launch {
            val resultado = listarConformeBusca()
            _uiState.update { it.copy(contatos = resultado) }
        }
    }

    fun carregarContatos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                var lista = contatoRepository.listarTodos()
                if (lista.isEmpty()) {
                    // Primeira execução: tenta popular o banco local a partir da API
                    try {
                        contatoRepository.sincronizar()
                        lista = contatoRepository.listarTodos()
                    } catch (e: Exception) {
                        // sem internet: segue com o banco local vazio
                    }
                }
                _uiState.update { it.copy(contatos = lista, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMsg = "Erro ao carregar contatos!") }
            }
        }
    }

    /** Remoto -> Local. Em caso de falha, continua mostrando os dados do banco local. */
    fun sincronizar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val novos = contatoRepository.sincronizar()
                val lista = listarConformeBusca()
                _uiState.update {
                    it.copy(
                        contatos = lista,
                        isLoading = false,
                        infoMsg = if (novos > 0) "$novos contato(s) importado(s)" else "Nenhum contato novo na API"
                    )
                }
            } catch (e: Exception) {
                val lista = listarConformeBusca()
                _uiState.update {
                    it.copy(
                        contatos = lista,
                        isLoading = false,
                        errorMsg = "Sem conexão com a API. Exibindo dados locais."
                    )
                }
            }
        }
    }

    // ---------- CEP (API remota) ----------
    fun buscarCep() {
        val cepAtual = _uiState.value.cep
        if (cepAtual.length != 8) {
            _uiState.update { it.copy(errorMsg = "Informe 8 dígitos para o CEP") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBuscandoCep = true) }
            try {
                val resp = contatoRepository.consultarCep(cepAtual)
                val rua = resp.street.ifEmpty { "Centro" }
                _uiState.update {
                    it.copy(endereco = "$rua - ${resp.city}/${resp.state}", isBuscandoCep = false)
                }
            } catch (e: HttpException) {
                _uiState.update { it.copy(isBuscandoCep = false, errorMsg = "CEP não encontrado!") }
            } catch (e: IOException) {
                _uiState.update { it.copy(isBuscandoCep = false, errorMsg = "Sem conexão com a internet!") }
            } catch (e: Exception) {
                _uiState.update { it.copy(isBuscandoCep = false, errorMsg = "Erro ao consultar o CEP!") }
            }
        }
    }

    // ---------- CRUD (banco local) ----------
    fun salvarContato(onSucesso: () -> Unit) {
        val state = _uiState.value
        if (state.nome.isBlank() || state.telefone.isBlank()) {
            _uiState.update { it.copy(errorMsg = "Preencha nome e telefone!") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                contatoRepository.inserir(
                    Contato(
                        nome = state.nome.trim(),
                        telefone = state.telefone.trim(),
                        email = state.email.trim(),
                        endereco = state.endereco.ifBlank { "Não informado" }
                    )
                )
                val lista = contatoRepository.listarTodos()
                _uiState.update {
                    it.copy(
                        contatos = lista,
                        nome = "", telefone = "", email = "", cep = "", endereco = "",
                        textoBusca = "",
                        isLoading = false,
                        infoMsg = "Contato salvo!"
                    )
                }
                onSucesso()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMsg = "Erro ao salvar contato!") }
            }
        }
    }

    fun deletarContato(contato: Contato) {
        viewModelScope.launch {
            try {
                contatoRepository.deletar(contato)
                val lista = listarConformeBusca()
                _uiState.update { it.copy(contatos = lista) }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMsg = "Erro ao excluir contato!") }
            }
        }
    }

    private suspend fun listarConformeBusca(): List<Contato> {
        val busca = _uiState.value.textoBusca
        return if (busca.isBlank()) contatoRepository.listarTodos()
        else contatoRepository.buscarPorNome(busca)
    }
}
