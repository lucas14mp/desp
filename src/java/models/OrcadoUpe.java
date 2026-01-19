package models;

public class OrcadoUpe {

    private Integer anoOrcado;
    private Integer mesOrcado;
    private Double valor;
    private Empresa empresa;

    public OrcadoUpe() {
    }

    public Integer getAnoOrcado() {
        return anoOrcado;
    }

    public void setAnoOrcado(Integer anoOrcado) {
        this.anoOrcado = anoOrcado;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public Integer getMesOrcado() {
        return mesOrcado;
    }

    public void setMesOrcado(Integer mesOrcado) {
        this.mesOrcado = mesOrcado;
    }

    @Override
    public String toString() {
        return "OrcadoUpe{" + "anoOrcado=" + anoOrcado + ", mesOrcado=" + mesOrcado + ", valor=" + valor + ", empresa=" + empresa + '}';
    }

}
