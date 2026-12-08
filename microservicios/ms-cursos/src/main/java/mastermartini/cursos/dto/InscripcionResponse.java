package mastermartini.cursos.dto;

import java.time.LocalDateTime;
import java.util.List;

import mastermartini.cursos.model.Inscripcion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionResponse {

    private Long id;
    private Long usuarioId;
    private Long cursoId;
    private String cursoTitulo;
    private LocalDateTime fechaInscripcion;
    private List<Long> leccionesCompletadas;
    private int totalLecciones;
    private int porcentaje;
    private boolean terminada;
    private LocalDateTime fechaTermino;
    /** Lecciones completas y el curso tiene quiz (un curso sin preguntas nunca lo tiene disponible, M25). */
    private boolean quizDisponible;
    private boolean quizAprobado;
    private Integer quizPorcentaje;

    public static InscripcionResponse desde(Inscripcion i) {
        List<Long> completadas = i.getLeccionesCompletadas().stream().sorted().toList();
        int total = i.getCurso().getLecciones().size();
        boolean todasCompletadas = i.getCurso().getLecciones().stream()
                .allMatch(l -> i.getLeccionesCompletadas().contains(l.getId()));
        int porcentaje = total == 0 ? 0 : completadas.size() * 100 / total;
        return new InscripcionResponse(
                i.getId(), i.getUsuarioId(), i.getCurso().getId(), i.getCurso().getTitulo(),
                i.getFechaInscripcion(), completadas, total, porcentaje,
                i.getFechaTermino() != null, i.getFechaTermino(),
                todasCompletadas && !i.getCurso().getPreguntas().isEmpty(), i.isQuizAprobado(), i.getQuizPorcentaje());
    }
}
