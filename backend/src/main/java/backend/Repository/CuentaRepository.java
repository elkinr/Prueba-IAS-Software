package backend.Repository;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import backend.Model.Cuenta;
import reactor.core.publisher.Mono;

public interface CuentaRepository extends ReactiveCrudRepository<Cuenta, Long> {

    Mono<Cuenta> findByNumero(String numero);

    @Query("SELECT * FROM cuentas WHERE TRIM(numero) = TRIM(:numero) LIMIT 1")
    Mono<Cuenta> findByNumeroExacto(String numero);

    @Query("SELECT * FROM cuentas WHERE id = :id FOR UPDATE")
    Mono<Cuenta> findByIdForUpdate(Long origenId);
}