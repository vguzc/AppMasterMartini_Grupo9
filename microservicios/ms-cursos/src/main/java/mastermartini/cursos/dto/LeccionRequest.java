package mastermartini.cursos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
public class LeccionRequest {

    @NotNull(message = "El número de la lección es obligatorio")
    @Min(value = 1, message = "El número de la lección debe ser al menos 1")
    private Integer numero;

    @NotBlank(message = "El título de la lección es obligatorio")
    @Size(max = 150, message = "El título de la lección no puede superar 150 caracteres")
    private String titulo;

    @Size(max = 20, message = "La duración no puede superar 20 caracteres")
    private String duracionTexto;

    private String contenido;

    @Min(value = 1, message = "El módulo de la lección debe ser al menos 1")
    private Integer modulo;

    /** Opcional (M24): nombre de recurso del APK ({@code R.raw}) o camino /media/….mp4 de un video subido. */
    @Size(max = 100, message = "El video no puede superar 100 caracteres")
    @Pattern(regexp = CursoRequest.RECURSO + "|" + CursoRequest.MEDIA + "mp4",
            message = "El video debe ser el nombre de un recurso de la app o un camino /media/<archivo>.mp4")
    private String video;
}
