package mastermartini.recetas.dto;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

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
    /** Ids del catálogo de la app; lista vacía si no hay. */
    private List<String> productos;
    private String imagen;
    private String video;
    private String autorNombre;
    private Long autorId;
    private boolean oficial;
    private boolean recetaDelDia;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public static RecetaResponse desde(Receta r) {
        return new RecetaResponse(
                r.getId(), r.getTitulo(), r.getDescripcion(), r.getCategoria(),
                r.getPorciones(), r.getTiempoMinutos(), r.getDificultad(),
                r.getIngredientes(), r.getPasos(), separarProductos(r.getProductos()),
                r.getImagen(), r.getVideo(),
                r.getAutorNombre(), r.getAutorId(), r.isOficial(), r.isRecetaDelDia(),
                r.getFechaCreacion(), r.getFechaActualizacion());
    }

    static List<String> separarProductos(String productos) {
        if (productos == null || productos.isBlank()) {
            return List.of();
        }
        return Arrays.stream(productos.split(",")).map(String::trim).filter(p -> !p.isEmpty()).toList();
    }
}
