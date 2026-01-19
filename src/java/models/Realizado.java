package models;

public class Realizado {

    private Integer anoRealizado;
    private Integer mesRealizado;
    private Double valor;
    private Item item;

    public Realizado() {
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

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    @Override
    public String toString() {
        return "Realizado{" + "anoRealizado=" + anoRealizado + ", mesRealizado=" + mesRealizado + ", valor=" + valor + ", item=" + item + '}';
    }

}
