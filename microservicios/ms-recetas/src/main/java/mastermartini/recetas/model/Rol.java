package mastermartini.recetas.model;

/**
 * Rol de un usuario de ms-usuarios. ms-recetas no guarda roles: los consulta en cada escritura.
 */
public enum Rol {
    CLIENTE, CHEF, ADMIN;

    /** CHEF y ADMIN publican recetas oficiales. */
    public boolean publicaOficial() {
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
