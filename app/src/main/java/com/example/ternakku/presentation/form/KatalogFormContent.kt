package com.example.ternakku.presentation.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.domain.model.HewanStatus
import com.example.ternakku.presentation.components.ErrorState
import com.example.ternakku.presentation.components.LoadingState
import com.example.ternakku.util.PriceFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogFormContent(
    title: String,
    editId: Int?,
    viewModel: KatalogFormViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) onSuccess()
    }

    val price = state.harga.toLongOrNull()
    val pricePreview = if (price != null && price > 0) PriceFormatter.rupiah(price) else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Button(
                    onClick = viewModel::save,
                    enabled = !state.isSaving && !state.initialLoadFailed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(20.dp)
                                .padding(end = 8.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    Text(if (editId == null) "Simpan Hewan" else "Simpan Perubahan")
                }
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading && editId != null -> LoadingState("Memuat data hewan...")
            state.initialLoadFailed -> ErrorState(
                message = state.errorMessage ?: "Gagal memuat data hewan.",
                onRetry = viewModel::loadEdit
            )
            else -> Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "Data hewan",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedTextField(
                    value = state.nama,
                    onValueChange = viewModel::onNamaChange,
                    label = { Text("Nama hewan") },
                    placeholder = { Text("Contoh: Kambing Anubis") },
                    isError = state.namaError != null,
                    supportingText = {
                        state.namaError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.jenis,
                    onValueChange = viewModel::onJenisChange,
                    label = { Text("Jenis") },
                    placeholder = { Text("Contoh: Kambing") },
                    isError = state.jenisError != null,
                    supportingText = {
                        state.jenisError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.tanggalLahir,
                    onValueChange = viewModel::onTanggalLahirChange,
                    label = { Text("Tanggal lahir") },
                    placeholder = { Text("YYYY-MM-DD") },
                    isError = state.tanggalError != null,
                    supportingText = {
                        state.tanggalError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Tanggal boleh kosong. Gunakan format YYYY-MM-DD.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = state.harga,
                    onValueChange = viewModel::onHargaChange,
                    label = { Text("Harga") },
                    isError = state.hargaError != null,
                    supportingText = {
                        state.hargaError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                pricePreview?.let {
                    Text(
                        text = "Preview: $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Status",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.status == HewanStatus.TERSEDIA,
                        onClick = { viewModel.onStatusChange(HewanStatus.TERSEDIA) },
                        label = { Text("Tersedia") }
                    )
                    FilterChip(
                        selected = state.status == HewanStatus.TERJUAL,
                        onClick = { viewModel.onStatusChange(HewanStatus.TERJUAL) },
                        label = { Text("Terjual") }
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
