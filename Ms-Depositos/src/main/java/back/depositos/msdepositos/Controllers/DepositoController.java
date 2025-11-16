package back.depositos.msdepositos.Controllers;

import back.depositos.msdepositos.DTOs.request.DepositoRequestDTO;
import back.depositos.msdepositos.DTOs.request.EntradaContenedorDTO;
import back.depositos.msdepositos.DTOs.response.ContenedorEnDepositoResponseDTO;
import back.depositos.msdepositos.DTOs.response.DepositoConContenedoresDTO;
import back.depositos.msdepositos.DTOs.response.DepositoDisponibleDTO;
import back.depositos.msdepositos.DTOs.response.DepositoResponseDTO;
import back.depositos.msdepositos.Exceptions.ErrorResponse;
import back.depositos.msdepositos.Services.DepositoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import back.depositos.msdepositos.Models.EstadoDeposito;

@RestController
@RequestMapping("/api/depositos")
@Tag(name = "Depósitos", description = "API para la gestión de depósitos")
public class DepositoController {
        @Autowired
        private DepositoService depositoService;

        @Operation(summary = "Obtener todos los depósitos", description = "Retorna una lista de todos los depósitos registrados")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Lista de depósitos obtenida exitosamente")
        })
        @GetMapping
        public ResponseEntity<List<DepositoResponseDTO>> obtenerTodos(
                        @Parameter(description = "Nombre del depósito para filtrar") @RequestParam(required = false) String nombre) {
                List<DepositoResponseDTO> depositos = depositoService.obtenerTodos(nombre);
                return ResponseEntity.ok(depositos);
        }

        @Operation(summary = "Obtener un depósito por ID", description = "Retorna un depósito específico según su ID")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Depósito encontrado", content = @Content(schema = @Schema(implementation = DepositoResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Depósito no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        })
        @GetMapping("/{id}")
        public ResponseEntity<DepositoConContenedoresDTO> obtenerPorId(
                        @Parameter(description = "ID del depósito") @PathVariable String id,
                        @RequestParam(required = false, defaultValue = "false") boolean incluirRetirados) {
                DepositoConContenedoresDTO deposito = depositoService.buscarDeposito(UUID.fromString(id), incluirRetirados);
                return ResponseEntity.ok(deposito);
        }

        @GetMapping("/disponibles")
        public ResponseEntity<List<DepositoDisponibleDTO>> obtenerDepositosDisponibles() {
                List<DepositoDisponibleDTO> depositosDisponibles = depositoService.getDepositosDisponibles();
                return ResponseEntity.ok(depositosDisponibles);
        }

        @Operation(summary = "Crear un nuevo depósito", description = "Crea un nuevo depósito en el sistema")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "201", description = "Depósito creado exitosamente", content = @Content(schema = @Schema(implementation = DepositoResponseDTO.class))),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PostMapping
        public ResponseEntity<DepositoResponseDTO> guardarDeposito(
                        @Valid @RequestBody DepositoRequestDTO depositoRequestDTO) {
                DepositoResponseDTO depositoGuardado = depositoService.guardarDeposito(depositoRequestDTO);
                return ResponseEntity.status(HttpStatus.CREATED).body(depositoGuardado);
        }

        @Operation(summary = "Actualizar un depósito", description = "Actualiza los datos de un depósito existente")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Depósito actualizado exitosamente", content = @Content(schema = @Schema(implementation = DepositoResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Depósito no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PutMapping("/{id}")
        public ResponseEntity<DepositoResponseDTO> updateDeposito(
                        @Parameter(description = "ID del depósito") @PathVariable String id,
                        @Valid @RequestBody DepositoRequestDTO depositoRequestDTO) {
                return ResponseEntity.ok(depositoService.updateDeposito(UUID.fromString(id), depositoRequestDTO));
        }

        @Operation(summary = "Cambiar el estado de un depósito", description = "Cambia sólo el estado del depósito usando el enum EstadoDeposito como request param")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "200", description = "Estado actualizado", content = @Content(schema = @Schema(implementation = DepositoResponseDTO.class))),
                        @ApiResponse(responseCode = "404", description = "Depósito no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        })
        @PatchMapping("/{id}/estado")
        public ResponseEntity<DepositoResponseDTO> changeEstado(
                        @Parameter(description = "ID del depósito") @PathVariable UUID id,
                        @Parameter(description = "Estado del depósito") @RequestParam EstadoDeposito estado) {
                return ResponseEntity.ok(depositoService.changeEstado(id, estado));
        }

        @Operation(summary = "Eliminar un depósito", description = "Elimina un depósito del sistema")
        @ApiResponses(value = {
                        @ApiResponse(responseCode = "204", description = "Depósito eliminado exitosamente"),
                        @ApiResponse(responseCode = "404", description = "Depósito no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> borrarDeposito(
                        @Parameter(description = "ID del depósito") @PathVariable String id) {
                depositoService.borrarDeposito(UUID.fromString(id));
                return ResponseEntity.noContent().build();
        }

        @PostMapping("/{id}/contenedores/ingreso")
        public ResponseEntity<ContenedorEnDepositoResponseDTO> ingresarContenedorEnDeposito(
                        @PathVariable UUID id,
                        @RequestBody EntradaContenedorDTO contenedor) {
                ContenedorEnDepositoResponseDTO response = depositoService.registrarEntradaContenedor(id, contenedor);
                return ResponseEntity.ok(response);
        }

        @PatchMapping("/{id}/contenedores/{contenedorId}/salida")
        public ResponseEntity<ContenedorEnDepositoResponseDTO> registrarSalidaContenedor(
                        @PathVariable UUID id,
                        @PathVariable UUID contenedorId) {
                ContenedorEnDepositoResponseDTO response = depositoService.registrarSalidaContenedor(id, contenedorId);
                return ResponseEntity.ok(response);
        }

        @DeleteMapping("/contenedores/{contenedorId}")
        public ResponseEntity<Void> eliminarContenedorDeDeposito(
                        @PathVariable UUID contenedorId) {
                depositoService.eliminarContenedorDeDeposito(contenedorId);
                return ResponseEntity.noContent().build();
        }
}
