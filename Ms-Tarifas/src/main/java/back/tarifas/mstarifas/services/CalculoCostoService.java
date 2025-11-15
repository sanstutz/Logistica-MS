package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.DTOs.CalculoCostoCreacionDTO;
import back.tarifas.mstarifas.DTOs.EstadiaDepositoDTO;
import back.tarifas.mstarifas.DTOs.TramoCostoCreacionDTO;
import back.tarifas.mstarifas.Mappers.CalculoCostoMapper;
import back.tarifas.mstarifas.models.CalculoCosto;
import back.tarifas.mstarifas.models.TipoCalculo;
import back.tarifas.mstarifas.repositories.CalculoCostoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CalculoCostoService {
    @Autowired
    private CalculoCostoRepository repository;

    @Autowired
    private TarifaContenedorService tarifaContenedorService;

    @Autowired
    private TarifaDepositoService tarifaDepositoService;

    @Autowired
    private TarifaCamionService tarifaCamionService;

    @Autowired
    private ConfiguracionGlobalService configuracionService;

    public CalculoCosto save(CalculoCosto calculo) {
        return repository.save(calculo);
    }

    public CalculoCosto findById(UUID id) {
        return repository.findById(id).orElse(null);
    }

    public List<CalculoCosto> findBySolicitud(UUID solicitudId) {
        return repository.findBySolicitudId(solicitudId);
    }

    public List<TipoCalculo> getTiposCalculo() {
        return List.of(TipoCalculo.values());
    }

    public CalculoCosto calculoEstimado(CalculoCostoCreacionDTO dto) {

        double costoKmBase = tarifaContenedorService.getCostoPorKmBase(
                dto.getVolumenContenedorM3(),
                dto.getPesoContenedorKg()
        );

        double consumoPromedio = configuracionService.obtenerConsumoPromedio();
        double valorLitroCombustible = configuracionService.obtenerPrecioCombustible();

        double costoEstadiaTotal = calcularCostoEstadiasSimplificado(dto.getCantidadDepositos()); // podria hacer el calculo real

        double consumoTotalLitros = consumoPromedio * dto.getDistanciaTotalKm();
        double costoCombustible = consumoTotalLitros * valorLitroCombustible;

        double cargoGestion = calcularCargoGestion(dto.getTramos().size());

        double costoTotal =
                (costoKmBase * dto.getDistanciaTotalKm()) +
                        costoCombustible +
                        costoEstadiaTotal +
                        cargoGestion;

        CalculoCosto calculo = CalculoCosto.builder()
                .solicitudId(dto.getSolicitudId())
                .rutaId(dto.getRutaId())
                .tipoCalculo(TipoCalculo.ESTIMADO)
                .distanciaTotalKm(dto.getDistanciaTotalKm())
                .pesoContenedorKg(dto.getPesoContenedorKg())
                .volumenContenedorM3(dto.getVolumenContenedorM3())
                .costoKmBase(costoKmBase)
                .costoPorKmCamion(0.0)
                .consumoCombustibleTotalLitros(consumoTotalLitros)
                .valorLitroCombustible(valorLitroCombustible)
                .costoCombustibleTotal(consumoTotalLitros * valorLitroCombustible)
                .costoEstadiaTotal(costoEstadiaTotal)
                .costoTotal(costoTotal)
                .detalle("Cálculo estimado (valores promedio)")
                .fechaCalculo(LocalDateTime.now())
                .build();

        return save(calculo);
    }


    public CalculoCosto calculoTotal(CalculoCostoCreacionDTO dto) {

        // 1️⃣ Datos reales del camión y configuración
        double valorLitroCombustible = configuracionService.obtenerPrecioCombustible();
        // el costo es del camion mas caro
        double costoKmCamion = dto.getTramos().stream()
                                                .mapToDouble(t ->
                                                    tarifaCamionService.getCostoPorKm(t.getCamionId(), dto.getVolumenContenedorM3(), dto.getPesoContenedorKg()))
                                                .max().orElse(0.0);
        

        // 2️⃣ Estadías reales
        double costoEstadiaTotal = calcularCostoEstadia(dto.getTramos());

        // 3️⃣ Consumo real de combustible
        double consumoTotalLitros = dto.getConsumoTotalLitros();
        double costoCombustible = consumoTotalLitros * valorLitroCombustible;

        // 4️⃣ Cargos fijos por tramo
        double cargoGestion = calcularCargoGestion(dto.getTramos().size());

        // 5️⃣ Costo final total
        double costoTotal =
                (costoKmCamion * dto.getDistanciaTotalKm()) +
                        costoCombustible +
                        costoEstadiaTotal +
                        cargoGestion;

        // 6️⃣ Crear y guardar registro
        CalculoCosto calculo = CalculoCosto.builder()
                .solicitudId(dto.getSolicitudId())
                .rutaId(dto.getRutaId())
                .tipoCalculo(TipoCalculo.TOTAL)
                .distanciaTotalKm(dto.getDistanciaTotalKm())
                .pesoContenedorKg(dto.getPesoContenedorKg())
                .volumenContenedorM3(dto.getVolumenContenedorM3())
                .costoKmBase(0.0) // costo base genérico no aplica
                .costoPorKmCamion(costoKmCamion)
                .consumoCombustibleTotalLitros(consumoTotalLitros)
                .valorLitroCombustible(valorLitroCombustible)
                .costoCombustibleTotal(costoCombustible)
                .costoEstadiaTotal(costoEstadiaTotal)
                .detalle("Cálculo real según datos de viaje")
                .fechaCalculo(LocalDateTime.now())
                .build();

        calculo.setCostoTotal(costoTotal);
        return save(calculo);
    }

    /** Estimado: asume 1 día por depósito */
    double calcularCostoEstadiasSimplificado(int cantidadDepositos) {
        if (cantidadDepositos <= 0) return 0.0;
        double tarifaPromedio = tarifaDepositoService.getTarifaPromedioDeposito();
        return tarifaPromedio * cantidadDepositos;
    }

    /** Real: suma (tarifa diaria × días de estadía) */
    double calcularCostoEstadia(Iterable<TramoCostoCreacionDTO> tramos) {
        double total = 0.0;
        for (TramoCostoCreacionDTO e : tramos) {
            if (e.getDepositoDestino() == null) continue; // no hay estadía
            double tarifa = tarifaDepositoService.getCostoEstadiaDiaria(e.getDepositoDestino());
            total += tarifa * e.getDiasEstadia();
        }
        return total;
    }

    /** Cargo fijo por tramo (puede parametrizarse) */
    double calcularCargoGestion(int cantidadTramos) {
        if (cantidadTramos <= 0) return 0.0;
        // double cargoPorTramo = 1000.0; // valor fijo configurable
        double cargoPorTramo = configuracionService.obtenerCargoFijoPorTramo();
        return cargoPorTramo * cantidadTramos;
    }
}
