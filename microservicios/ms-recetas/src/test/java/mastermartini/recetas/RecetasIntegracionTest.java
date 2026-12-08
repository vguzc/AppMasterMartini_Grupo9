package mastermartini.recetas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import mastermartini.recetas.cliente.UsuariosCliente;
import mastermartini.recetas.dto.RecetaRequest;
import mastermartini.recetas.dto.RecetaResponse;
import mastermartini.recetas.dto.UsuarioRemoto;
import mastermartini.recetas.model.Rol;
import mastermartini.recetas.service.RecetaService;

/**
 * Aplica las migraciones Flyway en H2 en memoria (modo MySQL) con ddl-auto=validate:
 * si una migración no calza con la entidad Receta, el contexto no levanta.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:recetas_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.show-sql=false"
})
class RecetasIntegracionTest {

    @Autowired
    private RecetaService service;

    /** ms-usuarios no está levantado en las pruebas: se simula. */
    @MockitoBean
    private UsuariosCliente usuarios;

    private Map<Long, RecetaResponse> porId() {
        return service.listar(null).stream().collect(Collectors.toMap(RecetaResponse::getId, Function.identity()));
    }

    @Test
    void hayQuinceRecetasSemillaTodasConImagen() {
        Map<Long, RecetaResponse> recetas = porId();

        assertThat(recetas).hasSize(15);
        assertThat(recetas.keySet()).containsExactlyInAnyOrder(
                1L, 2L, 3L, 4L, 5L, 100L, 101L, 102L, 103L, 104L, 105L, 106L, 107L, 108L, 109L);
        assertThat(recetas.values()).allSatisfy(r -> {
            assertThat(r.getImagen()).matches("receta_[a-z_]+");
            assertThat(r.getIngredientes()).isNotBlank();
            assertThat(r.getPasos()).isNotBlank();
        });
    }

    @Test
    void lasRecetasDeV2ConservanSusDatosYPasanSuProductoAlCatalogo() {
        Map<Long, RecetaResponse> recetas = porId();

        assertThat(recetas.get(1L).getProductos()).containsExactly("ariba-choc");
        assertThat(recetas.get(2L).getProductos()).containsExactly("caravella-cream");
        assertThat(recetas.get(3L).getProductos()).containsExactly("decor-up");
        assertThat(recetas.get(4L).getProductos()).containsExactly("orasi-barista");
        assertThat(recetas.get(5L).getProductos()).containsExactly("maxime-butter");
        assertThat(recetas.get(1L).getImagen()).isEqualTo("receta_cioccolato");
        assertThat(recetas.get(1L).getAutorId()).isEqualTo(1L);
        assertThat(recetas.get(1L).isOficial()).isTrue();
    }

    @Test
    void lasRecetasDeLaAppTienenSusDatosVideoYAutor() {
        Map<Long, RecetaResponse> recetas = porId();

        RecetaResponse bianca = recetas.get(100L);
        assertThat(bianca.getTitulo()).isEqualTo("Torta Bianca de Chocolate Blanco Ariba & Frutos Rojos");
        assertThat(bianca.isRecetaDelDia()).isTrue();
        assertThat(bianca.isOficial()).isTrue();
        assertThat(bianca.getAutorId()).isNull();
        assertThat(bianca.getImagen()).isEqualTo("receta_ricette_hero");
        assertThat(bianca.getProductos()).containsExactly("ariba-choc", "decor-up");
        assertThat(bianca.getIngredientes().split("\n")).hasSize(6);
        assertThat(recetas.values()).filteredOn(RecetaResponse::isRecetaDelDia)
                .extracting(RecetaResponse::getId).containsExactly(100L);

        RecetaResponse kuchen = recetas.get(102L);
        assertThat(kuchen.getVideo()).isEqualTo("video_don_saco_roto_1");
        assertThat(kuchen.getAutorNombre()).isEqualTo("Don Saco Roto");
        assertThat(kuchen.isOficial()).isFalse();
        assertThat(kuchen.getPasos().split("\n")).hasSize(7);
        assertThat(recetas.get(103L).getVideo()).isEqualTo("video_don_saco_roto_2");
        assertThat(recetas.get(103L).getProductos()).isEmpty();

        assertThat(recetas.values()).filteredOn(r -> r.getVideo() != null)
                .extracting(RecetaResponse::getId).containsExactlyInAnyOrder(102L, 103L);
        assertThat(recetas.values()).filteredOn(r -> !r.isOficial())
                .extracting(RecetaResponse::getId).containsExactlyInAnyOrder(102L, 103L, 104L, 107L);
        assertThat(recetas.get(107L).getAutorNombre()).isEqualTo("Valentina Soto");
        assertThat(recetas.values()).filteredOn(r -> r.getId() >= 100)
                .allSatisfy(r -> assertThat(r.getAutorId()).isNull());
    }

    @Test
    @Transactional
    void crearRecetaDespuesDeLaSemillaNoChocaConLosIds() {
        when(usuarios.obtener(3L)).thenReturn(new UsuarioRemoto(3L, "Demo Martini", Rol.CLIENTE));
        RecetaRequest req = RecetaRequest.builder()
                .titulo("Alfajores de maicena").categoria("Pastelería")
                .ingredientes("Maicena\nManjar").pasos("Mezclar\nHornear")
                .productos(List.of("decor-up")).imagen("/media/2c1d-ab.jpg").video("/media/2c1d-ab.mp4")
                .build();

        RecetaResponse primera = service.crear(req, 3L);
        RecetaResponse segunda = service.crear(req, 3L);

        assertThat(primera.getId()).isGreaterThan(109L);
        assertThat(segunda.getId()).isGreaterThan(primera.getId());
        assertThat(service.obtener(primera.getId()).getVideo()).isEqualTo("/media/2c1d-ab.mp4");
        assertThat(service.obtener(primera.getId()).getProductos()).containsExactly("decor-up");
        assertThat(service.listar(null)).hasSize(17);
    }
}
