package models;

public class Dependencia {

    private Integer prefixo;
    private String nomeDependencia;

    public Dependencia() {
    }

    public Integer getPrefixo() {
        return prefixo;
    }

    public void setPrefixo(Integer prefixo) {
        this.prefixo = prefixo;
    }

    public String getNomeDependencia() {
        return nomeDependencia;
    }

    public void setNomeDependencia(String nomeDependencia) {
        this.nomeDependencia = nomeDependencia;
    }

    @Override
    public String toString() {
        return "Dependencia{" + "prefixo=" + prefixo + ", nomeDependencia=" + nomeDependencia + '}';
    }
}
