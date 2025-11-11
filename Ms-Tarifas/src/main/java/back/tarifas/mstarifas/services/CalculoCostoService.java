package back.tarifas.mstarifas.services;

import back.tarifas.mstarifas.DTOs.CalculoCostoCreacionDTO;
import back.tarifas.mstarifas.DTOs.CalculoCostoDTO;
import back.tarifas.mstarifas.DTOs.EstadiaDepositoDTO;
import back.tarifas.mstarifas.Mappers.CalculoCostoMapper;
import back.tarifas.mstarifas.models.CalculoCosto;
import back.tarifas.mstarifas.models.TipoCalculo;
import back.tarifas.mstarifas.repositories.CalculoCostoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CalculoCostoService {
    @Autowired
    private CalculoCostoRepository repository;

    @Autowired
    private CalculoCostoMapper mapper;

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
        BigDecimal costoKmBase = tarifaContenedorService.getCostoPorKmBase(dto.getVolumenContenedorM3(),
                dto.getPesoContenedorKg());
        BigDecimal valorLitroCombustible = BigDecimal.valueOf(configuracionService.obtenerPrecioCombustible());
        BigDecimal costoEstadiaTotal = calcularCostoEstadia(dto.getEstadiasDepositos());
        CalculoCosto calculo = new CalculoCosto(
                dto.getSolicitudId(),
                dto.getRutaId(),
                TipoCalculo.ESTIMADO,
                dto.getDistanciaTotalKm(),
                dto.getPesoContenedorKg(),
                dto.getVolumenContenedorM3(),
                costoKmBase,
                BigDecimal.ZERO, // costo del camion no aplica en estimado
                configuracionService.obtenerConsumoPromedio() * dto.getDistanciaTotalKm(),
                valorLitroCombustible,
                costoEstadiaTotal,
                dto.getDetalle(),
                LocalDateTime.now());
        return save(calculo);
    }

    public CalculoCosto calculoTotal(CalculoCostoCreacionDTO dto) {
        BigDecimal costoKmBasePorCamion = tarifaCamionService.getCostoPorKm(dto.getCamionId(),
                dto.getVolumenContenedorM3());
        BigDecimal valorLitroCombustible = BigDecimal.valueOf(configuracionService.obtenerPrecioCombustible());
        BigDecimal costoEstadiaTotal = calcularCostoEstadia(dto.getEstadiasDepositos());
        CalculoCosto calculo = new CalculoCosto(
                dto.getSolicitudId(),
                dto.getRutaId(),
                TipoCalculo.TOTAL,
                dto.getDistanciaTotalKm(),
                dto.getPesoContenedorKg(),
                dto.getVolumenContenedorM3(),
                BigDecimal.ZERO, // costo base generico no aplica en calculo real
                costoKmBasePorCamion,
                dto.getConsumoPromedioLitro() * dto.getDistanciaTotalKm(),
                valorLitroCombustible,
                costoEstadiaTotal,
                dto.getDetalle(),
                LocalDateTime.now());
        return save(calculo);
    }

    BigDecimal calcularCostoEstadia(Iterable<EstadiaDepositoDTO> estadias) {
        BigDecimal costoEstadiaTotal = BigDecimal.ZERO;
        for (EstadiaDepositoDTO estadia : estadias) {
            BigDecimal tarifaDiaria = tarifaDepositoService.getCostoEstadiaDiaria(estadia.getDepositoId());
            costoEstadiaTotal = costoEstadiaTotal
                    .add(tarifaDiaria.multiply(BigDecimal.valueOf(estadia.getDiasEstadia())));
        }
        return costoEstadiaTotal;
    }
}