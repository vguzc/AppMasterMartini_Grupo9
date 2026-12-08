package mastermartini.recetas.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;

import mastermartini.recetas.cliente.UsuariosCliente;
import mastermartini.recetas.dto.RecetaRequest;
import mastermartini.recetas.dto.RecetaResponse;
import mastermartini.recetas.dto.UsuarioRemoto;
import mastermartini.recetas.exception.AccesoDenegadoException;
import mastermartini.recetas.exception.RecursoNoEncontradoException;
import mastermartini.recetas.model.Receta;
import mastermartini.recetas.model.Rol;
import mastermartini.recetas.repository.RecetaRepository;
import lombok.RequiredArgsConstructor;

/**
 * Permisos (M16): cualquier usuario registrado crea; CHEF y ADMIN publican recetas oficiales.
 * Editar y eliminar: el autor o un ADMIN. El rol se consulta a ms-usuarios en cada escritura.
 */
@Service
@RequiredArgsConstructor
public class RecetaService {

    private final RecetaRepository repo;
    private final UsuariosCliente usuarios;

    public List<RecetaResponse> listar(String categoria) {
        List<Receta> recetas = (categoria == null || categoria.isBlank())
                ? repo.findAllByOrderByFechaCreacionDescIdDesc()
                : repo.findByCategoriaIgnoreCaseOrderByFechaCreacionDescIdDesc(categoria.trim());
        return recetas.stream().map(RecetaResponse::desde).toList();
    }

    public RecetaResponse obtener(Long id) {
        return RecetaResponse.desde(buscar(id));
    }

    public RecetaResponse crear(RecetaRequest req, Long usuarioId) {
        UsuarioRemoto autor = usuarios.obtener(usuarioId);
        Receta receta = new Receta();
        copiarDatos(req, receta);
        receta.setAutorId(autor.id());
        receta.setAutorNombre(autor.nombre());
        receta.setOficial(autor.rol().publicaOficial());
        LocalDateTime ahora = ahora();
        receta.setFechaCreacion(ahora);
        receta.setFechaActualizacion(ahora);
        return RecetaResponse.desde(repo.save(receta));
    }

    /** Cambia solo el contenido: autor y oficial se mantienen aunque edite un ADMIN. */
    public RecetaResponse actualizar(Long id, RecetaRequest req, Long usuarioId) {
        Receta receta = buscar(id);
        exigirAutorOAdmin(receta, usuarioId, "editar");
        copiarDatos(req, receta);
        receta.setFechaActualizacion(ahora());
        return RecetaResponse.desde(repo.save(receta));
    }

    public void eliminar(Long id, Long usuarioId) {
        Receta receta = buscar(id);
        exigirAutorOAdmin(receta, usuarioId, "eliminar");
        repo.delete(receta);
    }

    private void exigirAutorOAdmin(Receta receta, Long usuarioId, String accion) {
        UsuarioRemoto usuario = usuarios.obtener(usuarioId);
        boolean esAutor = usuario.id().equals(receta.getAutorId());
        if (!esAutor && usuario.rol() != Rol.ADMIN) {
            throw new AccesoDenegadoException("Solo el autor o un administrador puede " + accion + " esta receta");
        }
    }

    private Receta buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Receta con id " + id + " no encontrada"));
    }

    private void copiarDatos(RecetaRequest req, Receta receta) {
        receta.setTitulo(req.getTitulo().trim());
        receta.setDescripcion(req.getDescripcion());
        receta.setCategoria(req.getCategoria().trim());
        receta.setPorciones(req.getPorciones());
        receta.setTiempoMinutos(req.getTiempoMinutos());
        receta.setDificultad(req.getDificultad());
        receta.setIngredientes(req.getIngredientes());
        receta.setPasos(req.getPasos());
        receta.setProductos(unirProductos(req.getProductos()));
        // imagen y video ya vienen validados (RecetaRequest): recurso del APK o /media/...
        receta.setImagen(req.getImagen());
        receta.setVideo(req.getVideo());
    }

    /** ["ariba-choc","decor-up"] → "ariba-choc,decor-up" (sin repetidos); null si no hay. */
    static String unirProductos(List<String> productos) {
        if (productos == null) {
            return null;
        }
        List<String> limpios = productos.stream().map(String::trim).filter(p -> !p.isEmpty()).distinct().toList();
        return limpios.isEmpty() ? null : String.join(",", limpios);
    }

    private LocalDateTime ahora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
