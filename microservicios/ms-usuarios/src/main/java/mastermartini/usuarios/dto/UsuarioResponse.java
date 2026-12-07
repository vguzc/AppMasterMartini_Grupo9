package mastermartini.usuarios.dto;

import java.time.LocalDateTime;

import mastermartini.usuarios.model.Rol;
import mastermartini.usuarios.model.Usuario;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String handle;
    private String correo;
    private String telefono;
    private String rut;
    private String tipoNegocio;
    private String tamanoNegocio;
    private String intereses;
    private LocalDateTime fechaRegistro;
    private Rol rol;
    private String region;
    private String comuna;
    private String direccion;

    public static UsuarioResponse desde(Usuario u) {
        return new UsuarioResponse(
                u.getId(), u.getNombre(), u.getHandle(), u.getCorreo(),
                u.getTelefono(), u.getRut(), u.getTipoNegocio(), u.getTamanoNegocio(),
                u.getIntereses(), u.getFechaRegistro(), u.getRol(),
                u.getRegion(), u.getComuna(), u.getDireccion());
    }
}
