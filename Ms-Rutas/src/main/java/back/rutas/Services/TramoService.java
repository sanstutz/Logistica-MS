package back.rutas.Services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

import back.rutas.DTOs.DistanciaGetDTO;
import back.rutas.DTOs.Tramo.TramoCamionPatchDTO;
import back.rutas.DTOs.Tramo.TramoDetalleDTO;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.DTOs.Tramo.TramoPostDTO;
import back.rutas.Mappers.Tramo.TramoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;
import back.rutas.DTOs.DistanciaDTO;
import back.rutas.Models.EstadoTramo;
import back.rutas.Models.Ruta;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.TramoRepository;

@Service
public class TramoService {
    @Autowired
    private TramoRepository tramoRepository;

    @Autowired
    private EstadoTramoService estadoTramoService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private GeoService geoService;


    public TramoDetalleDTO findById(@NonNull UUID id) throws EntityNotFoundException {
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontro tramo con ese id"));

        return TramoMapper.INSTANCE.toDetalleDTO(tramo);
    }

    public Tramo save(@NonNull Tramo tramo) {
        return tramoRepository.save(tramo);
    }

    public void deleteById(@NonNull UUID id) {
        Tramo tramo = tramoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No se encontro tramo con ese id"));
        tramoRepository.delete(tramo);
    }

    // no lo guarda porque los tramos cuando se crean se agregan a una ruta, y si no pasa la validacion se debe descartar sin persistir
    // lo guarda el rutaService luego de que pase las validaciones
    public Tramo createTramo(TramoPostDTO dto) throws Exception {


        DistanciaGetDTO distanciaGetDTO = new DistanciaGetDTO();
        distanciaGetDTO.setDestinoLat(dto.getLatitudDestino());
        distanciaGetDTO.setDestinoLon(dto.getLongitudDestino());
        distanciaGetDTO.setOrigenLat(dto.getLatitudOrigen());
        distanciaGetDTO.setOrigenLon(dto.getLongitudOrigen());


        // Calculo distancia y duración estimadas usando el servicio de geolocalización
        DistanciaDTO distancia = geoService.calcularDistancia(distanciaGetDTO);

        // Construyo el tramo usando los datos del DTO
        Tramo tramo = new Tramo();
        tramo.setRuta(dto.getRuta());
        tramo.setOrden(dto.getOrden());
        tramo.setTipo(dto.getTipo());
        tramo.setLatitudOrigen(dto.getLatitudOrigen());
        tramo.setLongitudOrigen(dto.getLongitudOrigen());
        tramo.setLatitudDestino(dto.getLatitudDestino());
        tramo.setDescripcionOrigen(dto.getDescripcionOrigen());
        tramo.setDescripcionDestino(dto.getDescripcionDestino());
        tramo.setLongitudDestino(dto.getLongitudDestino());
        tramo.setDistancia(distancia.getKilometros());

        if (dto.getDepositoOrigenId() != null) {
            tramo.setDepositoOrigenId(dto.getDepositoOrigenId());
        }
        if (dto.getDepositoDestinoId() != null) {
            tramo.setDepositoDestinoId(dto.getDepositoDestinoId());
        }
        LocalDateTime fechaEstimadaInicio = LocalDateTime.now().plusDays(dto.getOrden() - 1);
        tramo.setFechaEstimadaInicio(fechaEstimadaInicio.toLocalDate());
        LocalDateTime fechaEstimadaFin = fechaEstimadaInicio.plusMinutes(distancia.getDuracion());
        tramo.setFechaEstimadaFin(fechaEstimadaFin.toLocalDate());

        tramo.setEstado(EstadoTramo.PENDIENTE);

        return tramo;
    }


    public TramoGetDTO asignarCamionToTramo(@NonNull UUID id, @NonNull TramoCamionPatchDTO dto){
        Tramo tramo = tramoRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro tramo con ese id")
        );
        // Verificar si el camion existe en el servicio de rutas
        tramo.setCamionId(dto.getCamionId());
        tramo = tramoRepository.save(tramo);
        return TramoMapper.INSTANCE.toDTO(tramo);
    }

    public TramoGetDTO iniciarTramo(@NonNull UUID id)  {
        Tramo tramo = tramoRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro tramo con ese id")
        );
        tramo.setFechaRealInicio(LocalDate.now());
        tramo.setEstado(EstadoTramo.INICIADO);
        tramo = tramoRepository.save(tramo);
        return TramoMapper.INSTANCE.toDTO(tramo);
    }

    public TramoGetDTO finalizarTramo(@NonNull UUID id) {
        Tramo tramo = tramoRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro tramo con ese id")
        );
        tramo.setFechaRealFin(LocalDate.now());
        tramo.setEstado(EstadoTramo.FINALIZADO);
        tramo = tramoRepository.save(tramo);
        return TramoMapper.INSTANCE.toDTO(tramo);
    }
}
