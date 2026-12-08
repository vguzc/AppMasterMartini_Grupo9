package com.example.appmastermartini_grupo9

import com.example.appmastermartini_grupo9.data.remote.dto.CursoDto
import com.example.appmastermartini_grupo9.data.remote.dto.CursoRequest
import com.example.appmastermartini_grupo9.data.remote.dto.InscripcionDto
import com.example.appmastermartini_grupo9.data.remote.dto.LeccionDto
import com.example.appmastermartini_grupo9.data.remote.dto.LeccionRequest
import com.example.appmastermartini_grupo9.data.remote.dto.ModuloDto
import com.example.appmastermartini_grupo9.data.remote.dto.PreguntaDto
import com.example.appmastermartini_grupo9.data.remote.dto.PostreDto
import com.example.appmastermartini_grupo9.data.remote.dto.RecetaDto
import com.example.appmastermartini_grupo9.data.remote.dto.UsuarioDto
import com.example.appmastermartini_grupo9.repository.aRecetaOficial
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

object TestData {

    fun receta(
        id: Long = 1,
        titulo: String = "Bombones Ariba",
        categoria: String = "Chocolatería",
        autorId: Long? = null,
        oficial: Boolean = false,
        imagen: String? = null,
        video: String? = null,
        productos: List<String> = listOf("ariba-choc")
    ) = RecetaDto(
        id = id,
        titulo = titulo,
        descripcion = "Bombones con cobertura Ariba",
        categoria = categoria,
        porciones = 20,
        tiempoMinutos = 90,
        dificultad = "Avanzada",
        ingredientes = "500 g Ariba 72%\n200 ml Decor Up",
        pasos = "Temperar\nModelar",
        productos = productos,
        imagen = imagen,
        video = video,
        autorNombre = "Chef Demo",
        autorId = autorId,
        oficial = oficial,
        fechaCreacion = "2026-12-07T10:15:00"
    )

    fun recetaOficial(id: Int = 1, titulo: String = "Receta $id") =
        receta(id.toLong(), titulo, oficial = true).aRecetaOficial(usuarioId = null)

    fun usuario(id: Long = 7, rol: String? = "CLIENTE") = UsuarioDto(
        id = id,
        nombre = "Ana Pastelera",
        handle = "@ana",
        correo = "ana@pasteleria.cl",
        telefono = "+56912345678",
        tipoNegocio = "Pastelería",
        rol = rol
    )

    fun postre(id: String = "52768", nombre: String = "Apple Frangipan Tart") = PostreDto(
        idMeal = id,
        strMeal = nombre,
        strMealThumb = "https://www.themealdb.com/images/x.jpg",
        strArea = "British"
    )

    fun cursoDto(id: Long = 1, precio: Int = 0) = CursoDto(
        id = id,
        moduloNumero = id.toInt(),
        titulo = "Bombonería de Autor",
        especialidades = listOf("CHOCOLATERIA", "PASTELERIA_VITRINA", "DESCONOCIDA"),
        nivel = "Intermedio",
        chef = "Chef Matteo Rossi",
        duracion = "3h 20m",
        insumoClave = "Ariba",
        resumen = "Templado y ganaches",
        imagen = "curso_bombones_finitos",
        precio = precio,
        esGratuito = precio == 0,
        rating = 4.8,
        reviewsCount = 2431,
        siglasBadge = "Ar",
        colorBadge = "#5C3828",
        colorFondoCard = "#FBF4F0",
        leccionesCount = 2,
        lecciones = listOf(
            LeccionDto(id = id * 100 + 2, numero = 2, titulo = "Templado", duracionTexto = "20 mins",
                modulo = 2, video = "video_don_saco_roto_1"),
            LeccionDto(id = id * 100 + 1, numero = 1, titulo = "Cacao", duracionTexto = "10 mins", contenido = "Compara coberturas")
        ),
        modulos = listOf(ModuloDto(2, "Técnica"), ModuloDto(1, "Fundamentos")),
        preguntas = listOf(
            PreguntaDto(id = 12, numero = 2, enunciado = "¿Temperatura de trabajo?", opciones = listOf("24 °C", "31 °C")),
            PreguntaDto(id = 11, numero = 1, enunciado = "¿Qué forma cristalina?", opciones = listOf("IV", "V", "VI"))
        )
    )

    fun cursoRequest() = CursoRequest(
        moduloNumero = 100,
        titulo = "Entremets con Decor Up",
        especialidades = listOf("PASTELERIA_VITRINA"),
        nivel = "Básico",
        resumen = "Montado estable y brillo",
        precio = 4990,
        modulos = listOf(ModuloDto(1, "Base")),
        lecciones = listOf(LeccionRequest(numero = 1, titulo = "Bizcocho", contenido = "# Objetivo\nHornear", modulo = 1))
    )

    fun inscripcionDto(
        id: Long = 5,
        cursoId: Long = 1,
        completadas: List<Long> = emptyList(),
        terminada: Boolean = false,
        quizAprobado: Boolean = terminada,
        quizPorcentaje: Int? = null
    ) =
        InscripcionDto(
            id = id,
            usuarioId = 7,
            cursoId = cursoId,
            leccionesCompletadas = completadas,
            totalLecciones = 2,
            porcentaje = completadas.size * 50,
            terminada = terminada,
            fechaTermino = if (terminada) "2026-12-02T18:30:00" else null,
            quizDisponible = completadas.size == 2,
            quizAprobado = quizAprobado,
            quizPorcentaje = quizPorcentaje
        )

    fun <T> errorHttp(codigo: Int, json: String): Response<T> =
        Response.error(codigo, json.toResponseBody("application/json".toMediaType()))
}
