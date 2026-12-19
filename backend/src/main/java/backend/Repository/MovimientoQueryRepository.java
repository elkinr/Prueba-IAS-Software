package backend.Repository;

import java.time.Instant;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

import backend.Dto.MovimientoResponse;
import reactor.core.publisher.Flux;

@Repository
public class MovimientoQueryRepository {
    private final DatabaseClient db;

    public MovimientoQueryRepository(DatabaseClient db) {
        this.db = db;
    }

    public Flux<MovimientoResponse> listarPorCuenta(Long cuentaId, int limit, int offset) {
        String sql = """
            SELECT tipo, monto, contraparte_enmascarada, fecha_hora, estado, descripcion
            FROM (
                SELECT
                    'DEBITO' AS tipo,
                    t.monto AS monto,
                    CONCAT('***', RIGHT(cd.numero, 4)) AS contraparte_enmascarada,
                    t.fecha_hora AS fecha_hora,
                    t.estado AS estado,
                    t.descripcion AS descripcion
                FROM transferencias t
                JOIN cuentas cd ON cd.id = t.cuenta_destino_id
                WHERE t.cuenta_origen_id = :cuentaId
                UNION ALL
                SELECT
                    'CREDITO' AS tipo,
                    t.monto AS monto,
                    CONCAT('***', RIGHT(co.numero, 4)) AS contraparte_enmascarada,
                    t.fecha_hora AS fecha_hora,
                    t.estado AS estado,
                    t.descripcion AS descripcion
                FROM transferencias t
                JOIN cuentas co ON co.id = t.cuenta_origen_id
                WHERE t.cuenta_destino_id = :cuentaId
            ) mov
            ORDER BY fecha_hora DESC
            LIMIT :limit OFFSET :offset
            """;

        return db.sql(sql)
            .bind("cuentaId", cuentaId)
            .bind("limit", limit)
            .bind("offset", offset)
            .map((row, meta) -> new MovimientoResponse(
                row.get("tipo", String.class),
                row.get("monto", Long.class),
                row.get("contraparte_enmascarada", String.class),
                row.get("fecha_hora", Instant.class),
                row.get("estado", String.class),
                row.get("descripcion", String.class)
            ))
            .all();
    }
}
