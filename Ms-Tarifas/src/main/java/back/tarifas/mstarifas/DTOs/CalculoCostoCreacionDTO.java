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

    private UUID camionId;

    private double distanciaTotalKm;
    private double volumenContenedorM3;
    private double pesoContenedorKg;
    private double consumoPromedioLitro;
    private List<EstadiaDepositoDTO> estadiasDepositos;
    private String detalle;
}