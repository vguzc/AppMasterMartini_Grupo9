package com.example.appmastermartini_grupo9.repository

import android.net.Uri
import com.example.appmastermartini_grupo9.R
import com.example.appmastermartini_grupo9.model.ComentarioComunidad
import com.example.appmastermartini_grupo9.model.PublicacionComunidad

class ComunidadRepositoryLocal : ComunidadRepository {

    override fun obtenerLikesIniciales(): Set<Int> = setOf(201)

    override fun obtenerRepostsIniciales(): Set<Int> = setOf(202)

    override fun obtenerLikesComentariosIniciales(): Set<String> = setOf("201-1", "205-2")

    override fun obtenerPublicacionesIniciales(): List<PublicacionComunidad> {
        return listOf(
            PublicacionComunidad(
                id = 201,
                tipoPublicacion = "Comunidad",
                autor = "Valentina Soto",
                rolAutor = "Pastelería Artesanal • Providencia",
                esOficialMartini = false,
                esPropiaUsuario = true,
                haceCuanto = "Hace 1 h",
                titulo = "¿A qué temperatura montan Decor Up en verano cuando el obrador pasa de 26°C?",
                descripcion = "En días calurosos noto que si bato a velocidad alta me cuesta mantener los picos definidos al manguear rosetas finas. ¿Ustedes enfrían también el bowl antes o trabajan solo a velocidad media?",
                productosUtilizados = emptyList(),
                imagenRes = 0,
                likesBase = 24,
                repostsBase = 5,
                recetaOficialId = null,
                comentarios = listOf(
                    ComentarioComunidad(
                        id = 1,
                        autor = "Chef Matteo Rossi",
                        haceCuanto = "Hace 38 min",
                        texto = "¡Hola Valentina! Clave refrigerar el envase mínimo 12 h entre 4°C y 6°C y batir a velocidad media (nunca máxima) con bowl frío: incorpora microburbujas parejas que resisten el calor de sala.",
                        esOficialMartini = true
                    ),
                    ComentarioComunidad(
                        id = 2,
                        autor = "Cristóbal Vera",
                        haceCuanto = "Hace 15 min",
                        texto = "Tal cual dice el Chef: velocidad media y llenar solo hasta 1/4 de la cubeta de la batidora cambia todo el rendimiento."
                    )
                )
            ),
            PublicacionComunidad(
                id = 202,
                tipoPublicacion = "Comunidad",
                autor = "Cristóbal Vera",
                rolAutor = "Banquetería & Eventos • Concepción",
                esOficialMartini = false,
                esPropiaUsuario = false,
                haceCuanto = "Hace 4 h",
                titulo = "Así quedaron las mini Tortas Bianca en formato individual para matrimonio",
                descripcion = "Adaptamos la receta oficial a aros de 7 cm para 120 invitados. El corte salió súper limpio y aguantaron 3 horas montadas en mesa dulce sin soltar nada de suero.",
                productosUtilizados = emptyList(),
                imagenRes = R.drawable.receta_ricette_hero,
                likesBase = 42,
                repostsBase = 8,
                recetaOficialId = 100,
                comentarios = listOf(
                    ComentarioComunidad(
                        id = 1,
                        autor = "Don Saco Roto",
                        haceCuanto = "Hace 2 h",
                        texto = "¡Se ven impecables! ¿Cuánto tiempo de abatidor les diste antes de desmoldar los aros?"
                    )
                )
            ),
            PublicacionComunidad(
                id = 203,
                tipoPublicacion = "Comunidad",
                autor = "Chef Matteo Rossi",
                rolAutor = "Technical Chef Master Martini",
                esOficialMartini = true,
                esPropiaUsuario = false,
                haceCuanto = "Ayer",
                titulo = "Tip rápido para evitar vetas grises al desmoldar bombones con Ariba 72%",
                descripcion = "Antes de encamisar, verifiquen con termómetro infrarrojo que el molde de policarbonato esté entre 20°C y 22°C. Si el molde está muy frío (<16°C), el choque térmico opaca el brillo espejo aunque el templado esté perfecto.",
                productosUtilizados = emptyList(),
                imagenRes = 0,
                likesBase = 53,
                repostsBase = 16,
                recetaOficialId = 105,
                comentarios = listOf(
                    ComentarioComunidad(
                        id = 1,
                        autor = "Diego Muñoz",
                        haceCuanto = "Hace 18 h",
                        texto = "Tremendo dato, en invierno en Valparaíso me pasaba siempre hasta que empecé a templar levemente los moldes con pistola de calor suave."
                    )
                )
            ),
            PublicacionComunidad(
                id = 204,
                tipoPublicacion = "Comunidad",
                autor = "Diego Muñoz",
                rolAutor = "Barista & Gelatiere • Valparaíso",
                esOficialMartini = false,
                esPropiaUsuario = false,
                haceCuanto = "Hace 2 d",
                titulo = "Prueba de vitrina: Gelato 100% plant-based con base OraSì",
                descripcion = "Hicimos la tanda de fin de semana siguiendo el balance de azúcares de la receta y la espátula quedó igual de sedosa que una base láctea tradicional.",
                productosUtilizados = emptyList(),
                imagenRes = R.drawable.receta_gelato,
                likesBase = 31,
                repostsBase = 4,
                recetaOficialId = 108,
                comentarios = emptyList()
            ),
            PublicacionComunidad(
                id = 205,
                tipoPublicacion = "Comunidad",
                autor = "Don Saco Roto",
                rolAutor = "Maestro Pastelero • Santiago",
                esOficialMartini = false,
                esPropiaUsuario = false,
                haceCuanto = "Hace 3 d",
                titulo = "Kuchen de Nuez Tradicional",
                descripcion = "Es mucho más fácil de lo que parece y con pocos ingredientes. La clave: cocinar las nueces con leche, azúcar y mantequilla hasta espesar, y una masa rápida que no se pega en las manos.",
                productosUtilizados = emptyList(),
                imagenRes = R.drawable.receta_foodservice,
                imagenUri = Uri.parse("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTNExG6SyAeyJ0z_PE5Km4dADWVrlju7077z8bqwfpl0Cz8ZEwO2GKn7uI&s=10"),
                videoRes = R.raw.video_don_saco_roto_1,
                likesBase = 34,
                repostsBase = 12,
                recetaOficialId = 102,
                comentarios = listOf(
                    ComentarioComunidad(
                        id = 1,
                        autor = "Sofía Valenzuela",
                        haceCuanto = "Hace 2 d",
                        texto = "¡Quedó espectacular Don Saco Roto! El caramelo de nuez tiene la textura ideal, bien húmedo."
                    ),
                    ComentarioComunidad(
                        id = 2,
                        autor = "Chef Matteo Rossi",
                        haceCuanto = "Hace 1 d",
                        texto = "Excelente técnica maestro. Agregar un toque de sal marina al caramelo realza aún más las nueces.",
                        esOficialMartini = true
                    )
                )
            ),
            PublicacionComunidad(
                id = 207,
                tipoPublicacion = "Comunidad",
                autor = "Don Saco Roto",
                rolAutor = "Creador Gastronómico • Santiago",
                esOficialMartini = false,
                esPropiaUsuario = false,
                haceCuanto = "Hace 1 d",
                titulo = "Huevos Marinados para Ramen",
                descripcion = "Seguramente has visto el huevo que lleva el ramen. Esto es comer arroz con huevo pero al siguiente nivel: 6 minutos exactos en agua hirviendo, choque con hielo y 24 horas en salsa de soya con cebollín, chalota y sésamo.",
                productosUtilizados = emptyList(),
                imagenRes = R.drawable.receta_foodservice,
                imagenUri = Uri.parse("https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT3sIN4ep07qsfXjOxaLx8cfZdOZbSAyqKZmRW3UTvfXIqBjPs02N3rDn-S&s=10"),
                videoRes = R.raw.video_don_saco_roto_2,
                likesBase = 46,
                repostsBase = 18,
                recetaOficialId = 103,
                comentarios = listOf(
                    ComentarioComunidad(
                        id = 1,
                        autor = "Valentina Soto",
                        haceCuanto = "Hace 1 d",
                        texto = "¡Quedan atómicos! El marinado de 24 horas les da un sabor increíble al arroz con huevo."
                    ),
                    ComentarioComunidad(
                        id = 2,
                        autor = "Chef Matteo Rossi",
                        haceCuanto = "Hace 16 h",
                        texto = "Tremendo dato el de los 6 minutos exactos de cocción, la yema queda cremosa y perfecta.",
                        esOficialMartini = true
                    )
                )
            ),
            PublicacionComunidad(
                id = 208,
                tipoPublicacion = "Comunidad",
                autor = "Don Saco Roto",
                rolAutor = "Maestro Pastelero • Santiago",
                esOficialMartini = false,
                esPropiaUsuario = false,
                haceCuanto = "Hace 5 d",
                titulo = "Torta Hojarasca Caravella & Merengue",
                descripcion = "Capas finas y crocantes de hojarasca casera rellenas con abundantes capas de Caravella Avellana y merengue suizo flameado con soplete.",
                productosUtilizados = listOf("caravella-cream"),
                imagenRes = R.drawable.receta_pasteleria,
                imagenUri = Uri.parse("https://cdnx.jumpseller.com/la-josefa/image/24364266/resize/1200/1200?1684012464"),
                likesBase = 58,
                repostsBase = 21,
                recetaOficialId = 104,
                comentarios = listOf(
                    ComentarioComunidad(
                        id = 1,
                        autor = "Chef Matteo Rossi",
                        haceCuanto = "Hace 4 d",
                        texto = "El brillo y la combinación con Caravella Crema Avellana queda sensacional en masa de hojarasca seca.",
                        esOficialMartini = true
                    )
                )
            ),
            PublicacionComunidad(
                id = 206,
                tipoPublicacion = "Comunidad",
                autor = "Mesa Técnica Master Martini",
                rolAutor = "Technical Team",
                esOficialMartini = true,
                esPropiaUsuario = false,
                haceCuanto = "Oficial",
                titulo = "Consultas: Copa Gianduja & Mousse Caravella",
                descripcion = "Hilo de consultas técnicas sobre montado con Decor Up.",
                productosUtilizados = emptyList(),
                imagenRes = R.drawable.receta_pasteleria,
                likesBase = 19,
                repostsBase = 6,
                recetaOficialId = 101,
                comentarios = listOf(
                    ComentarioComunidad(
                        id = 1,
                        autor = "Don Saco Roto",
                        haceCuanto = "Hace 4 h",
                        texto = "¿Qué boquilla recomiendan para escudillar la mousse en copa cónica?"
                    ),
                    ComentarioComunidad(
                        id = 2,
                        autor = "Chef Matteo Rossi",
                        haceCuanto = "Hace 2 h",
                        texto = "Una boquilla rizada de 12 mm permite mantener la definición de los surcos sin calentar la crema con la mano.",
                        esOficialMartini = true
                    )
                )
            )
        )
    }
}
