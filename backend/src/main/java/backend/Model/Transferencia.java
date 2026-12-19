package backend.Model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

@Table("transferencias")
public class Transferencia implements Persistable<String> {

    @Id
    private String id;

    @Transient
    private String idempotencyKey;
    private Long cuentaOrigenId;
    private Long cuentaDestinoId;
    private long monto;
    private long gmf;
    private String estado;
    private Instant fechaHora;
    private String descripcion;

    @Transient
    private boolean nueva;

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    @Transient
    public boolean isNew() {
        return Boolean.TRUE.equals(this.nueva);
    }

    public boolean isNueva() {
        return nueva || id == null;
    }

    public void setNueva(boolean nueva) {
        this.nueva = nueva;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public Long getCuentaOrigenId() {
        return cuentaOrigenId;
    }

    public void setCuentaOrigenId(Long cuentaOrigenId) {
        this.cuentaOrigenId = cuentaOrigenId;
    }

    public Long getCuentaDestinoId() {
        return cuentaDestinoId;
    }

    public void setCuentaDestinoId(Long cuentaDestinoId) {
        this.cuentaDestinoId = cuentaDestinoId;
    }

    public long getMonto() {
        return monto;
    }

    public void setMonto(long monto) {
        this.monto = monto;
    }

    public long getGmf() {
        return gmf;
    }

    public void setGmf(long gmf) {
        this.gmf = gmf;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Instant getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Instant fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
