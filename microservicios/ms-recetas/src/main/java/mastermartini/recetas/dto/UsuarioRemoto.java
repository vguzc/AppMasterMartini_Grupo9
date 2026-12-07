package mastermartini.recetas.dto;

import mastermartini.recetas.model.Rol;

/** Lo que ms-recetas necesita de un usuario de ms-usuarios. */
public record UsuarioRemoto(Long id, String nombre, Rol rol) {
}
