package com.example.ternakku.presentation.form

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.LocalAppContainer

@Composable
fun AddKatalogScreen(
    onBack: () -> Unit
) {
    val viewModel: KatalogFormViewModel = viewModel(
        factory = KatalogFormViewModel.factory(
            hewanRepository = LocalAppContainer.current.hewanRepository,
            editId = null
        )
    )
    KatalogFormContent(
        title = "Tambah Hewan",
        editId = null,
        viewModel = viewModel,
        onBack = onBack,
        onSuccess = onBack
    )
}
