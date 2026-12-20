package com.novatec.apisolicitudes.infrastructure.adapter.in.web;

import com.novatec.apisolicitudes.domain.model.Solicitud;
import com.novatec.apisolicitudes.domain.port.in.SolicitudUseCase;
import com.novatec.apisolicitudes.infrastructure.adapter.in.web.dto.RegistrarSolicitudRequest;
import com.novatec.apisolicitudes.infrastructure.adapter.in.web.dto.SolicitudResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/solicitudes")
@RequiredArgsConstructor
@Tag(name = "Solicitudes", description = "Gestión de solicitudes de apertura de productos")
public class SolicitudController {
    private final SolicitudUseCase useCase;

    @PostMapping
    @Operation(summary = "Crear una solicitud de apertura (queda PENDIENTE o RECHAZADA con motivo)")
    public ResponseEntity<SolicitudResponse> crear(@Valid @RequestBody RegistrarSolicitudRequest request) {
        Solicitud creada = useCase.crear(
                request.numeroDocumentoCliente(),
                request.codigoProducto(),
                request.montoInicial(),
                request.moneda()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(SolicitudResponse.fromDomain(creada));
    }

    @PatchMapping("/{id}/aprobar")
    @Operation(summary = "Aprobar una solicitud en estado PENDIENTE (acción del asesor)")
    public ResponseEntity<SolicitudResponse> aprobar(@PathVariable Long id) {
        return ResponseEntity.ok(SolicitudResponse.fromDomain(useCase.aprobar(id)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar una solicitud por su identificador")
    public ResponseEntity<SolicitudResponse> consultarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(SolicitudResponse.fromDomain(useCase.consultarPorId(id)));
    }

    @GetMapping("/cliente/{numeroDocumento}")
    @Operation(summary = "Listar todas las solicitudes de un cliente")
    public ResponseEntity<List<SolicitudResponse>> listarPorCliente(@PathVariable String numeroDocumento) {
        List<SolicitudResponse> respuesta = useCase.listarPorCliente(numeroDocumento)
                .stream()
                .map(SolicitudResponse::fromDomain)
                .toList();
        return ResponseEntity.ok(respuesta);
    }
}
