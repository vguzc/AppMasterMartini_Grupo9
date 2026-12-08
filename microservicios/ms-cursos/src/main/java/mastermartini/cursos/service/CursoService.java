package mastermartini.cursos.service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mastermartini.cursos.cliente.UsuariosCliente;
import mastermartini.cursos.dto.CursoRequest;
import mastermartini.cursos.dto.CursoResponse;
import mastermartini.cursos.dto.LeccionRequest;
import mastermartini.cursos.dto.ModuloDto;
import mastermartini.cursos.dto.PreguntaEditorResponse;
import mastermartini.cursos.dto.PreguntaRequest;
import mastermartini.cursos.dto.PreguntasRequest;
import mastermartini.cursos.dto.UsuarioRemoto;
import mastermartini.cursos.exception.AccesoDenegadoException;
import mastermartini.cursos.exception.ConflictoException;
import mastermartini.cursos.exception.RecursoNoEncontradoException;
import mastermartini.cursos.exception.ValidacionException;
import mastermartini.cursos.model.Curso;
import mastermartini.cursos.model.Especialidad;
import mastermartini.cursos.model.Leccion;
import mastermartini.cursos.model.Modulo;
import mastermartini.cursos.model.Pregunta;
import mastermartini.cursos.model.Rol;
import mastermartini.cursos.repository.CursoRepository;
import mastermartini.cursos.repository.InscripcionRepository;
import lombok.RequiredArgsConstructor;

