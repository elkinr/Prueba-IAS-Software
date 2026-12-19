package backend.Service;

import org.springframework.stereotype.Service;
import backend.Dto.CuentaDto.CuentaResponse;
import backend.Dto.MovimientoResponse;
import backend.Exception.DomainExceptions.RecursoNoEncontradoException;
import backend.Exception.DomainExceptions.ReglaNegocioException;
import backend.Model.Cuenta;
import backend.Repository.CuentaRepository;
import backend.Repository.MovimientoQueryRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class CuentaService {

    private final CuentaRepository cuentaRepository;
    private final MovimientoQueryRepository movimientoQueryRepository;

    public CuentaService(
            CuentaRepository cuentaRepository,
            MovimientoQueryRepository movimientoQueryRepository) {
        this.cuentaRepository = cuentaRepository;
        this.movimientoQueryRepository = movimientoQueryRepository;
    }

    public Flux<CuentaResponse> listar() {
        return cuentaRepository.findAll().map(this::toResponse);
    }

    public Mono<CuentaResponse> obtenerPorId(Long id) {
        return cuentaRepository.findById(id)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Cuenta no encontrada: " + id)))
                .map(this::toResponse);
    }

    public Flux<MovimientoResponse> listarMovimientos(Long cuentaId, int limit, int offset) {
        if (limit < 1 || limit > 100 || offset < 0) {
            return Flux.error(new ReglaNegocioException("Parámetros de paginación inválidos"));
        }
        return cuentaRepository.findById(cuentaId)
                .switchIfEmpty(Mono.error(new RecursoNoEncontradoException("Cuenta no encontrada: " + cuentaId)))
                .flatMapMany(c -> movimientoQueryRepository.listarPorCuenta(cuentaId, limit, offset));
    }

    private CuentaResponse toResponse(Cuenta c) {
        long contable = c.getSaldoContable() == null ? 0L : c.getSaldoContable();
        long canje = c.getSaldoEnCanje() == null ? 0L : c.getSaldoEnCanje();
        return new CuentaResponse(
                c.getId(),
                c.getNumero(),
                c.getTitularId(),
                c.getTipoTitular(),
                c.getTipoCuenta(),
                contable,
                canje,
                contable - canje,
                c.getExentaGmf(),
                c.getAcumuladoExentoMes(),
                c.getEstado());
    }

}
