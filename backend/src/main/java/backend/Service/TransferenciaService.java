package backend.Service;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;

import backend.Dto.TransferenciaDtos.CrearTransferenciaRequest;
import backend.Dto.TransferenciaDtos.TransferenciaResponse;
import backend.Exception.DomainExceptions.ConflictoEstadoException;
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
        TransactionalOperator txOperator
    ) {
        this.cuentaRepository = cuentaRepository;
        this.transferenciaRepository = transferenciaRepository;
        this.txOperator = txOperator;
    }

    public Mono<TransferenciaResponse> crearReactive(String idempotencyKey, CrearTransferenciaRequest req) {
        if (req.cuentaOrigenId().equals(req.cuentaDestinoId())) {
            return Mono.error(new ReglaNegocioException("La cuenta origen y destino no pueden ser iguales"));
        }

        Mono<TransferenciaResponse> existente = (idempotencyKey == null || idempotencyKey.isBlank())
            ? Mono.empty()
            : transferenciaRepository.findByIdempotencyKey(idempotencyKey).map(this::toResponse);

        Mono<TransferenciaResponse> operacion = existente.switchIfEmpty(
            Mono.defer(() -> ejecutarTransferencia(idempotencyKey, req))
        );

        return operacion.as(txOperator::transactional);
    }

    public Mono<TransferenciaResponse> obtenerPorId(String id) {
        return transferenciaRepository.findById(id)
            .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Transferencia no encontrada: " + id)))
            .map(this::toResponse);
    }

    private Mono<TransferenciaResponse> ejecutarTransferencia(String idempotencyKey, CrearTransferenciaRequest req) {
        return cuentaRepository.findByIdForUpdate(req.cuentaOrigenId())
            .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Cuenta origen no encontrada")))
            .flatMap(origen -> cuentaRepository.findByIdForUpdate(req.cuentaDestinoId())
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Cuenta destino no encontrada")))
                .flatMap(destino -> {
                    if (!"ACTIVA".equals(origen.getEstado()) || !"ACTIVA".equals(destino.getEstado())) {
                        return Mono.error(new ConflictoEstadoException("Una de las cuentas no está ACTIVA"));
                    }

                    long contable = origen.getSaldoContable() == null ? 0L : origen.getSaldoContable();
                    long canje = origen.getSaldoEnCanje() == null ? 0L : origen.getSaldoEnCanje();
                    long disponible = contable - canje;
                    long gmf = calcularGmf(origen, req.monto());
                    long totalDebito = req.monto() + gmf;

                    if (disponible < totalDebito) {
                        return Mono.error(new ReglaNegocioException("Saldo disponible insuficiente"));
                    }

                    origen.setSaldoContable(contable - totalDebito);
                    long saldoDestino = destino.getSaldoContable() == null ? 0L : destino.getSaldoContable();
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
                })
            );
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
            t.getDescripcion()
        );
    }
    
    public record FluxOrMonoCrear(Mono<TransferenciaResponse> mono) {}

    public Mono<TransferenciaResponse> crear(String idempotencyKey, CrearTransferenciaRequest req) {
    if (req.cuentaOrigenId().equals(req.cuentaDestinoId())) {
        return Mono.error(new ReglaNegocioException("La cuenta origen y destino no pueden ser iguales"));
    }

    String clave = (idempotencyKey == null || idempotencyKey.isBlank()) ? null : idempotencyKey.trim();

    Mono<TransferenciaResponse> existente = (clave == null)
        ? Mono.empty()
        : transferenciaRepository.findByIdempotencyKey(clave).map(this::toResponse);

    return existente
        .switchIfEmpty(Mono.defer(() -> ejecutarTransferencia(clave, req)))
        .as(txOperator::transactional);
}
}
