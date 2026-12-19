package backend.Dto;

import java.time.Instant;

public record MovimientoResponse(
    String tipo,
    Long monto,
    String contraparteEnmascarada,
    Instant fechaHora,
    String estado,
    String descripcion
) {}
