package mastermartini.recetas.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.net.ServerSocket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import mastermartini.recetas.dto.UsuarioRemoto;
import mastermartini.recetas.exception.AccesoDenegadoException;
import mastermartini.recetas.exception.ServicioNoDisponibleException;
import mastermartini.recetas.model.Rol;

class UsuariosClienteTest {

    private MockRestServiceServer servidor;
    private UsuariosCliente cliente;

    @BeforeEach
    void preparar() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://ms-usuarios");
        servidor = MockRestServiceServer.bindTo(builder).build();
        cliente = new UsuariosCliente(builder.build());
    }

    @Test
    void obtieneNombreYRol() {
        servidor.expect(requestTo("http://ms-usuarios/api/usuarios/1")).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":1,"nombre":"Ana Pérez","correo":"ana.perez@pasteleriadulce.cl",
                         "fechaRegistro":"2026-11-01T10:00:00","rol":"CHEF"}
                        """, MediaType.APPLICATION_JSON));

        UsuarioRemoto u = cliente.obtener(1L);

        assertThat(u).isEqualTo(new UsuarioRemoto(1L, "Ana Pérez", Rol.CHEF));
        servidor.verify();
    }

    @Test
    void rolDesconocidoSeTrataComoCliente() {
        servidor.expect(requestTo("http://ms-usuarios/api/usuarios/7"))
                .andRespond(withSuccess("{\"id\":7,\"nombre\":\"X\",\"rol\":\"JEFE\"}", MediaType.APPLICATION_JSON));

        assertThat(cliente.obtener(7L).rol()).isEqualTo(Rol.CLIENTE);
    }

    @Test
    void usuarioInexistenteLanzaAccesoDenegado() {
        servidor.expect(requestTo("http://ms-usuarios/api/usuarios/99"))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> cliente.obtener(99L))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessage("El usuario 99 no existe");
    }

    @Test
    void errorDelServidorLanzaServicioNoDisponible() {
        servidor.expect(requestTo("http://ms-usuarios/api/usuarios/1")).andRespond(withServerError());

        assertThatThrownBy(() -> cliente.obtener(1L))
                .isInstanceOf(ServicioNoDisponibleException.class)
                .hasMessage(UsuariosCliente.MENSAJE_NO_DISPONIBLE);
    }

    @Test
    void msUsuariosApagadoLanzaServicioNoDisponible() throws Exception {
        int puertoLibre;
        try (ServerSocket s = new ServerSocket(0)) {
            puertoLibre = s.getLocalPort();
        }
        UsuariosCliente sinServidor = new UsuariosCliente("http://localhost:" + puertoLibre);

        assertThatThrownBy(() -> sinServidor.obtener(1L))
                .isInstanceOf(ServicioNoDisponibleException.class)
                .hasMessage(UsuariosCliente.MENSAJE_NO_DISPONIBLE);
    }
}
