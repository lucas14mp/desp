package models;

public class Empresa {

    private String itemUpe;
    private int ior;
    private int prefixo;
    private String nomeEmpresa;
    private String tipo;
    private int codVisao;
    private String nomeVisao;

    public Empresa() {

    }

    public String getItemUpe() {
        return itemUpe;
    }

    public void setItemUpe(String itemUpe) {
        this.itemUpe = itemUpe;
    }

    public int getIor() {
        return ior;
    }

    public void setIor(int ior) {
        this.ior = ior;
    }

    public int getPrefixo() {
        return prefixo;
    }

    public void setPrefixo(int prefixo) {
        this.prefixo = prefixo;
    }

    public String getNomeEmpresa() {
        return nomeEmpresa;
    }

    public void setNomeEmpresa(String nomeEmpresa) {
        this.nomeEmpresa = nomeEmpresa;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;

    }

    public int getCodVisao() {
        return codVisao;
    }

    public void setCodVisao(int codVisao) {
        this.codVisao = codVisao;
    }

    public String getNomeVisao() {
        return nomeVisao;
    }

    public void setNomeVisao(String nomeVisao) {
        this.nomeVisao = nomeVisao;
    }

    @Override
    public String toString() {
        return "Empresa{"
                + "prefixo=" + prefixo
                + ", tipo='" + tipo + '\''
                + ", itemUpe='" + itemUpe + '\''
                + ", nomeEmpresa='" + nomeEmpresa + '\''
                + '}';
    }

}
