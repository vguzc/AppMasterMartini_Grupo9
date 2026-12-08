package mastermartini.cursos.dto;

import java.util.List;

import mastermartini.cursos.model.Especialidad;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CursoRequest {

    /** Nombre de un recurso del APK (ej. {@code curso_gelato_orasi}); máx. 100, como la columna. */
    public static final String RECURSO = "[a-z][a-z0-9_]{0,99}";
    /** Camino de un archivo subido con {@code POST /api/media} (M20); se completa con la extensión. */
    public static final String MEDIA = "/media/[A-Za-z0-9-]+\\.";

    @NotNull(message = "El número de módulo es obligatorio")
    @Min(value = 1, message = "El número de módulo debe ser al menos 1")
    private Integer moduloNumero;

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 150, message = "El título debe tener entre 3 y 150 caracteres")
    private String titulo;

    @NotEmpty(message = "Debe indicar al menos una especialidad")
    private List<Especialidad> especialidades;

    @NotBlank(message = "El nivel es obligatorio")
    @Size(max = 40, message = "El nivel no puede superar 40 caracteres")
    private String nivel;

    /** Opcional: si no viene, se usa el nombre del autor en ms-usuarios (M17). */
    @Size(max = 100, message = "El chef no puede superar 100 caracteres")
    private String chef;

    @Size(max = 20, message = "La duración no puede superar 20 caracteres")
    private String duracion;

    @Size(max = 100, message = "El insumo clave no puede superar 100 caracteres")
    private String insumoClave;

    @NotBlank(message = "El resumen es obligatorio")
    @Size(max = 500, message = "El resumen no puede superar 500 caracteres")
    private String resumen;

    private String descripcionDetallada;

    /** Opcional (M24): nombre de recurso del APK o camino /media/… de una imagen subida. */
    @Size(max = 100, message = "La imagen no puede superar 100 caracteres")
    @Pattern(regexp = RECURSO + "|" + MEDIA + "(jpg|png|webp)",
            message = "La imagen debe ser el nombre de un recurso de la app o un camino /media/<archivo>.jpg|png|webp")
    private String imagen;

    @NotNull(message = "El precio es obligatorio (0 = gratis)")
    @Min(value = 0, message = "El precio no puede ser negativo")
    private Integer precio;

    @Min(value = 0, message = "El precio original no puede ser negativo")
    private Integer precioOriginal;

    @DecimalMin(value = "0.0", message = "El rating debe estar entre 0 y 5")
    @DecimalMax(value = "5.0", message = "El rating debe estar entre 0 y 5")
    private Double rating;

    @Min(value = 0, message = "La cantidad de reseñas no puede ser negativa")
    private Integer reviewsCount;

    @Size(max = 5, message = "Las siglas no pueden superar 5 caracteres")
    private String siglasBadge;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "El color debe tener el formato #RRGGBB")
    private String colorBadge;

    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "El color debe tener el formato #RRGGBB")
    private String colorFondoCard;

    @Size(max = 40, message = "El badge de descuento no puede superar 40 caracteres")
    private String descuentoBadge;

    private List<@Valid ModuloDto> modulos;

    @NotEmpty(message = "El curso debe tener al menos una lección")
    private List<@Valid LeccionRequest> lecciones;
}
