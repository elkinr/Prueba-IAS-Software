package backend.Dto;

public class CuentaDto {

    private CuentaDto() {}

    public record CuentaResponse(
        Long id,
        String numero,
        String titularId,
        String tipoTitular,
        String tipoCuenta,
        Long saldoContable,
        Long saldoEnCanje,
        Long saldoDisponible,
        Boolean exentaGmf,
        Long acumuladoExentoMes,
        String estado
    ) {}
    
}

