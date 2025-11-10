package back.flota.msflota.services;

import back.flota.msflota.DTOs.camion.*;
import back.flota.msflota.Mappers.CamionMapper;
import back.flota.msflota.models.Camion;
import back.flota.msflota.models.EstadoCamion;
import back.flota.msflota.models.Transportista;
import back.flota.msflota.repositories.CamionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class CamionService {
    @Autowired
    private CamionRepository camionRepository;

    @Autowired
    private TransportistaService transportistaService;



    public List<CamionDTO> findAll() {
        List<Camion> camiones = camionRepository.findAll();
        return CamionMapper.INSTANCE.camionToCamionDTO(camiones);
    }

    public CamionDetalleDTO findById(UUID id) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id)
        );
        return CamionMapper.INSTANCE.camionToCamionDetalleDTO(camion);
    }

    public CamionDTO save(CamionCreateDTO dto) {
        Camion camion = CamionMapper.INSTANCE.camionCreacionDTOToCamion(dto);

        if (camion.getAnio() >= LocalDate.now().getYear()) {
            throw new IllegalArgumentException("El año del camion no puede ser mayor o igual al año actual.");
        }

        Transportista transportista = transportistaService.findTransportistaById(dto.getTransportistaId());
        camion.setTransportista(transportista);

        camion.setEstado(EstadoCamion.DISPONIBLE);

        Camion savedCamion = camionRepository.save(camion);
        return CamionMapper.INSTANCE.camionToCamionDTO(savedCamion);
    }

    public CamionDTO update(UUID id, CamionCreateDTO camionDetails) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id)
        );

        Transportista transportista = transportistaService.findTransportistaById(camionDetails.getTransportistaId());
        camion.setTransportista(transportista);
        camion.setDominio(camionDetails.getDominio());
        camion.setMarca(camionDetails.getMarca());
        camion.setModelo(camionDetails.getModelo());
        camion.setCapacidadPeso(camionDetails.getCapacidadPeso());
        camion.setCapacidadVolumen(camionDetails.getCapacidadVolumen());
        camion.setAnio(camionDetails.getAnio());
        camion.setCostoBaseKm(camionDetails.getCostoBaseKm());
        camion.setConsumoPromedioLitro(camionDetails.getConsumoPromedioLitro());

        Camion updatedCamion = camionRepository.save(camion);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }

    public CamionDTO partialUpdate(UUID id, CamionPartialUpdateDTO camionDetails) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id)
        );

        if (camionDetails.getTransportistaId() != null) {
            Transportista transportista = transportistaService.findTransportistaById(camionDetails.getTransportistaId());
            camion.setTransportista(transportista);
        }

        if (camionDetails.getDominio() != null) {
            camion.setDominio(camionDetails.getDominio());
        }
        if (camionDetails.getMarca() != null) {
            camion.setMarca(camionDetails.getMarca());
        }
        if (camionDetails.getModelo() != null) {
            camion.setModelo(camionDetails.getModelo());
        }
        if (camionDetails.getCapacidadPeso() != null) {
            camion.setCapacidadPeso(camionDetails.getCapacidadPeso());
        }
        if (camionDetails.getCapacidadVolumen() != null) {
            camion.setCapacidadVolumen(camionDetails.getCapacidadVolumen());
        }
        if (camionDetails.getAnio() != null) {
            camion.setAnio(camionDetails.getAnio());
        }
        if (camionDetails.getConsumoPromedioLitro() != null) {
            camion.setConsumoPromedioLitro(camionDetails.getConsumoPromedioLitro());
        }
        if (camionDetails.getCostoBaseKm() != null) {
            camion.setCostoBaseKm(camionDetails.getCostoBaseKm());
        }

        Camion updatedCamion = camionRepository.save(camion);
        return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
    }

    public void deleteById(UUID id) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id)
        );
        camionRepository.delete(camion);
    }

    public CamionDTO updateEstado(UUID id, EstadoCamionUpdateDTO estado) {
        Camion camion = camionRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el camion con el Id: " + id)
        );
        try {
            EstadoCamion nuevoEstado = EstadoCamion.valueOf(estado.getEstado().toUpperCase());
            camion.setEstado(nuevoEstado);
            Camion updatedCamion = camionRepository.save(camion);
            return CamionMapper.INSTANCE.camionToCamionDTO(updatedCamion);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Estado de camion invalido: " + estado.getEstado());
        }
    }
}
