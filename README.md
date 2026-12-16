# AppContatos

Agenda de contatos em **Kotlin + Jetpack Compose**, seguindo a arquitetura recomendada
pela documentação oficial do Android (camada de **UI** e camada de **Dados**).

## Arquitetura

```
ui/            Camada de UI
 ├─ contatos/    ContatosViewModel + ContatosUiState + telas (lista, cadastro, detalhe)
 ├─ components/  Composables reutilizáveis (ContatoCard, MensagensEffect)
 ├─ navigation/  Rotas do NavHost
 └─ theme/
data/          Camada de Dados
 ├─ repository/  ContatoRepository  (decide entre Data Source local e remoto)
 ├─ db/          Data Source LOCAL  -> Room (AppDatabase, ContatoDao)
 └─ api/         Data Sources REMOTOS -> Retrofit
                   RemoteContatoApiDataSource  (JSONPlaceholder - lista de contatos)
                   RemoteCepApiDataSource      (BrasilAPI - consulta de CEP)
domain/        Modelos (Contato, Endereco)
```

Fluxo: `Screen (Compose)` → `ContatosViewModel` (StateFlow de `ContatosUiState`)
→ `ContatoRepository` → `ContatoDao` (Room) e/ou APIs (Retrofit).

## Funcionalidades
- Cadastrar contato (nome, telefone, e-mail, CEP e endereço) com preenchimento do endereço via BrasilAPI
- Listar, pesquisar por nome, ver detalhes e excluir contatos (Room)
- Sincronizar contatos da API para o banco local (botão de atualizar). Na primeira execução,
  se o banco estiver vazio, a importação é feita automaticamente. Sem internet o app continua
  funcionando com os dados locais.

## Tecnologias
Kotlin · Jetpack Compose · Navigation Compose · ViewModel/StateFlow · Room · Retrofit + Gson · Coroutines

Projeto da disciplina de Programação para Dispositivos Móveis - IFAL Arapiraca
