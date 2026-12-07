package mastermartini.cursos.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer moduloNumero;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 200)
    private String especialidades;

    @Column(nullable = false, length = 40)
    private String nivel;

    @Column(nullable = false, length = 100)
    private String chef;

    @Column(length = 20)
    private String duracion;

    @Column(length = 100)
    private String insumoClave;

    @Column(nullable = false, length = 500)
    private String resumen;

    @Column(columnDefinition = "TEXT")
    private String descripcionDetallada;

    @Column(length = 100)
    private String imagen;

    @Column(nullable = false)
    private Integer precio;

    private Integer precioOriginal;

    private Double rating;

    private Integer reviewsCount;

    @Column(length = 5)
    private String siglasBadge;

    @Column(length = 9)
    private String colorBadge;

    @Column(length = 9)
    private String colorFondoCard;

    @Column(length = 40)
    private String descuentoBadge;

    /** Id del usuario de ms-usuarios que creó el curso; null en los cursos de Master Martini (semilla). */
    private Long autorId;

    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero ASC")
    private List<Leccion> lecciones = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "modulos", joinColumns = @JoinColumn(name = "curso_id"))
    @OrderBy("numero ASC")
    private List<Modulo> modulos = new ArrayList<>();

    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero ASC")
    private List<Pregunta> preguntas = new ArrayList<>();

    public void agregarLeccion(Leccion leccion) {
        leccion.setCurso(this);
        lecciones.add(leccion);
    }

    public void agregarPregunta(Pregunta pregunta) {
        pregunta.setCurso(this);
        preguntas.add(pregunta);
    }
}
