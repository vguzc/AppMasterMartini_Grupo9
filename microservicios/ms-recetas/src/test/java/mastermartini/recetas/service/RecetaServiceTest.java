package mastermartini.recetas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mastermartini.recetas.cliente.UsuariosCliente;
import mastermartini.recetas.dto.RecetaRequest;
import mastermartini.recetas.dto.RecetaResponse;
import mastermartini.recetas.dto.UsuarioRemoto;
import mastermartini.recetas.exception.AccesoDenegadoException;
import mastermartini.recetas.exception.RecursoNoEncontradoException;
import mastermartini.recetas.exception.ServicioNoDisponibleException;
import mastermartini.recetas.model.Receta;
import mastermartini.recetas.model.Rol;
import mastermartini.recetas.repository.RecetaRepository;

@ExtendWith(MockitoExtension.class)
class RecetaServiceTest {

    private static final UsuarioRemoto ANA_CHEF = new UsuarioRemoto(1L, "Ana Pérez", Rol.CHEF);
    private static final UsuarioRemoto DEMO_CLIENTE = new UsuarioRemoto(3L, "Demo Martini", Rol.CLIENTE);
    private static final UsuarioRemoto ADMIN = new UsuarioRemoto(4L, "Admin Martini", Rol.ADMIN);
    private static final UsuarioRemoto OTRO_CHEF = new UsuarioRemoto(5L, "Otro Chef", Rol.CHEF);

    @Mock
    private RecetaRepository repo;

    @Mock
    private UsuariosCliente usuarios;

    @InjectMocks
    private RecetaService service;

    /** Receta oficial de Ana (id de autor 1). */
    private Receta recetaEjemplo() {
        LocalDateTime fecha = LocalDateTime.of(2026, 11, 20, 10, 0);
        return new Receta(1L, "Gelato de pistacho", "Cremoso", "Gelato", 10, 60, "Media",
                "Leche\nPistacho", "Mezclar\nMantecar", "orasi-barista", "receta_gelato", null,
                "Ana Pérez", 1L, true, false, fecha, fecha);
    }

    private RecetaRequest requestEjemplo() {
        return RecetaRequest.builder()
                .titulo("Bombones de frambuesa").categoria("Chocolatería")
                .porciones(30).tiempoMinutos(120).dificultad("Avanzada")
                .ingredientes("Chocolate\nFrambuesa").pasos("Templar\nRellenar")
                .productos(List.of("ariba-choc"))
                .imagen("/media/1b2c3d.jpg")
                .video("/media/9f8e7d.mp4")
                .build();
    }

    private void guardarDevuelveLoMismo() {
        when(repo.save(any(Receta.class))).thenAnswer(inv -> {
            Receta r = inv.getArgument(0);
            if (r.getId() == null) {
                r.setId(10L);
            }
            return r;
        });
    }

