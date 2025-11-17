package back.rutas.Services;

import back.rutas.DTOs.*;
import back.rutas.DTOs.Camiones.CamionDTO;
import back.rutas.DTOs.Ruta.*;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class RutaService {

    private static final Logger log = LoggerFactory.getLogger(RutaService.class);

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

    @Autowired
    private ContenedorService contenedorService;

    private static final double DURACION_MAXIMA_TRAMO = 240;

    public List<RutaGetDTO> findAll() {
        log.info("Obteniendo todas las rutas");
        List<RutaGetDTO> rutas = RutaMapper.INSTANCE.toGetDTOList(rutaRepository.findAll());
        log.info("Se encontraron {} rutas en total", rutas.size());
        return rutas;
    }

    public RutaDetalleGetDTO findById(UUID id) throws EntityNotFoundException {
        log.info("Buscando ruta con ID: {}", id);
        Ruta ruta = rutaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("No existe ruta con ese id"));
        log.info("Ruta encontrada con ID: {}, solicitud: {}", id, ruta.getSolicitudId());
        return RutaMapper.INSTANCE.toDetalleGetDTO(ruta);
    }

    @Transactional
    public Ruta save(RutaPostDTO dto) {
        log.debug("Guardando nueva ruta para solicitud: {}", dto.getSolicitudId());
        // Convertir DTO → Entidad
        Ruta nuevaRuta = RutaMapper.INSTANCE.toEntity(dto);
        // Validar que la solicitud exista (puedes inyectar SolicitudRepository)
        // Ejemplo:
        // if (!solicitudRepository.existsById(dto.getSolicitudId())) {
        // throw new EntityNotFoundException("No existe la solicitud con id " +
        // dto.getSolicitudId());
        // }

        // Guardar en la base
        Ruta saved = rutaRepository.save(nuevaRuta);
        log.info("Ruta guardada exitosamente con ID: {}", saved.getId());
        return saved;
    }

    public RutaGetDTO createRuta(RutaPostDTO dto) {
        log.info("Creando ruta para solicitud: {}", dto.getSolicitudId());
        // Verificar si la solicitud existe
        validarExistenciaSolicitud(dto.getSolicitudId());
        
        // Devolver la entidad (para manipular tramos luego)
        RutaGetDTO ruta = RutaMapper.INSTANCE.toGetDTO(save(dto));
        log.info("Ruta creada exitosamente con ID: {}", ruta.getId());
        return ruta;
    }

    private void validarExistenciaSolicitud(UUID solicitudId) {
        log.debug("Validando existencia de solicitud: {}", solicitudId);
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
                log.error("Solicitud no encontrada: {}", solicitudId);
                throw new EntityNotFoundException("No se encontro una solicitud con ese id");
            }
            log.error("Error al comunicarse con el servicio de solicitudes: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        catch (RestClientException e) {
            log.error("Error de conexión con el servicio de solicitudes: {}", e.getMessage());
            throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
        }
        log.debug("Solicitud validada correctamente: {}", solicitudId);
    }

    @Transactional
    public void deleteById(@NonNull UUID id) {
        log.info("Eliminando ruta con ID: {}", id);
        Ruta ruta = rutaRepository.findById(id)
                .orElseThrow(
                        () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        rutaRepository.delete(ruta);
        log.info("Ruta eliminada exitosamente: {}", id);
    }

    public RutaGetDTO update(@NonNull UUID id, RutaPostDTO dto) throws EntityNotFoundException {
        log.info("Actualizando ruta completa con ID: {}", id);
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        ruta.setDireccionOrigen(dto.getDireccionOrigen());
        ruta.setDireccionDestino(dto.getDireccionDestino());
        ruta.setLatitudOrigen(dto.getLatitudOrigen());
        ruta.setLongitudOrigen(dto.getLongitudOrigen());
        ruta.setLatitudDestino(dto.getLatitudDestino());
        ruta.setLongitudDestino(dto.getLongitudDestino());
        Ruta updatedRuta = rutaRepository.save(ruta);
        log.info("Ruta actualizada exitosamente: {}", id);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    // IMPORTANTE: usar las clases wrapper en vez de los primitivos para permitir
    // null y evitar NullPointerException
    public RutaGetDTO partialUpdate(@NonNull UUID id, RutaPatchDTO dto) {
        log.info("Actualizando parcialmente ruta con ID: {}", id);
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
        log.info("Ruta actualizada parcialmente: {}", id);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    public RutaGetDTO setEstado(@NonNull UUID id, RutaEstadoDTO dto) {
        log.info("Cambiando estado de ruta {} a: {}", id, dto.getEstado());
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        EstadoRuta estado = EstadoRuta.valueOf(dto.getEstado().toUpperCase());
        ruta.setEstado(estado);
        Ruta updatedRuta = rutaRepository.save(ruta);
        log.info("Estado de ruta {} cambiado exitosamente a: {}", id, estado);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    @Transactional
    public RutaGetDTO seleccionarRuta(@NonNull UUID id) {
        log.info("Seleccionando ruta: {}", id);
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));

        ruta.setEstado(EstadoRuta.ASIGNADA);
        if (ruta.getSolicitudId() != null) {
            log.debug("Eliminando otras rutas tentativas del grupo de solicitud: {}", ruta.getSolicitudId());
            rutaRepository.deleteGroupOf(ruta.getId(), ruta.getSolicitudId());
        }
        Ruta updatedRuta = rutaRepository.save(ruta);
        log.info("Ruta seleccionada y asignada exitosamente: {}", id);
        return RutaMapper.INSTANCE.toGetDTO(updatedRuta);
    }

    public List<TramoGetDTO> findTramosInRutaById(@NonNull UUID id) {
        log.info("Buscando tramos de la ruta: {}", id);
        Ruta ruta = rutaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No existe ruta con el id: " + id));
        List<TramoGetDTO> tramos = TramoMapper.INSTANCE.toDTO(ruta.getTramos());
        log.info("Se encontraron {} tramos para la ruta: {}", tramos.size(), id);
        return tramos;
    }

    @EventListener
    public void onTramoIniciado(TramoCambioEstadoEvent event) {
        Tramo tramo = event.getTramo();
        if (tramo.getEstado() != EstadoTramo.INICIADO) {
            return;
        }
        log.info("Evento: Tramo iniciado - ID: {}, Ruta: {}", tramo.getId(), tramo.getRuta().getId());
        Ruta ruta = tramo.getRuta();
        if (ruta.esPrimerTramo(tramo)) {
            log.info("Es el primer tramo de la ruta, notificando inicio de ruta: {}", ruta.getId());
            try {
                restClientSolicitudes.patch()
                    .uri("/{id}/ruta-iniciada", ruta.getSolicitudId())
                    .retrieve()
                    .toBodilessEntity();
            }
            catch (RestClientResponseException e) {
                if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                    log.error("Error al notificar inicio de ruta, solicitud no encontrada: {}", ruta.getSolicitudId());
                    throw new EntityNotFoundException("No se encontro una solicitud con ese id");
                }
                log.error("Error al comunicarse con el servicio de solicitudes: {}", e.getMessage());
                throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
            }
            catch (RestClientException e) {
                log.error("Error de conexión con el servicio de solicitudes: {}", e.getMessage());
                throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
            }

            ruta.setEstado(EstadoRuta.EN_PROGRESO);
            rutaRepository.save(ruta);
            log.info("Ruta {} marcada como EN_PROGRESO", ruta.getId());
        }
    }

    @EventListener
    public void onTramoFinalizado(TramoCambioEstadoEvent event) {
        Tramo tramo = event.getTramo();
        if (tramo.getEstado() != EstadoTramo.FINALIZADO) {
            return;
        }
        log.info("Evento: Tramo finalizado - ID: {}, Ruta: {}", tramo.getId(), tramo.getRuta().getId());
        Ruta ruta = tramo.getRuta();
        if (ruta.esUltimoTramo(tramo)) {
            log.info("Es el último tramo de la ruta, notificando finalización de ruta: {}", ruta.getId());
            ruta.finalizarRuta(EstadoRuta.FINALIZADA);
            double costoReal = calcularCostoRealRuta(ruta);
            ruta.setCostoReal(costoReal);

            try {
                restClientSolicitudes.patch()
                    .uri("/{id}/ruta-finalizada", ruta.getSolicitudId())
                    .body(RutaMapper.INSTANCE.toGetDTO(ruta))
                    .retrieve()
                    .toBodilessEntity();
            }
            catch (RestClientResponseException e) {
                if (e.getStatusCode().isSameCodeAs(HttpStatus.NOT_FOUND)) {
                    log.error("Error al notificar finalización de ruta, solicitud no encontrada: {}", ruta.getSolicitudId());
                    throw new EntityNotFoundException("No se encontro una solicitud con ese id");
                }
                log.error("Error al comunicarse con el servicio de solicitudes: {}", e.getMessage());
                throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
            }
            catch (RestClientException e) {
                log.error("Error de conexión con el servicio de solicitudes: {}", e.getMessage());
                throw new IllegalStateException("Error al comunicarse con el servicio de solicitudes: " + e.getMessage());
            }


            rutaRepository.save(ruta);
            log.info("Ruta {} finalizada con costo real: {}", ruta.getId(), costoReal);
        }
    }

    public double calcularCostoEstimadoRuta(Ruta ruta) {
        log.debug("Calculando costo estimado para ruta: {}", ruta.getId());
        List<TramoTarifaDto> tramos = ruta.calcularTramosYEstadiasEstimadas();

        // busco contenedor
        double[] dimensiones = contenedorService.obtenerDimensionesContenedor(ruta.getSolicitudId());
        double volumen = dimensiones[0];
        double peso = dimensiones[1];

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
        log.info("Costo estimado calculado para ruta {}: {}", ruta.getId(), costoDto.getCostoTotal());
        return costoDto.getCostoTotal();
    }

    public double calcularCostoRealRuta(Ruta ruta) {
        log.debug("Calculando costo real para ruta: {}", ruta.getId());
        List<TramoTarifaDto> tramos = ruta.calcularTramosYEstadiasReales();
        // buscar consumo promedio de los camiones
        for (TramoTarifaDto tramo : tramos) {
            CamionDTO camion = restClientCamiones.get()
                .uri("/api/camiones/{id}", tramo.getCamionId())
                .retrieve()
                .toEntity(CamionDTO.class)
                .getBody();
            if (camion == null)
                throw new IllegalStateException("No se pudo obtener el camion para el tramo");
            tramo.setConsumoPromedioLitro(camion.getConsumoPromedioLitro());
        }

        // busco contenedor
        double[] dimensiones = contenedorService.obtenerDimensionesContenedor(ruta.getSolicitudId());
        double volumen = dimensiones[0];
        double peso = dimensiones[1];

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
        log.info("Costo real calculado para ruta {}: {}", ruta.getId(), costoDto.getCostoTotal());
        return costoDto.getCostoTotal();
    }

    // no persiste, se usa en los algoritmos de generacion de rutas
    public void addTramoToRuta(Ruta ruta, TramoPostDTO tramoDto) {
        log.debug("Agregando tramo orden {} a ruta", tramoDto.getOrden());
        Tramo tramo = tramoService.createTramo(tramoDto);
        ruta.addTramo(tramo);
    }

    public List<RutaTentativaDTO> generarRutasTentativas(PostRutasTentativasDTO dto) {
        log.info("Generando rutas tentativas para solicitud: {}", dto.getSolicitudId());
        log.debug("Origen: ({}, {}), Destino: ({}, {})", dto.getOrigenLat(), dto.getOrigenLng(),
                  dto.getDestinoLat(), dto.getDestinoLng());

        // 1) Calcular duración total (para definir cantidad de tramos)
        DistanciaDTO distanciaTotal = geoService.calcularDistancia(
                new DistanciaGetDTO(dto.getOrigenLat(), dto.getOrigenLng(),
                        dto.getDestinoLat(), dto.getDestinoLng())
        );

        int cantidadTramos = (int) Math.ceil(distanciaTotal.getDuracion() / DURACION_MAXIMA_TRAMO);
        log.info("Distancia total: {} km, Duración: {} min, Cantidad de tramos: {}",
                 distanciaTotal.getKilometros(), distanciaTotal.getDuracion(), cantidadTramos);

        if (cantidadTramos <= 1) {
            log.info("Se requiere ruta directa (1 tramo)");
            // Ruta directa si no se requieren tramos intermedios
            return generarRutaDirecta(dto);
        }

        // 2) Obtener depósitos desde MS-depósitos
        log.debug("Obteniendo depósitos disponibles");
        ResponseEntity<List<Deposito>> response = restClientDepositos.get()
                .uri("/disponibles")
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

        if (!response.getStatusCode().is2xxSuccessful()) {
            log.error("Error al obtener depósitos disponibles");
            throw new IllegalStateException("Error al obtener depósitos disponibles");
        }

        List<Deposito> depositosDisponibles = response.getBody();
        if (depositosDisponibles == null || depositosDisponibles.isEmpty()) {
            log.warn("No hay depósitos disponibles");
            throw new IllegalStateException("No hay depósitos disponibles");
        }
        log.info("Se encontraron {} depósitos disponibles", depositosDisponibles.size());

        // 3) Puntos intermedios
        List<Punto> puntosIntermedios = subdividirTramoEnPuntosIntermedios(
                dto.getOrigenLat(), dto.getOrigenLng(),
                dto.getDestinoLat(), dto.getDestinoLng(),
                cantidadTramos
        );
        log.debug("Puntos intermedios generados: {}", puntosIntermedios.size());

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
                log.debug("Rutas base generadas: {}", rutasTentativas.size());
                continue;
            }

            // Segundo punto → generar TODAS las combinaciones y quedarnos con las 3 mejores por distancia total aproximada
            if (i == 1) {
                List<List<Deposito>> combinaciones = new ArrayList<>();

                for (List<Deposito> ruta : rutasTentativas) {
                    for (Deposito dep : depositosCercanos) {
                        if (!ruta.getLast().getId().equals(dep.getId())) {
                            List<Deposito> extendida = new ArrayList<>(ruta);
                            extendida.add(dep);
                            combinaciones.add(extendida);
                        }
                    }
                }

                // Ordenar las combinaciones por distancia total aproximada y quedarse con máx 3
                combinaciones.sort(Comparator.comparingDouble(r -> calcularDistanciaAproximada(dto, r)));
                rutasTentativas = combinaciones.subList(0, Math.min(3, combinaciones.size()));
                log.debug("Combinaciones optimizadas: {} rutas seleccionadas", rutasTentativas.size());
                continue;
            }

            Deposito masCercano = depositosCercanos.getFirst();

            for (List<Deposito> ruta : rutasTentativas) {

                if (!ruta.getLast().getId().equals(masCercano.getId())) {
                    ruta.add(masCercano);
                } else {
                    if (depositosCercanos.size() > 1) {
                        ruta.add(depositosCercanos.get(1));
                    }
                }
            }
        }

        log.info("Construyendo {} rutas finales", rutasTentativas.size());
        List<Ruta> rutasFinales = new ArrayList<>();
        
        for (List<Deposito> secuenciaDepositos : rutasTentativas) {
            Ruta ruta = construirRuta(dto, secuenciaDepositos);
            rutasFinales.add(ruta);
        }

        // 7) Calcular coste estimado
        log.debug("Guardando rutas para generar UUIDs");
        rutaRepository.saveAll(rutasFinales);
        for (Ruta r : rutasFinales) {
            r.setCostoEstimado(calcularCostoEstimadoRuta(r));
        }
        // guardar costos
        rutaRepository.saveAll(rutasFinales);

        // 8) Mapear a DTO de respuesta
        List<RutaTentativaDTO> resultado = mapearRutasTentativas(rutasFinales);
        log.info("Se generaron {} rutas tentativas exitosamente", resultado.size());
        return resultado;
    }

    private List<RutaTentativaDTO> generarRutaDirecta(PostRutasTentativasDTO dto) {
        log.info("Generando ruta directa (sin depósitos intermedios)");
        Ruta ruta = construirRuta(dto, List.of());
        rutaRepository.save(ruta);
        ruta.setCostoEstimado(calcularCostoEstimadoRuta(ruta));
        rutaRepository.save(ruta);
        log.info("Ruta directa generada con ID: {}", ruta.getId());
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
        log.debug("Construyendo ruta con {} depósitos", depositos.size());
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
                    .id(ruta.getId())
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
        log.warn("Eliminando todas las rutas de la base de datos");
        rutaRepository.deleteAll();
        log.warn("Todas las rutas han sido eliminadas");
    }
}
