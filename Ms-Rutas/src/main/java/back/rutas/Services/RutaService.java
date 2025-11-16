package back.rutas.Services;

import back.rutas.DTOs.*;
import back.rutas.DTOs.Camiones.CamionDTO;
import back.rutas.DTOs.Ruta.*;
import back.rutas.DTOs.Solicitudes.ContenedorResumenDTO;
import back.rutas.DTOs.Solicitudes.SolicitudGetDTO;
import back.rutas.DTOs.Tarifa.CalculoCostoCreacionDto;
import back.rutas.DTOs.Tarifa.CalculoCostoDto;
import back.rutas.DTOs.Tarifa.TramoTarifaDto;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.DTOs.Tramo.TramoPostDTO;
import back.rutas.DTOs.Tramo.TramoTentativoGetDTO;
import back.rutas.Events.TramoCambioEstadoEvent;
import back.rutas.Mappers.Ruta.RutaMapper;
import back.rutas.Mappers.Tramo.TramoMapper;
import back.rutas.Models.EstadoRuta;
import back.rutas.Models.EstadoTramo;
import back.rutas.Models.Ruta;
import back.rutas.Models.TipoTramo;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.RutaRepository;
import jakarta.persistence.EntityNotFoundException;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class RutaService {
    @Autowired
    private RutaRepository rutaRepository;

    @Autowired
    private GeoService geoService;

    @Autowired
    private TramoService tramoService;

    @Autowired
    private RestClient restClientDepositos;

    @Autowired
    private RestClient restClientTarifas;

    @Autowired
    private RestClient restClientCamiones;

    @Autowired
    private RestClient restClientSolicitudes;

    private static final double DURACION_MAXIMA_TRAMO = 240;

    public List<RutaGetDTO> findAll() {
        return RutaMapper.INSTANCE.toGetDTOList(rutaRepository.findAll());
    }

    public RutaDetalleGetDTO findById(UUID id) throws EntityNotFoundException {
        Ruta ruta = rutaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe ruta con ese id"));

        return RutaMapper.INSTANCE.toDetalleGetDTO(ruta);
    }

    @Transactional
    public Ruta save(RutaPostDTO dto) {
        // Convertir DTO → Entidad
        Ruta nuevaRuta = RutaMapper.INSTANCE.toEntity(dto);
        // Validar que la solicitud exista (puedes inyectar SolicitudRepository)
        // Ejemplo:
        // if (!solicitudRepository.existsById(dto.getSolicitudId())) {
        // throw new EntityNotFoundException("No existe la solicitud con id " +
        // dto.getSolicitudId());
        // }

        // Guardar en la base
        return rutaRepository.save(nuevaRuta);
    }

    public RutaGetDTO createRuta(RutaPostDTO dto) {
        // Verificar si la solicitud existe
        validarExistenciaSolicitud(dto.getSolicitudId());
        
        // Devolver la entidad (para manipular tramos luego)
        return RutaMapper.INSTANCE.toGetDTO(save(dto));
    }

    private void validarExistenciaSolicitud(UUID solicitudId) {
        try {
            ResponseEntity<SolicitudGetDTO> response = restClientSolicitudes.get()
                    .uri("/{id}", solicitudId)
                    .retrieve()
                    .toEntity(SolicitudGetDTO.class);
            if (response.getBody() == null)
                throw new EntityNotFoundException("No se encontro una solicitud con ese id");
        }
        catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new EntityNotFoundException("No se encontro una solicitud con ese id");
            }
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        catch (RestClientException e) {
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
    }

    @Transactional
    public void deleteById(@NonNull UUID id) {
        Ruta ruta = rutaRepository.findById(id)
                .orElseThrow(
                        () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        rutaRepository.delete(ruta);
    }

    public RutaGetDTO update(@NonNull UUID id, RutaPostDTO dto) throws EntityNotFoundException {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        ruta.setDireccionOrigen(dto.getDireccionOrigen());
        ruta.setDireccionDestino(dto.getDireccionDestino());
        ruta.setLatitudOrigen(dto.getLatitudOrigen());
        ruta.setLongitudOrigen(dto.getLongitudOrigen());
        ruta.setLatitudDestino(dto.getLatitudDestino());
        ruta.setLongitudDestino(dto.getLongitudDestino());
        Ruta updatedRuta = rutaRepository.save(ruta);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    // IMPORTANTE: usar las clases wrapper en vez de los primitivos para permitir
    // null y evitar NullPointerException
    public RutaGetDTO partialUpdate(@NonNull UUID id, RutaPatchDTO dto) {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));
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

    public RutaGetDTO setEstado(@NonNull UUID id, RutaEstadoDTO dto) {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        EstadoRuta estado = EstadoRuta.valueOf(dto.getEstado().toUpperCase());
        ruta.setEstado(estado);
        Ruta updatedRuta = rutaRepository.save(ruta);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    @Transactional
    public RutaGetDTO seleccionarRuta(@NonNull UUID id) {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        ruta.setEstado(EstadoRuta.ASIGNADA);
        if (ruta.getGroupId() != null) {
            // deleteGroupOf expects (rutaId, groupId)
            rutaRepository.deleteGroupOf(ruta.getId(), ruta.getGroupId()); // eliminar rutas descartadas
        }
        Ruta updatedRuta = rutaRepository.save(ruta);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    public List<TramoGetDTO> findTramosInRutaById(@NonNull UUID id) {
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        return TramoMapper.INSTANCE.toDTO(ruta.getTramos());
    }

    @EventListener
    public void onTramoIniciado(TramoCambioEstadoEvent event) {
        Tramo tramo = event.getTramo();
        if (tramo.getEstado() != EstadoTramo.INICIADO) {
            return;
        }
        Ruta ruta = tramo.getRuta();
        if (ruta.esPrimerTramo(tramo)) {
            try {
                ruta.setEstado(EstadoRuta.EN_PROGRESO);
                rutaRepository.save(ruta);
            } catch (EntityNotFoundException e) {
                // loguear el error
                System.err.println("No se encontro el estado 'EN_CURSO' para la ruta");
            }
        }
    }

    @EventListener
    public void onTramoFinalizado(TramoCambioEstadoEvent event) {
        Tramo tramo = event.getTramo();
        if (tramo.getEstado() != EstadoTramo.FINALIZADO) {
            return;
        }
        Ruta ruta = tramo.getRuta();
        if (ruta.esUltimoTramo(tramo)) {
            try {
                ruta.finalizarRuta(EstadoRuta.FINALIZADA);
                ruta.setCostoReal(calcularCostoRealRuta(ruta));
                rutaRepository.save(ruta);
            } catch (EntityNotFoundException e) {
                // loguear el error
                System.err.println("No se encontro el estado 'FINALIZADA' para la ruta");
            }
        }
    }

    public double calcularCostoEstimadoRuta(Ruta ruta) {
        List<TramoTarifaDto> tramos = ruta.calcularTramosYEstadiasEstimadas();

        double peso = 0;
        double volumen = 0;
        try {
            ResponseEntity<SolicitudGetDTO> response = restClientSolicitudes.get()
                    .uri("/{id}", ruta.getSolicitudId())
                    .retrieve()
                    .toEntity(SolicitudGetDTO.class);
            if (response.getBody() == null || response.getBody().getContenedor() == null)
                throw new EntityNotFoundException("No se encontro una solicitud con es id " + ruta.getSolicitudId() + " con contenedor");
            ContenedorResumenDTO contenedor = response.getBody().getContenedor();
            peso = contenedor.getPeso();
            volumen = contenedor.getVolumen();
        }
        catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new EntityNotFoundException("No se encontro una solicitud con el id " + ruta.getSolicitudId());
            }
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        catch (RestClientException e) {
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }

        CalculoCostoCreacionDto creacionDto = CalculoCostoCreacionDto.builder()
                .solicitudId(ruta.getSolicitudId())
                .rutaId(ruta.getId())
                .volumenContenedorM3(volumen) // buscar volumen y peso
                .pesoContenedorKg(peso)
                .detalle("Costo estimado ruta tentativa")
                .tramos(tramos)
                .build();

        ResponseEntity<CalculoCostoDto> response = restClientTarifas.post()
                .uri("/estimado")
                .body(creacionDto)
                .retrieve()
                .toEntity(CalculoCostoDto.class);
            CalculoCostoDto costoDto = response.getBody();
        if (costoDto == null)
            throw new IllegalStateException("No se pudo obtener el costo estimado de la tarifa");
        return costoDto.getCostoTotal();
    }

    public double calcularCostoRealRuta(Ruta ruta) {
        List<TramoTarifaDto> tramos = ruta.calcularTramosYEstadiasReales();
        // buscar consumo promedio de los camiones
        for (TramoTarifaDto tramo : tramos) {
            CamionDTO camion = restClientCamiones.get()
                .uri("/{id}", tramo.getCamionId())
                .retrieve()
                .toEntity(CamionDTO.class)
                .getBody();
            if (camion == null)
                throw new IllegalStateException("No se pudo obtener el camion para el tramo");
            tramo.setConsumoPromedioLitro(camion.getConsumoPromedioLitro());
        }

        // busco contenedor
        double peso = 0;
        double volumen = 0;
        try {
            ResponseEntity<SolicitudGetDTO> response = restClientSolicitudes.get()
                    .uri("/{id}", ruta.getSolicitudId())
                    .retrieve()
                    .toEntity(SolicitudGetDTO.class);
            if (response.getBody() == null || response.getBody().getContenedor() == null)
                throw new EntityNotFoundException("No se encontro una solicitud con es id " + ruta.getSolicitudId() + " con contenedor");
            ContenedorResumenDTO contenedor = response.getBody().getContenedor();
            peso = contenedor.getPeso();
            volumen = contenedor.getVolumen();
        }
        catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                throw new EntityNotFoundException("No se encontro una solicitud con el id " + ruta.getSolicitudId());
            }
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        catch (RestClientException e) {
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }

        CalculoCostoCreacionDto creacionDto = CalculoCostoCreacionDto.builder()
                .solicitudId(ruta.getSolicitudId())
                .rutaId(ruta.getId())
                .volumenContenedorM3(volumen) // buscar volumen y peso
                .pesoContenedorKg(peso)
                .detalle("Costo real ruta finalizada")
                .tramos(tramos)
                .build();

        ResponseEntity<CalculoCostoDto> response = restClientTarifas.post()
                .uri("/real")
                .body(creacionDto)
                .retrieve()
                .toEntity(CalculoCostoDto.class);
            CalculoCostoDto costoDto = response.getBody();
        if (costoDto == null)
            throw new IllegalStateException("No se pudo obtener el costo real de la tarifa");
        return costoDto.getCostoTotal();
    }

    // no persiste, se usa en los algoritmos de generacion de rutas
    public void addTramoToRuta(Ruta ruta, TramoPostDTO tramoDto) {
        Tramo tramo = tramoService.createTramo(tramoDto);
        ruta.addTramo(tramo);
    }

    public List<RutaTentativaDTO> generarRutasTentativas(PostRutasTentativasDTO dto) {

        // 1) Calcular duración total (para definir cantidad de tramos)
        DistanciaDTO distanciaTotal = geoService.calcularDistancia(
                new DistanciaGetDTO(dto.getOrigenLat(), dto.getOrigenLng(),
                        dto.getDestinoLat(), dto.getDestinoLng())
        );

        int cantidadTramos = (int) Math.ceil(distanciaTotal.getDuracion() / DURACION_MAXIMA_TRAMO);
        if (cantidadTramos <= 1) {
            // Ruta directa si no se requieren tramos intermedios
            return generarRutaDirecta(dto);
        }

        // 2) Obtener depósitos desde MS-depósitos
        ResponseEntity<List<Deposito>> response = restClientDepositos.get()
                .uri("/disponibles")
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Error al obtener depósitos disponibles");
        }

        List<Deposito> depositosDisponibles = response.getBody();
        if (depositosDisponibles == null || depositosDisponibles.isEmpty()) {
            throw new IllegalStateException("No hay depósitos disponibles");
        }


        // 3) Puntos intermedios
        List<Punto> puntosIntermedios = subdividirTramoEnPuntosIntermedios(
                dto.getOrigenLat(), dto.getOrigenLng(),
                dto.getDestinoLat(), dto.getDestinoLng(),
                cantidadTramos
        );

        // 4) Obtener depósitos cerca de cada punto (máx 3)
        List<List<Deposito>> depositosPorPunto = new ArrayList<>();
        for (Punto p : puntosIntermedios) {
            List<Deposito> cercanos = getDepositosCercanos(p, depositosDisponibles);
            depositosPorPunto.add(cercanos);
        }

        List<List<Deposito>> rutasTentativas = new ArrayList<>();

        for (int i = 0; i < depositosPorPunto.size(); i++) {

            List<Deposito> depositosCercanos = depositosPorPunto.get(i);

            // Primer punto → crear rutas base (máx 3)
            if (i == 0) {
                for (Deposito dep : depositosCercanos) {
                    rutasTentativas.add(new ArrayList<>(List.of(dep)));
                    if (rutasTentativas.size() == 3) break;
                }
                continue;
            }

            // Segundo punto → generar TODAS las combinaciones y quedarnos con las 3 mejores por distancia total aproximada
            if (i == 1) {
                List<List<Deposito>> combinaciones = new ArrayList<>();

                for (List<Deposito> ruta : rutasTentativas) {
                    for (Deposito dep : depositosCercanos) {
                        List<Deposito> extendida = new ArrayList<>(ruta);
                        extendida.add(dep);
                        combinaciones.add(extendida);
                    }
                }

                // Ordenar las combinaciones por distancia total aproximada y quedarse con máx 3
                combinaciones.sort(Comparator.comparingDouble(r -> calcularDistanciaAproximada(dto, r)));
                rutasTentativas = combinaciones.subList(0, Math.min(3, combinaciones.size()));
                continue;
            }

            Deposito masCercano = depositosCercanos.getFirst();

            for (List<Deposito> ruta : rutasTentativas) {
                ruta.add(masCercano);
            }
        }


        List<Ruta> rutasFinales = new ArrayList<>();
        UUID groupId = UUID.randomUUID();
        
        for (List<Deposito> secuenciaDepositos : rutasTentativas) {
            Ruta ruta = construirRuta(dto, secuenciaDepositos);
            ruta.setGroupId(groupId);
            rutasFinales.add(ruta);
        }

        // 7) Calcular coste estimado
        // guardar para generar uuids
        rutaRepository.saveAll(rutasFinales);
        for (Ruta r : rutasFinales) {
            r.setCostoEstimado(calcularCostoEstimadoRuta(r));
        }
        // guardar costos
        rutaRepository.saveAll(rutasFinales);

        // 8) Mapear a DTO de respuesta
        return mapearRutasTentativas(rutasFinales);
    }

    private List<RutaTentativaDTO> generarRutaDirecta(PostRutasTentativasDTO dto) {
        Ruta ruta = construirRuta(dto, List.of());
        rutaRepository.save(ruta);
        ruta.setCostoEstimado(calcularCostoEstimadoRuta(ruta));
        rutaRepository.save(ruta);
        return mapearRutasTentativas(List.of(ruta));
    }

    private double calcularDistanciaAproximada(PostRutasTentativasDTO dto, List<Deposito> depositos) {
        double distanciaTotalKm = 0.0;

        double latActual = dto.getOrigenLat();
        double lonActual = dto.getOrigenLng();

        for (Deposito deposito : depositos) {
            distanciaTotalKm += haversine(
                    latActual, lonActual,
                    deposito.getLatitud(), deposito.getLongitud()
            );
            latActual = deposito.getLatitud();
            lonActual = deposito.getLongitud();
        }

        // Último salto hacia el destino
        distanciaTotalKm += haversine(
                latActual, lonActual,
                dto.getDestinoLat(), dto.getDestinoLng()
        );

        return distanciaTotalKm;
    }



    private List<Punto> subdividirTramoEnPuntosIntermedios(
            double latOrigen,
            double lonOrigen,
            double latDestino,
            double lonDestino,
            int cantidadTramos
    ) {
        List<Punto> puntosIntermedios = new ArrayList<>();
        // cantidadTramos tramos → cantidadTramos - 1 puntos intermedios
        for (int i = 1; i < cantidadTramos; i++) {
            double lat = latOrigen + i * (latDestino - latOrigen) / cantidadTramos;
            double lon = lonOrigen + i * (lonDestino - lonOrigen) / cantidadTramos;
            puntosIntermedios.add(new Punto(lat, lon, "Punto intermedio " + i));
        }
        return puntosIntermedios;
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371; // Radio de la tierra en km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private List<Deposito> getDepositosCercanos(Punto punto, List<Deposito> depositosDisponibles) {

        return depositosDisponibles.stream()
                .map(dep -> new DepositoDistancia(
                        dep,
                        haversine(
                                dep.getLatitud(), dep.getLongitud(),
                                punto.getLatitud(), punto.getLongitud()
                        )
                ))
                .sorted(Comparator.comparingDouble(DepositoDistancia::getDistancia))
                .limit(3)
                .map(DepositoDistancia::getDeposito)
                .toList();
    }

    private Ruta construirRuta(PostRutasTentativasDTO dto, List<Deposito> depositos) {

        Ruta ruta = RutaMapper.INSTANCE.toEntity(new RutaPostDTO(
                dto.getSolicitudId(),
                dto.getOrigenDireccion(),
                dto.getDestinoDireccion(),
                dto.getOrigenLat(),
                dto.getOrigenLng(),
                dto.getDestinoLat(),
                dto.getDestinoLng()
        ));

        int orden = 1;

        double latA = dto.getOrigenLat();
        double lonA = dto.getOrigenLng();

        // Tramos origen → depósitos e inter-depósitos
        for (int i = 0; i < depositos.size(); i++) {

            Deposito dep = depositos.get(i);

            TipoTramo tipo;
            String descripcionOrigen;
            UUID depositoOrigenId = null;
            UUID depositoDestinoId = dep.getId();

            if (i == 0) {
                // Primer tramo: ORIGEN → PRIMER DEPÓSITO
                tipo = TipoTramo.ORIGEN_DEPOSITO;
                descripcionOrigen = dto.getOrigenDireccion();
            } else {
                // Tramos subsiguientes: DEPÓSITO → DEPÓSITO
                tipo = TipoTramo.DEPOSITO_DEPOSITO;
                Deposito depAnterior = depositos.get(i - 1);
                descripcionOrigen = depAnterior.getDireccion();
                depositoOrigenId = depAnterior.getId();
            }

            TramoPostDTO tramo = TramoPostDTO.builder()
                    .ruta(ruta)
                    .orden(orden++)
                    .tipo(tipo)
                    .latitudOrigen(latA)
                    .longitudOrigen(lonA)
                    .latitudDestino(dep.getLatitud())
                    .longitudDestino(dep.getLongitud())
                    .descripcionOrigen(descripcionOrigen)
                    .descripcionDestino(dep.getDireccion())
                    .depositoOrigenId(depositoOrigenId)
                    .depositoDestinoId(depositoDestinoId)
                    .build();

            addTramoToRuta(ruta, tramo);

            // Actualizar origen para el próximo tramo
            latA = dep.getLatitud();
            lonA = dep.getLongitud();
        }

        // Tramo último depósito (o origen) → destino
        boolean sinDepositos = depositos.isEmpty();

        TipoTramo tipoUltimo = sinDepositos
                ? TipoTramo.ORIGEN_DESTINO
                : TipoTramo.DEPOSITO_DESTINO;

        String descripcionOrigenUltimo = sinDepositos
                ? dto.getOrigenDireccion()
                : depositos.getLast().getDireccion();

        UUID depositoOrigenIdUltimo = sinDepositos
                ? null
                : depositos.getLast().getId();

        TramoPostDTO ultimo = TramoPostDTO.builder()
                .ruta(ruta)
                .orden(orden)
                .tipo(tipoUltimo)
                .latitudOrigen(latA)
                .longitudOrigen(lonA)
                .latitudDestino(dto.getDestinoLat())
                .longitudDestino(dto.getDestinoLng())
                .descripcionOrigen(descripcionOrigenUltimo)
                .descripcionDestino(dto.getDestinoDireccion())
                .depositoOrigenId(depositoOrigenIdUltimo)
                .build();

        addTramoToRuta(ruta, ultimo);

        return ruta;
    }

    // debería estar en un mapper pero tiene mucha lógica de negocio
    private List<RutaTentativaDTO> mapearRutasTentativas(List<Ruta> rutas) {
        List<RutaTentativaDTO> rutasDTO = new ArrayList<>();
        for (Ruta ruta : rutas) {
            List<TramoTentativoGetDTO> tramosDTO = new ArrayList<>();
            double distanciaAcumulada = 0.0;

            for (Tramo tramo : ruta.getTramos()) {
                TramoTentativoGetDTO tramoDTO = TramoTentativoGetDTO.builder()
                        .origenDescripcion(tramo.getDescripcionOrigen())
                        .destinoDescripcion(tramo.getDescripcionDestino())
                        .latitudOrigen(tramo.getLatitudOrigen())
                        .longitudOrigen(tramo.getLongitudOrigen())
                        .latitudDestino(tramo.getLatitudDestino())
                        .longitudDestino(tramo.getLongitudDestino())
                        .tipoTramo(tramo.getTipo())
                        .estadoTramo(tramo.getEstado())
                        .distanciaEstimada(tramo.getDistancia())
                        .duracionEstimada(tramo.getTiempoEstimado())
                        .build();
                distanciaAcumulada += tramo.getDistancia();
                tramosDTO.add(tramoDTO);
            }

            RutaTentativaDTO rutaDTO = RutaTentativaDTO.builder()
                    .solicitudId(ruta.getSolicitudId())
                    .cantidadTramos(ruta.getTramos().size())
                    .cantidadDepositos(ruta.getTramos().size() - 1) // tu lógica original
                    .distanciaTotalKm(distanciaAcumulada)
                    .duracionEstimadaTotal(ruta.getTiempoEstimado())
                    .costoEstimadoTotal(ruta.getCostoEstimado())
                    .tramos(tramosDTO)
                    .build();

            rutasDTO.add(rutaDTO);
        }
        return rutasDTO;
    }

    public void deletAll() {
        rutaRepository.deleteAll();
    }
}
