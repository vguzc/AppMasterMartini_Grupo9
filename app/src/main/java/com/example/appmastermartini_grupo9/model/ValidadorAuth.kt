package com.example.appmastermartini_grupo9.model

import com.example.appmastermartini_grupo9.ui.utils.ValidacionesChile

object ValidadorAuth {

    const val NOMBRE = "nombre"
    const val CORREO = "correo"
    const val CLAVE = "clave"
    const val CONFIRMACION = "confirmacion"
    const val TELEFONO = "telefono"
    const val DIRECCION = "direccion"
    const val REGION = "region"
    const val COMUNA = "comuna"
    const val RUT = "rut"
    const val CODIGO = "codigo"

    private const val CLAVE_MINIMA = 6

    fun validarLogin(correo: String, clave: String): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        errorCorreo(correo)?.let { errores[CORREO] = it }
        errorClave(clave, mensajeVacia = "Ingresa tu contraseña")?.let { errores[CLAVE] = it }
        return errores
    }

    fun validarRegistro(
        nombre: String,
        correo: String,
        clave: String,
        confirmacion: String,
        telefono: String,
        direccion: String,
        rut: String,
        region: String,
        comuna: String,
        comunasDeRegion: List<String>
    ): Map<String, String> {
        val errores = mutableMapOf<String, String>()

        val nombreLimpio = nombre.trim()
        when {
            nombreLimpio.isBlank() -> errores[NOMBRE] = "Ingresa tu nombre completo"
            nombreLimpio.count { it.isLetter() } < 2 -> errores[NOMBRE] = "Ingresa un nombre válido"
        }

        errorCorreo(correo)?.let { errores[CORREO] = it }
        errorClave(clave, mensajeVacia = "Crea una contraseña")?.let { errores[CLAVE] = it }

        when {
            confirmacion.isBlank() -> errores[CONFIRMACION] = "Confirma tu contraseña"
            confirmacion != clave -> errores[CONFIRMACION] = "Las contraseñas no coinciden"
        }

        when {
            telefono.isBlank() -> errores[TELEFONO] = "Ingresa tu teléfono de contacto"
            ValidacionesChile.normalizarTelefono(telefono) == null ->
                errores[TELEFONO] = "Ingresa un teléfono chileno de 9 dígitos"
        }

        errores += validarDireccion(region, comuna, direccion, comunasDeRegion)

        when {
            rut.isBlank() -> errores[RUT] = "Ingresa tu RUT"
            ValidacionesChile.normalizarRut(rut) == null -> errores[RUT] = "Revisa el RUT y su dígito verificador"
        }

        return errores
    }

    /**
     * Región y comuna obligatorias (la comuna debe ser de la región) y calle con número.
     * [comunasDeRegion] son las comunas de la región elegida (vacía si la región no existe).
     */
    fun validarDireccion(
        region: String,
        comuna: String,
        direccion: String,
        comunasDeRegion: List<String>
    ): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        if (region.isBlank()) errores[REGION] = "Elige tu región"
        when {
            comuna.isBlank() -> errores[COMUNA] = "Elige tu comuna"
            region.isNotBlank() && comuna !in comunasDeRegion ->
                errores[COMUNA] = "La comuna no pertenece a la región elegida"
        }
        when {
            direccion.isBlank() -> errores[DIRECCION] = "Ingresa calle y número"
            direccion.none { it.isLetter() } -> errores[DIRECCION] = "Escribe el nombre de la calle"
        }
        return errores
    }

    fun validarCorreoRecuperacion(correo: String): Map<String, String> =
        errorCorreo(correo)?.let { mapOf(CORREO to it) } ?: emptyMap()

    fun validarRestablecer(codigo: String, clave: String, confirmacion: String): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        val codigoLimpio = codigo.trim()
        when {
            codigoLimpio.isBlank() -> errores[CODIGO] = "Ingresa el código de 6 dígitos"
            !CODIGO_REGEX.matches(codigoLimpio) -> errores[CODIGO] = "El código tiene 6 dígitos"
        }
        errorClave(clave, mensajeVacia = "Crea una nueva contraseña")?.let { errores[CLAVE] = it }
        when {
            confirmacion.isBlank() -> errores[CONFIRMACION] = "Confirma tu contraseña"
            confirmacion != clave -> errores[CONFIRMACION] = "Las contraseñas no coinciden"
        }
        return errores
    }

    private val CODIGO_REGEX = Regex("\\d{6}")

    private fun errorCorreo(correo: String): String? {
        val limpio = correo.trim()
        return when {
            limpio.isBlank() -> "Ingresa tu correo electrónico"
            !ValidacionesChile.esCorreoValido(limpio) -> "Ingresa un correo válido (ej. usuario@dominio.cl)"
            else -> null
        }
    }

    private fun errorClave(clave: String, mensajeVacia: String): String? = when {
        clave.isBlank() -> mensajeVacia
        clave.length < CLAVE_MINIMA -> "La contraseña debe tener al menos 6 caracteres"
        else -> null
    }
}
