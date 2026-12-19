package backend.Dto;

import java.time.Instant;

public final class TransferenciaDtos {

    private TransferenciaDtos() {}

    public record CrearTransferenciaRequest(
        Long cuentaOrigenId,
        Long cuentaDestinoId,
        String cuentaDestinoNumero,
        Long monto,
        String descripcion
    ) {}

    public record TransferenciaResponse(
        String id,
        Long cuentaOrigenId,
        Long cuentaDestinoId,
        long monto,
        long gmf,
        String estado,
        Instant fechaHora,
        String descripcion
) {}
}