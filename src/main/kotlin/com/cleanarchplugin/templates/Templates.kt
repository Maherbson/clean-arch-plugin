package com.cleanarchplugin.templates

object Templates {

    // ─── PRESENTATION ────────────────────────────────────────────────────────

    fun viewModel(packageName: String, feature: String, fullArch: Boolean): String {
        val useCaseImport = if (fullArch) "\nimport $packageName.domain.usecase.${feature}UseCase" else ""
        val useCaseParam = if (fullArch) "\n    private val useCase: ${feature}UseCase" else ""
        val useCaseBody = if (fullArch) """
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            useCase()
                .onSuccess { data ->
                    _uiState.update { it.copy(isLoading = false, data = data) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }""" else """
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // TODO: implement
        }
    }"""

        return """package $packageName.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch$useCaseImport

class ${feature}ViewModel($useCaseParam
) : ViewModel() {

    private val _uiState = MutableStateFlow(${feature}UiState())
    val uiState: StateFlow<${feature}UiState> = _uiState.asStateFlow()
$useCaseBody
}
"""
    }

    fun uiState(packageName: String, feature: String): String = """package $packageName.presentation

data class ${feature}UiState(
    val isLoading: Boolean = false,
    val data: Any? = null,
    val error: String? = null
)
"""

    fun screen(packageName: String, feature: String): String = """package $packageName.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.koin.androidx.compose.koinViewModel

@Composable
fun ${feature}Screen(
    viewModel: ${feature}ViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    ${feature}Content(uiState = uiState)
}

@Composable
private fun ${feature}Content(uiState: ${feature}UiState) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when {
            uiState.isLoading -> CircularProgressIndicator()
            uiState.error != null -> Text(text = uiState.error)
            else -> Text(text = "${feature} Screen")
        }
    }
}
"""

    // ─── DOMAIN ──────────────────────────────────────────────────────────────

    fun useCase(packageName: String, feature: String): String = """package $packageName.domain.usecase

import $packageName.domain.repository.${feature}Repository

class ${feature}UseCase(
    private val repository: ${feature}Repository
) {
    suspend operator fun invoke(): Result<Any> {
        return repository.get${feature}()
    }
}
"""

    fun repository(packageName: String, feature: String): String = """package $packageName.domain.repository

interface ${feature}Repository {
    suspend fun get${feature}(): Result<Any>
}
"""

    // ─── DATA ─────────────────────────────────────────────────────────────────

    fun repositoryImpl(packageName: String, feature: String): String = """package $packageName.data.repository

import $packageName.domain.repository.${feature}Repository

class ${feature}RepositoryImpl : ${feature}Repository {

    override suspend fun get${feature}(): Result<Any> {
        return runCatching {
            // TODO: implement data source call
        }
    }
}
"""

    // ─── DI ──────────────────────────────────────────────────────────────────

    fun koinModule(packageName: String, feature: String): String = """package $packageName.di

import $packageName.data.repository.${feature}RepositoryImpl
import $packageName.domain.repository.${feature}Repository
import $packageName.domain.usecase.${feature}UseCase
import $packageName.presentation.${feature}ViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val ${feature.replaceFirstChar { it.lowercase() }}Module = module {
    viewModel { ${feature}ViewModel(get()) }
    factory { ${feature}UseCase(get()) }
    single<${feature}Repository> { ${feature}RepositoryImpl() }
}
"""
}
