package backend.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import backend.Dto.CuentaDto.CuentaResponse;
import backend.Dto.MovimientoResponse;
import backend.Service.CuentaService;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/cuentas")
public class CuentaController {
    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GetMapping
    public Flux<CuentaResponse> listar() {
        return cuentaService.listar();
    }

    @GetMapping("/{id}")
    public Mono<CuentaResponse> obtenerPorId(@PathVariable Long id) {
        return cuentaService.obtenerPorId(id);
    }

    @GetMapping("/{id}/movimientos")
    public Flux<MovimientoResponse> listarMovimientos(
        @PathVariable Long id,
        @RequestParam(defaultValue = "20") int limit,
        @RequestParam(defaultValue = "0") int offset
    ) {
        return cuentaService.listarMovimientos(id, limit, offset);
    }
}
