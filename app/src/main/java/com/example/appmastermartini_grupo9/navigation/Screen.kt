package com.example.appmastermartini_grupo9.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Splash : Screen("splash_page")

    data object Home : Screen("home_page")
    data object Recetas : Screen("recetas_page")
    data object Profile : Screen("profile_page")
    data object CrearReceta : Screen("crear_receta_page")
    data object Cursos : Screen("cursos_page")
    data object EditorCurso : Screen("editor_curso_page")

    data object PostresMundo : Screen("postres_mundo_page")

    data object Comunidad : Screen("comunidad_page")

    data class PostDetalle(val postId: Int) : Screen("post_detalle/$postId")

    data object CamaraFoto : Screen("camara_page")

    data class PerfilCreador(val autorNombre: String) : Screen("perfil_creador/${Uri.encode(autorNombre)}") {
        companion object {
            const val ROUTE_PATTERN = "perfil_creador/{autorNombre}"
        }
    }

    data class RecetaDetalle(val recetaId: Int) : Screen("receta_detalle/$recetaId") {
        companion object {
            const val ROUTE_PATTERN = "receta_detalle/{recetaId}"
        }
    }

    data object FontOnboarding : Screen("font_onboarding_page")
    data object Login : Screen("login_page")
    data object Registro : Screen("registro")
    data object Settings : Screen("settings_page")

    data class Detail(val itemId: String) : Screen("detail_page/$itemId") {
        companion object {
            const val ROUTE_PATTERN = "detail_page/{itemId}"
        }
    }
}
