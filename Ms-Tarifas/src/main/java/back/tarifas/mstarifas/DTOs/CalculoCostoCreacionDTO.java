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

    // private UUID camionId; // vacio si es calculo estimado

    // private double distanciaTotalKm;
    private double volumenContenedorM3;
    private double pesoContenedorKg;
    /*private double consumoPromedioLitro; // vacio si es estimado, del camion si es real
    private int cantidadDepositos; // para calculo estimado simplificado (1 día por depósito)
    private List<EstadiaDepositoDTO> estadiasDepositos; // para calculo real/total*/
    private List<TramoDTO> tramos;
    private String detalle;

    public double getDistanciaTotalKm() {
        return tramos.stream().mapToDouble(TramoDTO::getDistanciaKm).sum();
    }

    public int getCantidadDepositos() {
        return tramos.stream().filter(t -> t.getDepositoDestino() != null).toList().size();
    }

    public double getConsumoTotalLitros() {
        return tramos.stream()
                .mapToDouble(t -> t.getConsumoPromedioLitro() * t.getDistanciaKm())
                .sum();
    }
}