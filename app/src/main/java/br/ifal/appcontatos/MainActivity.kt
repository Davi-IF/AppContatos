package br.ifal.appcontatos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.ifal.appcontatos.data.api.RetrofitApiHelper
import br.ifal.appcontatos.data.db.AppDatabase
import br.ifal.appcontatos.data.repository.ContatoRepository
import br.ifal.appcontatos.ui.contatos.ContatoDetailScreen
import br.ifal.appcontatos.ui.contatos.ContatoFormScreen
import br.ifal.appcontatos.ui.contatos.ContatosListScreen
import br.ifal.appcontatos.ui.contatos.ContatosViewModel
import br.ifal.appcontatos.ui.navigation.Routes
import br.ifal.appcontatos.ui.theme.AppContatosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppContatosTheme {
                ContatosApp()
            }
        }
    }
}

@Composable
fun ContatosApp() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // ViewModel com o Repository (Data Source local + Data Sources remotos) injetado
    val contatosViewModel: ContatosViewModel = viewModel(
        initializer = {
            ContatosViewModel(
                contatoRepository = ContatoRepository(
                    localContatoDataSource = AppDatabase.getDatabase(context).contatoDao(),
                    remoteContatoDataSource = RetrofitApiHelper.contatoApi,
                    remoteCepDataSource = RetrofitApiHelper.cepApi
                )
            )
        }
    )

    NavHost(
        navController = navController,
        startDestination = Routes.LISTA
    ) {
        composable(Routes.LISTA) {
            ContatosListScreen(navController = navController, viewModel = contatosViewModel)
        }

        composable(Routes.CADASTRO) {
            ContatoFormScreen(navController = navController, viewModel = contatosViewModel)
        }

        composable(
            route = Routes.DETALHE_ROTA,
            arguments = listOf(navArgument(Routes.DETALHE_ARG_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            ContatoDetailScreen(
                navController = navController,
                viewModel = contatosViewModel,
                contatoId = backStackEntry.arguments?.getInt(Routes.DETALHE_ARG_ID) ?: 0
            )
        }
    }
}
