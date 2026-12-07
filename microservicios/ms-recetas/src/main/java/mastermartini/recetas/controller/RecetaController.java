package mastermartini.recetas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import mastermartini.recetas.dto.RecetaRequest;
import mastermartini.recetas.dto.RecetaResponse;
import mastermartini.recetas.service.RecetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/recetas")
@RequiredArgsConstructor
public class RecetaController {

    /** Id del usuario que pide la escritura (como en ms-usuarios, M07). Sin ella: 401. */
    static final String CABECERA_USUARIO = "X-Usuario-Id";

    private final RecetaService service;

    @GetMapping
    public ResponseEntity<List<RecetaResponse>> listar(@RequestParam(required = false) String categoria) {
        return ResponseEntity.ok(service.listar(categoria));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecetaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PostMapping
    public ResponseEntity<RecetaResponse> crear(@RequestHeader(CABECERA_USUARIO) Long usuarioId,
            @Valid @RequestBody RecetaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req, usuarioId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecetaResponse> actualizar(@PathVariable Long id,
            @RequestHeader(CABECERA_USUARIO) Long usuarioId, @Valid @RequestBody RecetaRequest req) {
        return ResponseEntity.ok(service.actualizar(id, req, usuarioId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
            @RequestHeader(CABECERA_USUARIO) Long usuarioId) {
        service.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
