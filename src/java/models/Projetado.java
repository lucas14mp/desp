/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author T1092408
 */
public class Projetado {
    
    private Integer anoProjetado;
    private Integer mesProjetado;
    private Double valor;
    private Item item;

    public Projetado() {
    }
    
    

    public Integer getAnoProjetado() {
        return anoProjetado;
    }

    public void setAnoProjetado(Integer anoProjetado) {
        this.anoProjetado = anoProjetado;
    }

    public Integer getMesProjetado() {
        return mesProjetado;
    }

    public void setMesProjetado(Integer mesProjetado) {
        this.mesProjetado = mesProjetado;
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
    
}
