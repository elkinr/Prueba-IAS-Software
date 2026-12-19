package backend.Model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("cuentas")
public class Cuenta {
    
    @Id
    private Long id;

    private String numero;

    @Column("titular_id")
    private String titularId;

    @Column("tipo_titular")
    private String tipoTitular;

    @Column("tipo_cuenta")
    private String tipoCuenta;

    @Column("saldo_contable")
    private Long saldoContable;

    @Column("saldo_en_canje")
    private Long saldoEnCanje;

    @Column("exenta_gmf")
    private Boolean exentaGmf;

    @Column("acumulado_exento_mes")
    private Long acumuladoExentoMes;

    private String estado;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getTitularId() {
        return titularId;
    }

    public void setTitularId(String titularId) {
        this.titularId = titularId;
    }

    public String getTipoTitular() {
        return tipoTitular;
    }

    public void setTipoTitular(String tipoTitular) {
        this.tipoTitular = tipoTitular;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(String tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public Long getSaldoContable() {
        return saldoContable;
    }

    public void setSaldoContable(Long saldoContable) {
        this.saldoContable = saldoContable;
    }

    public Long getSaldoEnCanje() {
        return saldoEnCanje;
    }

    public void setSaldoEnCanje(Long saldoEnCanje) {
        this.saldoEnCanje = saldoEnCanje;
    }

    public Boolean getExentaGmf() {
        return exentaGmf;
    }

    public void setExentaGmf(Boolean exentaGmf) {
        this.exentaGmf = exentaGmf;
    }

    public Long getAcumuladoExentoMes() {
        return acumuladoExentoMes;
    }

    public void setAcumuladoExentoMes(Long acumuladoExentoMes) {
        this.acumuladoExentoMes = acumuladoExentoMes;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    
}
