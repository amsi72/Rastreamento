package com.rastreamento

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rastreamento.data.AppDatabase
import com.rastreamento.data.PackageRepository
import com.rastreamento.ml.MercadoLivreService
import com.rastreamento.theme.RastreamentoTheme
import com.rastreamento.ui.AddPackageScreen
import com.rastreamento.ui.HomeScreen
import com.rastreamento.ui.PackageDetailScreen
import com.rastreamento.ui.PackageListViewModel

class MainActivity : ComponentActivity() {

    private class PackageListViewModelFactory(
        private val repository: PackageRepository,
        private val mercadoLivreService: MercadoLivreService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PackageListViewModel::class.java)) {
                return PackageListViewModel(repository, mercadoLivreService) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as? RastreamentoApp
        val repository = app?.repository
            ?: PackageRepository(AppDatabase.getInstance(applicationContext).packageDao())
        val mercadoLivreService = app?.mercadoLivreService
            ?: MercadoLivreService(applicationContext)

        val viewModel = ViewModelProvider(
            this,
            PackageListViewModelFactory(repository, mercadoLivreService)
        )[PackageListViewModel::class.java]

        setContent {
            RastreamentoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = "home"
                    ) {
                        composable("home") {
                            HomeScreen(
                                vm = viewModel,
                                onAddClick = { navController.navigate("add") },
                                onPackageClick = { pkg ->
                                    navController.navigate("detail/${pkg.id}")
                                }
                            )
                        }

                        composable("add") {
                            AddPackageScreen(
                                onSave = { code, shipmentId, description, carrier ->
                                    viewModel.addPackage(code, shipmentId, description, carrier)
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = "detail/{packageId}",
                            arguments = listOf(
                                navArgument("packageId") { type = NavType.LongType }
                            )
                        ) { backStackEntry ->
                            val packageId = backStackEntry.arguments?.getLong("packageId") ?: -1L
                            val packages by viewModel.packages.collectAsState()
                            val pkg = packages.firstOrNull { it.id == packageId }

                            if (pkg != null) {
                                PackageDetailScreen(
                                    pkg = pkg,
                                    vm = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Encomenda não encontrada.")
                                    Button(
                                        onClick = { navController.popBackStack() },
                                        modifier = Modifier.padding(top = 12.dp)
                                    ) {
                                        Text("Voltar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
