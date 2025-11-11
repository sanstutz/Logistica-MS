package back.depositos.msdepositos.DTOs.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepositoDisponibleDTO {
    private UUID id;

    private String nombre;

    private String direccion;

    private Double latitud;

    private Double longitud;
}
