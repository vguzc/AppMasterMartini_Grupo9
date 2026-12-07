package mastermartini.recetas.dto;

import java.time.LocalDateTime;

import mastermartini.recetas.model.Receta;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecetaResponse {

    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Integer porciones;
    private Integer tiempoMinutos;
    private String dificultad;
    private String ingredientes;
    private String pasos;
    private String productoMartini;
    private String autorNombre;
    private Long autorId;
    private boolean oficial;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public static RecetaResponse desde(Receta r) {
        return new RecetaResponse(
                r.getId(), r.getTitulo(), r.getDescripcion(), r.getCategoria(),
                r.getPorciones(), r.getTiempoMinutos(), r.getDificultad(),
                r.getIngredientes(), r.getPasos(), r.getProductoMartini(),
                r.getAutorNombre(), r.getAutorId(), r.isOficial(),
                r.getFechaCreacion(), r.getFechaActualizacion());
    }
}
