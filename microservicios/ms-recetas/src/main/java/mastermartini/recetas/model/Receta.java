package mastermartini.recetas.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "recetas")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false, length = 50)
    private String categoria;

    private Integer porciones;

    private Integer tiempoMinutos;

    @Column(length = 20)
    private String dificultad;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String ingredientes;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String pasos;

    /** Ids del catálogo de la app separados por coma (ej. "ariba-choc,decor-up"); null si no hay. */
    @Column(length = 300)
    private String productos;

    /** Nombre de un recurso del APK (receta_cioccolato) o camino de M20 (/media/<uuid>.jpg). */
    @Column(length = 200)
    private String imagen;

    /** Nombre de un recurso del APK (video_don_saco_roto_1) o camino de M20 (/media/<uuid>.mp4). */
    @Column(length = 200)
    private String video;

    @Column(length = 100)
    private String autorNombre;

    private Long autorId;

    /** true si la publicó un CHEF o ADMIN (sello Martini); false si es de la comunidad. */
    @Column(nullable = false)
    private boolean oficial;

    /** La destaca la app arriba del mosaico. Solo se fija en la semilla (no viene en el request). */
    @Column(nullable = false)
    private boolean recetaDelDia;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;
}
