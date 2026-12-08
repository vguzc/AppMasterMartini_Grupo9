package mastermartini.cursos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import mastermartini.cursos.dto.InscripcionRequest;
import mastermartini.cursos.dto.InscripcionResponse;
import mastermartini.cursos.dto.QuizRequest;
import mastermartini.cursos.dto.ResultadoQuizResponse;
import mastermartini.cursos.exception.ValidacionException;
import mastermartini.cursos.service.InscripcionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InscripcionController {

    private final InscripcionService service;

    @PostMapping("/cursos/{cursoId}/inscripciones")
    public ResponseEntity<InscripcionResponse> inscribir(@PathVariable Long cursoId,
            @Valid @RequestBody InscripcionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.inscribir(cursoId, req.getUsuarioId()));
    }

    @GetMapping("/inscripciones")
    public ResponseEntity<List<InscripcionResponse>> listarPorUsuario(@RequestParam Long usuarioId) {
        return ResponseEntity.ok(service.listarPorUsuario(usuarioId));
    }

    @PutMapping("/inscripciones/{id}/lecciones/{leccionId}")
    public ResponseEntity<InscripcionResponse> completarLeccion(@PathVariable Long id, @PathVariable Long leccionId,
            @RequestParam(required = false) String usuarioNombre) {
        if (usuarioNombre != null && usuarioNombre.length() > 100) {
            throw new ValidacionException("El nombre no puede superar los 100 caracteres");
        }
        return ResponseEntity.ok(service.completarLeccion(id, leccionId, usuarioNombre));
    }

    @PostMapping("/inscripciones/{id}/quiz")
    public ResponseEntity<ResultadoQuizResponse> enviarQuiz(@PathVariable Long id, @Valid @RequestBody QuizRequest req) {
        return ResponseEntity.ok(service.enviarQuiz(id, req.getRespuestas(), req.getUsuarioNombre()));
    }
}
