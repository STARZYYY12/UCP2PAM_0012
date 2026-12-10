package com.example.ternakku.presentation.katalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.LocalAppContainer
import com.example.ternakku.presentation.components.EmptyState
import com.example.ternakku.presentation.components.ErrorState
import com.example.ternakku.presentation.components.HewanCard
import com.example.ternakku.presentation.components.LoadingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogScreen(
    onItemClick: (Int) -> Unit,
    onAdd: () -> Unit,
    onProfile: () -> Unit,
    viewModel: KatalogViewModel = viewModel(
        factory = KatalogViewModel.factory(LocalAppContainer.current.hewanRepository)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val errorMessage = state.errorMessage

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Katalog") },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Text("↻", style = MaterialTheme.typography.titleMedium)
                    }
                    IconButton(onClick = onProfile) {
                        Icon(imageVector = Icons.Filled.Person, contentDescription = "Profil")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Tambah hewan")
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading && state.hewan.isEmpty() -> LoadingState()
            errorMessage != null && state.hewan.isEmpty() -> ErrorState(
                message = errorMessage,
                onRetry = viewModel::load
            )
            state.hewan.isEmpty() -> EmptyState(
                title = "Belum ada data katalog",
                description = "Tambahkan hewan pertama untuk memulai katalog.",
                onAction = onAdd,
                actionLabel = "Tambah Hewan"
            )
            else -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                if (state.isRefreshing) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                if (errorMessage != null && state.hewan.isNotEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp)) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(onClick = viewModel::refresh) {
                                Text("Coba lagi")
                            }
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 8.dp,
                        end = 16.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.hewan, key = { it.id }) { hewan ->
                        HewanCard(
                            hewan = hewan,
                            onClick = { onItemClick(hewan.id) }
                        )
                    }
                }
            }
        }
    }
}
