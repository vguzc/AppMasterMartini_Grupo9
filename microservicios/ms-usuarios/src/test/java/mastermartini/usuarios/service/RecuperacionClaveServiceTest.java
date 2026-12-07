package mastermartini.usuarios.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import mastermartini.usuarios.dto.RestablecerClaveRequest;
import mastermartini.usuarios.exception.ValidacionException;
import mastermartini.usuarios.model.CodigoRecuperacion;
import mastermartini.usuarios.model.Rol;
import mastermartini.usuarios.model.Usuario;
import mastermartini.usuarios.repository.CodigoRecuperacionRepository;
import mastermartini.usuarios.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class RecuperacionClaveServiceTest {

    private static final ZoneId ZONA = ZoneId.of("America/Santiago");
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 2, 10, 0);
    private static final String CORREO = "demo@mastermartini.cl";

    @Mock
    private UsuarioRepository usuarioRepo;

    @Mock
    private CodigoRecuperacionRepository codigoRepo;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    private RecuperacionClaveService service;

    @BeforeEach
    void setUp() {
        Clock fijo = Clock.fixed(AHORA.atZone(ZONA).toInstant(), ZONA);
        service = new RecuperacionClaveService(usuarioRepo, codigoRepo, encoder, fijo);
    }

    private Usuario usuarioDemo() {
        return new Usuario(3L, "Demo Martini", "@demomartini", CORREO, encoder.encode("Martini123"),
                null, null, null, null, null, LocalDateTime.of(2026, 11, 1, 10, 0), Rol.CLIENTE,
                null, null, null);
    }

    private CodigoRecuperacion codigo(Usuario usuario, String valor, LocalDateTime expiracion) {
        return new CodigoRecuperacion(20L, usuario, valor, expiracion, false, 0);
    }

    private RestablecerClaveRequest request(String codigo) {
        return new RestablecerClaveRequest(CORREO, codigo, "NuevaClave1");
    }


    @Test
    void solicitarGeneraCodigoDeSeisDigitosValidoPor15Minutos() {
        Usuario usuario = usuarioDemo();
        when(usuarioRepo.findByCorreoIgnoreCase(CORREO)).thenReturn(Optional.of(usuario));
        when(codigoRepo.findByUsuarioIdAndUsadoFalse(3L)).thenReturn(List.of());

        service.solicitar("  " + CORREO + " ");

        ArgumentCaptor<CodigoRecuperacion> captor = ArgumentCaptor.forClass(CodigoRecuperacion.class);
        verify(codigoRepo).save(captor.capture());
        CodigoRecuperacion guardado = captor.getValue();
        assertThat(guardado.getCodigo()).matches("\\d{6}");
        assertThat(guardado.getExpiracion()).isEqualTo(AHORA.plusMinutes(15));
        assertThat(guardado.getUsuario()).isSameAs(usuario);
        assertThat(guardado.isUsado()).isFalse();
        assertThat(guardado.getIntentos()).isZero();
    }

    @Test
    void solicitarInvalidaLosCodigosAnteriores() {
        Usuario usuario = usuarioDemo();
        CodigoRecuperacion anterior = codigo(usuario, "111111", AHORA.plusMinutes(5));
        when(usuarioRepo.findByCorreoIgnoreCase(CORREO)).thenReturn(Optional.of(usuario));
        when(codigoRepo.findByUsuarioIdAndUsadoFalse(3L)).thenReturn(List.of(anterior));

        service.solicitar(CORREO);

        assertThat(anterior.isUsado()).isTrue();
        verify(codigoRepo).save(anterior);
    }

    @Test
    void solicitarConCorreoInexistenteNoGeneraNadaNiFalla() {
        when(usuarioRepo.findByCorreoIgnoreCase("nadie@correo.cl")).thenReturn(Optional.empty());

        service.solicitar("nadie@correo.cl");

        verify(codigoRepo, never()).save(any());
    }


    @Test
    void restablecerConCodigoValidoCambiaLaClaveYMarcaElCodigoUsado() {
        Usuario usuario = usuarioDemo();
        CodigoRecuperacion vigente = codigo(usuario, "482913", AHORA.plusMinutes(10));
        when(usuarioRepo.findByCorreoIgnoreCase(CORREO)).thenReturn(Optional.of(usuario));
        when(codigoRepo.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(3L)).thenReturn(Optional.of(vigente));

        service.restablecer(request("482913"));

        verify(usuarioRepo).save(usuario);
        assertThat(encoder.matches("NuevaClave1", usuario.getClave())).isTrue();
        assertThat(encoder.matches("Martini123", usuario.getClave())).isFalse();
        assertThat(vigente.isUsado()).isTrue();
        verify(codigoRepo).save(vigente);
    }

    @Test
    void restablecerConCodigoExpiradoFallaYLoInvalida() {
        Usuario usuario = usuarioDemo();
        String claveAnterior = usuario.getClave();
        CodigoRecuperacion expirado = codigo(usuario, "482913", AHORA.minusSeconds(1));
        when(usuarioRepo.findByCorreoIgnoreCase(CORREO)).thenReturn(Optional.of(usuario));
        when(codigoRepo.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(3L)).thenReturn(Optional.of(expirado));

        assertThatThrownBy(() -> service.restablecer(request("482913")))
                .isInstanceOf(ValidacionException.class)
                .hasMessage(RecuperacionClaveService.MENSAJE_CODIGO_INVALIDO);

        assertThat(expirado.isUsado()).isTrue();
        assertThat(usuario.getClave()).isEqualTo(claveAnterior);
        verify(usuarioRepo, never()).save(any());
    }

    @Test
    void restablecerConCodigoQueVenceJustoAhoraTodaviaFunciona() {
        Usuario usuario = usuarioDemo();
        CodigoRecuperacion alLimite = codigo(usuario, "482913", AHORA);
        when(usuarioRepo.findByCorreoIgnoreCase(CORREO)).thenReturn(Optional.of(usuario));
        when(codigoRepo.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(3L)).thenReturn(Optional.of(alLimite));

        service.restablecer(request("482913"));

        assertThat(alLimite.isUsado()).isTrue();
    }

    @Test
    void restablecerConCodigoYaUsadoFalla() {
        Usuario usuario = usuarioDemo();
        when(usuarioRepo.findByCorreoIgnoreCase(CORREO)).thenReturn(Optional.of(usuario));
        when(codigoRepo.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.restablecer(request("482913")))
                .isInstanceOf(ValidacionException.class)
                .hasMessage(RecuperacionClaveService.MENSAJE_CODIGO_INVALIDO);

        verify(usuarioRepo, never()).save(any());
    }

    @Test
    void restablecerConCodigoIncorrectoSumaUnIntento() {
        Usuario usuario = usuarioDemo();
        CodigoRecuperacion vigente = codigo(usuario, "482913", AHORA.plusMinutes(10));
        when(usuarioRepo.findByCorreoIgnoreCase(CORREO)).thenReturn(Optional.of(usuario));
        when(codigoRepo.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(3L)).thenReturn(Optional.of(vigente));

        assertThatThrownBy(() -> service.restablecer(request("000000")))
                .isInstanceOf(ValidacionException.class)
                .hasMessage(RecuperacionClaveService.MENSAJE_CODIGO_INVALIDO);

        assertThat(vigente.getIntentos()).isEqualTo(1);
        assertThat(vigente.isUsado()).isFalse();
        verify(codigoRepo).save(vigente);
        verify(usuarioRepo, never()).save(any());
    }

    @Test
    void restablecerTrasCincoIntentosFallidosInvalidaElCodigo() {
        Usuario usuario = usuarioDemo();
        CodigoRecuperacion vigente = codigo(usuario, "482913", AHORA.plusMinutes(10));
        vigente.setIntentos(4);
        when(usuarioRepo.findByCorreoIgnoreCase(CORREO)).thenReturn(Optional.of(usuario));
        when(codigoRepo.findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(3L)).thenReturn(Optional.of(vigente));

        assertThatThrownBy(() -> service.restablecer(request("000000")))
                .isInstanceOf(ValidacionException.class);

        assertThat(vigente.getIntentos()).isEqualTo(5);
        assertThat(vigente.isUsado()).isTrue();
    }

    @Test
    void restablecerConCorreoInexistenteFallaConElMismoMensaje() {
        when(usuarioRepo.findByCorreoIgnoreCase("nadie@correo.cl")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.restablecer(
                new RestablecerClaveRequest("nadie@correo.cl", "482913", "NuevaClave1")))
                .isInstanceOf(ValidacionException.class)
                .hasMessage(RecuperacionClaveService.MENSAJE_CODIGO_INVALIDO);

        verify(codigoRepo, never()).findFirstByUsuarioIdAndUsadoFalseOrderByIdDesc(any());
    }
}
