/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.time.LocalDateTime;
import interfaces.IPremissa;

public class PremissaAudit implements IPremissa{

    private Integer idPremissa;
    private LocalDateTime dataHoraPreenchimento;
    private String premissa;
    private Funcionario funcionario;
    private Dependencia dependencia;
    private Integer statusGestor;
    

    public PremissaAudit() {
    }

    @Override
    public Integer getIdPremissa() {
        return idPremissa;
    }

    @Override
    public void setIdPremissa(Integer idPremissa) {
        this.idPremissa = idPremissa;
    }

    @Override
    public LocalDateTime getDataHoraPreenchimento() {
        return dataHoraPreenchimento;
    }

    @Override
    public void setDataHoraPreenchimento(LocalDateTime dataHoraPreenchimento) {
        this.dataHoraPreenchimento = dataHoraPreenchimento;
    }

    @Override
    public String getPremissa() {
        return premissa;
    }

    @Override
    public void setPremissa(String premissa) {
        this.premissa = premissa;
    }

    @Override
    public Funcionario getFuncionario() {
        return funcionario;
    }

    @Override
    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    @Override
    public Dependencia getDependencia() {
        return dependencia;
    }

    @Override
    public void setDependencia(Dependencia dependencia) {
        this.dependencia = dependencia;
    }

    @Override
    public Integer getStatusGestor() {
        return statusGestor;
    }

    @Override
    public void setStatusGestor(Integer statusGestor) {
        this.statusGestor = statusGestor;
    }
}
