package back.rutas.Services;

import back.rutas.DTOs.Ruta.*;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.Mappers.Ruta.RutaMapper;
import back.rutas.Mappers.Tramo.TramoMapper;
import back.rutas.Models.EstadoRuta;
import back.rutas.Models.Ruta;
import back.rutas.Repositories.RutaRepository;
import jakarta.persistence.EntityNotFoundException;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RutaService {
    @Autowired
    private RutaRepository rutaRepository;

    public List<RutaGetDTO> findAll() {
        return RutaMapper.INSTANCE.toGetDTOList(rutaRepository.findAll());
    }

    public RutaDetalleGetDTO findById(UUID id) throws EntityNotFoundException {
        Ruta ruta = rutaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe ruta con ese id"));

        return RutaMapper.INSTANCE.toDetalleGetDTO(ruta);
    }

    @Transactional
    public RutaGetDTO save(RutaPostDTO ruta) {
        Ruta nuevaRuta = RutaMapper.INSTANCE.toEntity(ruta);

        // validar que exista la solicitud a asociar


        Ruta savedRuta = rutaRepository.save(nuevaRuta);

        return RutaMapper.INSTANCE.toGetDTO(savedRuta);
    }

    @Transactional
    public void deleteById(@NonNull UUID id) {
        Ruta ruta = rutaRepository.findById(id)
            .orElseThrow(
                    () -> new EntityNotFoundException("No existe ruta con el id: " + id)
            );
        rutaRepository.delete(ruta);
    }

    public RutaGetDTO update(@NonNull UUID id, RutaPostDTO dto) throws EntityNotFoundException {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id)
        );
        ruta.setDireccionOrigen(dto.getDireccionOrigen());
        ruta.setDireccionDestino(dto.getDireccionDestino());
        ruta.setLatitudOrigen(dto.getLatitudOrigen());
        ruta.setLongitudOrigen(dto.getLongitudOrigen());
        ruta.setLatitudDestino(dto.getLatitudDestino());
        ruta.setLongitudDestino(dto.getLongitudDestino());
        Ruta updatedRuta = rutaRepository.save(ruta);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    // IMPORTANTE: usar las clases wrapper en vez de los primitivos para permitir null y evitar NullPointerException
    public RutaGetDTO partialUpdate(@NonNull UUID id, RutaPatchDTO dto) throws EntityNotFoundException {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id)
        );
        if (dto.getDireccionOrigen() != null) {
            ruta.setDireccionOrigen(dto.getDireccionOrigen());
        }
        if (dto.getDireccionDestino() != null) {
            ruta.setDireccionDestino(dto.getDireccionDestino());
        }
        if (dto.getLatitudOrigen() != null) {
            ruta.setLatitudOrigen(dto.getLatitudOrigen());
        }
        if (dto.getLongitudOrigen() != null) {
            ruta.setLongitudOrigen(dto.getLongitudOrigen());
        }
        if (dto.getLatitudDestino() != null) {
            ruta.setLatitudDestino(dto.getLatitudDestino());
        }
        if (dto.getLongitudDestino() != null) {
            ruta.setLongitudDestino(dto.getLongitudDestino());
        }
        Ruta updatedRuta = rutaRepository.save(ruta);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    public RutaGetDTO setEstado(@NonNull UUID id, RutaEstadoDTO dto) throws EntityNotFoundException {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id)
        );
        EstadoRuta estado = EstadoRuta.valueOf(dto.getEstado().toUpperCase());
        ruta.setEstado(estado);
        Ruta updatedRuta = rutaRepository.save(ruta);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    public List<TramoGetDTO> findTramosInRutaById(@NonNull UUID id) throws EntityNotFoundException {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id)
        );
        return TramoMapper.INSTANCE.toDTO(ruta.getTramos());
    }
}

