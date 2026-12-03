package com.example.segundo_parcial_progra3.ui.producto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.segundo_parcial_progra3.data.local.AppDatabase
import com.example.segundo_parcial_progra3.data.repository.ProductoRepository
import com.example.segundo_parcial_progra3.model.ProductoMercado
import com.example.segundo_parcial_progra3.ui.state.UiState
import com.example.segundo_parcial_progra3.util.Resultado
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductoViewModel(
    private val repository: ProductoRepository
) : ViewModel() {

    private val categoriaSeleccionada = MutableStateFlow<String?>(null)
    private val cargando = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val productosFlow = categoriaSeleccionada.flatMapLatest { categoria ->
        if (categoria.isNullOrBlank()) {
            repository.getProductos()
        } else {
            repository.getProductosPorCategoria(categoria)
        }
    }

    val uiState: StateFlow<UiState<List<ProductoMercado>>> = combine(
        productosFlow,
        cargando,
        error
    ) { productos, estaCargando, mensajeError ->
        when {
            estaCargando && productos.isEmpty() -> UiState.Loading
            mensajeError != null && productos.isEmpty() -> UiState.Error(mensajeError)
            else -> UiState.Success(productos)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading
    )

    init {
        cargarProductos()
    }

    fun cargarProductos() {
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

    fun filtrarPorCategoria(cat: String?) {
        categoriaSeleccionada.value = cat?.takeIf { it.isNotBlank() }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val database = AppDatabase.getInstance(app)
                ProductoViewModel(
                    repository = ProductoRepository(
                        productoDao = database.productoDao(),
                        exchangeRateDao = database.exchangeRateDao()
                    )
                )
            }
        }
    }
}
