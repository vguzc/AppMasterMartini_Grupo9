package mastermartini.cursos.dto;

import java.util.List;

import mastermartini.cursos.model.Pregunta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pregunta con su respuesta correcta (M25). Solo la reciben el autor del curso o un ADMIN
 * (`GET`/`PUT /api/cursos/{id}/preguntas`); el catálogo sigue usando {@link PreguntaResponse}, sin la respuesta.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreguntaEditorResponse {

    private Long id;
    private Integer numero;
    private String enunciado;
    private List<String> opciones;
    private Integer respuestaCorrecta;

    public static PreguntaEditorResponse desde(Pregunta p) {
        return new PreguntaEditorResponse(p.getId(), p.getNumero(), p.getEnunciado(), p.listaOpciones(),
                p.getRespuestaCorrecta());
    }
}
