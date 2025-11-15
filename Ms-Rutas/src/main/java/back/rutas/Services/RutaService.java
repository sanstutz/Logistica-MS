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

    // no persiste, se usa en los algoritmos de generacion de rutas
    public void addTramoToRuta(Ruta ruta, TramoPostDTO tramoDto) {
        Tramo tramo = tramoService.createTramo(tramoDto);
        ruta.addTramo(tramo);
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

    public List<RutaTentativaDTO> generarRutasTentativas(PostRutasTentativasDTO dto) {
        ResponseEntity<List<Deposito>> response = restClientDepositos.get()
                .uri("/disponibles")
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() { });

        List<Deposito> depositosDisponibles = response.getBody();
        if (depositosDisponibles == null || depositosDisponibles.isEmpty()) {
            throw new IllegalStateException("No hay depósitos disponibles para generar rutas tentativas");
        }

        // Paso 1. Calcular la distancia total
        DistanciaGetDTO distanciaGetDTO = new DistanciaGetDTO(dto.getOrigenLat(), dto.getOrigenLng(),
                dto.getDestinoLat(), dto.getDestinoLng());
        DistanciaDTO total = geoService.calcularDistancia(distanciaGetDTO);
        double duracionTotal = total.getDuracion();

        // Paso 2. Determinar cantidad de tramos según duración (máx. 480 min por tramo)
        int cantidadTramos = (int) Math.ceil(duracionTotal / 240.0);
        if (cantidadTramos < 1)
            cantidadTramos = 1;

        // Paso 3. Generar puntos intermedios teóricos (para buscar depósitos cerca)
        List<Punto> puntosIntermedios = subdividirTramoEnPuntosIntermedios(dto.getOrigenLat(), dto.getOrigenLng(),
                dto.getDestinoLat(), dto.getDestinoLng(), cantidadTramos);

        // Paso 4. Para cada punto intermedio, obtener los 3 depósitos más cercanos
        List<List<Deposito>> depositosPorPunto = new ArrayList<>();
        int cantidadDepositos = Math.min(3, depositosDisponibles.size());
        for (Punto intermedio : puntosIntermedios) {
            // solo los 3 más cercanos
            List<Deposito> cercanos = getDepositosCercanos(intermedio, depositosDisponibles, cantidadDepositos);
            depositosPorPunto.add(cercanos);
        }

        // Paso 5. Generar combinaciones distintas de depósitos (hasta 3 rutas)
        List<Ruta> rutas = crearRutasPorDepositos(dto, depositosPorPunto, cantidadDepositos);

        // Paso 6. Mapear
        return mapearRutasTentativas(rutas);
    }

    private List<Punto> subdividirTramoEnPuntosIntermedios(double latOrigen, double lonOrigen, double latDestino,
            double lonDestino, int cantidadTramos) {
        List<Punto> puntosIntermedios = new ArrayList<>();
        for (int i = 1; i < cantidadTramos; i++) {
            double lat = latOrigen + i * (latDestino - latOrigen) / cantidadTramos;
            double lon = lonOrigen + i * (lonDestino - lonOrigen) / cantidadTramos;
            puntosIntermedios.add(new Punto(lat, lon, "Punto intermedio " + i));
        }
        return puntosIntermedios;
    }

    private List<Deposito> getDepositosCercanos(Punto punto, List<Deposito> depositosDisponibles, int cantidad) {
        List<Deposito> cercanos = depositosDisponibles.stream()
                .sorted(Comparator.comparingDouble(d -> geoService.calcularDistancia(
                        new DistanciaGetDTO(d.getLatitud(), d.getLongitud(),
                                punto.getLatitud(), punto.getLongitud()))
                        .getDuracion()))
                .limit(cantidad)
                .toList();
        return cercanos;
    }

    private List<Ruta> crearRutasPorDepositos(PostRutasTentativasDTO dto, List<List<Deposito>> depositosPorPunto, int dimension) {
        List<Ruta> rutas = new ArrayList<>();
        for (int i = 0; i < dimension; i++) {
            Ruta ruta = RutaMapper.INSTANCE.toEntity(new RutaPostDTO(
                    dto.getSolicitudId(),
                    dto.getOrigenDireccion(),
                    dto.getDestinoDireccion(),
                    dto.getOrigenLat(),
                    dto.getOrigenLng(),
                    dto.getDestinoLat(),
                    dto.getDestinoLng()));
            rutas.add(ruta);

            // si no hay depósitos, crear ruta directa
            if (depositosPorPunto.isEmpty()) {
                TramoPostDTO tramoDto = TramoPostDTO.builder()
                        .ruta(ruta)
                        .orden(1)
                        .tipo(TipoTramo.ORIGEN_DESTINO)
                        .latitudOrigen(dto.getOrigenLat())
                        .longitudOrigen(dto.getOrigenLng())
                        .latitudDestino(dto.getDestinoLat())
                        .longitudDestino(dto.getDestinoLng())
                        .descripcionOrigen(dto.getOrigenDireccion())
                        .descripcionDestino(dto.getDestinoDireccion())
                        .build();
                addTramoToRuta(ruta, tramoDto);
                continue;
            }

            // hay depositos intermedios

            // el primer tramo va del origen al primer deposito desde el origen
            TramoPostDTO primerTramoDto = TramoPostDTO.builder()
                    .ruta(ruta)
                    .orden(1)
                    .tipo(TipoTramo.ORIGEN_DEPOSITO)
                    .latitudOrigen(dto.getOrigenLat())
                    .longitudOrigen(dto.getOrigenLng())
                    .latitudDestino(depositosPorPunto.get(0).get(i).getLatitud())
                    .longitudDestino(depositosPorPunto.get(0).get(i).getLongitud())
                    .descripcionOrigen(dto.getOrigenDireccion())
                    .descripcionDestino(depositosPorPunto.get(0).get(i).getDireccion())
                    .depositoDestinoId(depositosPorPunto.get(0).get(i).getId())
                    .build();
                addTramoToRuta(ruta, primerTramoDto);

            // los tramos intermedios son entre depositos
            for (int j = 0; j <= depositosPorPunto.size() - 2; j++) {
                TramoPostDTO tramoIntermedioDto = TramoPostDTO.builder()
                        .ruta(ruta)
                        .orden(j + 2)
                        .tipo(TipoTramo.DEPOSITO_DEPOSITO)
                        .latitudOrigen(depositosPorPunto.get(j).get(i).getLatitud())
                        .longitudOrigen(depositosPorPunto.get(j).get(i).getLongitud())
                        .latitudDestino(depositosPorPunto.get(j + 1).get(i).getLatitud())
                        .longitudDestino(depositosPorPunto.get(j + 1).get(i).getLongitud())
                        .descripcionOrigen(depositosPorPunto.get(j).get(i).getDireccion())
                        .descripcionDestino(depositosPorPunto.get(j + 1).get(i).getDireccion())
                        .depositoOrigenId(depositosPorPunto.get(j).get(i).getId())
                        .depositoDestinoId(depositosPorPunto.get(j + 1).get(i).getId())
                        .build();
                addTramoToRuta(ruta, tramoIntermedioDto);
            }
            
            // el último tramo va del último deposito al destino
            TramoPostDTO ultimoTramoDto = TramoPostDTO.builder()
                    .ruta(ruta)
                    .orden(depositosPorPunto.size() + 1)
                    .tipo(TipoTramo.DEPOSITO_DESTINO)
                    .latitudOrigen(depositosPorPunto.getLast().get(i).getLatitud())
                    .longitudOrigen(depositosPorPunto.getLast().get(i).getLongitud())
                    .latitudDestino(dto.getDestinoLat())
                    .longitudDestino(dto.getDestinoLng())
                    .descripcionOrigen(depositosPorPunto.getLast().get(i).getDireccion())
                    .descripcionDestino(dto.getDestinoDireccion())
                    .depositoOrigenId(depositosPorPunto.getLast().get(i).getId())
                    .build();
            addTramoToRuta(ruta, ultimoTramoDto);

            // esto lo saque porque los tramos son entre depositos, no entre puntos intermedios
            // Si un tramo supera las 8h, intentar subdividir
            /*
            if (d.getDuracion() > 480) {
                int subTramos = (int) Math.ceil(d.getDuracion() / 480.0);
                for (int k = 0; k < subTramos; k++) {
                    double lat = puntosRuta.get(j).getLatitud()
                            + (k + 1) * (puntosRuta.get(j + 1).getLatitud() - puntosRuta.get(j).getLatitud())
                            / subTramos;
                    double lon = puntosRuta.get(j).getLongitud()
                            + (k + 1) * (puntosRuta.get(j + 1).getLongitud() - puntosRuta.get(j).getLongitud())
                            / subTramos;
                    Punto subPunto = new Punto(lat, lon, "Segmento intermedio");
                    tramos.add(tramoService.crearTramo(puntosRuta.get(j), subPunto));
                }
            } else {
                tramos.add(tramoService.crearTramo(puntosRuta.get(j), puntosRuta.get(j + 1)));
            }
            */
        }
        // guardo aca por si hay un error no dejar datos a medio guardar
        rutaRepository.saveAll(rutas);
        // esto tiene que ir despues de guardar para tener el id
        for (Ruta ruta : rutas) ruta.setCostoEstimado(calcularCostoEstimadoRuta(ruta));
        // actualizo los costes
        rutaRepository.saveAll(rutas);
        return rutas;
    }

    // deberia estar en un mapper pero tiene mucha logica de negocio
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
                    .cantidadDepositos(ruta.getTramos().size() - 1)
                    .distanciaTotalKm(distanciaAcumulada)
                    .duracionTotalMin(ruta.getTiempoEstimado())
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
