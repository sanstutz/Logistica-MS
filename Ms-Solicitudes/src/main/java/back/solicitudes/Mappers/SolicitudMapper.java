package back.solicitudes.Mappers;

import back.solicitudes.DTOs.solicitud.SolicitudCreacionDTO;
import back.solicitudes.DTOs.solicitud.SolicitudDTO;
import back.solicitudes.DTOs.solicitud.SolicitudDetalleDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import back.solicitudes.Models.Solicitud;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "default")
public interface SolicitudMapper {

    SolicitudMapper INSTANCE = Mappers.getMapper(SolicitudMapper.class);

    // ---- LISTADO RESUMEN ----
    @Mapping(target = "estadoNombre",
            expression = "java(solicitud.getEstado() != null ? solicitud.getEstado().getDisplayName() : \"Sin estado\")")
    SolicitudResumenDTO solicitudToSolicitudResumenDTO(Solicitud solicitud);

    List<SolicitudResumenDTO> solicitudToSolicitudResumenDTO(List<Solicitud> solicitudes);

    // ---- CREACIÓN DE ENTIDAD ----
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente", ignore = true) // se setea manualmente luego
    @Mapping(target = "contenedor", ignore = true) // se crea luego
    @Mapping(target = "numeroSerial", ignore = true)
    @Mapping(target = "fechaSolicitud", ignore = true)
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "costoEstimado", ignore = true)
    @Mapping(target = "tiempoEstimadoMin", ignore = true)
    @Mapping(target = "costoFinal", ignore = true)
    @Mapping(target = "tiempoRealMin", ignore = true)
    @Mapping(target = "rutaId", ignore = true) // no existe en el DTO, se ignora
    Solicitud toEntity(SolicitudCreacionDTO dto);

    // ---- DETALLE COMPLETO ----
    SolicitudDetalleDTO toDetalleDTO(Solicitud solicitud);

    // ---- CONVERSIÓN A DTO SIMPLE ----
    @Mapping(target = "contenedorId", source = "contenedor.id")
    @Mapping(target = "clienteId", source = "cliente.id")
    SolicitudDTO toSolicitudDTO(Solicitud solicitud);

    @Mapping(target = "contenedorId", source = "contenedor.id")
    @Mapping(target = "clienteId", source = "cliente.id")
    List<SolicitudDTO> toSolicitudDTO(List<Solicitud> solicitudes);
}
