package back.flota.msflota;

import back.flota.msflota.DTOs.camion.CamionCreateDTO;
import back.flota.msflota.DTOs.camion.CamionDTO;
import back.flota.msflota.DTOs.camion.CamionUpdateDTO;
import back.flota.msflota.DTOs.transportista.TransportistaCreateDTO;
import back.flota.msflota.DTOs.transportista.TransportistaDTO;
import back.flota.msflota.Mappers.CamionMapper;
import back.flota.msflota.Mappers.TransportistaMapper;
import back.flota.msflota.models.Camion;
import back.flota.msflota.models.EstadoCamion;
import back.flota.msflota.models.Transportista;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MappersIntegrationTest {

    @Autowired
    private CamionMapper camionMapper;

    @Autowired
    private TransportistaMapper transportistaMapper;

    @Test
    void testCamionMapperToDTO() {
        // Arrange
        EstadoCamion estado = EstadoCamion.builder()
                .id(1L)
                .nombre("Disponible")
                .build();

        Transportista transportista = Transportista.builder()
                .id(UUID.randomUUID())
                .nombre("Juan")
                .apellido("Pérez")
                .dni("12345678")
                .email("juan@example.com")
                .telefono("123456789")
                .build();

        Camion camion = Camion.builder()
                .id(UUID.randomUUID())
                .dominio("ABC123")
                .marca("Scania")
                .modelo("R450")
                .anio(2023)
                .capacidadPeso(25000.0)
                .capacidadVolumen(80.0)
                .consumoPromedioLitro(35.0)
                .costoBaseKm(5.5)
                .estado(estado)
                .transportista(transportista)
                .build();

        // Act
        CamionDTO dto = camionMapper.toDTO(camion);

        // Assert
        assertNotNull(dto);
        assertEquals(camion.getId(), dto.getId());
        assertEquals(camion.getDominio(), dto.getDominio());
        assertEquals(camion.getMarca(), dto.getMarca());
        assertEquals(camion.getModelo(), dto.getModelo());
        assertEquals(estado.getId(), dto.getEstadoId());
        assertEquals(estado.getNombre(), dto.getEstadoNombre());
        assertEquals(transportista.getId(), dto.getTransportistaId());
        assertEquals(transportista.getNombre(), dto.getTransportistaNombre());
        assertEquals(transportista.getApellido(), dto.getTransportistaApellido());
    }

    @Test
    void testCamionMapperToEntity() {
        // Arrange
        CamionCreateDTO dto = CamionCreateDTO.builder()
                .dominio("XYZ789")
                .marca("Volvo")
                .modelo("FH16")
                .anio(2024)
                .capacidadPeso(30000.0)
                .capacidadVolumen(90.0)
                .consumoPromedioLitro(40.0)
                .costoBaseKm(6.0)
                .estadoId(1L)
                .transportistaId(UUID.randomUUID())
                .build();

        // Act
        Camion camion = camionMapper.toEntity(dto);

        // Assert
        assertNotNull(camion);
        assertNull(camion.getId()); // El ID no debe setearse en creación
        assertEquals(dto.getDominio(), camion.getDominio());
        assertEquals(dto.getMarca(), camion.getMarca());
        assertEquals(dto.getModelo(), camion.getModelo());
        assertNotNull(camion.getEstado());
        assertEquals(dto.getEstadoId(), camion.getEstado().getId());
        assertNotNull(camion.getTransportista());
        assertEquals(dto.getTransportistaId(), camion.getTransportista().getId());
    }

    @Test
    void testCamionMapperUpdateEntity() {
        // Arrange
        Camion camion = Camion.builder()
                .id(UUID.randomUUID())
                .dominio("OLD123")
                .marca("Mercedes")
                .modelo("Actros")
                .anio(2020)
                .capacidadPeso(20000.0)
                .capacidadVolumen(70.0)
                .consumoPromedioLitro(30.0)
                .costoBaseKm(4.5)
                .build();

        CamionUpdateDTO dto = CamionUpdateDTO.builder()
                .dominio("NEW123")
                .marca("Mercedes")
                .modelo("Actros 2023")
                .build();

        // Act
        camionMapper.updateEntityFromDTO(dto, camion);

        // Assert
        assertEquals("NEW123", camion.getDominio());
        assertEquals("Mercedes", camion.getMarca());
        assertEquals("Actros 2023", camion.getModelo());
        // Campos no actualizados deben permanecer igual
        assertEquals(2020, camion.getAnio());
        assertEquals(20000.0, camion.getCapacidadPeso());
    }

    @Test
    void testTransportistaMapperToDTO() {
        // Arrange
        UUID transportistaId = UUID.randomUUID();
        Transportista transportista = Transportista.builder()
                .id(transportistaId)
                .keycloakId(UUID.randomUUID())
                .nombre("María")
                .apellido("González")
                .dni("87654321")
                .email("maria@example.com")
                .telefono("987654321")
                .build();

        // Act
        TransportistaDTO dto = transportistaMapper.toDTO(transportista);

        // Assert
        assertNotNull(dto);
        assertEquals(transportista.getId(), dto.getId());
        assertEquals(transportista.getNombre(), dto.getNombre());
        assertEquals(transportista.getApellido(), dto.getApellido());
        assertEquals(transportista.getDni(), dto.getDni());
        assertEquals(transportista.getEmail(), dto.getEmail());
        assertEquals(transportista.getTelefono(), dto.getTelefono());
    }

    @Test
    void testTransportistaMapperToEntity() {
        // Arrange
        TransportistaCreateDTO dto = TransportistaCreateDTO.builder()
                .keycloakId(UUID.randomUUID())
                .nombre("Carlos")
                .apellido("López")
                .dni("11223344")
                .email("carlos@example.com")
                .telefono("112233445")
                .build();

        // Act
        Transportista transportista = transportistaMapper.toEntity(dto);

        // Assert
        assertNotNull(transportista);
        assertNull(transportista.getId()); // El ID no debe setearse en creación
        assertEquals(dto.getKeycloakId(), transportista.getKeycloakId());
        assertEquals(dto.getNombre(), transportista.getNombre());
        assertEquals(dto.getApellido(), transportista.getApellido());
        assertEquals(dto.getDni(), transportista.getDni());
        assertEquals(dto.getEmail(), transportista.getEmail());
        assertEquals(dto.getTelefono(), transportista.getTelefono());
    }

    @Test
    void testMappersAreInjected() {
        // Verifica que los mappers son inyectados correctamente por Spring
        assertNotNull(camionMapper);
        assertNotNull(transportistaMapper);
    }
}

