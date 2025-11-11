package back.tarifas.mstarifas.DTOs;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CalculoCostoCreacionDTO {

    @NotNull
    private UUID solicitudId;

    @NotNull
    private UUID rutaId;

    private UUID camionId; // vacio si es calculo estimado

    private double distanciaTotalKm;
    private double volumenContenedorM3;
    private double pesoContenedorKg;
    private double consumoPromedioLitro; // vacio si es estimado, del camion si es real
    private List<EstadiaDepositoDTO> estadiasDepositos;
    private String detalle;
}