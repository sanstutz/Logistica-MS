package back.tarifas.mstarifas.DTOs;

import java.util.UUID;

import lombok.Data;

@Data
public class TramoCostoCreacionDTO {
    private UUID camionId;
    private double consumoPromedioLitro;
    private double distanciaKm;
    private UUID depositoDestino;
    private int diasEstadia;
}
