package backend.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import backend.Dto.TransferenciaDtos.CrearTransferenciaRequest;
import backend.Dto.TransferenciaDtos.TransferenciaResponse;
import backend.Service.TransferenciaService;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/transferencia")
public class TransferenciaController {
    private final TransferenciaService transferenciaService;

    public TransferenciaController(TransferenciaService transferenciaService) {
        this.transferenciaService = transferenciaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<TransferenciaResponse> crear(
        @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
        @Validated @RequestBody CrearTransferenciaRequest request
    ) {
        return transferenciaService.crearReactive(idempotencyKey, request);
    }

    @GetMapping("/{id}")
    public Mono<TransferenciaResponse> obtenerPorId(@PathVariable String id) {
        return transferenciaService.obtenerPorId(id);
    }
}
