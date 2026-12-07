package mastermartini.usuarios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import mastermartini.usuarios.dto.CambioRolRequest;
import mastermartini.usuarios.dto.LoginRequest;
import mastermartini.usuarios.dto.RestablecerClaveRequest;
import mastermartini.usuarios.dto.UsuarioRequest;
import mastermartini.usuarios.dto.UsuarioResponse;
import mastermartini.usuarios.exception.AccesoDenegadoException;
import mastermartini.usuarios.exception.CredencialesInvalidasException;
import mastermartini.usuarios.exception.ValidacionException;
import mastermartini.usuarios.model.CodigoRecuperacion;
import mastermartini.usuarios.model.Rol;
import mastermartini.usuarios.repository.CodigoRecuperacionRepository;
import mastermartini.usuarios.service.RecuperacionClaveService;
import mastermartini.usuarios.service.UsuarioService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:usuarios_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.show-sql=false"
})
class UsuariosIntegracionTest {

    @Autowired
    private UsuarioService service;

    @Autowired
    private RecuperacionClaveService recuperacion;

    @Autowired
    private CodigoRecuperacionRepository codigos;

    @Test
    void usuariosSemillaTienenUnRolCadaUno() {
        assertThat(login("demo@mastermartini.cl", "Martini123").getRol()).isEqualTo(Rol.CLIENTE);
        assertThat(login("pedro.soto@panaderiasoto.cl", "Panadero2026").getRol()).isEqualTo(Rol.CLIENTE);
        assertThat(login("ana.perez@pasteleriadulce.cl", "Chefana2026").getRol()).isEqualTo(Rol.CHEF);
        assertThat(login("admin@mastermartini.cl", "Admin2026").getRol()).isEqualTo(Rol.ADMIN);
    }

    @Test
    void registroGuardaLaDireccionYUsuariosSemillaQuedanSinElla() {
        UsuarioResponse nuevo = service.crear(UsuarioRequest.builder()
                .nombre("Tomás Rojas").correo("tomas.direccion@correo.cl").clave("Helado2026")
                .region("Región de Los Lagos").comuna("Puerto Varas").direccion("San José 321").build());

        UsuarioResponse leido = login("tomas.direccion@correo.cl", "Helado2026");
        assertThat(leido.getId()).isEqualTo(nuevo.getId());
        assertThat(leido.getRegion()).isEqualTo("Región de Los Lagos");
        assertThat(leido.getComuna()).isEqualTo("Puerto Varas");
        assertThat(leido.getDireccion()).isEqualTo("San José 321");

        assertThat(login("demo@mastermartini.cl", "Martini123").getComuna()).isNull();
    }

    @Test
    void registroCreaClienteYAdminLoAscendeAChef() {
        UsuarioResponse nuevo = service.crear(UsuarioRequest.builder()
                .nombre("Sofía Muñoz").correo("sofia.integracion@correo.cl").clave("Helado2026").build());
        assertThat(nuevo.getRol()).isEqualTo(Rol.CLIENTE);

        Long adminId = login("admin@mastermartini.cl", "Admin2026").getId();
        Long chefId = login("ana.perez@pasteleriadulce.cl", "Chefana2026").getId();

        assertThatThrownBy(() -> service.cambiarRol(nuevo.getId(), chefId, new CambioRolRequest(Rol.ADMIN)))
                .isInstanceOf(AccesoDenegadoException.class);

        UsuarioResponse cambiado = service.cambiarRol(nuevo.getId(), adminId, new CambioRolRequest(Rol.CHEF));
        assertThat(cambiado.getRol()).isEqualTo(Rol.CHEF);
        assertThat(service.obtener(nuevo.getId()).getRol()).isEqualTo(Rol.CHEF);
    }

    @Test
    void recuperarClaveCambiaLaClaveYElCodigoNoSirveDosVeces() {
        UsuarioResponse nuevo = service.crear(UsuarioRequest.builder()
                .nombre("Olvido Clave").correo("olvido.integracion@correo.cl").clave("Original1").build());

        recuperacion.solicitar("olvido.integracion@correo.cl");
        String primero = vigente(nuevo.getId()).getCodigo();
        recuperacion.solicitar("OLVIDO.integracion@correo.cl");
        String codigo = vigente(nuevo.getId()).getCodigo();
        if (!primero.equals(codigo)) {
            assertThatThrownBy(() -> recuperacion.restablecer(
                    new RestablecerClaveRequest("olvido.integracion@correo.cl", primero, "NuevaClave1")))
                    .isInstanceOf(ValidacionException.class);
        }

        recuperacion.restablecer(new RestablecerClaveRequest("olvido.integracion@correo.cl", codigo, "NuevaClave1"));

        assertThat(login("olvido.integracion@correo.cl", "NuevaClave1").getId()).isEqualTo(nuevo.getId());
        assertThatThrownBy(() -> login("olvido.integracion@correo.cl", "Original1"))
                .isInstanceOf(CredencialesInvalidasException.class);
        assertThat(codigos.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(nuevo.getId())).isEmpty();

        assertThatThrownBy(() -> recuperacion.restablecer(
                new RestablecerClaveRequest("olvido.integracion@correo.cl", codigo, "OtraClave2")))
                .isInstanceOf(ValidacionException.class);
    }

    @Test
    void intentoFallidoQuedaGuardadoAunqueSeLanceElError() {
        UsuarioResponse nuevo = service.crear(UsuarioRequest.builder()
                .nombre("Intento Fallido").correo("intento.integracion@correo.cl").clave("Original1").build());
        recuperacion.solicitar("intento.integracion@correo.cl");
        String codigo = vigente(nuevo.getId()).getCodigo();
        String incorrecto = codigo.equals("000000") ? "111111" : "000000";

        assertThatThrownBy(() -> recuperacion.restablecer(
                new RestablecerClaveRequest("intento.integracion@correo.cl", incorrecto, "NuevaClave1")))
                .isInstanceOf(ValidacionException.class);

        assertThat(vigente(nuevo.getId()).getIntentos()).isEqualTo(1);
    }

    private CodigoRecuperacion vigente(Long usuarioId) {
        Optional<CodigoRecuperacion> codigo = codigos.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(usuarioId);
        assertThat(codigo).isPresent();
        return codigo.get();
    }

    private UsuarioResponse login(String correo, String clave) {
        return service.login(new LoginRequest(correo, clave));
    }
}
