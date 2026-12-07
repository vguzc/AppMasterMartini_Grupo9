package mastermartini.cursos.dto;

import java.util.Arrays;
import java.util.List;

import mastermartini.cursos.model.Curso;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CursoResponse {

    private Long id;
    private Integer moduloNumero;
    private String titulo;
    private List<String> especialidades;
    private String nivel;
    private String chef;
    private String duracion;
    private String insumoClave;
    private String resumen;
    private String descripcionDetallada;
    private String imagen;
    private Integer precio;
    private Integer precioOriginal;
    private boolean esGratuito;
    private Double rating;
    private Integer reviewsCount;
    private String siglasBadge;
    private String colorBadge;
    private String colorFondoCard;
    private String descuentoBadge;
    /** null = curso de Master Martini (solo un ADMIN lo edita o borra). */
    private Long autorId;
    private int leccionesCount;
    private List<LeccionResponse> lecciones;
    private List<ModuloDto> modulos;
    private List<PreguntaResponse> preguntas;

    public static CursoResponse desde(Curso c) {
        List<LeccionResponse> lecciones = c.getLecciones().stream().map(LeccionResponse::desde).toList();
        return new CursoResponse(
                c.getId(), c.getModuloNumero(), c.getTitulo(),
                Arrays.asList(c.getEspecialidades().split(",")),
                c.getNivel(), c.getChef(), c.getDuracion(), c.getInsumoClave(),
                c.getResumen(), c.getDescripcionDetallada(), c.getImagen(),
                c.getPrecio(), c.getPrecioOriginal(), c.getPrecio() == 0,
                c.getRating(), c.getReviewsCount(), c.getSiglasBadge(),
                c.getColorBadge(), c.getColorFondoCard(), c.getDescuentoBadge(), c.getAutorId(),
                lecciones.size(), lecciones,
                c.getModulos().stream().map(ModuloDto::desde).toList(),
                c.getPreguntas().stream().map(PreguntaResponse::desde).toList());
    }
}
