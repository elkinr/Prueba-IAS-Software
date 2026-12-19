package backend.Repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import backend.Model.Transferencia;
import reactor.core.publisher.Mono;

public interface TransferenciaRepository extends ReactiveCrudRepository<Transferencia, String> {

    Mono<Transferencia> findByIdempotencyKey(String idempotencyKey);
}
