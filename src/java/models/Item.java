package models;

public class Item {

    private Integer idItem;
    private String nomeItem;
    private Dependencia dependencia;
    private GrupoItem grupoItem;

    public Item() {
    }

    public Integer getIdItem() {
        return idItem;
    }

    public void setIdItem(Integer idItem) {
        this.idItem = idItem;
    }

    public String getNomeItem() {
        return nomeItem;
    }

    public void setNomeItem(String nomeItem) {
        this.nomeItem = nomeItem;
    }

    public Dependencia getDependencia() {
        return dependencia;
    }

    public void setDependencia(Dependencia dependencia) {
        this.dependencia = dependencia;
    }

    public GrupoItem getGrupoItem() {
        return grupoItem;
    }

    public void setGrupoItem(GrupoItem grupoItem) {
        this.grupoItem = grupoItem;
    }

    @Override
    public String toString() {
        return "Item{" + "idItem=" + idItem + ", nomeItem=" + nomeItem + ", dependencia=" + dependencia + ", grupoItem=" + grupoItem + '}';
    }

}
