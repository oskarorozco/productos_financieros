package com.novatec.apiproductos.infrastructure.adapter.in.web;

import com.novatec.apiproductos.domain.model.EstadoProducto;
import com.novatec.apiproductos.domain.model.PaginaResultado;
import com.novatec.apiproductos.domain.model.Producto;
import com.novatec.apiproductos.domain.model.ProductoFiltro;
import com.novatec.apiproductos.domain.port.in.ProductoUseCase;
import com.novatec.apiproductos.infrastructure.adapter.in.web.dto.ActualizarProductoRequest;
import com.novatec.apiproductos.infrastructure.adapter.in.web.dto.ProductoResponse;
import com.novatec.apiproductos.infrastructure.adapter.in.web.dto.RegistrarProductoRequest;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/productos")
@Validated
@Tag(name = "Productos", description = "Gestión de los productos")
public class ProductoController {

    private final ProductoUseCase useCase;

    public ProductoController(ProductoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo producto")
    public ResponseEntity<ProductoResponse> registrar(@Valid @RequestBody RegistrarProductoRequest request) {
        Producto entrada = new Producto(
                null,
                request.codigo(),
                request.nombre(),
                request.tipo(),
                request.descripcion(),
                request.tasaInteresAnual(),
                request.montoMinimoApertura(),
                request.moneda(),
                request.estado(),
                null,
                null
        );
        Producto creado = useCase.registrar(entrada);
        return ResponseEntity.status(HttpStatus.CREATED).body(ProductoResponse.fromDomain(creado));
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consultar un producto por su código")
    public ResponseEntity<ProductoResponse> consultarPorCodigo(
            @PathVariable String codigo,
            @Parameter(description = "Si es true, oculta productos inactivos (uso de app de clientes)")
            @RequestParam(defaultValue = "false") boolean soloActivos) {
        return ResponseEntity.ok(ProductoResponse.fromDomain(useCase.consultarPorCodigo(codigo, soloActivos)));
    }

    @GetMapping
    @Operation(summary = "Listar productos paginados con filtros opcionales")
    public ResponseEntity<PaginaResultado<ProductoResponse>> listar(
            @RequestParam(required = false) String tipo,
            @Parameter(description = "Para la app de clientes enviar estado=ACTIVO")
            @RequestParam(required = false) EstadoProducto estado,
            @RequestParam(required = false) BigDecimal tasaMin,
            @RequestParam(required = false) BigDecimal tasaMax,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        PaginaResultado<Producto> resultado = useCase.listar(
                new ProductoFiltro(tipo, estado, tasaMin, tasaMax, page, size)
        );
        PaginaResultado<ProductoResponse> respuesta = new PaginaResultado<>(
                resultado.contenido().stream().map(ProductoResponse::fromDomain).toList(),
                resultado.pagina(),
                resultado.tamano(),
                resultado.totalElementos(),
                resultado.totalPaginas()
        );
        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Actualizar un producto existente")
    public ResponseEntity<ProductoResponse> actualizar(
            @PathVariable String codigo,
            @Valid @RequestBody ActualizarProductoRequest request) {
        Producto cambios = new Producto(
                null,
                codigo,
                request.nombre(),
                request.tipo(),
                request.descripcion(),
                request.tasaInteresAnual(),
                request.montoMinimoApertura(),
                request.moneda(),
                request.estado(),
                null,
                null
        );
        return ResponseEntity.ok(ProductoResponse.fromDomain(useCase.actualizar(codigo, cambios)));
    }

    @PatchMapping("/{codigo}/desactivar")
    @Operation(summary = "Desactivar lógicamente un producto (pasa a estado INACTIVO)")
    public ResponseEntity<ProductoResponse> desactivar(@PathVariable String codigo) {
        return ResponseEntity.ok(ProductoResponse.fromDomain(useCase.desactivar(codigo)));
    }
}
