package models;

public class GrupoItem {

    private Integer idGrupo;
    private String nomeGrupo;
    private Dependencia dependencia;

    public GrupoItem() {
    }

    public Integer getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(Integer idGrupo) {
        this.idGrupo = idGrupo;
    }

    public String getNomeGrupo() {
        return nomeGrupo;
    }

    public void setNomeGrupo(String nomeGrupo) {
        this.nomeGrupo = nomeGrupo;
    }

    public Dependencia getDependencia() {
        return dependencia;
    }

    public void setDependencia(Dependencia dependencia) {
        this.dependencia = dependencia;
    }

    @Override
    public String toString() {
        return "GrupoItem{" + "idGrupo=" + idGrupo + ", nomeGrupo=" + nomeGrupo + ", dependencia=" + dependencia + '}';
    }

}
