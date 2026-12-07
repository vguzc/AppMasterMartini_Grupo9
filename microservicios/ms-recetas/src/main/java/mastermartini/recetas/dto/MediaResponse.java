package mastermartini.recetas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import mastermartini.recetas.model.TipoMedia;

/** Respuesta de POST /api/media: camino relativo del archivo ("/media/<uuid>.<ext>") y su tipo. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MediaResponse {

    private String url;
    private TipoMedia tipo;
}