    @Test
    void listarSinCategoriaDevuelveTodas() {
        when(repo.findAllByOrderByFechaCreacionDescIdDesc()).thenReturn(List.of(recetaEjemplo()));

        List<RecetaResponse> resultado = service.listar(null);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getTitulo()).isEqualTo("Gelato de pistacho");
        assertThat(resultado.get(0).isOficial()).isTrue();
        assertThat(resultado.get(0).getAutorId()).isEqualTo(1L);
        verifyNoInteractions(usuarios);
    }

    @Test
    void listarConCategoriaFiltra() {
        when(repo.findByCategoriaIgnoreCaseOrderByFechaCreacionDescIdDesc("gelato"))
                .thenReturn(List.of(recetaEjemplo()));

        List<RecetaResponse> resultado = service.listar("gelato");

        assertThat(resultado).extracting(RecetaResponse::getCategoria).containsExactly("Gelato");
    }

    @Test
    void obtenerExistente() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));

        RecetaResponse r = service.obtener(1L);

        assertThat(r.getId()).isEqualTo(1L);
        assertThat(r.getProductos()).containsExactly("orasi-barista");
        assertThat(r.getImagen()).isEqualTo("receta_gelato");
        assertThat(r.getVideo()).isNull();
        assertThat(r.isRecetaDelDia()).isFalse();
    }

    @Test
    void obtenerInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(9L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Receta con id 9 no encontrada");
    }

    // --- Crear ---

    @Test
    void crearComoClienteQuedaDeLaComunidad() {
        when(usuarios.obtener(3L)).thenReturn(DEMO_CLIENTE);
        guardarDevuelveLoMismo();

        RecetaResponse r = service.crear(requestEjemplo(), 3L);

        assertThat(r.getId()).isEqualTo(10L);
        assertThat(r.isOficial()).isFalse();
        assertThat(r.getAutorId()).isEqualTo(3L);
        assertThat(r.getAutorNombre()).isEqualTo("Demo Martini");
        assertThat(r.getFechaCreacion()).isNotNull();
        assertThat(r.getFechaActualizacion()).isEqualTo(r.getFechaCreacion());
    }

    @Test
    void crearComoChefQuedaOficial() {
        when(usuarios.obtener(1L)).thenReturn(ANA_CHEF);
        guardarDevuelveLoMismo();

        RecetaResponse r = service.crear(requestEjemplo(), 1L);

        assertThat(r.isOficial()).isTrue();
        assertThat(r.getAutorId()).isEqualTo(1L);
        assertThat(r.getAutorNombre()).isEqualTo("Ana Pérez");
    }

    @Test
    void editarCambiaFotoYVideoYConservaRecetaDelDia() {
        Receta delDia = recetaEjemplo();
        delDia.setRecetaDelDia(true);
        when(repo.findById(1L)).thenReturn(Optional.of(delDia));
        when(usuarios.obtener(4L)).thenReturn(ADMIN);
        guardarDevuelveLoMismo();
        RecetaRequest req = requestEjemplo();
        req.setVideo(null);

        RecetaResponse r = service.actualizar(1L, req, 4L);

        assertThat(r.getImagen()).isEqualTo("/media/1b2c3d.jpg");
        assertThat(r.getVideo()).isNull();
        assertThat(r.getProductos()).containsExactly("ariba-choc");
        assertThat(r.isRecetaDelDia()).isTrue();
    }

    @Test
    void crearComoAdminQuedaOficial() {
        when(usuarios.obtener(4L)).thenReturn(ADMIN);
        guardarDevuelveLoMismo();

        assertThat(service.crear(requestEjemplo(), 4L).isOficial()).isTrue();
    }

    @Test
    void crearConUsuarioInexistenteLanza403YNoGuarda() {
        when(usuarios.obtener(99L)).thenThrow(new AccesoDenegadoException("El usuario 99 no existe"));

        assertThatThrownBy(() -> service.crear(requestEjemplo(), 99L))
                .isInstanceOf(AccesoDenegadoException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void crearConMsUsuariosCaidoLanza503YNoGuarda() {
        when(usuarios.obtener(3L)).thenThrow(new ServicioNoDisponibleException("ms-usuarios caído", null));

        assertThatThrownBy(() -> service.crear(requestEjemplo(), 3L))
                .isInstanceOf(ServicioNoDisponibleException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void crearGuardaProductosImagenYVideo() {
        when(usuarios.obtener(3L)).thenReturn(DEMO_CLIENTE);
        guardarDevuelveLoMismo();
        RecetaRequest req = requestEjemplo();
        req.setProductos(List.of("ariba-choc", " decor-up ", "ariba-choc"));

        RecetaResponse r = service.crear(req, 3L);

        ArgumentCaptor<Receta> guardada = ArgumentCaptor.forClass(Receta.class);
        verify(repo).save(guardada.capture());
        assertThat(guardada.getValue().getProductos()).isEqualTo("ariba-choc,decor-up");
        assertThat(guardada.getValue().getImagen()).isEqualTo("/media/1b2c3d.jpg");
        assertThat(guardada.getValue().getVideo()).isEqualTo("/media/9f8e7d.mp4");
        assertThat(guardada.getValue().isRecetaDelDia()).isFalse();
        assertThat(r.getProductos()).containsExactly("ariba-choc", "decor-up");
        assertThat(r.getImagen()).isEqualTo("/media/1b2c3d.jpg");
        assertThat(r.getVideo()).isEqualTo("/media/9f8e7d.mp4");
    }

    @Test
    void crearSinProductosNiArchivosGuardaNulosYRespondeListaVacia() {
        when(usuarios.obtener(3L)).thenReturn(DEMO_CLIENTE);
        guardarDevuelveLoMismo();
        RecetaRequest req = requestEjemplo();
        req.setProductos(List.of());
        req.setImagen(null);
        req.setVideo(null);

        RecetaResponse r = service.crear(req, 3L);

        assertThat(r.getProductos()).isEmpty();
        assertThat(r.getImagen()).isNull();
        assertThat(r.getVideo()).isNull();
    }

    @Test
    void unirProductosNuloDevuelveNulo() {
        assertThat(RecetaService.unirProductos(null)).isNull();
        assertThat(RecetaService.unirProductos(List.of(" ", ""))).isNull();
    }

    // --- Editar ---

    @Test
    void autorEditaSuRecetaYSeMantienenAutorYOficial() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));
        when(usuarios.obtener(1L)).thenReturn(ANA_CHEF);
        guardarDevuelveLoMismo();

        RecetaResponse r = service.actualizar(1L, requestEjemplo(), 1L);

        assertThat(r.getTitulo()).isEqualTo("Bombones de frambuesa");
        assertThat(r.getAutorId()).isEqualTo(1L);
        assertThat(r.isOficial()).isTrue();
        assertThat(r.getFechaCreacion()).isEqualTo(LocalDateTime.of(2026, 11, 20, 10, 0));
        assertThat(r.getFechaActualizacion()).isAfter(r.getFechaCreacion());
    }

    @Test
    void adminEditaRecetaAjenaSinCambiarElAutor() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));
        when(usuarios.obtener(4L)).thenReturn(ADMIN);
        guardarDevuelveLoMismo();

        RecetaResponse r = service.actualizar(1L, requestEjemplo(), 4L);

        assertThat(r.getAutorId()).isEqualTo(1L);
        assertThat(r.getAutorNombre()).isEqualTo("Ana Pérez");
    }

    @Test
    void clienteNoEditaRecetaAjena() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));
        when(usuarios.obtener(3L)).thenReturn(DEMO_CLIENTE);

        assertThatThrownBy(() -> service.actualizar(1L, requestEjemplo(), 3L))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessage("Solo el autor o un administrador puede editar esta receta");
        verify(repo, never()).save(any());
    }

    @Test
    void chefNoEditaRecetaAjena() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));
        when(usuarios.obtener(5L)).thenReturn(OTRO_CHEF);

        assertThatThrownBy(() -> service.actualizar(1L, requestEjemplo(), 5L))
                .isInstanceOf(AccesoDenegadoException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void actualizarInexistenteLanza404SinConsultarUsuarios() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(9L, requestEjemplo(), 1L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).save(any());
        verifyNoInteractions(usuarios);
    }

    // --- Eliminar ---

    @Test
    void autorEliminaSuReceta() {
        Receta existente = recetaEjemplo();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarios.obtener(1L)).thenReturn(ANA_CHEF);

        service.eliminar(1L, 1L);

        verify(repo).delete(existente);
    }

    @Test
    void adminEliminaRecetaOficialAjena() {
        Receta existente = recetaEjemplo();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(usuarios.obtener(4L)).thenReturn(ADMIN);

        service.eliminar(1L, 4L);

        verify(repo).delete(existente);
    }

    @Test
    void clienteNoEliminaRecetaAjena() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));
        when(usuarios.obtener(3L)).thenReturn(DEMO_CLIENTE);

        assertThatThrownBy(() -> service.eliminar(1L, 3L))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessage("Solo el autor o un administrador puede eliminar esta receta");
        verify(repo, never()).delete(any());
    }

    @Test
    void chefNoEliminaRecetaAjena() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));
        when(usuarios.obtener(5L)).thenReturn(OTRO_CHEF);

        assertThatThrownBy(() -> service.eliminar(1L, 5L))
                .isInstanceOf(AccesoDenegadoException.class);
        verify(repo, never()).delete(any());
    }

    @Test
    void eliminarConUsuarioInexistenteLanza403() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));
        when(usuarios.obtener(99L)).thenThrow(new AccesoDenegadoException("El usuario 99 no existe"));

        assertThatThrownBy(() -> service.eliminar(1L, 99L))
                .isInstanceOf(AccesoDenegadoException.class);
        verify(repo, never()).delete(any());
    }

    @Test
    void eliminarConMsUsuariosCaidoLanza503() {
        when(repo.findById(1L)).thenReturn(Optional.of(recetaEjemplo()));
        when(usuarios.obtener(4L)).thenThrow(new ServicioNoDisponibleException("ms-usuarios caído", null));

        assertThatThrownBy(() -> service.eliminar(1L, 4L))
                .isInstanceOf(ServicioNoDisponibleException.class);
        verify(repo, never()).delete(any());
    }

    @Test
    void eliminarInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(9L, 4L))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).delete(any());
    }
}
