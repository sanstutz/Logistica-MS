package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.DTOs.CalculoCostoCreacionDTO;
import back.tarifas.mstarifas.DTOs.TramoCostoCreacionDTO;
import back.tarifas.mstarifas.models.CalculoCosto;
import back.tarifas.mstarifas.models.TipoCalculo;
import back.tarifas.mstarifas.repositories.CalculoCostoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CalculoCostoService {

    private static final Logger log = LoggerFactory.getLogger(CalculoCostoService.class);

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
        log.info("Guardando cálculo de costo para solicitud: {}", calculo.getSolicitudId());
        CalculoCosto saved = repository.save(calculo);
        log.info("Cálculo de costo guardado exitosamente con id: {}", saved.getId());
        return saved;
    }

    public CalculoCosto findById(UUID id) {
        log.info("Buscando cálculo de costo con id: {}", id);
        CalculoCosto calculo = repository.findById(id).orElse(null);
        if (calculo != null) {
            log.info("Cálculo de costo encontrado con id: {}", id);
        } else {
            log.warn("Cálculo de costo no encontrado con id: {}", id);
        }
        return calculo;
    }

    public List<CalculoCosto> findBySolicitud(UUID solicitudId) {
        log.info("Buscando cálculos de costo para solicitud: {}", solicitudId);
        List<CalculoCosto> calculos = repository.findBySolicitudId(solicitudId);
        log.info("Se encontraron {} cálculos para la solicitud: {}", calculos.size(), solicitudId);
        return calculos;
    }

    public List<TipoCalculo> getTiposCalculo() {
        log.info("Obteniendo tipos de cálculo disponibles");
        List<TipoCalculo> tipos = List.of(TipoCalculo.values());
        log.info("Se obtuvieron {} tipos de cálculo", tipos.size());
        return tipos;
    }

    public CalculoCosto calculoEstimado(CalculoCostoCreacionDTO dto) {
        log.info("Iniciando cálculo estimado para solicitud: {}", dto.getSolicitudId());

        double costoKmBase = tarifaContenedorService.getCostoPorKmBase(
                dto.getVolumenContenedorM3(),
                dto.getPesoContenedorKg()
        );
        log.debug("Costo por km base calculado: {}", costoKmBase);

        double consumoPromedio = configuracionService.obtenerConsumoPromedio();
        double valorLitroCombustible = configuracionService.obtenerPrecioCombustible();
        log.debug("Consumo promedio: {}, Valor litro combustible: {}", consumoPromedio, valorLitroCombustible);

        double costoEstadiaTotal = calcularCostoEstadiasSimplificado(dto.getCantidadDepositos());
        log.debug("Costo estadía total: {}", costoEstadiaTotal);

        double consumoTotalLitros = consumoPromedio * dto.getDistanciaTotalKm();
        double costoCombustible = consumoTotalLitros * valorLitroCombustible;
        log.debug("Consumo total litros: {}, Costo combustible: {}", consumoTotalLitros, costoCombustible);

        double cargoGestion = calcularCargoGestion(dto.getTramos().size());
        log.debug("Cargo gestión: {}", cargoGestion);

        double costoTotal =
                (costoKmBase * dto.getDistanciaTotalKm()) +
                        costoCombustible +
                        costoEstadiaTotal +
                        cargoGestion;
        log.info("Costo total estimado calculado: {}", costoTotal);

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

        log.info("Cálculo estimado completado para solicitud: {}", dto.getSolicitudId());
        return save(calculo);
    }


    public CalculoCosto calculoTotal(CalculoCostoCreacionDTO dto) {
        log.info("Iniciando cálculo total para solicitud: {}", dto.getSolicitudId());

        // 1️⃣ Datos reales del camión y configuración
        double valorLitroCombustible = configuracionService.obtenerPrecioCombustible();
        // el costo es del camion mas caro
        double costoKmCamion = dto.getTramos().stream()
                                                .mapToDouble(t ->
                                                    tarifaCamionService.getCostoPorKm(t.getCamionId(), dto.getVolumenContenedorM3(), dto.getPesoContenedorKg()))
                                                .max().orElse(0.0);
        log.debug("Costo por km camión (más caro): {}", costoKmCamion);

        // 2️⃣ Estadías reales
        double costoEstadiaTotal = calcularCostoEstadia(dto.getTramos());
        log.debug("Costo estadía total (real): {}", costoEstadiaTotal);

        // 3️⃣ Consumo real de combustible
        double consumoTotalLitros = dto.getConsumoTotalLitros();
        double costoCombustible = consumoTotalLitros * valorLitroCombustible;
        log.debug("Consumo total litros: {}, Costo combustible: {}", consumoTotalLitros, costoCombustible);

        // 4️⃣ Cargos fijos por tramo
        double cargoGestion = calcularCargoGestion(dto.getTramos().size());
        log.debug("Cargo gestión: {}", cargoGestion);

        // 5️⃣ Costo final total
        double costoTotal =
                (costoKmCamion * dto.getDistanciaTotalKm()) +
                        costoCombustible +
                        costoEstadiaTotal +
                        cargoGestion;
        log.info("Costo total real calculado: {}", costoTotal);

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
        log.info("Cálculo total completado para solicitud: {}", dto.getSolicitudId());
        return save(calculo);
    }

    /** Estimado: asume 1 día por depósito */
    double calcularCostoEstadiasSimplificado(int cantidadDepositos) {
        log.debug("Calculando costo de estadías simplificado para {} depósitos", cantidadDepositos);
        if (cantidadDepositos <= 0) return 0.0;
        double tarifaPromedio = tarifaDepositoService.getTarifaPromedioDeposito();
        double costo = tarifaPromedio * cantidadDepositos;
        log.debug("Costo estadías simplificado: {}", costo);
        return costo;
    }

    /** Real: suma (tarifa diaria × días de estadía) */
    double calcularCostoEstadia(Iterable<TramoCostoCreacionDTO> tramos) {
        log.debug("Calculando costo de estadía real por tramos");
        double total = 0.0;
        for (TramoCostoCreacionDTO e : tramos) {
            if (e.getDepositoDestino() == null) continue; // no hay estadía
            double tarifa = tarifaDepositoService.getCostoEstadiaDiaria(e.getDepositoDestino());
            total += tarifa * e.getDiasEstadia();
        }
        log.debug("Costo estadía real total: {}", total);
        return total;
    }

    /** Cargo fijo por tramo (puede parametrizarse) */
    double calcularCargoGestion(int cantidadTramos) {
        log.debug("Calculando cargo de gestión para {} tramos", cantidadTramos);
        if (cantidadTramos <= 0) return 0.0;
        // double cargoPorTramo = 1000.0; // valor fijo configurable
        double cargoPorTramo = configuracionService.obtenerCargoFijoPorTramo();
        double cargo = cargoPorTramo * cantidadTramos;
        log.debug("Cargo gestión total: {}", cargo);
        return cargo;
    }
}
