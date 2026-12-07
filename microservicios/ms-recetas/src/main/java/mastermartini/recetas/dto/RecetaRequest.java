package mastermartini.recetas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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

    @Size(max = 80, message = "El producto Martini no puede superar 80 caracteres")
    private String productoMartini;

    // autorId, autorNombre y oficial no se reciben: los fija el servidor con la cabecera X-Usuario-Id
    // y el rol de ms-usuarios (si vienen en el JSON, se ignoran).
}
