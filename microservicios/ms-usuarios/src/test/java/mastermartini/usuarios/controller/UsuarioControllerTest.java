package mastermartini.usuarios.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import mastermartini.usuarios.dto.CambioRolRequest;
import mastermartini.usuarios.dto.LoginRequest;
import mastermartini.usuarios.dto.UsuarioRequest;
import mastermartini.usuarios.dto.UsuarioResponse;
import mastermartini.usuarios.exception.AccesoDenegadoException;
import mastermartini.usuarios.exception.ConflictoException;
import mastermartini.usuarios.exception.CredencialesInvalidasException;
import mastermartini.usuarios.exception.RecursoNoEncontradoException;
import mastermartini.usuarios.model.Rol;
import mastermartini.usuarios.service.RecuperacionClaveService;
import mastermartini.usuarios.service.UsuarioService;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService service;

    @MockitoBean
    private RecuperacionClaveService recuperacion;

    private static final String JSON_VALIDO = """
            {"nombre":"Ana Pérez","handle":"@chefana","correo":"ana@correo.cl","clave":"secreta1",
             "telefono":"+56911112222","rut":"12.345.678-5","tipoNegocio":"Pastelería",
             "tamanoNegocio":"Pequeña","intereses":"Gelato,Chocolatería"}
            """;

    private UsuarioResponse respuestaEjemplo() {
        return new UsuarioResponse(1L, "Ana Pérez", "@chefana", "ana@correo.cl", "+56911112222",
                "12.345.678-5", "Pastelería", "Pequeña", "Gelato,Chocolatería",
                LocalDateTime.of(2026, 11, 30, 12, 0), Rol.CLIENTE,
                "Región Metropolitana de Santiago", "Providencia", "Av. Providencia 1234");
    }

    private UsuarioResponse respuestaConRol(Rol rol) {
        UsuarioResponse r = respuestaEjemplo();
        r.setRol(rol);
        return r;
    }

    @Test
    void listarDevuelve200() throws Exception {
        when(service.listar()).thenReturn(List.of(respuestaEjemplo()));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].handle").value("@chefana"))
                .andExpect(jsonPath("$[0].fechaRegistro").value("2026-11-30T12:00:00"))
                .andExpect(jsonPath("$[0].clave").doesNotExist());
    }

    @Test
    void segmentoDevuelve200() throws Exception {
        when(service.listarPorTipoNegocio("Pastelería")).thenReturn(List.of(respuestaEjemplo()));

        mockMvc.perform(get("/api/usuarios/segmento").param("tipoNegocio", "Pastelería"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipoNegocio").value("Pastelería"));
    }

    @Test
    void obtenerInexistenteDevuelve404() throws Exception {
        when(service.obtener(9L)).thenThrow(new RecursoNoEncontradoException("Usuario con id 9 no encontrado"));

        mockMvc.perform(get("/api/usuarios/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensaje").value("Usuario con id 9 no encontrado"));
    }

    @Test
    void crearDevuelve201() throws Exception {
        when(service.crear(any(UsuarioRequest.class))).thenReturn(respuestaEjemplo());

        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.correo").value("ana@correo.cl"));
    }

    @Test
    void crearDevuelveRegionComunaYDireccion() throws Exception {
        when(service.crear(any(UsuarioRequest.class))).thenReturn(respuestaEjemplo());

        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.region").value("Región Metropolitana de Santiago"))
                .andExpect(jsonPath("$.comuna").value("Providencia"))
                .andExpect(jsonPath("$.direccion").value("Av. Providencia 1234"));
    }

    @Test
    void crearConComunaMuyLargaDevuelve400() throws Exception {
        String json = JSON_VALIDO.replace("\"intereses\"", "\"comuna\":\"" + "x".repeat(61) + "\",\"intereses\"");

        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.comuna").exists());
    }

    @Test
    void crearInvalidoDevuelve400ConErrores() throws Exception {
        String invalido = """
                {"nombre":"","correo":"no-es-correo","clave":"123"}
                """;

        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(invalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.correo").exists())
                .andExpect(jsonPath("$.errores.clave").exists());

        verify(service, never()).crear(any());
    }

    @Test
    void crearDuplicadoDevuelve409() throws Exception {
        when(service.crear(any(UsuarioRequest.class)))
                .thenThrow(new ConflictoException("El correo ana@correo.cl ya está registrado"));

        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void actualizarConClaveVaciaEsValido() throws Exception {
        when(service.actualizar(eq(1L), any(UsuarioRequest.class))).thenReturn(respuestaEjemplo());
        String sinClave = """
                {"nombre":"Ana Pérez","correo":"ana@correo.cl","clave":""}
                """;

        mockMvc.perform(put("/api/usuarios/1").contentType(MediaType.APPLICATION_JSON).content(sinClave))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana Pérez"));
    }

    @Test
    void eliminarDevuelve204() throws Exception {
        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1L);
    }

    @Test
    void eliminarInexistenteDevuelve404() throws Exception {
        doThrow(new RecursoNoEncontradoException("Usuario con id 9 no encontrado")).when(service).eliminar(9L);

        mockMvc.perform(delete("/api/usuarios/9"))
                .andExpect(status().isNotFound());
    }

    @Test
    void loginCorrectoDevuelve200() throws Exception {
        when(service.login(any(LoginRequest.class))).thenReturn(respuestaEjemplo());

        mockMvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"ana@correo.cl\",\"clave\":\"secreta1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.handle").value("@chefana"));
    }

    @Test
    void loginInvalidoDevuelve401() throws Exception {
        when(service.login(any(LoginRequest.class))).thenThrow(new CredencialesInvalidasException());

        mockMvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"ana@correo.cl\",\"clave\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje").value("Correo o clave incorrectos"));
    }


    @Test
    void crearConRolEnviadoLoIgnoraYDevuelveCliente() throws Exception {
        when(service.crear(any(UsuarioRequest.class))).thenReturn(respuestaEjemplo());
        String conRol = JSON_VALIDO.replace("\"intereses\"", "\"rol\":\"ADMIN\",\"intereses\"");

        mockMvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON).content(conRol))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }

    @Test
    void loginDevuelveRol() throws Exception {
        when(service.login(any(LoginRequest.class))).thenReturn(respuestaConRol(Rol.ADMIN));

        mockMvc.perform(post("/api/usuarios/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@mastermartini.cl\",\"clave\":\"Admin2026\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    void cambiarRolPorAdminDevuelve200() throws Exception {
        when(service.cambiarRol(eq(1L), eq(4L), any(CambioRolRequest.class))).thenReturn(respuestaConRol(Rol.CHEF));

        mockMvc.perform(put("/api/usuarios/1/rol").header("X-Usuario-Id", "4")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"CHEF\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.rol").value("CHEF"));
    }

    @Test
    void cambiarRolPorNoAdminDevuelve403() throws Exception {
        when(service.cambiarRol(eq(1L), eq(2L), any(CambioRolRequest.class)))
                .thenThrow(new AccesoDenegadoException("Solo un administrador puede cambiar roles"));

        mockMvc.perform(put("/api/usuarios/1/rol").header("X-Usuario-Id", "2")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"ADMIN\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.mensaje").value("Solo un administrador puede cambiar roles"));
    }

    @Test
    void cambiarRolDeUsuarioInexistenteDevuelve404() throws Exception {
        when(service.cambiarRol(eq(9L), eq(4L), any(CambioRolRequest.class)))
                .thenThrow(new RecursoNoEncontradoException("Usuario con id 9 no encontrado"));

        mockMvc.perform(put("/api/usuarios/9/rol").header("X-Usuario-Id", "4")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"CHEF\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void cambiarSuPropioRolDevuelve409() throws Exception {
        when(service.cambiarRol(eq(4L), eq(4L), any(CambioRolRequest.class)))
                .thenThrow(new ConflictoException("Un administrador no puede cambiar su propio rol"));

        mockMvc.perform(put("/api/usuarios/4/rol").header("X-Usuario-Id", "4")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"CLIENTE\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void cambiarRolSinCabeceraDevuelve401() throws Exception {
        mockMvc.perform(put("/api/usuarios/1/rol")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"CHEF\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Falta la cabecera X-Usuario-Id"));

        verify(service, never()).cambiarRol(any(), any(), any());
    }

    @Test
    void cambiarRolInvalidoDevuelve400() throws Exception {
        mockMvc.perform(put("/api/usuarios/1/rol").header("X-Usuario-Id", "4")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rol\":\"INVITADO\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/usuarios/1/rol").header("X-Usuario-Id", "4")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.rol").exists());

        verify(service, never()).cambiarRol(any(), any(), any());
    }
}
