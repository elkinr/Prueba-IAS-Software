package backend.Service;

import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;

import backend.Dto.TransferenciaDtos.CrearTransferenciaRequest;
import backend.Dto.TransferenciaDtos.TransferenciaResponse;
import backend.Exception.DomainExceptions;

import backend.Exception.DomainExceptions.RecursoNoEncontradoException;
import backend.Exception.DomainExceptions.ReglaNegocioException;
import backend.Model.Cuenta;
import backend.Model.Transferencia;
import backend.Repository.CuentaRepository;
import backend.Repository.TransferenciaRepository;
import reactor.core.publisher.Mono;

@Service
public class TransferenciaService {

    private final CuentaRepository cuentaRepository;
    private final TransferenciaRepository transferenciaRepository;
    private final TransactionalOperator txOperator;

    public TransferenciaService(
            CuentaRepository cuentaRepository,
            TransferenciaRepository transferenciaRepository,
            TransactionalOperator txOperator) {
        this.cuentaRepository = cuentaRepository;
        this.transferenciaRepository = transferenciaRepository;
        this.txOperator = txOperator;
    }

    public Mono<TransferenciaResponse> obtenerPorId(String id) {
        return transferenciaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Transferencia no encontrada: " + id)))
                .map(this::toResponse);
    }

    private Mono<TransferenciaResponse> ejecutarTransferencia(String idempotencyKey, CrearTransferenciaRequest req) {
        String destinoNumero = req.cuentaDestinoNumero() == null ? "" : req.cuentaDestinoNumero().trim();

        if (destinoNumero.isBlank()) {
            return Mono.error(new IllegalArgumentException("La cuenta destino es obligatoria"));
        }

        return cuentaRepository.findByIdForUpdate(req.cuentaOrigenId())
                .switchIfEmpty(Mono.error(
                        new DomainExceptions.RecursoNoEncontradoException("Cuenta origen no encontrada")))
                .flatMap(origen -> cuentaRepository.findByNumeroExacto(destinoNumero)
                        .doOnNext(c -> System.out.println("DESTINO OK: " + c.getId() + " -> " + c.getNumero()))
                        .switchIfEmpty(Mono.error(
                                new DomainExceptions.RecursoNoEncontradoException("Cuenta destino no encontrada")))
                        .flatMap(destino -> {
                            if (origen.getId().equals(destino.getId())) {
                                return Mono.error(new IllegalArgumentException(
                                        "La cuenta origen y destino no pueden ser iguales"));
                            }

                            long gmf = calcularGmf(origen, req.monto());
                            long saldoOrigen = origen.getSaldoContable();
                            long saldoDestino = destino.getSaldoContable();

                            if (saldoOrigen < req.monto() + gmf) {
                                return Mono.error(new IllegalStateException("Saldo insuficiente"));
                            }

                            origen.setSaldoContable(saldoOrigen - req.monto() - gmf);
                            destino.setSaldoContable(saldoDestino + req.monto());

                            Transferencia transferencia = new Transferencia();
                            transferencia.setId("T-" + UUID.randomUUID().toString().substring(0, 8));
                            transferencia.setIdempotencyKey(idempotencyKey);
                            transferencia.setCuentaOrigenId(origen.getId());
                            transferencia.setCuentaDestinoId(destino.getId());
                            transferencia.setMonto(req.monto());
                            transferencia.setGmf(gmf);
                            transferencia.setEstado("APROBADA");
                            transferencia.setFechaHora(Instant.now());
                            transferencia.setDescripcion(req.descripcion());
                            transferencia.setNueva(true);

                            return cuentaRepository.save(origen)
                                    .then(cuentaRepository.save(destino))
                                    .then(transferenciaRepository.save(transferencia))
                                    .map(this::toResponse);
                        }));
    }

    private long calcularGmf(Cuenta origen, long monto) {
        if (Boolean.TRUE.equals(origen.getExentaGmf())) {
            return 0L;
        }
        return Math.round(monto * 0.004);
    }

    private TransferenciaResponse toResponse(Transferencia t) {
        return new TransferenciaResponse(
                t.getId(),
                t.getCuentaOrigenId(),
                t.getCuentaDestinoId(),
                t.getMonto(),
                t.getGmf(),
                t.getEstado(),
                t.getFechaHora(),
                t.getDescripcion());
    }

    public record FluxOrMonoCrear(Mono<TransferenciaResponse> mono) {
    }

public Mono<TransferenciaResponse> crear(String idempotencyKey, CrearTransferenciaRequest req) {
    return ejecutarTransferencia(idempotencyKey, req);
}

public Mono<TransferenciaResponse> crearReactive(String idempotencyKey, CrearTransferenciaRequest req) {
    return crear(idempotencyKey, req);
}

}
