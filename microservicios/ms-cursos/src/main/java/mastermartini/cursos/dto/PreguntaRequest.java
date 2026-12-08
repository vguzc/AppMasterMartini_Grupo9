package mastermartini.cursos.dto;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Una pregunta del editor del quiz (M25): 4 opciones y el índice (0–3) de la correcta. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreguntaRequest {

    public static final int OPCIONES = 4;

    @NotBlank(message = "Escribe el enunciado de la pregunta")
    @Size(max = 300, message = "El enunciado no puede superar 300 caracteres")
    private String enunciado;

    /** Se guardan unidas por saltos de línea (columna `opciones`), por eso una opción no puede tener uno. */
    @NotNull(message = "La pregunta debe tener 4 opciones")
    @Size(min = OPCIONES, max = OPCIONES, message = "La pregunta debe tener 4 opciones")
    private List<
            @NotBlank(message = "Ninguna opción puede quedar vacía")
            @Size(max = 150, message = "Una opción no puede superar 150 caracteres")
            @Pattern(regexp = "[^\\r\\n]*", message = "Una opción no puede tener saltos de línea")
            String> opciones;

    @NotNull(message = "Marca la respuesta correcta")
    @Min(value = 0, message = "La respuesta correcta debe ser una de las 4 opciones")
    @Max(value = OPCIONES - 1, message = "La respuesta correcta debe ser una de las 4 opciones")
    private Integer respuestaCorrecta;
}
