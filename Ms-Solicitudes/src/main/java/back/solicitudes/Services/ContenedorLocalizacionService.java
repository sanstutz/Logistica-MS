package back.solicitudes.Services;

import back.solicitudes.Models.ContenedorLocalizacion;
import back.solicitudes.Repositories.ContenedorLocalizacionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContenedorLocalizacionService {
    @Autowired
    private ContenedorLocalizacionRepository contenedorLocalizacionRepository;

    public List<ContenedorLocalizacion> findAll() {
        return contenedorLocalizacionRepository.findAll();
    }

    public ContenedorLocalizacion findById(UUID id) {
        return contenedorLocalizacionRepository.findById(id).orElse(null);
    }

    public ContenedorLocalizacion save(ContenedorLocalizacion contenedorLocalizacion) {
        return contenedorLocalizacionRepository.save(contenedorLocalizacion);
    }

    public ContenedorLocalizacion update(UUID id, ContenedorLocalizacion contenedorLocalizacionDetails) {
        ContenedorLocalizacion contenedorLocalizacion = contenedorLocalizacionRepository.findById(id).orElse(null);
        if (contenedorLocalizacion != null) {
            contenedorLocalizacion.setContenedor(contenedorLocalizacionDetails.getContenedor());
            contenedorLocalizacion.setDescripcion(contenedorLocalizacionDetails.getDescripcion());
            contenedorLocalizacion.setLat(contenedorLocalizacionDetails.getLat());
            contenedorLocalizacion.setLng(contenedorLocalizacionDetails.getLng());
            contenedorLocalizacion.setFechaRegistro(contenedorLocalizacionDetails.getFechaRegistro());
            contenedorLocalizacion.setTipo(contenedorLocalizacionDetails.getTipo());
            contenedorLocalizacion.setReferenciaId(contenedorLocalizacionDetails.getReferenciaId());
            return contenedorLocalizacionRepository.save(contenedorLocalizacion);
        }
        return null;
    }

    public ContenedorLocalizacion partialUpdate(UUID id, ContenedorLocalizacion contenedorLocalizacionDetails) {
        ContenedorLocalizacion contenedorLocalizacion = contenedorLocalizacionRepository.findById(id).orElse(null);
        if (contenedorLocalizacion != null) {
            if (contenedorLocalizacionDetails.getContenedor() != null) {
                contenedorLocalizacion.setContenedor(contenedorLocalizacionDetails.getContenedor());
            }
            if (contenedorLocalizacionDetails.getDescripcion() != null) {
                contenedorLocalizacion.setDescripcion(contenedorLocalizacionDetails.getDescripcion());
            }
            if (contenedorLocalizacionDetails.getLat() != null) {
                contenedorLocalizacion.setLat(contenedorLocalizacionDetails.getLat());
            }
            if (contenedorLocalizacionDetails.getLng() != null) {
                contenedorLocalizacion.setLng(contenedorLocalizacionDetails.getLng());
            }
            if (contenedorLocalizacionDetails.getFechaRegistro() != null) {
                contenedorLocalizacion.setFechaRegistro(contenedorLocalizacionDetails.getFechaRegistro());
            }
            if (contenedorLocalizacionDetails.getTipo() != null) {
                contenedorLocalizacion.setTipo(contenedorLocalizacionDetails.getTipo());
            }
            if (contenedorLocalizacionDetails.getReferenciaId() != null) {
                contenedorLocalizacion.setReferenciaId(contenedorLocalizacionDetails.getReferenciaId());
            }
            return contenedorLocalizacionRepository.save(contenedorLocalizacion);
        }
        return null;
    }


    public void deleteById(UUID id) {
        contenedorLocalizacionRepository.deleteById(id);
    }


}
