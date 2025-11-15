package back.tarifas.mstarifas.DTOs;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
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
    private List<TramoCostoCreacionDTO> tramos;
    private String detalle;

    @Schema(hidden = true)
    @JsonIgnore
    public double getDistanciaTotalKm() {
        return tramos.stream().mapToDouble(TramoCostoCreacionDTO::getDistanciaKm).sum();
    }

    @Schema(hidden = true)
    @JsonIgnore
    public int getCantidadDepositos() {
        return tramos.stream().filter(t -> t.getDepositoDestino() != null).toList().size();
    }

    @Schema(hidden = true)
    @JsonIgnore
    public double getConsumoTotalLitros() {
        return tramos.stream()
                .mapToDouble(t -> t.getConsumoPromedioLitro() * t.getDistanciaKm())
                .sum();
    }
}