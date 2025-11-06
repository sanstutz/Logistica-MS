package back.solicitudes.Mappers;

import back.solicitudes.DTOs.solicitud.SolicitudCreacionDTO;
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

    @Mapping(target = "estadoNombre", expression = "java(solicitud.getEstado() != null ? solicitud.getEstado().getNombre() : \"Sin estado\")")
    SolicitudResumenDTO solicitudToSolicitudResumenDTO(Solicitud solicitud);

    List<SolicitudResumenDTO> solicitudToSolicitudResumenDTO(List<Solicitud> solicitudes);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "cliente.id", source = "clienteId")
    @Mapping(target = "contenedor.id", source = "contenedorId")
    @Mapping(target = "numeroSerial", expression = "java(java.util.UUID.randomUUID().toString())")
    @Mapping(target = "fechaSolicitud", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "estado", ignore = true)
    @Mapping(target = "costoEstimado", ignore = true)
    @Mapping(target = "tiempoEstimadoMin", ignore = true)
    @Mapping(target = "costoFinal", ignore = true)
    @Mapping(target = "tiempoRealMin", ignore = true)
    Solicitud toEntity(SolicitudCreacionDTO dto);

    @Mapping(target = "estadoNombre", expression = "java(solicitud.getEstado() != null ? solicitud.getEstado().getNombre() : \"Sin estado\")")
    @Mapping(target = "cliente", source = "cliente")
    @Mapping(target = "contenedor", source = "contenedor")
    SolicitudDetalleDTO toDetalleDTO(Solicitud solicitud);
}