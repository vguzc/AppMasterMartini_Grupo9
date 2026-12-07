package mastermartini.cursos.dto;

import mastermartini.cursos.model.Rol;

/** Lo que ms-cursos necesita de un usuario de ms-usuarios. */
public record UsuarioRemoto(Long id, String nombre, Rol rol) {
}
