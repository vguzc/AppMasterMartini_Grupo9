package mastermartini.cursos.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Cuerpo de `PUT /api/cursos/{id}/preguntas` (M25): reemplaza todo el quiz; el orden de la lista es el del quiz. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreguntasRequest {

    public static final int MINIMO = 3;
    public static final int MAXIMO = 20;

    @NotNull(message = "Envía la lista de preguntas")
    @Size(min = MINIMO, max = MAXIMO, message = "El quiz debe tener entre 3 y 20 preguntas")
    private List<@NotNull(message = "Pregunta vacía") @Valid PreguntaRequest> preguntas;
}
