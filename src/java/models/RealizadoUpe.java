package models;

public class RealizadoUpe {

    private Integer anoRealizado;
    private Integer mesRealizado;
    private Double valor;
    private Empresa empresa;

    public RealizadoUpe() {
    }

    public Integer getAnoRealizado() {
        return anoRealizado;
    }

    public void setAnoRealizado(Integer anoRealizado) {
        this.anoRealizado = anoRealizado;
    }

    public Integer getMesRealizado() {
        return mesRealizado;
    }

    public void setMesRealizado(Integer mesRealizado) {
        this.mesRealizado = mesRealizado;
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

    @Override
    public String toString() {
        return "RealizadoUpe{" + "anoRealizado=" + anoRealizado + ", mesRealizado=" + mesRealizado + ", valor=" + valor + ", empresa=" + empresa + '}';
    }

}
