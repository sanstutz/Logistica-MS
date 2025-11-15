package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.DTOs.CalculoCostoCreacionDTO;
import back.tarifas.mstarifas.DTOs.EstadiaDepositoDTO;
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

    /* =====================================================
     * MÉTODOS CRUD
     * ===================================================== */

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


    /* =====================================================
     * CÁLCULO ESTIMADO
     * ===================================================== */
    public CalculoCosto calculoEstimado(CalculoCostoCreacionDTO dto) {

        // 1️⃣ Datos base: costo por km según contenedor
        double costoKmBase = tarifaContenedorService.getCostoPorKmBase(
                dto.getVolumenContenedorM3(),
                dto.getPesoContenedorKg()
        );

        // 2️⃣ Buscar camión más apto y económico
        double costoKmCamion = tarifaCamionService.getCostoPorKmAproximado(
                dto.getVolumenContenedorM3(),
                dto.getPesoContenedorKg()
        );

        // 3️⃣ Configuración global
        double consumoPromedio = configuracionService.obtenerConsumoPromedio();
        double valorLitroCombustible = configuracionService.obtenerPrecioCombustible();

        // 4️⃣ Costos de estadías (simplificado: 1 día por depósito)
        double costoEstadiaTotal = calcularCostoEstadiasSimplificado(dto.getCantidadDepositos());

        // 5️⃣ Consumo y combustible total
        double consumoTotalLitros = consumoPromedio * dto.getDistanciaTotalKm();
        double costoCombustible = consumoTotalLitros * valorLitroCombustible;

        // 6️⃣ Cargo de gestión
        double cargoGestion = calcularCargoGestion(dto.getCantidadDepositos() + 1);

        // 7️⃣ Costo total estimado
        double costoTotal =
                (costoKmCamion * dto.getDistanciaTotalKm()) +
                        costoCombustible +
                        costoEstadiaTotal +
                        cargoGestion;

        // 8️⃣ Crear y guardar registro
        CalculoCosto calculo = CalculoCosto.builder()
                .solicitudId(dto.getSolicitudId())
                .rutaId(dto.getRutaId())
                .tipoCalculo(TipoCalculo.ESTIMADO)
                .distanciaTotalKm(dto.getDistanciaTotalKm())
                .pesoContenedorKg(dto.getPesoContenedorKg())
                .volumenContenedorM3(dto.getVolumenContenedorM3())
                .costoKmBase(costoKmBase)
                .costoPorKmCamion(costoKmCamion)
                .consumoCombustibleTotalLitros(consumoTotalLitros)
                .valorLitroCombustible(valorLitroCombustible)
                .costoCombustibleTotal(costoCombustible)
                .costoEstadiaTotal(costoEstadiaTotal)
                .costoTotal(costoTotal)
                .detalle("Cálculo estimado (valores promedio, camión más apto)")
                .fechaCalculo(LocalDateTime.now())
                .build();

        return save(calculo);
    }


    /* =====================================================
     * CÁLCULO REAL / TOTAL
     * ===================================================== */
    public CalculoCosto calculoTotal(CalculoCostoCreacionDTO dto) {

        // 1️⃣ Datos reales del camión y configuración
        double costoKmCamion = tarifaCamionService.getCostoPorKm(
                dto.getCamionId(),
                dto.getVolumenContenedorM3(),
                dto.getPesoContenedorKg()
        );

        double valorLitroCombustible = configuracionService.obtenerPrecioCombustible();

        // 2️⃣ Estadías reales
        double costoEstadiaTotal = calcularCostoEstadia(dto.getEstadiasDepositos());

        // 3️⃣ Consumo real de combustible
        double consumoTotalLitros = dto.getConsumoPromedioLitro() * dto.getDistanciaTotalKm();
        double costoCombustible = consumoTotalLitros * valorLitroCombustible;

        // 4️⃣ Cargo fijo por tramo
        double cargoGestion = calcularCargoGestion(dto.getCantidadTramos());

        // 5️⃣ Costo final total
        double costoTotal =
                (costoKmCamion * dto.getDistanciaTotalKm()) +
                        costoCombustible +
                        costoEstadiaTotal +
                        cargoGestion;

        // 6️⃣ Crear y guardar registro
        CalculoCosto calculo = new CalculoCosto(
                dto.getSolicitudId(),
                dto.getRutaId(),
                TipoCalculo.TOTAL,
                dto.getDistanciaTotalKm(),
                dto.getPesoContenedorKg(),
                dto.getVolumenContenedorM3(),
                0.0, // costo base no aplica al real
                costoKmCamion,
                consumoTotalLitros,
                valorLitroCombustible,
                costoEstadiaTotal,
                "Cálculo real según datos del viaje",
                LocalDateTime.now()
        );

        calculo.setCostoTotal(costoTotal);
        return save(calculo);
    }


    /* =====================================================
     * UTILIDADES
     * ===================================================== */

    /** Estimado: asume 1 día de estadía por depósito */
    double calcularCostoEstadiasSimplificado(int cantidadDepositos) {
        if (cantidadDepositos <= 0) return 0.0;
        double tarifaPromedio = tarifaDepositoService.getTarifaPromedioDeposito();
        return tarifaPromedio * cantidadDepositos;
    }

    /** Real: suma (tarifa diaria × días de estadía) */
    double calcularCostoEstadia(Iterable<EstadiaDepositoDTO> estadias) {
        double total = 0.0;
        for (EstadiaDepositoDTO e : estadias) {
            double tarifa = tarifaDepositoService.getCostoEstadiaDiaria(e.getDepositoId());
            total += tarifa * e.getDiasEstadia();
        }
        return total;
    }

    /** Cargo fijo por tramo (puede parametrizarse globalmente) */
    double calcularCargoGestion(int cantidadTramos) {
        if (cantidadTramos <= 0) return 0.0;
        double cargoPorTramo = configuracionService.obtenerCargoGestionTramo(); // configurable global
        return cargoPorTramo * cantidadTramos;
    }
}
