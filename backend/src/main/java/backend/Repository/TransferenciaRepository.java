package backend.Repository;

import backend.Model.Transferencia;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface TransferenciaRepository extends ReactiveCrudRepository<Transferencia, String> {
    @Query("SELECT * FROM transferencias WHERE id = :id LIMIT 1")
    Mono<Transferencia> findByIdExacto(String id);
}