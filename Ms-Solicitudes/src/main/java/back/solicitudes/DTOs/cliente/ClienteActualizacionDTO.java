package back.solicitudes.DTOs.cliente;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClienteActualizacionDTO {

    @Size(min = 2, max = 100, message = "el nombre debe tener entre 2 y 100 caracteres")
    @Pattern(regexp = "^$|^(?=\\S)(?!\\s+$).*$", message = "el nombre no puede estar vacío")
    private String nombre;

    @Size(min = 2, max = 100, message = "el apellido debe tener entre 2 y 100 caracteres")
    @Pattern(regexp = "^$|^(?=\\S)(?!\\s+$).*$", message = "el apellido no puede estar vacío")
    private String apellido;

    @Size(max = 100, message = "la razón social no puede superar los 100 caracteres")
    @Pattern(regexp = "^$|^(?=\\S)(?!\\s+$).*$", message = "la razón social no puede estar vacía")
    private String razonSocial;

    @Email(message = "Debe ser un email válido")
    @Size(max = 255, message = "el email no puede superar los 255 caracteres")
    @Pattern(regexp = "^$|^(?=\\S)(?!\\s+$).*$", message = "el email no puede estar vacío")
    private String email;

    @Size(min = 5, max = 50, message = "el teléfono debe tener entre 5 y 50 caracteres")
    @Pattern(regexp = "^$|^(?=\\S)(?!\\s+$).*$", message = "el teléfono no puede estar vacío")
    private String telefono;
}
