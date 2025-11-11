package back.rutas.Services;

import back.rutas.DTOs.*;
import back.rutas.DTOs.Ruta.GetRutasTentativasDTO;
import back.rutas.DTOs.Ruta.*;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.DTOs.Tramo.TramoTentativoGetDTO;
import back.rutas.Mappers.Ruta.RutaMapper;
import back.rutas.Mappers.Tramo.TramoMapper;
import back.rutas.Models.EstadoRuta;
import back.rutas.Models.Ruta;
import back.rutas.Models.Tramo;
import back.rutas.Repositories.RutaRepository;
import jakarta.persistence.EntityNotFoundException;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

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
        //     throw new EntityNotFoundException("No existe la solicitud con id " + dto.getSolicitudId());
        // }

        // Guardar en la base
        return rutaRepository.save(nuevaRuta);
    }

    public RutaGetDTO createRuta(RutaPostDTO dto) {
        // Convertir DTO → Entidad
        Ruta nuevaRuta = RutaMapper.INSTANCE.toEntity(dto);

        // Validar que la solicitud exista (puedes inyectar SolicitudRepository)
        // Ejemplo:
        // if (!solicitudRepository.existsById(dto.getSolicitudId())) {
        //     throw new EntityNotFoundException("No existe la solicitud con id " + dto.getSolicitudId());
        // }

        // Guardar en la base
        Ruta savedRuta = rutaRepository.save(nuevaRuta);

        // Devolver la entidad (para manipular tramos luego)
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


    public List<RutaTentativaDTO> generarRutasTentativas(
            GetRutasTentativasDTO dto
    ) {

        ResponseEntity<List<Deposito>> response = restClientDepositos.get()
                .uri("/api/depositos/disponibles")
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {
                });

        List<Deposito> depositosDisponibles = response.getBody();

        List<Ruta> rutas = new ArrayList<>();

        DistanciaGetDTO distanciaGetDTO = new DistanciaGetDTO();
        distanciaGetDTO.setOrigenLat(dto.getOrigenLat());
        distanciaGetDTO.setOrigenLon(dto.getOrigenLng());
        distanciaGetDTO.setDestinoLat(dto.getDestinoLat());
        distanciaGetDTO.setDestinoLon(dto.getDestinoLng());

        // Paso 1. Calcular la distancia total
        DistanciaDTO total = geoService.calcularDistancia(distanciaGetDTO);
        double duracionTotal = total.getDuracion();

        // Paso 2. Determinar cantidad de tramos según duración (máx. 480 min por tramo)
        int cantidadTramos = (int) Math.ceil(duracionTotal / 480.0);
        if (cantidadTramos < 1) cantidadTramos = 1;


        // Paso 3. Generar puntos intermedios teóricos (para buscar depósitos cerca)
        List<Punto> puntosIntermedios = new ArrayList<>();
        for (int i = 1; i < cantidadTramos; i++) {
            double lat = dto.getOrigenLat() + i * (dto.getDestinoLat() - dto.getOrigenLat()) / cantidadTramos;
            double lon = dto.getOrigenLng() + i * (dto.getDestinoLng() - dto.getOrigenLng()) / cantidadTramos;
            puntosIntermedios.add(new Punto(lat, lon, "Punto intermedio " + i));
        }

        // Paso 4. Para cada punto intermedio, obtener los 3 depósitos más cercanos
        List<List<Deposito>> candidatosPorPunto = new ArrayList<>();
        for (Punto intermedio : puntosIntermedios) {
            assert depositosDisponibles != null;
            List<Deposito> cercanos = depositosDisponibles.stream()
                    .sorted(Comparator.comparingDouble(d ->
                            geoService.calcularDistancia(
                                    new DistanciaGetDTO(d.getLatitud(), d.getLongitud(),
                                            intermedio.getLatitud(), intermedio.getLongitud())
                            ).getDuracion()
                    ))
                    .limit(3) // solo los 3 más cercanos
                    .toList();
            candidatosPorPunto.add(cercanos);
        }

        // Paso 5. Generar combinaciones distintas de depósitos (hasta 3 rutas)
        for (int i = 0; i < 3; i++) {
            List<Punto> puntosRuta = new ArrayList<>();
            puntosRuta.add(new Punto(dto.getOrigenLat(), dto.getOrigenLng(), "Origen"));

            for (List<Deposito> lista : candidatosPorPunto) {
                if (lista.size() > i) {
                    Deposito dep = lista.get(i); // toma el i-ésimo más cercano
                    puntosRuta.add(new Punto(dep.getLatitud(), dep.getLongitud(), dep.getNombre()));
                } else {
                    // si no hay suficientes depósitos, repetir el más cercano
                    puntosRuta.add(new Punto(lista.getFirst().getLatitud(), lista.getFirst().getLongitud(),
                            lista.getFirst().getNombre()));
                }
            }

            puntosRuta.add(new Punto(dto.getDestinoLat(), dto.getDestinoLng(), "Destino"));

            // Paso 6. Construir los tramos de esta ruta
            Ruta ruta = save(new RutaPostDTO(
                    dto.getSolicitudId(),
                    dto.getOrigenDireccion(),
                    dto.getDestinoDireccion(),
                    dto.getOrigenLat(),
                    dto.getOrigenLng(),
                    dto.getDestinoLat(),
                    dto.getDestinoLng()
            ));

            List<Tramo> tramos = new ArrayList<>();

            for (int j = 0; j < puntosRuta.size() - 1; j++) {
                DistanciaDTO d = geoService.calcularDistancia(new DistanciaGetDTO(
                        puntosRuta.get(j).getLatitud(),
                        puntosRuta.get(j).getLongitud(),
                        puntosRuta.get(j + 1).getLatitud(),
                        puntosRuta.get(j + 1).getLongitud()
                ));

                // Si un tramo supera las 8h, intentar subdividir
                if (d.getDuracion() > 480) {
                    int subTramos = (int) Math.ceil(d.getDuracion() / 480.0);
                    for (int k = 0; k < subTramos; k++) {
                        double lat = puntosRuta.get(j).getLatitud()
                                + (k + 1) * (puntosRuta.get(j + 1).getLatitud() - puntosRuta.get(j).getLatitud()) / subTramos;
                        double lon = puntosRuta.get(j).getLongitud()
                                + (k + 1) * (puntosRuta.get(j + 1).getLongitud() - puntosRuta.get(j).getLongitud()) / subTramos;
                        Punto subPunto = new Punto(lat, lon, "Segmento intermedio");
                        tramos.add(tramoService.crearTramo(puntosRuta.get(j), subPunto));
                    }
                } else {
                    tramos.add(tramoService.crearTramo(puntosRuta.get(j), puntosRuta.get(j + 1)));
                }
            }
            ruta.setTramos(tramos);
            rutas.add(ruta);
        }

        List<RutaTentativaDTO> rutasDTO = new ArrayList<>();
        for (Ruta ruta : rutas) {
            List<TramoTentativoGetDTO> tramosDTO = new ArrayList<>();
            double distanciaTotal = 0;
            double duracionTotalRuta = 0;

            for (Tramo tramo : ruta.getTramos()) {
                DistanciaDTO d = geoService.calcularDistancia(new DistanciaGetDTO(
                        tramo.getLatitudOrigen(),
                        tramo.getLongitudOrigen(),
                        tramo.getLatitudDestino(),
                        tramo.getLongitudDestino()
                ));
                distanciaTotal += d.getKilometros();
                duracionTotalRuta += d.getDuracion();

                TramoTentativoGetDTO tramoDTO = TramoTentativoGetDTO.builder()
                        .origenDescripcion(tramo.getDescripcionOrigen())
                        .destinoDescripcion(tramo.getDescripcionDestino())
                        .latitudOrigen(tramo.getLatitudOrigen())
                        .longitudOrigen(tramo.getLongitudOrigen())
                        .latitudDestino(tramo.getLatitudDestino())
                        .longitudDestino(tramo.getLongitudDestino())
                        .tipoTramo(tramo.getTipo())
                        .estadoTramo(tramo.getEstado())
                        .distanciaEstimada(d.getKilometros())
                        .duracionEstimada(d.getDuracion())
                        .build();
                tramosDTO.add(tramoDTO);
            }

            double costoEstimado = distanciaTotal * 0.5; // Ejemplo: $0.5 por km

            RutaTentativaDTO rutaDTO = RutaTentativaDTO.builder()
                    .solicitudId(ruta.getSolicitudId())
                    .cantidadTramos(ruta.getTramos().size())
                    .cantidadDepositos(ruta.getTramos().size() - 1)
                    .distanciaTotalKm(distanciaTotal)
                    .duracionTotalMin((int) duracionTotalRuta)
                    .costoEstimadoTotal(costoEstimado)
                    .tramos(tramosDTO)
                    .build();

            rutasDTO.add(rutaDTO);
        }
        return rutasDTO;
    }
}


