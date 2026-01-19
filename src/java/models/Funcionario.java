package models;

public class Funcionario {

    private String chave;
    private Integer uorEquipe;
    private String nome;
    private Dependencia dependencia;
    private String nomeGuerra;
    private Integer uorDependencia;
    private String cargo;

    public Funcionario() {
    }

    public String getChave() {
        return chave;
    }

    public void setChave(String chave) {
        this.chave = chave;
    }

    public Integer getUorEquipe() {
        return uorEquipe;
    }

    public void setUorEquipe(Integer uorEquipe) {
        this.uorEquipe = uorEquipe;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Dependencia getDependencia() {
        return dependencia;
    }

    public void setDependencia(Dependencia dependencia) {
        this.dependencia = dependencia;
    }

    public String getNomeGuerra() {
        return nomeGuerra;
    }

    public void setNomeGuerra(String nomeGuerra) {
        this.nomeGuerra = nomeGuerra;
    }

    public Integer getUorDependencia() {
        return uorDependencia;
    }

    public void setUorDependencia(Integer uorDependencia) {
        this.uorDependencia = uorDependencia;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    @Override
    public String toString() {
        return "Funcionario{" + "chave=" + chave + ", uorEquipe=" + uorEquipe + ", nome=" + nome + ", dependencia=" + dependencia + ", nomeGuerra=" + nomeGuerra + ", uorDependencia=" + uorDependencia + ", cargo=" + cargo + '}';
    }

}
