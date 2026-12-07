package mastermartini.cursos.model;

/**
 * Rol de un usuario de ms-usuarios. ms-cursos no guarda roles: los consulta en cada escritura de cursos.
 */
public enum Rol {
    CLIENTE, CHEF, ADMIN;

    /** CHEF y ADMIN crean cursos. */
    public boolean creaCursos() {
        return this == CHEF || this == ADMIN;
    }

    /** Un rol nulo o desconocido nunca da más permisos que CLIENTE. */
    public static Rol desdeTexto(String texto) {
        if (texto == null) {
            return CLIENTE;
        }
        try {
            return Rol.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return CLIENTE;
        }
    }
}
