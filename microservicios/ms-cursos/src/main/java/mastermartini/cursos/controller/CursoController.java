package mastermartini.cursos.controller;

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
import org.springframework.web.bind.annotation.RestController;

import mastermartini.cursos.dto.CursoRequest;
import mastermartini.cursos.dto.CursoResponse;
import mastermartini.cursos.dto.PreguntaEditorResponse;
import mastermartini.cursos.dto.PreguntasRequest;
import mastermartini.cursos.service.CursoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/cursos")
@RequiredArgsConstructor
public class CursoController {

    /** Id del usuario que pide la escritura (como en ms-usuarios y ms-recetas). Sin ella: 401. */
    static final String CABECERA_USUARIO = "X-Usuario-Id";

    private final CursoService service;

    @GetMapping
    public ResponseEntity<List<CursoResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CursoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PostMapping
    public ResponseEntity<CursoResponse> crear(@RequestHeader(CABECERA_USUARIO) Long usuarioId,
            @Valid @RequestBody CursoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req, usuarioId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CursoResponse> actualizar(@PathVariable Long id,
            @RequestHeader(CABECERA_USUARIO) Long usuarioId, @Valid @RequestBody CursoRequest req) {
        return ResponseEntity.ok(service.actualizar(id, req, usuarioId));
    }

    /** Quiz con las respuestas correctas (M25): solo el autor o un ADMIN. */
    @GetMapping("/{id}/preguntas")
    public ResponseEntity<List<PreguntaEditorResponse>> preguntas(@PathVariable Long id,
            @RequestHeader(CABECERA_USUARIO) Long usuarioId) {
        return ResponseEntity.ok(service.preguntasParaEditar(id, usuarioId));
    }

    /** Reemplaza el quiz completo (3 a 20 preguntas, 4 opciones, una correcta); mismos permisos que editar. */
    @PutMapping("/{id}/preguntas")
    public ResponseEntity<List<PreguntaEditorResponse>> reemplazarPreguntas(@PathVariable Long id,
            @RequestHeader(CABECERA_USUARIO) Long usuarioId, @Valid @RequestBody PreguntasRequest req) {
        return ResponseEntity.ok(service.reemplazarPreguntas(id, req, usuarioId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id,
            @RequestHeader(CABECERA_USUARIO) Long usuarioId) {
        service.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
