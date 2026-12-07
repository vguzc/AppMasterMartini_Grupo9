package mastermartini.usuarios.service;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import mastermartini.usuarios.dto.CambioRolRequest;
import mastermartini.usuarios.dto.LoginRequest;
import mastermartini.usuarios.dto.UsuarioRequest;
import mastermartini.usuarios.dto.UsuarioResponse;
import mastermartini.usuarios.exception.AccesoDenegadoException;
import mastermartini.usuarios.exception.ConflictoException;
import mastermartini.usuarios.exception.CredencialesInvalidasException;
import mastermartini.usuarios.exception.RecursoNoEncontradoException;
import mastermartini.usuarios.exception.ValidacionException;
import mastermartini.usuarios.model.Rol;
import mastermartini.usuarios.model.Usuario;
import mastermartini.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::desde).toList();
    }

    public List<UsuarioResponse> listarPorTipoNegocio(String tipoNegocio) {
        return repo.findByTipoNegocioIgnoreCase(tipoNegocio.trim()).stream().map(UsuarioResponse::desde).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.desde(buscar(id));
    }

    public UsuarioResponse crear(UsuarioRequest req) {
        if (estaVacio(req.getClave())) {
            throw new ValidacionException("clave", "La clave es obligatoria");
        }

        String correo = req.getCorreo().trim();
        if (repo.existsByCorreoIgnoreCase(correo)) {
            throw new ConflictoException("El correo " + correo + " ya está registrado");
        }

        String handle;
        if (estaVacio(req.getHandle())) {
            handle = generarHandle(req.getNombre());
        } else {
            handle = normalizarHandle(req.getHandle());
            if (repo.existsByHandleIgnoreCase(handle)) {
                throw new ConflictoException("El handle " + handle + " ya está en uso");
            }
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(req.getNombre().trim());
        usuario.setTelefono(req.getTelefono());
        usuario.setRut(req.getRut());
        usuario.setTipoNegocio(req.getTipoNegocio());
        usuario.setTamanoNegocio(req.getTamanoNegocio());
        usuario.setIntereses(req.getIntereses());
        usuario.setRegion(req.getRegion());
        usuario.setComuna(req.getComuna());
        usuario.setDireccion(req.getDireccion());
        usuario.setCorreo(correo);
        usuario.setHandle(handle);
        usuario.setClave(passwordEncoder.encode(req.getClave()));
        usuario.setFechaRegistro(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
        usuario.setRol(Rol.CLIENTE);
        return UsuarioResponse.desde(repo.save(usuario));
    }

    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario usuario = buscar(id);

        String correo = req.getCorreo().trim();
        if (repo.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new ConflictoException("El correo " + correo + " ya está registrado");
        }

        if (!estaVacio(req.getHandle())) {
            String handle = normalizarHandle(req.getHandle());
            if (repo.existsByHandleIgnoreCaseAndIdNot(handle, id)) {
                throw new ConflictoException("El handle " + handle + " ya está en uso");
            }
            usuario.setHandle(handle);
        }

        usuario.setNombre(req.getNombre().trim());
        usuario.setCorreo(correo);

        if (req.getTelefono() != null) usuario.setTelefono(req.getTelefono());
        if (req.getRut() != null) usuario.setRut(req.getRut());
        if (req.getTipoNegocio() != null) usuario.setTipoNegocio(req.getTipoNegocio());
        if (req.getTamanoNegocio() != null) usuario.setTamanoNegocio(req.getTamanoNegocio());
        if (req.getIntereses() != null) usuario.setIntereses(req.getIntereses());
        if (req.getRegion() != null) usuario.setRegion(req.getRegion());
        if (req.getComuna() != null) usuario.setComuna(req.getComuna());
        if (req.getDireccion() != null) usuario.setDireccion(req.getDireccion());

        if (!estaVacio(req.getClave())) {
            usuario.setClave(passwordEncoder.encode(req.getClave()));
        }
        return UsuarioResponse.desde(repo.save(usuario));
    }

    public void eliminar(Long id) {
        Usuario usuario = buscar(id);
        repo.delete(usuario);
    }

    public UsuarioResponse login(LoginRequest req) {
        Usuario usuario = repo.findByCorreoIgnoreCase(req.getCorreo().trim())
                .orElseThrow(CredencialesInvalidasException::new);
        if (!passwordEncoder.matches(req.getClave(), usuario.getClave())) {
            throw new CredencialesInvalidasException();
        }
        return UsuarioResponse.desde(usuario);
    }

    public UsuarioResponse cambiarRol(Long id, Long solicitanteId, CambioRolRequest req) {
        boolean esAdmin = repo.findById(solicitanteId)
                .map(u -> u.getRol() == Rol.ADMIN)
                .orElse(false);
        if (!esAdmin) {
            throw new AccesoDenegadoException("Solo un administrador puede cambiar roles");
        }

        Usuario usuario = buscar(id);
        if (id.equals(solicitanteId)) {
            throw new ConflictoException("Un administrador no puede cambiar su propio rol");
        }

        usuario.setRol(req.getRol());
        return UsuarioResponse.desde(repo.save(usuario));
    }

    private Usuario buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario con id " + id + " no encontrado"));
    }

    private String normalizarHandle(String handle) {
        String limpio = handle.trim();
        return limpio.startsWith("@") ? limpio : "@" + limpio;
    }

    private String generarHandle(String nombre) {
        String base = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]", "");
        if (base.isEmpty()) {
            base = "usuario";
        }
        if (base.length() > 50) {
            base = base.substring(0, 50);
        }
        String handle = "@" + base;
        int numero = 2;
        while (repo.existsByHandleIgnoreCase(handle)) {
            handle = "@" + base + numero;
            numero++;
        }
        return handle;
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
