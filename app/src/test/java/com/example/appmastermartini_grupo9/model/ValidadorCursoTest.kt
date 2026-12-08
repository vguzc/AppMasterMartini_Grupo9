package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.TestData
import com.example.appmastermartini_grupo9.data.remote.dto.LeccionDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorCursoTest {

    private val contenido = "# Objetivo\nTemplar cobertura\n\n# Paso a paso\n1. Fundir a 45 °C"

    private val valido = BorradorCurso(
        titulo = "Entremets con Decor Up",
        resumen = "Montado estable y brillo de vitrina",
        especialidades = setOf(EspecialidadCurso.PASTELERIA_VITRINA),
        nivel = "Básico",
        precio = "4990",
        modulos = listOf(
            BorradorModulo(1, "Base", listOf(BorradorLeccion(2, titulo = "Bizcocho", contenido = contenido))),
            BorradorModulo(3, "Montaje", listOf(BorradorLeccion(4, titulo = "Glaseado", contenido = contenido)))
        )
    )

    private fun error(transform: (BorradorCurso) -> BorradorCurso) = ValidadorCurso.validar(transform(valido))

    @Test
    fun `borrador completo es valido`() {
        assertNull(ValidadorCurso.validar(valido))
    }

    @Test
    fun `datos del curso obligatorios y largos maximos`() {
        assertEquals("Ingresa un título de al menos 3 caracteres.", error { it.copy(titulo = "  ab ") })
        assertEquals("El título no puede superar 150 caracteres.", error { it.copy(titulo = "a".repeat(151)) })
        assertEquals("Escribe un resumen del curso (al menos 10 caracteres).", error { it.copy(resumen = "Corto") })
        assertEquals("El resumen no puede superar 500 caracteres.", error { it.copy(resumen = "a".repeat(501)) })
        assertEquals("Elige al menos una especialidad.", error { it.copy(especialidades = emptySet()) })
        assertEquals("Elige el nivel del curso.", error { it.copy(nivel = " ") })
        assertEquals(
            "La duración no puede superar 20 caracteres (ej. 2h 30m).",
            error { it.copy(duracion = "x".repeat(21)) }
        )
        assertEquals("El insumo clave no puede superar 100 caracteres.", error { it.copy(insumoClave = "x".repeat(101)) })
    }

    @Test
    fun `precio entero desde cero, con puntos de miles o signo peso`() {
        assertEquals(0, ValidadorCurso.precio("0"))
        assertEquals(4990, ValidadorCurso.precio("4.990"))
        assertEquals(12990, ValidadorCurso.precio("$ 12.990"))
        assertNull(ValidadorCurso.precio(""))
        assertNull(ValidadorCurso.precio("-100"))
        assertNull(ValidadorCurso.precio("49,90"))
        assertNull(ValidadorCurso.precio("gratis"))
        assertNull(ValidadorCurso.precio("99999999999"))
        assertEquals("Indica el precio en pesos, sin decimales (0 = gratis).", error { it.copy(precio = "abc") })
    }

    @Test
    fun `modulos y lecciones obligatorios con titulo y contenido`() {
        assertEquals("Agrega al menos un módulo.", error { it.copy(modulos = emptyList()) })
        assertEquals("Ponle un título al módulo 2.", error {
            it.copy(modulos = listOf(it.modulos[0], it.modulos[1].copy(titulo = " ")))
        })
        assertEquals("Agrega al menos una lección en el módulo 1.", error {
            it.copy(modulos = listOf(it.modulos[0].copy(lecciones = emptyList()), it.modulos[1]))
        })
        assertEquals("Ponle un título a la lección 1 del módulo 2.", error {
            it.copy(modulos = listOf(it.modulos[0], it.modulos[1].copy(lecciones = listOf(BorradorLeccion(9, contenido = contenido)))))
        })
        assertEquals("La duración de la lección 1 del módulo 1 no puede superar 20 caracteres.", error {
            it.copy(modulos = listOf(
                it.modulos[0].copy(lecciones = listOf(it.modulos[0].lecciones[0].copy(duracion = "x".repeat(21)))),
                it.modulos[1]
            ))
        })
    }

    @Test
    fun `la plantilla vacia no cuenta como contenido`() {
        assertFalse(ValidadorCurso.tieneTexto(PLANTILLA_CONTENIDO_LECCION))
        assertFalse(ValidadorCurso.tieneTexto("   "))
        assertTrue(ValidadorCurso.tieneTexto("# Objetivo\nTemplar"))
        assertTrue(ValidadorCurso.tieneTexto("# Paso a paso\n1. Fundir"))
        assertEquals("Escribe el contenido de la lección 1 del módulo 1 (objetivo, insumos, paso a paso…).", error {
            it.copy(modulos = listOf(
                it.modulos[0].copy(lecciones = listOf(BorradorLeccion(9, titulo = "Bizcocho"))),
                it.modulos[1]
            ))
        })
    }

    @Test
    fun `al guardar se quitan las vinetas vacias y las secciones sin texto de la plantilla`() {
        val escrito = "# Objetivo\nLograr una masa crujiente\n\n\n# Insumos\n- \n\n# Paso a paso\n1. Hornear a 170 grados\n2.\n\n# Errores comunes\n- "

        assertEquals(
            "# Objetivo\nLograr una masa crujiente\n\n# Paso a paso\n1. Hornear a 170 grados",
            ValidadorCurso.limpiarContenido(escrito)
        )
        assertEquals("", ValidadorCurso.limpiarContenido(PLANTILLA_CONTENIDO_LECCION))
        assertEquals("Texto sin títulos", ValidadorCurso.limpiarContenido("  Texto sin títulos  "))
    }

    @Test
    fun `siglas de un curso nuevo`() {
        assertEquals("ED", ValidadorCurso.siglas("Entremets con Decor Up"))
        assertEquals("GO", ValidadorCurso.siglas("Gelato  Orasi"))
        assertEquals("MM", ValidadorCurso.siglas("Té"))
    }

    @Test
    fun `request de un curso nuevo numera modulos y lecciones en orden`() {
        val request = valido.copy(descripcion = " ", duracion = "2h").aRequest(
            imagen = "/media/p.jpg",
            videos = mapOf(4L to "/media/v.mp4")
        )

        assertEquals(MODULO_NUMERO_CURSO_NUEVO, request.moduloNumero)
        assertEquals(listOf("PASTELERIA_VITRINA"), request.especialidades)
        assertEquals(4990, request.precio)
        assertNull(request.chef)
        assertNull(request.descripcionDetallada)
        assertEquals("2h", request.duracion)
        assertEquals("/media/p.jpg", request.imagen)
        assertEquals("ED", request.siglasBadge)
        assertEquals(listOf(1 to "Base", 2 to "Montaje"), request.modulos.map { it.numero to it.titulo })
        assertEquals(listOf(1, 2), request.lecciones.map { it.numero })
        assertEquals(listOf(1, 2), request.lecciones.map { it.modulo })
        assertEquals(listOf(null, "/media/v.mp4"), request.lecciones.map { it.video })
        assertEquals(contenido, request.lecciones[0].contenido)
    }

    @Test
    fun `al editar conserva numeros, datos que no estan en el formulario y no reutiliza numeros borrados`() {
        // En el servidor el curso tenía las lecciones 1, 2 y 3; la 3 se borró en el formulario y se agregó una nueva.
        val base = TestData.cursoDto(1).copy(
            lecciones = TestData.cursoDto(1).lecciones + LeccionDto(id = 103, numero = 3, titulo = "Borrada")
        )
        val borrador = valido.copy(
            idEdicion = 1,
            modulos = listOf(
                BorradorModulo(1, "Base", listOf(BorradorLeccion(2, numero = 2, titulo = "Templado", contenido = contenido))),
                BorradorModulo(3, "Montaje", listOf(
                    BorradorLeccion(4, numero = 1, titulo = "Cacao", contenido = contenido),
                    BorradorLeccion(5, titulo = "Nueva", contenido = contenido)
                ))
            )
        )

        val request = borrador.aRequest(imagen = "curso_bombones_finitos", videos = emptyMap(), base = base)

        assertEquals(listOf(2, 1, 4), request.lecciones.map { it.numero })
        assertEquals(listOf(1, 2, 2), request.lecciones.map { it.modulo })
        assertEquals(base.moduloNumero, request.moduloNumero)
        assertEquals(4.8, request.rating)
        assertEquals(2431, request.reviewsCount)
        assertEquals("Ar", request.siglasBadge)
        assertEquals("#5C3828", request.colorBadge)
    }
}
