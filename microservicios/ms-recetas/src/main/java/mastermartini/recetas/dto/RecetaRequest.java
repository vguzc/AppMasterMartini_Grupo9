package mastermartini.recetas.dto;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
public class RecetaRequest {

    /** Nombre de recurso del APK (minúsculas, dígitos y _) o camino devuelto por POST /api/media. */
    static final String RECURSO = "[a-z][a-z0-9_]{0,99}";
    static final String MEDIA = "/media/[A-Za-z0-9-]+\\.";

    @NotBlank(message = "El título es obligatorio")
    @Size(min = 3, max = 120, message = "El título debe tener entre 3 y 120 caracteres")
    private String titulo;

    private String descripcion;

    @NotBlank(message = "La categoría es obligatoria")
    @Size(max = 50, message = "La categoría no puede superar 50 caracteres")
    private String categoria;

    @Min(value = 1, message = "Las porciones deben ser al menos 1")
    private Integer porciones;

    @Min(value = 1, message = "El tiempo debe ser al menos 1 minuto")
    private Integer tiempoMinutos;

    @Size(max = 20, message = "La dificultad no puede superar 20 caracteres")
    private String dificultad;

    @NotBlank(message = "Los ingredientes son obligatorios")
    private String ingredientes;

    @NotBlank(message = "Los pasos son obligatorios")
    private String pasos;

    /** Ids del catálogo de la app (ej. ["ariba-choc","decor-up"]). Opcional. */
    @Size(max = 8, message = "No se pueden asociar más de 8 productos")
    private List<@NotBlank(message = "El id de producto no puede estar vacío")
            @Pattern(regexp = "[a-z0-9-]{1,30}", message = "Id de producto inválido (minúsculas, dígitos y -)")
            String> productos;

    /** Opcional. null = sin foto. */
    @Size(max = 200, message = "La imagen no puede superar 200 caracteres")
    @Pattern(regexp = RECURSO + "|" + MEDIA + "(jpg|png|webp)",
            message = "La imagen debe ser el nombre de un recurso de la app o un camino /media/<archivo>.jpg|png|webp")
    private String imagen;

    /** Opcional. null = sin video. */
    @Size(max = 200, message = "El video no puede superar 200 caracteres")
    @Pattern(regexp = RECURSO + "|" + MEDIA + "mp4",
            message = "El video debe ser el nombre de un recurso de la app o un camino /media/<archivo>.mp4")
    private String video;

    // autorId, autorNombre, oficial y recetaDelDia no se reciben: los fija el servidor
    // (si vienen en el JSON, se ignoran).
}
