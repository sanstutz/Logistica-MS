package back.depositos.msdepositos.DTOs.response;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CiudadResponseDTO {
    private UUID id;
    private String nombre;
    private String provincia;
    private String pais;
    private Double latitud;
    private Double longitud;
}
