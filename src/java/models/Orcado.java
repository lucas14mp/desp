package models;

public class Orcado {

    private Integer anoOrcado;
    private Integer mesOrcado;
    private Double valor;
    private Item item;

    public Orcado() {
    }

    public Integer getMesOrcado() {
        return mesOrcado;
    }

    public void setMesOrcado(Integer mesOrcado) {
        this.mesOrcado = mesOrcado;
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

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    @Override
    public String toString() {
        return "Orcado{" + "anoOrcado=" + anoOrcado + ", valor=" + valor + ", item=" + item + '}';
    }

}
