package back.depositos.msdepositos.DTOs.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CiudadRequestDTO {
    private String nombre;
    private String provincia;
    private String pais;
    private Double latitud;
    private Double longitud;
}
