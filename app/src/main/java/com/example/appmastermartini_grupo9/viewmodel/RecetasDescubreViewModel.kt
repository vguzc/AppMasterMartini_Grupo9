package com.example.appmastermartini_grupo9.viewmodel

import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.model.BorradorReceta
import com.example.appmastermartini_grupo9.model.ProductItem
import com.example.appmastermartini_grupo9.model.RecetaOficial
import com.example.appmastermartini_grupo9.model.Rol
import com.example.appmastermartini_grupo9.repository.ProductRepository
import com.example.appmastermartini_grupo9.repository.ProductRepositoryLocal
import com.example.appmastermartini_grupo9.repository.RecetasDescubreRepository
import com.example.appmastermartini_grupo9.repository.RecetasDescubreRepositoryLocal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RecetasDescubreUiState(
    val recetas: List<RecetaOficial> = emptyList(),
    val borrador: BorradorReceta = borradorVacio()
)

private fun borradorVacio() = BorradorReceta(imagenRes = R.drawable.receta_cioccolato)

class RecetasDescubreViewModel(
    repository: RecetasDescubreRepository = RecetasDescubreRepositoryLocal(),
    productRepository: ProductRepository = ProductRepositoryLocal()
) : ViewModel() {

    private val catalogoProductos: List<ProductItem> = productRepository.getFeaturedProducts()

    private val _uiState = MutableStateFlow(
        RecetasDescubreUiState(recetas = repository.obtenerRecetasIniciales())
    )
    val uiState: StateFlow<RecetasDescubreUiState> = _uiState.asStateFlow()

    fun obtenerRecetaPorId(recetaId: Int): RecetaOficial? =
        _uiState.value.recetas.find { it.id == recetaId }

    fun recetasAsociadasAProducto(productId: String): List<RecetaOficial> =
        _uiState.value.recetas.filter { it.productosAsociadosIds.contains(productId) }

    fun sincronizarConUsuario(nombreActual: String) {
        _uiState.update { estado ->
            estado.copy(recetas = estado.recetas.map { receta ->
                val esMia = nombreActual.isNotBlank() && receta.autor.equals(nombreActual, ignoreCase = true)
                receta.copy(esPropiaUsuario = esMia)
            })
        }
    }

    fun actualizarBorrador(transform: (BorradorReceta) -> BorradorReceta) {
        _uiState.update { it.copy(borrador = transform(it.borrador)) }
    }

    fun limpiarBorrador() {
        _uiState.update { it.copy(borrador = borradorVacio()) }
    }

    fun actualizarFotoBorrador(uri: Uri?, fallbackRes: Int) {
        actualizarBorrador { it.copy(imagenUri = uri, imagenRes = fallbackRes) }
    }

    fun actualizarVideoBorrador(uri: Uri?) {
        actualizarBorrador { it.copy(videoUri = uri, videoRes = 0) }
    }

    fun limpiarVideoBorrador() {
        actualizarBorrador { it.copy(videoUri = null, videoRes = 0) }
    }

    fun publicarRecetaDesdeBorrador(autor: String, rol: Rol): Int? {
        if (!rol.puedePublicar) return null
        val draft = _uiState.value.borrador
        val nuevoId = (_uiState.value.recetas.maxOfOrNull { it.id } ?: 100) + 1

        val listaIngredientes = draft.ingredientes
            .lines()
            .map { it.trim().removePrefix("-").removePrefix("•").trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Insumos Master Martini según proporción indicada") }

        val listaPasos = draft.pasos
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Integrar los ingredientes respetando temperaturas de trabajo y montar.") }

        val idsProductosAsociados = draft.productosSeleccionados.mapNotNull { nombreProd ->
            catalogoProductos.find { it.name.equals(nombreProd, ignoreCase = true) }?.id
        }

        val (bgCat, txtCat) = coloresPorCategoria(draft.categoria)

        val nuevaReceta = RecetaOficial(
            id = nuevoId,
            titulo = draft.nombre.trim(),
            subtitulo = draft.descripcion.trim().ifBlank { "Preparación compartida por $autor." },
            categoria = draft.categoria,
            tiempo = draft.tiempo.trim().ifBlank { "35'" },
            nivel = "Comunidad",
            porciones = "6-8 porciones",
            imagenRes = if (draft.imagenRes != 0) draft.imagenRes else R.drawable.receta_cioccolato,
            imagenUri = draft.imagenUri,
            videoRes = draft.videoRes,
            videoUri = draft.videoUri,
            autor = autor,
            esOficialMartini = draft.publicarComoOficial && rol.puedePublicarRecetaOficial,
            esPropiaUsuario = true,
            esRecetaDelDia = false,
            haceCuanto = "Ahora",
            ingredientes = listaIngredientes,
            pasos = listaPasos,
            productosAsociadosIds = idsProductosAsociados,
            colorCategoriaBg = bgCat,
            colorCategoriaTexto = txtCat
        )

        _uiState.update { it.copy(recetas = listOf(nuevaReceta) + it.recetas, borrador = borradorVacio()) }
        return nuevoId
    }

    fun eliminarMiReceta(recetaId: Int) {
        _uiState.update { estado ->
            estado.copy(recetas = estado.recetas.filterNot { it.id == recetaId && it.esPropiaUsuario })
        }
    }

    fun eliminarReceta(recetaId: Int, rol: Rol): Boolean {
        val receta = obtenerRecetaPorId(recetaId) ?: return false
        if (!rol.puedeEliminarReceta(receta.esPropiaUsuario)) return false
        _uiState.update { estado -> estado.copy(recetas = estado.recetas.filterNot { it.id == recetaId }) }
        return true
    }

    private fun coloresPorCategoria(categoria: String): Pair<Color, Color> {
        return when (categoria) {
            "Chocolatería" -> Color(0xFFF3E5DE) to Color(0xFFC37B58)
            "Bollería" -> Color(0xFFD6F0EB) to Color(0xFF258674)
            "Gelato" -> Color(0xFFE1EEF8) to Color(0xFF507FA6)
            else -> Color(0xFFF2ECDC) to Color(0xFF8E793C)
        }
    }
}
