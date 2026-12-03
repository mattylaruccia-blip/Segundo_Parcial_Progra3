package com.example.segundo_parcial_progra3.ui.publicacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.segundo_parcial_progra3.data.local.AppDatabase
import com.example.segundo_parcial_progra3.data.repository.PublicacionRepository
import com.example.segundo_parcial_progra3.model.PublicacionMercado
import com.example.segundo_parcial_progra3.ui.state.UiState
import com.example.segundo_parcial_progra3.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PublicacionViewModel(
    private val repository: PublicacionRepository
) : ViewModel() {

    private val cargando = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState<List<PublicacionMercado>>> = combine(
        repository.getPublicaciones(),
        cargando,
        error
    ) { publicaciones, estaCargando, mensajeError ->
        when {
            estaCargando && publicaciones.isEmpty() -> UiState.Loading
            mensajeError != null && publicaciones.isEmpty() -> UiState.Error(mensajeError)
            else -> UiState.Success(publicaciones)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading
    )

    init {
        cargarPublicaciones()
    }

    fun cargarPublicaciones() {
        viewModelScope.launch {
            cargando.value = true
            error.value = null
            when (val resultado = repository.refrescar()) {
                is Resultado.Exito -> cargando.value = false
                is Resultado.Error -> {
                    cargando.value = false
                    error.value = resultado.mensaje
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val database = AppDatabase.getInstance(app)
                PublicacionViewModel(
                    repository = PublicacionRepository(
                        publicacionDao = database.publicacionDao(),
                        exchangeRateDao = database.exchangeRateDao()
                    )
                )
            }
        }
    }
}
