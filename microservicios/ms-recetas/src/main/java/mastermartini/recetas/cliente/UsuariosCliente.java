package mastermartini.recetas.cliente;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import mastermartini.recetas.dto.UsuarioRemoto;
import mastermartini.recetas.exception.AccesoDenegadoException;
import mastermartini.recetas.exception.ServicioNoDisponibleException;
import mastermartini.recetas.model.Rol;

/**
 * Consulta a ms-usuarios quién es el usuario de la cabecera X-Usuario-Id y qué rol tiene.
 */
@Component
public class UsuariosCliente {

    static final String MENSAJE_NO_DISPONIBLE =
            "No se pudo verificar el usuario: ms-usuarios no está disponible. Intenta más tarde.";

    private final RestClient restClient;

    @Autowired
    public UsuariosCliente(@Value("${ms-usuarios.url}") String urlBase) {
        this(RestClient.builder()
                .baseUrl(urlBase)
                .requestFactory(fabricaConTiempos())
                .build());
    }

    UsuariosCliente(RestClient restClient) {
        this.restClient = restClient;
    }

    /**
     * @throws AccesoDenegadoException si el usuario no existe (403)
     * @throws ServicioNoDisponibleException si ms-usuarios no responde o falla (503)
     */
    public UsuarioRemoto obtener(Long usuarioId) {
        UsuarioJson json;
        try {
            json = restClient.get()
                    .uri("/api/usuarios/{id}", usuarioId)
                    .retrieve()
                    .body(UsuarioJson.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new AccesoDenegadoException("El usuario " + usuarioId + " no existe");
            }
            throw new ServicioNoDisponibleException(MENSAJE_NO_DISPONIBLE, e);
        } catch (RestClientException e) {
            throw new ServicioNoDisponibleException(MENSAJE_NO_DISPONIBLE, e);
        }
        if (json == null || json.id() == null) {
            throw new ServicioNoDisponibleException(MENSAJE_NO_DISPONIBLE, null);
        }
        return new UsuarioRemoto(json.id(), json.nombre(), Rol.desdeTexto(json.rol()));
    }

    private static SimpleClientHttpRequestFactory fabricaConTiempos() {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(Duration.ofSeconds(2));
        fabrica.setReadTimeout(Duration.ofSeconds(5));
        return fabrica;
    }

    /** Parte de UsuarioResponse de ms-usuarios que se usa aquí; el resto se ignora. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record UsuarioJson(Long id, String nombre, String rol) {
    }
}