/**
 * Permisos (M17): crean CHEF y ADMIN; editan y eliminan el autor o un ADMIN. Los cursos sin autor
 * (semilla de Master Martini) solo los toca un ADMIN. El rol se consulta a ms-usuarios en cada escritura.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CursoService {

    private final CursoRepository repo;
    private final InscripcionRepository inscripcionRepo;
    private final UsuariosCliente usuarios;

    @Transactional(readOnly = true)
    public List<CursoResponse> listar() {
        return repo.findAllByOrderByModuloNumeroAscIdAsc().stream().map(CursoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public CursoResponse obtener(Long id) {
        return CursoResponse.desde(buscar(id));
    }

    public CursoResponse crear(CursoRequest req, Long usuarioId) {
        validarNumerosUnicos(req.getLecciones());
        UsuarioRemoto autor = usuarios.obtener(usuarioId);
        if (!autor.rol().creaCursos()) {
            throw new AccesoDenegadoException("Solo un chef o un administrador puede crear cursos");
        }
        Curso curso = new Curso();
        copiarDatos(req, curso);
        curso.setAutorId(autor.id());
        if (curso.getChef() == null) {
            curso.setChef(autor.nombre());
        }
        copiarModulos(req, curso);
        req.getLecciones().forEach(lr -> curso.agregarLeccion(nuevaLeccion(lr)));
        return CursoResponse.desde(repo.save(curso));
    }

    /** Cambia solo el contenido: el autor se mantiene aunque edite un ADMIN. */
    public CursoResponse actualizar(Long id, CursoRequest req, Long usuarioId) {
        validarNumerosUnicos(req.getLecciones());
        Curso curso = buscar(id);
        exigirAutorOAdmin(curso, usuarioId, "editar");
        String chefActual = curso.getChef();
        copiarDatos(req, curso);
        if (curso.getChef() == null) {
            curso.setChef(chefActual);
        }
        copiarModulos(req, curso);

        Map<Integer, LeccionRequest> pedidas = req.getLecciones().stream()
                .collect(Collectors.toMap(LeccionRequest::getNumero, Function.identity()));
        curso.getLecciones().removeIf(l -> !pedidas.containsKey(l.getNumero()));
        Map<Integer, Leccion> actuales = curso.getLecciones().stream()
                .collect(Collectors.toMap(Leccion::getNumero, Function.identity()));
        for (LeccionRequest lr : req.getLecciones()) {
            Leccion existente = actuales.get(lr.getNumero());
            if (existente != null) {
                copiarLeccion(lr, existente);
            } else {
                curso.agregarLeccion(nuevaLeccion(lr));
            }
        }
        curso.getLecciones().sort((a, b) -> a.getNumero().compareTo(b.getNumero()));
        return CursoResponse.desde(repo.save(curso));
    }

    public void eliminar(Long id, Long usuarioId) {
        Curso curso = buscar(id);
        exigirAutorOAdmin(curso, usuarioId, "eliminar");
        if (inscripcionRepo.existsByCursoId(id)) {
            throw new ConflictoException("El curso con id " + id + " tiene inscripciones y no se puede eliminar");
        }
        repo.delete(curso);
    }

    // ---- Quiz (M25) ----

    /** Preguntas con la respuesta correcta, para el editor: solo el autor o un ADMIN. */
    public List<PreguntaEditorResponse> preguntasParaEditar(Long id, Long usuarioId) {
        Curso curso = buscar(id);
        exigirAutorOAdmin(curso, usuarioId, "editar");
        return curso.getPreguntas().stream().map(PreguntaEditorResponse::desde).toList();
    }

    /**
     * Reemplaza todo el quiz (numeradas 1..n en el orden recibido). No toca inscripciones ni certificados:
     * quien ya aprobó o terminó lo conserva; quien no, rinde el quiz nuevo.
     */
    public List<PreguntaEditorResponse> reemplazarPreguntas(Long id, PreguntasRequest req, Long usuarioId) {
        validarOpcionesDistintas(req.getPreguntas());
        Curso curso = buscar(id);
        exigirAutorOAdmin(curso, usuarioId, "editar");
        curso.getPreguntas().clear();
        // Hibernate inserta antes de borrar: sin este flush chocaría la clave única (curso_id, numero).
        repo.flush();
        for (int i = 0; i < req.getPreguntas().size(); i++) {
            PreguntaRequest pr = req.getPreguntas().get(i);
            Pregunta pregunta = new Pregunta();
            pregunta.setNumero(i + 1);
            pregunta.setEnunciado(pr.getEnunciado().trim());
            pregunta.setOpciones(pr.getOpciones().stream().map(String::trim).collect(Collectors.joining("\n")));
            pregunta.setRespuestaCorrecta(pr.getRespuestaCorrecta());
            curso.agregarPregunta(pregunta);
        }
        return repo.saveAndFlush(curso).getPreguntas().stream().map(PreguntaEditorResponse::desde).toList();
    }

    private void validarOpcionesDistintas(List<PreguntaRequest> preguntas) {
        for (int i = 0; i < preguntas.size(); i++) {
            List<String> opciones = preguntas.get(i).getOpciones().stream().map(o -> o.trim().toLowerCase()).toList();
            if (new HashSet<>(opciones).size() != opciones.size()) {
                throw new ValidacionException("La pregunta " + (i + 1) + " tiene opciones repetidas");
            }
        }
    }

    private void exigirAutorOAdmin(Curso curso, Long usuarioId, String accion) {
        UsuarioRemoto usuario = usuarios.obtener(usuarioId);
        boolean esAutor = curso.getAutorId() != null && curso.getAutorId().equals(usuario.id());
        if (!esAutor && usuario.rol() != Rol.ADMIN) {
            throw new AccesoDenegadoException(curso.getAutorId() == null
                    ? "Los cursos de Master Martini solo los puede " + accion + " un administrador"
                    : "Solo el autor o un administrador puede " + accion + " este curso");
        }
    }

    Curso buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Curso con id " + id + " no encontrado"));
    }

    private void copiarModulos(CursoRequest req, Curso curso) {
        if (req.getModulos() != null) {
            Set<Integer> vistos = new HashSet<>();
            for (ModuloDto m : req.getModulos()) {
                if (!vistos.add(m.getNumero())) {
                    throw new ValidacionException("Hay dos módulos con el número " + m.getNumero());
                }
            }
            curso.getModulos().clear();
            req.getModulos().forEach(m -> curso.getModulos().add(new Modulo(m.getNumero(), m.getTitulo().trim())));
        } else if (curso.getModulos().isEmpty()) {
            curso.getModulos().add(new Modulo(1, "Contenido del curso"));
        }
        Set<Integer> numerosModulo = curso.getModulos().stream().map(Modulo::getNumero).collect(Collectors.toSet());
        for (LeccionRequest lr : req.getLecciones()) {
            int modulo = lr.getModulo() == null ? 1 : lr.getModulo();
            if (!numerosModulo.contains(modulo)) {
                throw new ValidacionException("La lección " + lr.getNumero() + " apunta al módulo " + modulo + ", que no existe");
            }
        }
    }

    private void validarNumerosUnicos(List<LeccionRequest> lecciones) {
        Set<Integer> vistos = new HashSet<>();
        for (LeccionRequest lr : lecciones) {
            if (!vistos.add(lr.getNumero())) {
                throw new ValidacionException("Hay dos lecciones con el número " + lr.getNumero());
            }
        }
    }

    private void copiarDatos(CursoRequest req, Curso curso) {
        curso.setModuloNumero(req.getModuloNumero());
        curso.setTitulo(req.getTitulo().trim());
        curso.setEspecialidades(req.getEspecialidades().stream().distinct()
                .map(Especialidad::name).collect(Collectors.joining(",")));
        curso.setNivel(req.getNivel().trim());
        curso.setChef(req.getChef() == null || req.getChef().isBlank() ? null : req.getChef().trim());
        curso.setDuracion(req.getDuracion());
        curso.setInsumoClave(req.getInsumoClave());
        curso.setResumen(req.getResumen().trim());
        curso.setDescripcionDetallada(req.getDescripcionDetallada());
        curso.setImagen(req.getImagen());
        curso.setPrecio(req.getPrecio());
        curso.setPrecioOriginal(req.getPrecioOriginal());
        curso.setRating(req.getRating());
        curso.setReviewsCount(req.getReviewsCount());
        curso.setSiglasBadge(req.getSiglasBadge());
        curso.setColorBadge(req.getColorBadge());
        curso.setColorFondoCard(req.getColorFondoCard());
        curso.setDescuentoBadge(req.getDescuentoBadge());
    }

    private Leccion nuevaLeccion(LeccionRequest lr) {
        Leccion leccion = new Leccion();
        copiarLeccion(lr, leccion);
        return leccion;
    }

    private void copiarLeccion(LeccionRequest lr, Leccion leccion) {
        leccion.setNumero(lr.getNumero());
        leccion.setTitulo(lr.getTitulo().trim());
        leccion.setDuracionTexto(lr.getDuracionTexto());
        leccion.setContenido(lr.getContenido());
        leccion.setModulo(lr.getModulo() == null ? 1 : lr.getModulo());
        leccion.setVideo(lr.getVideo());
    }
}
