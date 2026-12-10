package com.example.ternakku.presentation.form

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.di.LocalAppContainer

@Composable
fun EditKatalogScreen(
    id: Int,
    onBack: () -> Unit
) {
    val viewModel: KatalogFormViewModel = viewModel(
        factory = KatalogFormViewModel.factory(
            hewanRepository = LocalAppContainer.current.hewanRepository,
            editId = id
        )
    )
    KatalogFormContent(
        title = "Edit Hewan",
        editId = id,
        viewModel = viewModel,
        onBack = onBack,
        onSuccess = onBack
    )
}
