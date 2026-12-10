package com.example.ternakku.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.LocalAppContainer
import com.example.ternakku.domain.model.Hewan
import com.example.ternakku.domain.model.HewanStatus
import com.example.ternakku.presentation.components.ErrorState
import com.example.ternakku.presentation.components.LoadingState
import com.example.ternakku.presentation.components.StatusBadge
import com.example.ternakku.util.DateUtils
import com.example.ternakku.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit = onBack,
    viewModel: DetailViewModel = viewModel(
        factory = DetailViewModel.factory(
            hewanRepository = LocalAppContainer.current.hewanRepository,
            id = id
        )
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
        val hewan = state.hewan
        val errorMessage = state.errorMessage
        val isDeleting = state.isDeleting
        var showDeleteDialog by remember { mutableStateOf(false) }

        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            viewModel.load()
        }

    LaunchedEffect(state.deleteSuccess) {
        if (state.deleteSuccess) onDeleted()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Detail Hewan") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { onEdit(id) }, enabled = hewan != null) {
                        Icon(imageVector = Icons.Filled.Edit, contentDescription = "Edit")
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        enabled = hewan != null && !isDeleting
                    ) {
                        Icon(imageVector = Icons.Filled.Delete, contentDescription = "Hapus")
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
                hewan == null -> ErrorState(
                    message = errorMessage ?: "Data hewan tidak ditemukan.",
                    onRetry = {
                        if (errorMessage != null) viewModel::load else onBack
                    }
                )
                else -> DetailContent(
                    hewan = hewan,
                    isDeleting = isDeleting,
                    errorMessage = errorMessage,
                    onDeleteClick = { showDeleteDialog = true }
                )
            }
        }
    }

    if (showDeleteDialog && hewan != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteDialog = false },
            title = { Text("Hapus hewan?") },
            text = {
                Text("${hewan.nama} akan dihapus permanen. Tindakan ini tidak dapat dikembalikan.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    },
                    enabled = !state.isDeleting
                ) {
                    if (state.isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 8.dp).size(18.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false },
                    enabled = !state.isDeleting
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    isDeleting: Boolean,
    errorMessage: String?,
    onDeleteClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusBadge(status = hewan.status)
                Text(
                    text = PriceFormatter.rupiah(hewan.harga),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        DetailRow(label = "Jenis", value = hewan.jenis)
        DetailRow(label = "Tanggal lahir", value = DateUtils.format(hewan.tanggalLahir))
        DetailRow(label = "Status", value = if (hewan.status == HewanStatus.TERSEDIA) "Tersedia" else "Terjual")
        DetailRow(label = "Harga", value = PriceFormatter.rupiah(hewan.harga))
        DetailRow(label = "Dibuat", value = hewan.createdAt ?: "-")
        DetailRow(label = "Diperbarui", value = hewan.updatedAt ?: "-")

        errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Button(
            onClick = onDeleteClick,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isDeleting
        ) {
            if (isDeleting) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(end = 8.dp).size(18.dp),
                    strokeWidth = 2.dp
                )
            }
            Text("Hapus hewan")
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(4.dp))
    }
}
