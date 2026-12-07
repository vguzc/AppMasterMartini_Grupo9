package mastermartini.cursos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mastermartini.cursos.DatosPrueba;
import mastermartini.cursos.cliente.UsuariosCliente;
import mastermartini.cursos.dto.CursoRequest;
import mastermartini.cursos.dto.CursoResponse;
import mastermartini.cursos.dto.LeccionRequest;
import mastermartini.cursos.dto.ModuloDto;
import mastermartini.cursos.dto.UsuarioRemoto;
import mastermartini.cursos.exception.AccesoDenegadoException;
import mastermartini.cursos.exception.ConflictoException;
import mastermartini.cursos.exception.RecursoNoEncontradoException;
import mastermartini.cursos.exception.ServicioNoDisponibleException;
import mastermartini.cursos.exception.ValidacionException;
import mastermartini.cursos.model.Curso;
import mastermartini.cursos.model.Especialidad;
import mastermartini.cursos.model.Rol;
import mastermartini.cursos.repository.CursoRepository;
import mastermartini.cursos.repository.InscripcionRepository;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

    @Mock
    private CursoRepository repo;

    @Mock
    private InscripcionRepository inscripcionRepo;

    @Mock
    private UsuariosCliente usuarios;

    @InjectMocks
    private CursoService service;

    private static final Long CHEF_ID = 2L;
    private static final Long OTRO_CHEF_ID = 5L;
    private static final Long CLIENTE_ID = 3L;
    private static final Long ADMIN_ID = 4L;

    private void usuario(Long id, String nombre, Rol rol) {
        when(usuarios.obtener(id)).thenReturn(new UsuarioRemoto(id, nombre, rol));
    }

    private void comoChef() {
        usuario(CHEF_ID, "Ana Pérez", Rol.CHEF);
    }

    /** Curso de ejemplo creado por el chef CHEF_ID. */
    private Curso cursoDelChef() {
        Curso c = DatosPrueba.curso();
        c.setAutorId(CHEF_ID);
        return c;
    }

    @Test
    void listarDevuelveCursosConLecciones() {
        when(repo.findAllByOrderByModuloNumeroAscIdAsc()).thenReturn(List.of(DatosPrueba.curso()));

        List<CursoResponse> resultado = service.listar();

        assertThat(resultado).hasSize(1);
        CursoResponse c = resultado.get(0);
        assertThat(c.getEspecialidades()).containsExactly("CHOCOLATERIA", "PASTELERIA_VITRINA");
        assertThat(c.getLeccionesCount()).isEqualTo(3);
        assertThat(c.isEsGratuito()).isTrue();
    }

    @Test
    void obtenerExistente() {
        when(repo.findById(1L)).thenReturn(Optional.of(DatosPrueba.curso()));

        CursoResponse c = service.obtener(1L);

        assertThat(c.getTitulo()).isEqualTo("Bombonería de Autor");
        assertThat(c.getLecciones()).extracting("id").containsExactly(101L, 102L, 103L);
    }

    @Test
    void obtenerInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(9L))
                .isInstanceOf(RecursoNoEncontradoException.class)
                .hasMessage("Curso con id 9 no encontrado");
    }

    @Test
    void crearGuardaCursoYLecciones() {
        comoChef();
        when(repo.save(any(Curso.class))).thenAnswer(inv -> {
            Curso c = inv.getArgument(0);
            c.setId(8L);
            return c;
        });

        CursoResponse c = service.crear(DatosPrueba.cursoRequest(), CHEF_ID);

        assertThat(c.getId()).isEqualTo(8L);
        assertThat(c.getEspecialidades()).containsExactly("PASTELERIA_VITRINA");
        assertThat(c.isEsGratuito()).isFalse();
        assertThat(c.getLecciones()).extracting("titulo").containsExactly("Temperatura óptima", "Batido y volumen");
    }

    @Test
    void crearSinModulosUsaUnModuloPorDefecto() {
        comoChef();
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        CursoResponse c = service.crear(DatosPrueba.cursoRequest(), CHEF_ID);

        assertThat(c.getModulos()).extracting(ModuloDto::getNumero).containsExactly(1);
        assertThat(c.getLecciones()).allSatisfy(l -> assertThat(l.getModulo()).isEqualTo(1));
    }

    @Test
    void crearConModulosYLeccionesRepartidas() {
        comoChef();
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));
        CursoRequest req = DatosPrueba.cursoRequest();
        req.setModulos(List.of(new ModuloDto(1, "Base"), new ModuloDto(2, "Decoración")));
        req.getLecciones().get(1).setModulo(2);
        req.getLecciones().get(1).setVideo("video_demo");

        CursoResponse c = service.crear(req, CHEF_ID);

        assertThat(c.getModulos()).extracting(ModuloDto::getTitulo).containsExactly("Base", "Decoración");
        assertThat(c.getLecciones().get(1).getModulo()).isEqualTo(2);
        assertThat(c.getLecciones().get(1).getVideo()).isEqualTo("video_demo");
    }

    @Test
    void leccionEnModuloInexistenteLanza400() {
        comoChef();
        CursoRequest req = DatosPrueba.cursoRequest();
        req.getLecciones().get(0).setModulo(3);

        assertThatThrownBy(() -> service.crear(req, CHEF_ID))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("La lección 1 apunta al módulo 3, que no existe");
        verify(repo, never()).save(any());
    }

    @Test
    void modulosRepetidosLanza400() {
        comoChef();
        CursoRequest req = DatosPrueba.cursoRequest();
        req.setModulos(List.of(new ModuloDto(1, "A"), new ModuloDto(1, "B")));

        assertThatThrownBy(() -> service.crear(req, CHEF_ID))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("Hay dos módulos con el número 1");
    }

    @Test
    void actualizarSinModulosConservaLosActualesYElQuiz() {
        comoChef();
        Curso existente = cursoDelChef();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        CursoResponse c = service.actualizar(1L, DatosPrueba.cursoRequest(), CHEF_ID);

        assertThat(c.getModulos()).hasSize(2);
        assertThat(c.getPreguntas()).hasSize(5);
    }

    @Test
    void crearConNumerosDeLeccionRepetidosLanza400() {
        CursoRequest req = DatosPrueba.cursoRequest();
        req.getLecciones().get(1).setNumero(1);

        assertThatThrownBy(() -> service.crear(req, CHEF_ID))
                .isInstanceOf(ValidacionException.class)
                .hasMessage("Hay dos lecciones con el número 1");
        verify(repo, never()).save(any());
    }

    @Test
    void actualizarSincronizaLeccionesPorNumero() {
        comoChef();
        Curso existente = cursoDelChef();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        CursoRequest req = DatosPrueba.cursoRequest();
        req.setEspecialidades(List.of(Especialidad.CHOCOLATERIA, Especialidad.CHOCOLATERIA));
        req.setLecciones(List.of(
                LeccionRequest.builder().numero(4).titulo("Nueva").build(),
                LeccionRequest.builder().numero(1).titulo("Editada").build()));

        CursoResponse c = service.actualizar(1L, req, CHEF_ID);

        assertThat(c.getTitulo()).isEqualTo("Entremets con Decor Up");
        assertThat(c.getEspecialidades()).containsExactly("CHOCOLATERIA");
        assertThat(c.getLecciones()).extracting("numero").containsExactly(1, 4);
        assertThat(c.getLecciones().get(0).getId()).isEqualTo(101L);
        assertThat(c.getLecciones().get(0).getTitulo()).isEqualTo("Editada");
        assertThat(c.getLecciones().get(1).getId()).isNull();
    }

    @Test
    void actualizarInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(9L, DatosPrueba.cursoRequest(), CHEF_ID))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).save(any());
        verifyNoInteractions(usuarios);
    }

    @Test
    void eliminarPropioSinInscripciones() {
        comoChef();
        Curso existente = cursoDelChef();
        when(repo.findById(1L)).thenReturn(Optional.of(existente));
        when(inscripcionRepo.existsByCursoId(1L)).thenReturn(false);

        service.eliminar(1L, CHEF_ID);

        verify(repo).delete(existente);
    }

    @Test
    void eliminarConInscripcionesLanza409() {
        comoChef();
        when(repo.findById(1L)).thenReturn(Optional.of(cursoDelChef()));
        when(inscripcionRepo.existsByCursoId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.eliminar(1L, CHEF_ID))
                .isInstanceOf(ConflictoException.class);
        verify(repo, never()).delete(any());
    }

    @Test
    void eliminarInexistenteLanza404() {
        when(repo.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(9L, CHEF_ID))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(repo, never()).delete(any());
        verifyNoInteractions(usuarios);
    }

    // ---- Permisos (M17) ----

    @Test
    void crearComoChefFijaElAutor() {
        comoChef();
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        CursoResponse c = service.crear(DatosPrueba.cursoRequest(), CHEF_ID);

        assertThat(c.getAutorId()).isEqualTo(CHEF_ID);
        assertThat(c.getChef()).isEqualTo("Chef Sofía Lombardi");
    }

    @Test
    void crearComoAdminSePermite() {
        usuario(ADMIN_ID, "Admin Martini", Rol.ADMIN);
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.crear(DatosPrueba.cursoRequest(), ADMIN_ID).getAutorId()).isEqualTo(ADMIN_ID);
    }

    @Test
    void crearSinChefUsaElNombreDelAutor() {
        comoChef();
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));
        CursoRequest req = DatosPrueba.cursoRequest();
        req.setChef("  ");

        assertThat(service.crear(req, CHEF_ID).getChef()).isEqualTo("Ana Pérez");
    }

    @Test
    void crearComoClienteLanza403() {
        usuario(CLIENTE_ID, "Demo Martini", Rol.CLIENTE);

        assertThatThrownBy(() -> service.crear(DatosPrueba.cursoRequest(), CLIENTE_ID))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessage("Solo un chef o un administrador puede crear cursos");
        verify(repo, never()).save(any());
    }

    @Test
    void crearConUsuarioInexistenteLanza403() {
        when(usuarios.obtener(99L)).thenThrow(new AccesoDenegadoException("El usuario 99 no existe"));

        assertThatThrownBy(() -> service.crear(DatosPrueba.cursoRequest(), 99L))
                .isInstanceOf(AccesoDenegadoException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void crearConMsUsuariosCaidoLanza503() {
        when(usuarios.obtener(CHEF_ID)).thenThrow(new ServicioNoDisponibleException("caído", null));

        assertThatThrownBy(() -> service.crear(DatosPrueba.cursoRequest(), CHEF_ID))
                .isInstanceOf(ServicioNoDisponibleException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void editarSinChefConservaElActualYElAutor() {
        comoChef();
        when(repo.findById(1L)).thenReturn(Optional.of(cursoDelChef()));
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));
        CursoRequest req = DatosPrueba.cursoRequest();
        req.setChef(null);

        CursoResponse c = service.actualizar(1L, req, CHEF_ID);

        assertThat(c.getChef()).isEqualTo("Chef Matteo Rossi");
        assertThat(c.getAutorId()).isEqualTo(CHEF_ID);
    }

    @Test
    void editarAjenoComoChefLanza403() {
        usuario(OTRO_CHEF_ID, "Otro Chef", Rol.CHEF);
        when(repo.findById(1L)).thenReturn(Optional.of(cursoDelChef()));

        assertThatThrownBy(() -> service.actualizar(1L, DatosPrueba.cursoRequest(), OTRO_CHEF_ID))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessage("Solo el autor o un administrador puede editar este curso");
        verify(repo, never()).save(any());
    }

    @Test
    void editarAjenoComoAdminConservaElAutor() {
        usuario(ADMIN_ID, "Admin Martini", Rol.ADMIN);
        when(repo.findById(1L)).thenReturn(Optional.of(cursoDelChef()));
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        CursoResponse c = service.actualizar(1L, DatosPrueba.cursoRequest(), ADMIN_ID);

        assertThat(c.getAutorId()).isEqualTo(CHEF_ID);
    }

    @Test
    void editarSemillaComoChefLanza403() {
        comoChef();
        when(repo.findById(1L)).thenReturn(Optional.of(DatosPrueba.curso()));

        assertThatThrownBy(() -> service.actualizar(1L, DatosPrueba.cursoRequest(), CHEF_ID))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessage("Los cursos de Master Martini solo los puede editar un administrador");
    }

    @Test
    void editarSemillaComoAdminSePermite() {
        usuario(ADMIN_ID, "Admin Martini", Rol.ADMIN);
        when(repo.findById(1L)).thenReturn(Optional.of(DatosPrueba.curso()));
        when(repo.save(any(Curso.class))).thenAnswer(inv -> inv.getArgument(0));

        CursoResponse c = service.actualizar(1L, DatosPrueba.cursoRequest(), ADMIN_ID);

        assertThat(c.getAutorId()).isNull();
    }

    @Test
    void editarComoClienteAutorDeNadaLanza403() {
        usuario(CLIENTE_ID, "Demo Martini", Rol.CLIENTE);
        when(repo.findById(1L)).thenReturn(Optional.of(cursoDelChef()));

        assertThatThrownBy(() -> service.actualizar(1L, DatosPrueba.cursoRequest(), CLIENTE_ID))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void eliminarAjenoComoChefLanza403() {
        usuario(OTRO_CHEF_ID, "Otro Chef", Rol.CHEF);
        when(repo.findById(1L)).thenReturn(Optional.of(cursoDelChef()));

        assertThatThrownBy(() -> service.eliminar(1L, OTRO_CHEF_ID))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessage("Solo el autor o un administrador puede eliminar este curso");
        verify(repo, never()).delete(any());
        verifyNoInteractions(inscripcionRepo);
    }

    @Test
    void eliminarSemillaComoAdminSePermite() {
        usuario(ADMIN_ID, "Admin Martini", Rol.ADMIN);
        Curso semilla = DatosPrueba.curso();
        when(repo.findById(1L)).thenReturn(Optional.of(semilla));
        when(inscripcionRepo.existsByCursoId(1L)).thenReturn(false);

        service.eliminar(1L, ADMIN_ID);

        verify(repo).delete(semilla);
    }

    @Test
    void eliminarConMsUsuariosCaidoLanza503() {
        when(repo.findById(1L)).thenReturn(Optional.of(cursoDelChef()));
        when(usuarios.obtener(CHEF_ID)).thenThrow(new ServicioNoDisponibleException("caído", null));

        assertThatThrownBy(() -> service.eliminar(1L, CHEF_ID))
                .isInstanceOf(ServicioNoDisponibleException.class);
        verify(repo, never()).delete(any());
    }
}
