package back.rutas.DTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Deposito {
    UUID id;
    String nombre;
    Double latitud;
    Double longitud;
    String direccion;
}
