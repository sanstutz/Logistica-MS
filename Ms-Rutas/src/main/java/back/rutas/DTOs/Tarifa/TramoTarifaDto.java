package back.rutas.DTOs.Tarifa;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TramoTarifaDto {
    private UUID camionId;
    private double consumoPromedioLitro;
    private double distanciaKm;
    private UUID depositoDestino;
    private int diasEstadia;
}