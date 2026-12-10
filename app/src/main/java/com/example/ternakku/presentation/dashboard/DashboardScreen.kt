package com.example.ternakku.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.LocalAppContainer
import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanStatus
import com.example.ternakku.presentation.components.EmptyState
import com.example.ternakku.presentation.components.ErrorState
import com.example.ternakku.presentation.components.LoadingState
import com.example.ternakku.presentation.components.ScreenScaffold
import com.example.ternakku.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onManageCatalog: () -> Unit,
    onProfile: () -> Unit,
    onItemClick: (Int) -> Unit,
    viewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.factory(LocalAppContainer.current.hewanRepository)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
        val errorMessage = state.errorMessage

        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            viewModel.load()
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Dashboard") },
                actions = {
                    IconButton(onClick = onProfile) {
                        Icon(imageVector = Icons.Filled.Person, contentDescription = "Profil")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                state.isLoading -> LoadingState()
                errorMessage != null -> ErrorState(
                    message = errorMessage,
                    onRetry = viewModel::load
                )
                state.hewan.isEmpty() -> EmptyState(
                    title = "Belum ada data katalog",
                    description = "Tambahkan hewan pertama untuk mulai memanajemen ternakmu.",
                    onAction = onManageCatalog,
                    actionLabel = "Kelola Katalog"
                )
                else -> DashboardContent(
                    state = state,
                    onManageCatalog = onManageCatalog,
                    onItemClick = onItemClick
                )
            }
        }
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState,
    onManageCatalog: () -> Unit,
    onItemClick: (Int) -> Unit
) {
    val total = state.hewan.size
    val tersedia = state.hewan.count { it.status == HewanStatus.TERSEDIA }
    val terjual = state.hewan.count { it.status == HewanStatus.TERJUAL }
    val latest = state.hewan.firstOrNull()

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Ringkasan Katalog",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Total $total hewan, $tersedia tersedia, dan $terjual terjual.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard(label = "Total", value = total.toString(), modifier = Modifier.weight(1f))
            StatCard(label = "Tersedia", value = tersedia.toString(), modifier = Modifier.weight(1f))
            StatCard(label = "Terjual", value = terjual.toString(), modifier = Modifier.weight(1f))
        }

        latest?.let { hewan ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Hewan terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(text = hewan.nama, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "${hewan.jenis} • ${PriceFormatter.rupiah(hewan.harga)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(onClick = { onItemClick(hewan.id) }) {
                        Text("Lihat detail")
                    }
                }
            }
        }

        Button(
            onClick = onManageCatalog,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kelola Katalog")
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
